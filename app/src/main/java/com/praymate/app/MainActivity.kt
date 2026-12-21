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
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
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
        setContentView(buildUi())
        if (Store.guardOn(this) && hasOverlay() && hasUsage()) startGuard()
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

    private fun buildUi(): View {
        val c: Context = this
        val root = LinearLayout(c)
        root.orientation = LinearLayout.VERTICAL
        val pad = Ui.dp(c, 20)
        root.setPadding(pad, Ui.dp(c, 36), pad, Ui.dp(c, 40))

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
        val v = Verses.today()
        val verseCard = Ui.card(c)
        verseCard.addView(Ui.text(c, "Today's verse", 13f, Ui.MUTED))
        verseCard.addView(Ui.text(c, "“${v.text}”", 19f, Ui.TEXT, false, 8))
        verseCard.addView(Ui.text(c, "— ${v.ref}", 15f, Ui.GOLD, true, 8))
        verseCard.addView(Ui.text(c, "Prayer point", 13f, Ui.MUTED, false, 18))
        verseCard.addView(Ui.text(c, v.prayer, 16f, Ui.TEXT, false, 4))
        verseCard.addView(Ui.button(c, "Amen — I've read it") {
            Store.markRead(c)
            setContentView(buildUi())
        })
        root.addView(verseCard)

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
            cb.setOnCheckedChangeListener { _, on -> Store.setGuarded(c, pkg, on) }
            guard.addView(cb)
        }

        guard.addView(Ui.text(c, "After you pray, don't ask again for", 13f, Ui.MUTED, false, 14))
        val group = RadioGroup(c)
        group.orientation = RadioGroup.HORIZONTAL
        for (m in listOf(5, 15, 30)) {
            val rb = RadioButton(c)
            rb.id = View.generateViewId()
            rb.text = "$m min"
            rb.setTextColor(Ui.TEXT)
            rb.buttonTintList = ColorStateList.valueOf(Ui.GOLD)
            rb.isChecked = Store.passMinutes(c) == m
            rb.setOnClickListener { Store.setPassMinutes(c, m) }
            group.addView(rb)
        }
        guard.addView(group)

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

        val scroll = ScrollView(c)
        scroll.setBackgroundColor(Ui.BG)
        scroll.addView(root)
        return scroll
    }
}
