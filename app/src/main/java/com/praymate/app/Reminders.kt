package com.praymate.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

object Reminders {
    private const val AM_CODE = 101
    private const val PM_CODE = 102

    /** Sets or cancels both daily reminders to match the saved settings. */
    fun schedule(c: Context) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        set(c, am, AM_CODE, "am", Store.amOn(c), Store.amMinutes(c))
        set(c, am, PM_CODE, "pm", Store.pmOn(c), Store.PM_MINUTES)
    }

    private fun pending(c: Context, code: Int, kind: String): PendingIntent {
        val i = Intent(c, ReminderReceiver::class.java)
        i.putExtra("kind", kind)
        return PendingIntent.getBroadcast(
            c, code, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun set(c: Context, am: AlarmManager, code: Int, kind: String, on: Boolean, minutes: Int) {
        val pi = pending(c, code, kind)
        am.cancel(pi)
        if (!on) return
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, minutes / 60)
        cal.set(Calendar.MINUTE, minutes % 60)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1)
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi)
    }

    fun notifyNow(c: Context, kind: String) {
        if (kind == "pm" && Store.readToday(c)) return
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("reminders", "Daily reminders", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val v = Verses.today(c)
        val title = if (kind == "pm") "Keep your streak alive" else "Time with God"
        val short = if (v.text.length > 110) v.text.substring(0, 110) + "…" else v.text
        val body = if (kind == "pm") "You haven't read today yet. ${v.ref} is waiting." else "${v.ref}: $short"
        val open = PendingIntent.getActivity(
            c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(c, "reminders")
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            nm.notify(if (kind == "pm") 202 else 201, n)
        } catch (e: SecurityException) {
            // notifications not allowed
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            Reminders.notifyNow(context, intent.getStringExtra("kind") ?: "am")
        } catch (e: Exception) {
            // never crash from a reminder
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        try {
            Reminders.schedule(context)
            if (Store.guardOn(context)) {
                context.startForegroundService(Intent(context, GuardService::class.java))
            }
        } catch (e: Exception) {
            // the guard restarts the next time the app is opened
        }
    }
}
