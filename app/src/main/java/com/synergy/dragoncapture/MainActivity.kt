package com.synergy.dragoncapture

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {
    private val requestCapture = 4101
    private lateinit var status: TextView
    private lateinit var preview: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
        }
        val title = TextView(this).apply {
            text = "Dragon Tiger Capture Test 0.2"
            textSize = 22f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Start capture, switch to the game, wait a few seconds, then return here."
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 20)
        }
        val start = Button(this).apply {
            text = "Start Screen Capture"
            setOnClickListener {
                val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                startActivityForResult(manager.createScreenCaptureIntent(), requestCapture)
            }
        }
        val viewFrame = Button(this).apply {
            text = "View Latest Captured Frame"
            setOnClickListener { showLatestFrame() }
        }
        val stop = Button(this).apply {
            text = "Stop Capture"
            setOnClickListener {
                stopService(Intent(this@MainActivity, ScreenCaptureService::class.java))
                status.text = "Capture stopped."
            }
        }
        preview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(0, 12, 0, 12)
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(start)
        layout.addView(viewFrame)
        layout.addView(stop)
        layout.addView(preview, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(layout)
    }

    private fun showLatestFrame() {
        val file = File(filesDir, "latest_frame.jpg")
        if (!file.exists()) {
            status.text = "No frame saved yet. Start capture and wait for a game screen."
            preview.setImageDrawable(null)
            return
        }
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
        if (bitmap == null) {
            status.text = "The saved frame could not be decoded."
            return
        }
        preview.setImageBitmap(bitmap)
        status.text = "Latest captured frame: ${bitmap.width} × ${bitmap.height}. Check whether the game is visible."
    }

    @Deprecated("Deprecated by Android, retained for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestCapture) {
            if (resultCode == RESULT_OK && data != null) {
                val service = Intent(this, ScreenCaptureService::class.java).apply {
                    putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                    putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
                }
                startForegroundService(service)
                status.text = "Permission granted. Return to the game for 5–10 seconds, then view the latest frame."
            } else {
                status.text = "Permission was not granted. No screen capture is running."
            }
        }
    }
}
