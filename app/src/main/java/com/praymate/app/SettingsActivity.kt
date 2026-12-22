package com.praymate.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Switch

class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
        render()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2)
        }
    }

    private fun pickTime(current: Int, onPicked: (Int) -> Unit) {
        TimePickerDialog(
            this,
            TimePickerDialog.OnTimeSetListener { _, h, m -> onPicked(h * 60 + m) },
            current / 60, current % 60, true
        ).show()
    }

    private fun styledSwitch(label: String, on: Boolean): Switch {
        val sw = Switch(this)
        sw.text = label
        sw.textSize = 16f
        sw.setTextColor(Ui.TEXT)
        sw.isChecked = on
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = Ui.dp(this, 14)
        sw.layoutParams = lp
        return sw
    }

    private fun radioRow(options: List<Int>, suffix: String, current: Int, onPick: (Int) -> Unit): RadioGroup {
        val group = RadioGroup(this)
        group.orientation = RadioGroup.HORIZONTAL
        for (o in options) {
            val rb = RadioButton(this)
            rb.id = View.generateViewId()
            rb.text = "$o $suffix"
            rb.setTextColor(Ui.TEXT)
            rb.buttonTintList = ColorStateList.valueOf(Ui.GOLD)
            rb.isChecked = current == o
            rb.setOnClickListener { onPick(o) }
            group.addView(rb)
        }
        return group
    }

    private fun render() {
        val c: Context = this
        val root = Ui.column(c)
        root.addView(Ui.header(this, "Settings"))

        // Bible version
        val bible = Ui.card(c)
        bible.addView(Ui.text(c, "Bible version", 18f, Ui.GOLD, true))
        val g = RadioGroup(c)
        for ((id, name) in Bible.TRANSLATIONS) {
            val rb = RadioButton(c)
            rb.id = View.generateViewId()
            rb.text = name
            rb.setTextColor(Ui.TEXT)
            rb.buttonTintList = ColorStateList.valueOf(Ui.GOLD)
            rb.isChecked = Store.translation(c) == id
            rb.setOnClickListener { Store.setTranslation(c, id) }
            g.addView(rb)
        }
        bible.addView(g)
        root.addView(bible)

        // Reminders
        val rem = Ui.card(c)
        rem.addView(Ui.text(c, "Reminders", 18f, Ui.GOLD, true))
        val am = styledSwitch("Morning reminder", Store.amOn(c))
        val amTime: Button = Ui.button(c, "Time: ${Store.timeLabel(Store.amMinutes(c))}", false) {}
        amTime.setOnClickListener {
            pickTime(Store.amMinutes(c)) { m ->
                Store.setAmMinutes(c, m)
                amTime.text = "Time: ${Store.timeLabel(m)}"
                Reminders.schedule(c)
            }
        }
        am.setOnCheckedChangeListener { _, on ->
            Store.setAmOn(c, on)
            if (on) askNotificationPermission()
            Reminders.schedule(c)
        }
        rem.addView(am)
        rem.addView(amTime)
        val pm = styledSwitch("Evening reminder at 8:00 PM, only if you haven't read", Store.pmOn(c))
        pm.setOnCheckedChangeListener { _, on ->
            Store.setPmOn(c, on)
            if (on) askNotificationPermission()
            Reminders.schedule(c)
        }
        rem.addView(pm)
        root.addView(rem)

        // Prayer Guard options
        val guard = Ui.card(c)
        guard.addView(Ui.text(c, "Prayer Guard", 18f, Ui.GOLD, true))
        guard.addView(Ui.text(c, "Reading time before the Amen button unlocks", 13f, Ui.MUTED, false, 12))
        guard.addView(radioRow(listOf(5, 8, 15, 30), "s", Store.holdSeconds(c)) { Store.setHoldSeconds(c, it) })
        guard.addView(Ui.text(c, "After you pray, don't ask again for", 13f, Ui.MUTED, false, 14))
        guard.addView(radioRow(listOf(5, 15, 30), "min", Store.passMinutes(c)) { Store.setPassMinutes(c, it) })

        val sched = styledSwitch("Only guard during set hours", Store.schedOn(c))
        val startBtn: Button = Ui.button(c, "From ${Store.timeLabel(Store.schedStart(c))}", false) {}
        val endBtn: Button = Ui.button(c, "Until ${Store.timeLabel(Store.schedEnd(c))}", false) {}
        startBtn.setOnClickListener {
            pickTime(Store.schedStart(c)) { m ->
                Store.setSchedStart(c, m)
                startBtn.text = "From ${Store.timeLabel(m)}"
            }
        }
        endBtn.setOnClickListener {
            pickTime(Store.schedEnd(c)) { m ->
                Store.setSchedEnd(c, m)
                endBtn.text = "Until ${Store.timeLabel(m)}"
            }
        }
        sched.setOnCheckedChangeListener { _, on -> Store.setSchedOn(c, on) }
        guard.addView(sched)
        guard.addView(startBtn)
        guard.addView(endBtn)
        root.addView(guard)

        // PIN
        val lock = Ui.card(c)
        lock.addView(Ui.text(c, "PIN lock", 18f, Ui.GOLD, true))
        lock.addView(
            Ui.text(
                c,
                "With a PIN, PrayMate asks for it before the guard is turned off or an app is un-ticked. " +
                    "A PIN cannot stop someone from uninstalling the app.",
                13f, Ui.MUTED, false, 6
            )
        )
        if (Store.pin(c).isEmpty()) {
            lock.addView(Ui.button(c, "Set a PIN", false) { newPin() })
        } else {
            lock.addView(Ui.button(c, "Change PIN", false) {
                Ui.askPin(this, "Enter current PIN", { newPin() })
            })
            lock.addView(Ui.button(c, "Remove PIN", false) {
                Ui.askPin(this, "Enter current PIN", {
                    Store.setPin(c, "")
                    render()
                })
            })
        }
        root.addView(lock)

        // About
        val about = Ui.card(c)
        about.addView(Ui.text(c, "About the Bible texts", 18f, Ui.GOLD, true))
        about.addView(
            Ui.text(
                c,
                "The KJV, ASV and BBE are in the public domain and work fully offline. " +
                    "Newer versions such as NLT and NIV are copyrighted and cannot be bundled in the app. " +
                    "Everything you write stays on this phone.",
                13f, Ui.MUTED, false, 6
            )
        )
        root.addView(about)

        setContentView(Ui.page(c, root))
    }

    private fun newPin() {
        val et = EditText(this)
        et.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        et.hint = "4 to 8 digits"
        AlertDialog.Builder(this)
            .setTitle("Choose a PIN")
            .setView(et)
            .setPositiveButton("Save") { _, _ ->
                val p = et.text.toString()
                if (p.length in 4..8) {
                    Store.setPin(this, p)
                    Ui.toast(this, "PIN saved")
                    render()
                } else {
                    Ui.toast(this, "Use 4 to 8 digits")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
