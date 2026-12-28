package com.mdjewel.videodownloader

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.*

class MainActivity : Activity() {

    private data class Palette(
        val name: String,
        val background: Int,
        val surface: Int,
        val accent: Int,
        val text: Int,
        val secondary: Int
    )

    private val palettes = listOf(
        Palette("Crimson Red", Color.rgb(10, 10, 13), Color.rgb(30, 24, 29),
            Color.rgb(220, 20, 60), Color.WHITE, Color.LTGRAY),
        Palette("Maroon", Color.rgb(13, 8, 12), Color.rgb(39, 22, 30),
            Color.rgb(160, 35, 65), Color.WHITE, Color.LTGRAY),
        Palette("Pure Black", Color.BLACK, Color.rgb(24, 24, 27),
            Color.WHITE, Color.WHITE, Color.LTGRAY),
        Palette("Sky White", Color.rgb(235, 242, 249), Color.WHITE,
            Color.rgb(65, 135, 190), Color.rgb(22, 32, 45), Color.rgb(95, 108, 125)),
        Palette("Custom Accent", Color.rgb(10, 10, 13), Color.rgb(30, 24, 29),
            Color.rgb(220, 20, 60), Color.WHITE, Color.LTGRAY)
    )

    private val accentChoices = listOf(
        Color.rgb(220, 20, 60),
        Color.rgb(0, 150, 136),
        Color.rgb(65, 135, 220),
        Color.rgb(155, 89, 182),
        Color.rgb(230, 145, 35),
        Color.rgb(235, 235, 235)
    )

    private lateinit var urlInput: EditText
    private lateinit var status: TextView
    private lateinit var root: LinearLayout

    private var themeIndex = 0
    private var customAccent = Color.rgb(220, 20, 60)
    private var statusMessage = "Ready to download"

    private val currentPalette: Palette
        get() {
            val p = palettes[themeIndex]
            return if (themeIndex == 4) p.copy(accent = customAccent) else p
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("hello_downloader", Context.MODE_PRIVATE)
        themeIndex = prefs.getInt("theme", 0).coerceIn(0, 4)
        customAccent = prefs.getInt("custom_accent", Color.rgb(220, 20, 60))

        render()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(
        color: Int,
        radius: Int = 22,
        strokeColor: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (strokeColor != Color.TRANSPARENT) {
                setStroke(dp(1), strokeColor)
            }
        }
    }

