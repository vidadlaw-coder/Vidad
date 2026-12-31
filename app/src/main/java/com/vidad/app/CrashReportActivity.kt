package com.vidad.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class CrashReportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("vidad_crash_report", MODE_PRIVATE)
        val details = prefs.getString("last_crash", "گزارش خطا ثبت نشده است.").orEmpty()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            gravity = Gravity.TOP
            setBackgroundColor(android.graphics.Color.rgb(241, 244, 237))
        }
        root.addView(TextView(this).apply {
            text = "گزارش خطای اجرای ویداد"
            textSize = 20f
            setTextColor(android.graphics.Color.rgb(32, 57, 22))
        })
        root.addView(TextView(this).apply {
            text = "برنامه در اجرای قبلی با خطا بسته شده است. متن زیر برای تشخیص علت ذخیره شده؛ آن را کپی و ارسال کن."
            textSize = 14f
            setTextColor(android.graphics.Color.DKGRAY)
            setPadding(0, 14, 0, 14)
        })
        val body = TextView(this).apply {
            text = details
            textSize = 11f
            setTextColor(android.graphics.Color.BLACK)
            setTextIsSelectable(true)
            setPadding(12, 12, 12, 12)
            setBackgroundColor(android.graphics.Color.WHITE)
        }
        root.addView(ScrollView(this).apply { addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(Button(this).apply {
            text = "کپی گزارش خطا"
            setOnClickListener {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Vidad crash report", details))
                android.widget.Toast.makeText(this@CrashReportActivity, "گزارش کپی شد", android.widget.Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(Button(this).apply {
            text = "تلاش دوباره برای اجرای برنامه"
            setOnClickListener {
                prefs.edit().remove("last_crash").apply()
                startActivity(Intent(this@CrashReportActivity, MainActivity::class.java))
                finish()
            }
        })
        setContentView(root)
    }
}
