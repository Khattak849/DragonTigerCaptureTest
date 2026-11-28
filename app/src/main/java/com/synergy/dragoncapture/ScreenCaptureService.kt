package com.synergy.dragoncapture

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean

class ScreenCaptureService : Service() {
    companion object {
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val EXTRA_START_PAUSED = "start_paused"
        const val ACTION_PAUSE_SAVING = "com.synergy.dragoncapture.PAUSE_SAVING"
        const val ACTION_RESUME_SAVING = "com.synergy.dragoncapture.RESUME_SAVING"
        private const val CHANNEL_ID = "capture_test"
        private const val NOTIFICATION_ID = 101
    }

    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var lastFrameSavedAt = 0L
    private val savingFrame = AtomicBoolean(false)
    @Volatile private var firstFrameReported = false
    @Volatile private var capturePaused = false

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE_SAVING -> {
                capturePaused = true
                updateNotification("Preview محفوظ ہے؛ ایپ کھلی ہونے پر Capture محفوظ کرنا رکا ہوا ہے۔")
                return START_NOT_STICKY
            }
            ACTION_RESUME_SAVING -> {
                capturePaused = false
                updateNotification("گیم کی اسکرین سے Frames محفوظ کیے جا رہے ہیں۔")
                return START_NOT_STICKY
            }
        }

        createNotificationChannel()
        capturePaused = intent?.getBooleanExtra(EXTRA_START_PAUSED, false) ?: false
        startForeground(NOTIFICATION_ID, buildNotification(
            if (capturePaused) "ایپ کھلی ہے؛ گیم پر واپس جائیں تاکہ Frames محفوظ ہوں۔"
            else "Waiting for the first screen frame."
        ))

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        @Suppress("DEPRECATION")
        val resultData = intent?.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
        if (resultData == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = manager.getMediaProjection(resultCode, resultData)
        projection?.registerCallback(projectionCallback, null)

        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)

        val width = metrics.widthPixels
        val height = metrics.heightPixels
        val density = metrics.densityDpi

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 3)
        imageReader?.setOnImageAvailableListener({ reader ->
            val image = reader.acquireLatestImage() ?: return@setOnImageAvailableListener
            image.use {
                val now = System.currentTimeMillis()
                if (!capturePaused && now - lastFrameSavedAt >= 1000L && savingFrame.compareAndSet(false, true)) {
                    lastFrameSavedAt = now
                    try {
                        saveLatestFrame(it)
                        if (!firstFrameReported) {
                            firstFrameReported = true
                            updateNotification("Screen frames received. Latest game frame saved.")
                        }
                    } catch (_: Exception) {
                        updateNotification("A frame arrived, but saving the preview failed.")
                    } finally {
                        savingFrame.set(false)
                    }
                }
            }
        }, null)

        virtualDisplay = projection?.createVirtualDisplay(
            "DragonTigerCaptureTest",
            width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, null
        )
        return START_NOT_STICKY
    }

    private fun saveLatestFrame(image: Image) {
        val plane = image.planes[0]
        val buffer = plane.buffer
        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride
        val rowPadding = rowStride - pixelStride * image.width
        val paddedWidth = image.width + rowPadding / pixelStride

        val paddedBitmap = Bitmap.createBitmap(paddedWidth, image.height, Bitmap.Config.ARGB_8888)
        buffer.rewind()
        paddedBitmap.copyPixelsFromBuffer(buffer)
        val bitmap = if (paddedWidth == image.width) paddedBitmap
            else Bitmap.createBitmap(paddedBitmap, 0, 0, image.width, image.height)
        if (bitmap !== paddedBitmap) paddedBitmap.recycle()

        val output = File(filesDir, "latest_frame.jpg")
        FileOutputStream(output).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
            stream.flush()
        }
        bitmap.recycle()
    }

    private fun updateNotification(message: String) {
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .notify(NOTIFICATION_ID, buildNotification(message))
    }

    private fun buildNotification(message: String): Notification =
        Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Dragon Tiger Capture Test 0.3")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setOngoing(true)
            .build()

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Screen capture test", NotificationManager.IMPORTANCE_LOW
            )
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        virtualDisplay?.release()
        imageReader?.setOnImageAvailableListener(null, null)
        imageReader?.close()
        projection?.unregisterCallback(projectionCallback)
        projection?.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