    private fun gradient(p: Palette): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(p.surface, p.background)
        ).apply {
            cornerRadius = dp(26).toFloat()
            setStroke(dp(1), Color.argb(45, 255, 255, 255))
        }
    }

    private fun animate(view: View) {
        view.scaleX = 0.96f
        view.scaleY = 0.96f
        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(180)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun render() {
        val p = currentPalette
        val savedUrl = if (::urlInput.isInitialized) urlInput.text.toString() else ""

        window.statusBarColor = p.background
        window.navigationBarColor = p.background
        window.decorView.systemUiVisibility =
            if (themeIndex == 3) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(25), dp(22), dp(20))
            setBackgroundColor(p.background)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(root)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(text("HELLO", 12f, p.accent, true))
        brand.addView(text("Downloader", 29f, p.text, true))
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val themeButton = TextView(this).apply {
            text = "◐  Theme"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(p.text)
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = rounded(p.surface, 18, Color.argb(45, 255, 255, 255))
            setOnClickListener {
                animate(this)
                showThemeDialog()
            }
        }
        top.addView(themeButton)
        root.addView(top)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(23), dp(20), dp(22))
            background = gradient(p)
        }

        val heroIcon = text("↓", 38f, p.accent, true)
        hero.addView(heroIcon)

        val heroTitle = text("Your downloads,\nyour way.", 25f, p.text, true)
        heroTitle.setPadding(0, dp(8), 0, dp(8))
        hero.addView(heroTitle)

        hero.addView(
            text(
                "Save videos from direct links you are authorized to download.",
                14f, p.secondary
            )
        )

        val heroParams = LinearLayout.LayoutParams(-1, -2)
        heroParams.topMargin = dp(25)
        root.addView(hero, heroParams)

        val sectionTitle = text("VIDEO URL", 12f, p.secondary, true)
        sectionTitle.letterSpacing = 0.12f
        val sectionParams = LinearLayout.LayoutParams(-1, -2)
        sectionParams.topMargin = dp(28)
        root.addView(sectionTitle, sectionParams)

        urlInput = EditText(this).apply {
            hint = "Paste direct video URL here"
            setHintTextColor(p.secondary)
            setTextColor(p.text)
            textSize = 14f
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true)
            setPadding(dp(16), dp(17), dp(16), dp(17))
            background = rounded(p.surface, 17, Color.argb(50, 255, 255, 255))
            setText(savedUrl)
        }

        val inputParams = LinearLayout.LayoutParams(-1, -2)
        inputParams.topMargin = dp(12)
        root.addView(urlInput, inputParams)

        val downloadButton = TextView(this).apply {
            text = "↓     DOWNLOAD VIDEO"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(if (themeIndex == 2) Color.BLACK else Color.WHITE)
            background = rounded(p.accent, 18)
            setOnClickListener {
                animate(this)
                startDownload()
            }
        }

        val downloadParams = LinearLayout.LayoutParams(-1, dp(58))
        downloadParams.topMargin = dp(16)
        root.addView(downloadButton, downloadParams)

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(p.surface, 17, Color.argb(35, 255, 255, 255))
        }

        statusCard.addView(text("DOWNLOAD STATUS", 10f, p.secondary, true))
        status = text(statusMessage, 14f, p.text, true)
        status.setPadding(0, dp(7), 0, 0)
        statusCard.addView(status)

        val statusParams = LinearLayout.LayoutParams(-1, -2)
        statusParams.topMargin = dp(18)
        root.addView(statusCard, statusParams)

        val info = text(
            "SUPPORTED LINKS\nHTTP and HTTPS direct video URLs.\n\n" +
                "SAVED LOCATION\nYour device's Downloads folder.\n\n" +
                "PRIVACY\nNo account required. No video-hosting login bypass.",
            12f, p.secondary
        )
        info.setLineSpacing(dp(5).toFloat(), 1f)

        val infoParams = LinearLayout.LayoutParams(-1, -2)
        infoParams.topMargin = dp(25)
        root.addView(info, infoParams)

        val footer = text("HELLO DOWNLOADER  •  VERSION 1.0", 10f, p.secondary, true)
        footer.gravity = Gravity.CENTER
        val footerParams = LinearLayout.LayoutParams(-1, -2)
        footerParams.topMargin = dp(30)
        root.addView(footer, footerParams)

        setContentView(scroll)
        root.alpha = 0f
        root.animate().alpha(1f).setDuration(250).start()
    }

    private fun showThemeDialog() {
        val names = arrayOf(
            "Crimson Red + Black",
            "Maroon + Black",
            "Pure Black + White",
            "Sky White + Silver",
            "Custom Accent Color"
        )

        AlertDialog.Builder(this)
            .setTitle("Choose your theme")
            .setItems(names) { _, which ->
                themeIndex = which
                getSharedPreferences("hello_downloader", MODE_PRIVATE)
                    .edit().putInt("theme", themeIndex).apply()

                if (which == 4) {
                    showAccentDialog()
                } else {
                    render()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAccentDialog() {
        val names = arrayOf(
            "Crimson Red", "Teal", "Ocean Blue",
            "Purple", "Amber", "Silver White"
        )

        AlertDialog.Builder(this)
            .setTitle("Choose accent color")
            .setItems(names) { _, which ->
                customAccent = accentChoices[which]
                getSharedPreferences("hello_downloader", MODE_PRIVATE)
                    .edit()
                    .putInt("theme", 4)
                    .putInt("custom_accent", customAccent)
                    .apply()
                render()
            }
            .setNegativeButton("Cancel") { _, _ -> render() }
            .show()
    }

    private fun startDownload() {
        val raw = urlInput.text.toString().trim()

        try {
            val uri = Uri.parse(raw)

            if ((uri.scheme != "https" && uri.scheme != "http") ||
                uri.host.isNullOrBlank()) {
                statusMessage = "Please enter a valid HTTP or HTTPS URL."
                status.text = statusMessage
                return
            }

            if (Build.VERSION.SDK_INT <= 28 &&
                checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 100
                )
                return
            }

            val request = DownloadManager.Request(uri).apply {
                setTitle("Hello Downloader")
                setDescription("Downloading your video...")
                setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )
                setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "Hello_${System.currentTimeMillis()}.mp4"
                )
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
            }

            val manager = getSystemService(Context.DOWNLOAD_SERVICE)
                    as DownloadManager
            manager.enqueue(request)

            statusMessage = "Download added! Check your notification."
            status.text = statusMessage

        } catch (e: Exception) {
            statusMessage = "Download error: ${e.message ?: "Unknown error"}"
            status.text = statusMessage
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startDownload()
            } else {
                statusMessage = "Storage permission is required on this Android version."
                if (::status.isInitialized) status.text = statusMessage
            }
        }
    }
}
