package com.praymate.app

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object Store {
    val SOCIAL: Map<String, String> = linkedMapOf(
        "com.instagram.android" to "Instagram",
        "com.facebook.katana" to "Facebook",
        "com.zhiliaoapp.musically" to "TikTok",
        "com.twitter.android" to "X",
        "com.snapchat.android" to "Snapchat",
        "com.google.android.youtube" to "YouTube",
        "com.whatsapp" to "WhatsApp",
       "com.whatsapp.w4b" to "WhatsApp Business",
        "com.reddit.frontpage" to "Reddit",
        "org.telegram.messenger" to "Telegram",
        "com.pinterest" to "Pinterest",
        "com.facebook.orca" to "Messenger"
    )

    private val DEFAULT_GUARDED = setOf(
        "com.instagram.android",
        "com.facebook.katana",
        "com.zhiliaoapp.musically",
        "com.twitter.android",
        "com.snapchat.android"
    )

    private fun prefs(c: Context) = c.getSharedPreferences("praymate", Context.MODE_PRIVATE)
    private fun fmt() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun todayStr(): String = fmt().format(Calendar.getInstance().time)
    private fun yesterdayStr(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return fmt().format(cal.time)
    }

    fun markRead(c: Context) {
        val p = prefs(c)
        val last = p.getString("lastRead", "") ?: ""
        if (last == todayStr()) return
        val streak = if (last == yesterdayStr()) p.getInt("streak", 0) + 1 else 1
        p.edit()
            .putString("lastRead", todayStr())
            .putInt("streak", streak)
            .apply()
    }

    fun readToday(c: Context): Boolean = prefs(c).getString("lastRead", "") == todayStr()

    fun streak(c: Context): Int {
        val p = prefs(c)
        val last = p.getString("lastRead", "") ?: ""
        return if (last == todayStr() || last == yesterdayStr()) p.getInt("streak", 0) else 0
    }

    fun guarded(c: Context): Set<String> =
        HashSet(prefs(c).getStringSet("guarded", DEFAULT_GUARDED) ?: DEFAULT_GUARDED)

    fun setGuarded(c: Context, pkg: String, on: Boolean) {
        val set = guarded(c).toMutableSet()
        if (on) set.add(pkg) else set.remove(pkg)
        prefs(c).edit().putStringSet("guarded", set).apply()
    }

    fun guardOn(c: Context): Boolean = prefs(c).getBoolean("guardOn", false)
    fun setGuardOn(c: Context, on: Boolean) = prefs(c).edit().putBoolean("guardOn", on).apply()

    fun passMinutes(c: Context): Int = prefs(c).getInt("passMinutes", 15)
    fun setPassMinutes(c: Context, m: Int) = prefs(c).edit().putInt("passMinutes", m).apply()

    fun grantPass(c: Context, pkg: String) {
        val until = System.currentTimeMillis() + passMinutes(c) * 60_000L
        prefs(c).edit().putLong("pass_$pkg", until).apply()
    }

    fun hasPass(c: Context, pkg: String): Boolean =
        System.currentTimeMillis() < prefs(c).getLong("pass_$pkg", 0L)
}
