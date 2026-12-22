package com.praymate.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class JournalEntry(val time: Long, val ref: String, val text: String)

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

    const val PM_MINUTES = 20 * 60
    val BADGES: List<Int> = listOf(3, 7, 14, 30, 60, 100, 365)

    private fun prefs(c: Context) = c.getSharedPreferences("praymate", Context.MODE_PRIVATE)
    private fun fmt() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun dayStr(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return fmt().format(cal.time)
    }

    private fun todayStr(): String = dayStr(0)
    private fun yesterdayStr(): String = dayStr(1)

    fun timeLabel(minutes: Int): String =
        String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

    // ---------- streak and stats ----------

    fun markRead(c: Context) {
        val p = prefs(c)
        val last = p.getString("lastRead", "") ?: ""
        if (last == todayStr()) return
        val streak = if (last == yesterdayStr()) p.getInt("streak", 0) + 1 else 1
        val best = maxOf(p.getInt("best", 0), streak)
        p.edit()
            .putString("lastRead", todayStr())
            .putInt("streak", streak)
            .putInt("best", best)
            .apply()
    }

    /** Counts a finished prayer or reading and keeps the streak going. */
    fun recordPrayer(c: Context) {
        markRead(c)
        val p = prefs(c)
        val key = "cnt_" + todayStr()
        p.edit()
            .putInt(key, p.getInt(key, 0) + 1)
            .putInt("prayersTotal", p.getInt("prayersTotal", 0) + 1)
            .apply()
    }

    /** The person chose "take me home" instead of opening the app. */
    fun recordResisted(c: Context) {
        val p = prefs(c)
        p.edit().putInt("resisted", p.getInt("resisted", 0) + 1).apply()
    }

    fun readToday(c: Context): Boolean = prefs(c).getString("lastRead", "") == todayStr()

    fun streak(c: Context): Int {
        val p = prefs(c)
        val last = p.getString("lastRead", "") ?: ""
        return if (last == todayStr() || last == yesterdayStr()) p.getInt("streak", 0) else 0
    }

    fun bestStreak(c: Context): Int = maxOf(prefs(c).getInt("best", 0), streak(c))
    fun prayersTotal(c: Context): Int = prefs(c).getInt("prayersTotal", 0)
    fun resisted(c: Context): Int = prefs(c).getInt("resisted", 0)
    fun countDaysAgo(c: Context, daysAgo: Int): Int = prefs(c).getInt("cnt_" + dayStr(daysAgo), 0)

    fun dayLabel(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("EEE d", Locale.getDefault()).format(cal.time)
    }

    // ---------- verses ----------

    /** Picks a verse index that has not been used yet today. Starts over when all are used. */
    fun pickVerseIndex(c: Context, size: Int): Int {
        val p = prefs(c)
        val today = todayStr()
        val used: MutableList<Int> =
            if (p.getString("verseDay", "") == today)
                (p.getString("verseUsed", "") ?: "").split(",")
                    .mapNotNull { it.toIntOrNull() }.toMutableList()
            else mutableListOf()
        var free = (0 until size).filter { it !in used }
        if (free.isEmpty()) {
            val last = used.lastOrNull()
            used.clear()
            free = (0 until size).filter { it != last }
        }
        val pick = free.random()
        used.add(pick)
        p.edit()
            .putString("verseDay", today)
            .putString("verseUsed", used.joinToString(","))
            .apply()
        return pick
    }

    fun translation(c: Context): String = prefs(c).getString("translation", "kjv") ?: "kjv"
    fun setTranslation(c: Context, id: String) = prefs(c).edit().putString("translation", id).apply()

    fun lastPos(c: Context): Pair<Int, Int>? {
        val p = prefs(c)
        val b = p.getInt("lastBook", -1)
        val ch = p.getInt("lastChapter", -1)
        return if (b in 0..65 && ch >= 1) Pair(b, ch) else null
    }

    fun setLastPos(c: Context, book: Int, chapter: Int) =
        prefs(c).edit().putInt("lastBook", book).putInt("lastChapter", chapter).apply()

    // ---------- bookmarks (newest first, stored as "book:chapter:verse") ----------

    fun bookmarks(c: Context): List<String> {
        val out = ArrayList<String>()
        try {
            val arr = JSONArray(prefs(c).getString("bookmarks", "[]") ?: "[]")
            for (i in 0 until arr.length()) out.add(arr.getString(i))
        } catch (e: Exception) {
            // ignore a damaged list
        }
        return out
    }

    private fun saveBookmarks(c: Context, list: List<String>) {
        val arr = JSONArray()
        for (s in list) arr.put(s)
        prefs(c).edit().putString("bookmarks", arr.toString()).apply()
    }

    fun isBookmarked(c: Context, key: String): Boolean = key in bookmarks(c)

    fun toggleBookmark(c: Context, key: String): Boolean {
        val list = bookmarks(c).toMutableList()
        val now: Boolean
        if (key in list) {
            list.remove(key)
            now = false
        } else {
            list.add(0, key)
            now = true
        }
        saveBookmarks(c, list)
        return now
    }

    // ---------- journal (newest first) ----------

    fun journal(c: Context): List<JournalEntry> {
        val out = ArrayList<JournalEntry>()
        try {
            val arr = JSONArray(prefs(c).getString("journal", "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(JournalEntry(o.getLong("t"), o.optString("ref", ""), o.optString("text", "")))
            }
        } catch (e: Exception) {
            // ignore a damaged list
        }
        return out
    }

    private fun saveJournal(c: Context, list: List<JournalEntry>) {
        val arr = JSONArray()
        for (e in list) {
            val o = JSONObject()
            o.put("t", e.time)
            o.put("ref", e.ref)
            o.put("text", e.text)
            arr.put(o)
        }
        prefs(c).edit().putString("journal", arr.toString()).apply()
    }

    fun addJournal(c: Context, ref: String, text: String) {
        val list = journal(c).toMutableList()
        list.add(0, JournalEntry(System.currentTimeMillis(), ref, text))
        saveJournal(c, list)
    }

    fun deleteJournal(c: Context, time: Long) {
        saveJournal(c, journal(c).filter { it.time != time })
    }

    // ---------- Prayer Guard settings ----------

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

    fun holdSeconds(c: Context): Int = prefs(c).getInt("holdSeconds", 8)
    fun setHoldSeconds(c: Context, s: Int) = prefs(c).edit().putInt("holdSeconds", s).apply()

    fun grantPass(c: Context, pkg: String) {
        val until = System.currentTimeMillis() + passMinutes(c) * 60_000L
        prefs(c).edit().putLong("pass_$pkg", until).apply()
    }

    fun hasPass(c: Context, pkg: String): Boolean =
        System.currentTimeMillis() < prefs(c).getLong("pass_$pkg", 0L)

    // Guard only during chosen hours
    fun schedOn(c: Context): Boolean = prefs(c).getBoolean("schedOn", false)
    fun setSchedOn(c: Context, on: Boolean) = prefs(c).edit().putBoolean("schedOn", on).apply()
    fun schedStart(c: Context): Int = prefs(c).getInt("schedStart", 8 * 60)
    fun setSchedStart(c: Context, m: Int) = prefs(c).edit().putInt("schedStart", m).apply()
    fun schedEnd(c: Context): Int = prefs(c).getInt("schedEnd", 22 * 60)
    fun setSchedEnd(c: Context, m: Int) = prefs(c).edit().putInt("schedEnd", m).apply()

    fun inGuardWindow(c: Context): Boolean {
        if (!schedOn(c)) return true
        val cal = Calendar.getInstance()
        val now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val start = schedStart(c)
        val end = schedEnd(c)
        return if (start <= end) now in start until end else (now >= start || now < end)
    }

    // ---------- reminders ----------

    fun amOn(c: Context): Boolean = prefs(c).getBoolean("amOn", false)
    fun setAmOn(c: Context, on: Boolean) = prefs(c).edit().putBoolean("amOn", on).apply()
    fun amMinutes(c: Context): Int = prefs(c).getInt("amMinutes", 7 * 60)
    fun setAmMinutes(c: Context, m: Int) = prefs(c).edit().putInt("amMinutes", m).apply()
    fun pmOn(c: Context): Boolean = prefs(c).getBoolean("pmOn", false)
    fun setPmOn(c: Context, on: Boolean) = prefs(c).edit().putBoolean("pmOn", on).apply()

    // ---------- PIN ----------

    fun pin(c: Context): String = prefs(c).getString("pin", "") ?: ""
    fun setPin(c: Context, pin: String) = prefs(c).edit().putString("pin", pin).apply()
}
