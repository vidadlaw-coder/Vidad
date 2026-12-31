package com.vidad.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

/**
 * Lightweight branded entry screen. MainActivity is launched after the visual
 * entrance completes; its window uses the same dark background to avoid a
 * white flash during cold start.
 */
class SplashActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private val openMain = Runnable {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val previousCrash = getSharedPreferences("vidad_crash_report", MODE_PRIVATE).getString("last_crash", null)
        if (!previousCrash.isNullOrBlank()) {
            startActivity(Intent(this, CrashReportActivity::class.java))
            finish()
            return
        }
        window.statusBarColor = Color.rgb(32, 57, 22)
        window.navigationBarColor = Color.rgb(32, 57, 22)
        window.decorView.systemUiVisibility = 0

        val root = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(32, 57, 22), Color.rgb(45, 78, 29), Color.rgb(25, 44, 19))
            )
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(32), dp(24), dp(32), dp(24))
        }

        val icon = ImageView(this).apply {
            setImageResource(R.drawable.law_app_icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            alpha = 0f
            scaleX = .82f
            scaleY = .82f
        }
        content.addView(icon, LinearLayout.LayoutParams(dp(116), dp(116)).apply {
            bottomMargin = dp(25)
        })

        val title = TextView(this).apply {
            text = "قانون با ویداد"
            setTextColor(Color.WHITE)
            textSize = 25f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            gravity = Gravity.CENTER
            alpha = 0f
        }
        content.addView(title, LinearLayout.LayoutParams(-2, -2))

        val subtitle = TextView(this).apply {
            text = "دانش حقوقی، دسترسی روشن"
            setTextColor(Color.rgb(211, 222, 201))
            textSize = 13f
            gravity = Gravity.CENTER
            alpha = 0f
        }
        content.addView(subtitle, LinearLayout.LayoutParams(-2, -2).apply {
            topMargin = dp(9)
        })

        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            indeterminateTintList = android.content.res.ColorStateList.valueOf(Color.rgb(229, 181, 0))
            alpha = 0f
        }
        content.addView(progress, LinearLayout.LayoutParams(dp(150), dp(4)).apply {
            topMargin = dp(38)
        })

        val status = TextView(this).apply {
            text = "در حال آماده‌سازی فضای حقوقی..."
            setTextColor(Color.rgb(190, 204, 179))
            textSize = 11f
            gravity = Gravity.CENTER
            alpha = 0f
        }
        content.addView(status, LinearLayout.LayoutParams(-2, -2).apply {
            topMargin = dp(13)
        })

        root.addView(content, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        setContentView(root)

        icon.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(520)
            .setInterpolator(DecelerateInterpolator()).start()
        title.animate().alpha(1f).translationY(-dp(3).toFloat()).setStartDelay(160).setDuration(420).start()
        subtitle.animate().alpha(1f).setStartDelay(280).setDuration(420).start()
        progress.animate().alpha(1f).setStartDelay(360).setDuration(350).start()
        status.animate().alpha(1f).setStartDelay(430).setDuration(350).start()

        handler.postDelayed(openMain, 1250L)
    }

    override fun onDestroy() {
        handler.removeCallbacks(openMain)
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
