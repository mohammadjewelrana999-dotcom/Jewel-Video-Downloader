package com.mdjewel.videodownloader

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {

    private val black = Color.rgb(10, 10, 12)
    private val red = Color.rgb(220, 20, 60)
    private lateinit var urlInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = black
        window.navigationBarColor = black

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 38, 24, 24)
            setBackgroundColor(black)
        }

        val title = TextView(this).apply {
            text = "JEWEL"
            textSize = 32f
            setTextColor(red)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "VIDEO DOWNLOADER"
            textSize = 13f
            letterSpacing = 0.2f
            setTextColor(Color.WHITE)
        }
        root.addView(subtitle)

        val description = TextView(this).apply {
            text = "\nDownload videos from direct links you are authorized to save."
            textSize = 14f
            setTextColor(Color.LTGRAY)
        }
        root.addView(description)

        urlInput = EditText(this).apply {
            hint = "Paste direct video URL here"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true)
            setPadding(16, 18, 16, 18)
            setBackgroundColor(Color.rgb(32, 32, 36))
        }

        val inputParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        inputParams.topMargin = 30
        root.addView(urlInput, inputParams)

        val download = Button(this).apply {
            text = "DOWNLOAD VIDEO"
            setTextColor(Color.WHITE)
            setBackgroundColor(red)
            textSize = 15f
            setOnClickListener { startDownload() }
        }

        val buttonParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            58
        )
        buttonParams.topMargin = 20
        root.addView(download, buttonParams)

        status = TextView(this).apply {
            text = "Ready to download"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(4, 25, 4, 4)
        }
        root.addView(status)

        val footer = TextView(this).apply {
            text = "\n\nDownloads are saved in your Downloads folder.\n\nOnly direct, publicly accessible video links are supported in this version."
            textSize = 12f
            setTextColor(Color.GRAY)
        }
        root.addView(footer)

        setContentView(root)
    }

    private fun startDownload() {
        val raw = urlInput.text.toString().trim()

        try {
            val uri = Uri.parse(raw)
            if ((uri.scheme != "https" && uri.scheme != "http") ||
                uri.host.isNullOrBlank()) {
                status.text = "Please enter a valid HTTP or HTTPS URL."
                return
            }

            val request = DownloadManager.Request(uri).apply {
                setTitle("Jewel Video Downloader")
                setDescription("Downloading video...")
                setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )
                setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "Jewel_${System.currentTimeMillis()}.mp4"
                )
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
            }

            val manager = getSystemService(Context.DOWNLOAD_SERVICE)
                    as DownloadManager
            manager.enqueue(request)
            status.text = "Download added! Check your notification."
        } catch (e: Exception) {
            status.text = "Download error: ${e.message ?: "Unknown error"}"
        }
    }
}
