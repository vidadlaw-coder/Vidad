package com.vidad.app

import android.app.Application
import android.util.Log

class VidadApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                getSharedPreferences("vidad_crash_report", MODE_PRIVATE).edit()
                    .putString("last_crash", Log.getStackTraceString(error).take(24000))
                    .putLong("crash_time", System.currentTimeMillis())
                    .commit()
            } catch (_: Throwable) { }
            previous?.uncaughtException(thread, error)
        }
    }
}
