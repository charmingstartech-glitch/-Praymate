package com.praymate.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.WindowManager

/** Watches which app is on screen and shows a prayer over the guarded ones. */
class GuardService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var overlay: View? = null
    private var overlayPkg: String? = null
    private var lastFg: String? = null

    private val tick = object : Runnable {
        override fun run() {
            try {
                check()
            } catch (e: Exception) {
                // keep running even if one check fails
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("guard", "Prayer Guard", NotificationManager.IMPORTANCE_LOW)
        )
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(this, "guard")
            .setContentTitle("PrayMate is guarding your time")
            .setContentText("A prayer will appear before your chosen apps.")
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
        val app = applicationContext
        Thread {
            try {
                Bible.preload(app, Store.translation(app))
            } catch (e: Exception) {
                // the prayer screen loads it on demand instead
            }
        }.start()
        handler.post(tick)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        hideOverlay()
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun foregroundPackage(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val events = usm.queryEvents(end - 20_000, end)
        val e = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                lastFg = e.packageName
            }
        }
        return lastFg
    }

    private fun check() {
        val fg = foregroundPackage()
        if (overlay != null) {
            // Prayer is showing. Remove it if the person left that app.
            if (fg != null && fg != overlayPkg) hideOverlay()
            return
        }
        if (fg != null &&
            fg in Store.guarded(this) &&
            !Store.hasPass(this, fg) &&
            Store.inGuardWindow(this) &&
            Settings.canDrawOverlays(this)
        ) {
            showOverlay(fg)
        }
    }

    private fun showOverlay(pkg: String) {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val view = GateView(
            this, pkg,
            onAmen = {
                Store.grantPass(this, pkg)
                hideOverlay()
            },
            onHome = {
                goHome()
                hideOverlay()
            }
        )
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm.addView(view, lp)
        overlay = view
        overlayPkg = pkg
    }

    private fun hideOverlay() {
        val v = overlay ?: return
        try {
            (getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(v)
        } catch (e: Exception) {
            // already removed
        }
        overlay = null
        overlayPkg = null
    }

    private fun goHome() {
        val home = Intent(Intent.ACTION_MAIN)
        home.addCategory(Intent.CATEGORY_HOME)
        home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(home)
    }
}
