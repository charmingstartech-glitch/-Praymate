package com.praymate.app

import android.Manifest
import android.app.Activity
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
    }

    override fun onResume() {
        super.onResume()
        Ui.withBible(this) {
            setContentView(buildUi())
            if (Store.guardOn(this) && hasOverlay() && hasUsage()) startGuard()
            Reminders.schedule(this)
        }
    }

    private fun hasOverlay(): Boolean = Settings.canDrawOverlays(this)

    @Suppress("DEPRECATION")
    private fun hasUsage(): Boolean {
        val ops = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = ops.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun startGuard() {
        startForegroundService(Intent(this, GuardService::class.java))
    }

    private fun stopGuard() {
        stopService(Intent(this, GuardService::class.java))
    }

    private fun open(cls: Class<*>) {
        startActivity(Intent(this, cls))
    }

    private fun buildUi(): View {
        val c: Context = this
        val root = Ui.column(c)
        root.setPadding(Ui.dp(c, 20), Ui.dp(c, 36), Ui.dp(c, 20), Ui.dp(c, 40))

        root.addView(Ui.text(c, "PrayMate", 30f, Ui.GOLD, true))
        root.addView(Ui.text(c, "Draw near to God before you scroll.", 15f, Ui.MUTED))

        // Streak
        val streakCard = Ui.card(c)
        streakCard.addView(Ui.text(c, "🔥 ${Store.streak(c)} day streak", 22f, Ui.TEXT, true))
        val msg = if (Store.readToday(c)) "You've read today. Well done!"
        else "Read today's verse to keep your streak."
        streakCard.addView(Ui.text(c, msg, 14f, Ui.MUTED, false, 4))
        root.addView(streakCard)

        // Today's verse
        val v = Verses.today(c)
        val key = "${v.book}:${v.chapter}:${v.first}"
        val verseCard = Ui.card(c)
        verseCard.addView(Ui.text(c, "Today's verse", 13f, Ui.MUTED))
        verseCard.addView(Ui.text(c, "“${v.text}”", 19f, Ui.TEXT, false, 8))
        verseCard.addView(Ui.text(c, "— ${v.ref}", 15f, Ui.GOLD, true, 8))
        verseCard.addView(Ui.text(c, "Prayer point", 13f, Ui.MUTED, false, 18))
        verseCard.addView(Ui.text(c, v.prayer, 16f, Ui.TEXT, false, 4))
        if (!Store.readToday(c)) {
            verseCard.addView(Ui.button(c, "Amen — I've read it") {
                Store.recordPrayer(c)
                setContentView(buildUi())
            })
        }
        val actions = Ui.hrow(c)
        val marked = Store.isBookmarked(c, key)
        actions.addView(Ui.rowButton(c, "Share") {
            Ui.share(c, "“${v.text}”\n— ${v.ref} (${Store.translation(c).uppercase()})")
        })
        actions.addView(Ui.rowButton(c, if (marked) "★ Saved" else "☆ Save") {
            Store.toggleBookmark(c, key)
            setContentView(buildUi())
        })
        actions.addView(Ui.rowButton(c, "Read chapter") {
            startActivity(
                Intent(c, BibleActivity::class.java)
                    .putExtra("book", v.book).putExtra("chapter", v.chapter).putExtra("verse", v.first)
            )
        })
        verseCard.addView(actions)
        root.addView(verseCard)

        // Bible and tools
        val tools = Ui.card(c)
        tools.addView(Ui.text(c, "Bible and tools", 20f, Ui.GOLD, true))
        val last = Store.lastPos(c)
        if (last != null) {
            tools.addView(Ui.button(c, "Continue: ${Bible.BOOKS[last.first]} ${last.second}") {
                startActivity(
                    Intent(c, BibleActivity::class.java)
                        .putExtra("book", last.first).putExtra("chapter", last.second)
                )
            })
        }
        tools.addView(Ui.button(c, "📖 Read the Bible", last == null) { open(BibleActivity::class.java) })
        tools.addView(Ui.button(c, "🔎 Search the Bible", false) {
            startActivity(Intent(c, BibleActivity::class.java).putExtra("search", true))
        })
        val r1 = Ui.hrow(c)
        r1.addView(Ui.rowButton(c, "Bookmarks") { open(BookmarksActivity::class.java) })
        r1.addView(Ui.rowButton(c, "Journal") { open(JournalActivity::class.java) })
        tools.addView(r1)
        val r2 = Ui.hrow(c)
        r2.addView(Ui.rowButton(c, "Progress") { open(StatsActivity::class.java) })
        r2.addView(Ui.rowButton(c, "Settings") { open(SettingsActivity::class.java) })
        tools.addView(r2)
        root.addView(tools)

        // Prayer Guard
        val guard = Ui.card(c)
        guard.addView(Ui.text(c, "Prayer Guard", 20f, Ui.GOLD, true))
        guard.addView(
            Ui.text(
                c,
                "Shows a short prayer and scripture before the apps you choose open.",
                14f, Ui.MUTED, false, 4
            )
        )

        if (hasOverlay()) {
            guard.addView(Ui.text(c, "✓ Display over other apps: allowed", 14f, Ui.TEXT, false, 14))
        } else {
            guard.addView(Ui.button(c, "1. Allow display over other apps") {
                startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                )
            })
        }
        if (hasUsage()) {
            guard.addView(Ui.text(c, "✓ Usage access: allowed", 14f, Ui.TEXT, false, 8))
        } else {
            guard.addView(Ui.button(c, "2. Allow usage access") {
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            })
        }

        guard.addView(Ui.text(c, "Guard these apps", 13f, Ui.MUTED, false, 18))
        val chosen = Store.guarded(c)
        for ((pkg, name) in Store.SOCIAL) {
            val cb = CheckBox(c)
            cb.text = name
            cb.setTextColor(Ui.TEXT)
            cb.buttonTintList = ColorStateList.valueOf(Ui.GOLD)
            cb.isChecked = pkg in chosen
            cb.setOnCheckedChangeListener { btn, on ->
                if (!on && Store.pin(c).isNotEmpty() && Store.guarded(c).contains(pkg)) {
                    Ui.askPin(this, "Enter PIN to stop guarding $name",
                        { Store.setGuarded(c, pkg, false) },
                        { btn.isChecked = true })
                } else {
                    Store.setGuarded(c, pkg, on)
                }
            }
            guard.addView(cb)
        }
        guard.addView(
            Ui.text(c, "Reading time, hours, PIN and more are in Settings.", 12f, Ui.MUTED, false, 12)
        )

        val sw = Switch(c)
        sw.text = "Prayer Guard on"
        sw.textSize = 17f
        sw.setTextColor(Ui.TEXT)
        sw.isChecked = Store.guardOn(c) && hasOverlay() && hasUsage()
        sw.setOnCheckedChangeListener { btn, on ->
            if (on) {
                if (!hasOverlay() || !hasUsage()) {
                    Toast.makeText(c, "Please allow both permissions above first.", Toast.LENGTH_LONG).show()
                    btn.isChecked = false
                } else {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
                    }
                    Store.setGuardOn(c, true)
                    startGuard()
                }
            } else if (Store.pin(c).isNotEmpty() && Store.guardOn(c)) {
                Ui.askPin(this, "Enter PIN to turn the guard off",
                    {
                        Store.setGuardOn(c, false)
                        stopGuard()
                    },
                    { btn.isChecked = true })
            } else {
                Store.setGuardOn(c, false)
                stopGuard()
            }
        }
        val swLp = LinearLayout.LayoutParams(-1, -2)
        swLp.topMargin = Ui.dp(c, 18)
        sw.layoutParams = swLp
        guard.addView(sw)
        root.addView(guard)

        root.addView(
            Ui.text(
                c,
                "PrayMate only checks which app is on screen. Nothing leaves your phone.",
                12f, Ui.MUTED, false, 20
            )
        )

        return Ui.page(c, root)
    }
}
