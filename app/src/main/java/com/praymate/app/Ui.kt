package com.praymate.app

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Ui {
    val BG: Int = Color.parseColor("#0F1B2D")
    val CARD: Int = Color.parseColor("#1B2A41")
    val GOLD: Int = Color.parseColor("#E8C170")
    val TEXT: Int = Color.WHITE
    val MUTED: Int = Color.parseColor("#A9B7CC")

    fun dp(c: Context, v: Int): Int = (v * c.resources.displayMetrics.density).toInt()

    fun rounded(color: Int, radius: Int): GradientDrawable {
        val d = GradientDrawable()
        d.setColor(color)
        d.cornerRadius = radius.toFloat()
        return d
    }

    fun text(
        c: Context,
        s: String,
        size: Float,
        color: Int = TEXT,
        bold: Boolean = false,
        topDp: Int = 0
    ): TextView {
        val t = TextView(c)
        t.text = s
        t.textSize = size
        t.setTextColor(color)
        if (bold) t.setTypeface(t.typeface, Typeface.BOLD)
        t.setLineSpacing(0f, 1.15f)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = dp(c, topDp)
        t.layoutParams = lp
        return t
    }

    fun card(c: Context): LinearLayout {
        val l = LinearLayout(c)
        l.orientation = LinearLayout.VERTICAL
        l.background = rounded(CARD, dp(c, 16))
        val p = dp(c, 16)
        l.setPadding(p, p, p, p)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = dp(c, 14)
        l.layoutParams = lp
        return l
    }

    fun button(c: Context, label: String, primary: Boolean = true, onClick: () -> Unit): Button {
        val b = Button(c)
        b.text = label
        b.isAllCaps = false
        b.setTextColor(if (primary) BG else GOLD)
        if (primary) {
            b.background = rounded(GOLD, dp(c, 12))
        } else {
            val d = GradientDrawable()
            d.setColor(Color.TRANSPARENT)
            d.setStroke(dp(c, 1), GOLD)
            d.cornerRadius = dp(c, 12).toFloat()
            b.background = d
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.topMargin = dp(c, 10)
        b.layoutParams = lp
        b.setOnClickListener { onClick() }
        return b
    }

    /** A button that shares a row equally with its neighbours. */
    fun rowButton(c: Context, label: String, onClick: () -> Unit): Button {
        val b = button(c, label, false, onClick)
        val lp = LinearLayout.LayoutParams(0, -2, 1f)
        lp.topMargin = dp(c, 10)
        lp.marginEnd = dp(c, 6)
        b.layoutParams = lp
        b.textSize = 13f
        b.minWidth = 0
        b.minimumWidth = 0
        b.setPadding(dp(c, 6), 0, dp(c, 6), 0)
        return b
    }

    fun hrow(c: Context): LinearLayout {
        val l = LinearLayout(c)
        l.orientation = LinearLayout.HORIZONTAL
        l.layoutParams = LinearLayout.LayoutParams(-1, -2)
        return l
    }

    /** A vertical page column with the standard padding. */
    fun column(c: Context): LinearLayout {
        val l = LinearLayout(c)
        l.orientation = LinearLayout.VERTICAL
        val pad = dp(c, 20)
        l.setPadding(pad, dp(c, 24), pad, dp(c, 40))
        return l
    }

    fun page(c: Context, content: View): ScrollView {
        val s = ScrollView(c)
        s.setBackgroundColor(BG)
        s.addView(content)
        return s
    }

    fun header(a: Activity, title: String, onBack: () -> Unit = { a.finish() }): LinearLayout {
        val row = LinearLayout(a)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.layoutParams = LinearLayout.LayoutParams(-1, -2)
        val back = text(a, "‹ Back", 16f, GOLD, true)
        back.layoutParams = LinearLayout.LayoutParams(-2, -2)
        back.setPadding(0, dp(a, 8), dp(a, 16), dp(a, 8))
        back.setOnClickListener { onBack() }
        row.addView(back)
        val t = text(a, title, 20f, TEXT, true)
        t.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        row.addView(t)
        return row
    }

    fun loadingView(c: Context): View {
        val f = FrameLayout(c)
        f.setBackgroundColor(BG)
        val t = TextView(c)
        t.text = "Loading…"
        t.textSize = 16f
        t.setTextColor(MUTED)
        f.addView(t, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
        return f
    }

    /** Runs [then] once the chosen Bible is in memory. Loads it in the background if needed. */
    fun withBible(a: Activity, then: () -> Unit) {
        val tr = Store.translation(a)
        if (Bible.isLoaded(tr)) {
            then()
            return
        }
        a.setContentView(loadingView(a))
        val app = a.applicationContext
        Thread {
            try {
                Bible.preload(app, tr)
            } catch (e: Exception) {
                // the screen below will report the problem
            }
            a.runOnUiThread {
                if (!a.isFinishing && !a.isDestroyed) then()
            }
        }.start()
    }

    fun toast(c: Context, msg: String) {
        Toast.makeText(c, msg, Toast.LENGTH_SHORT).show()
    }

    fun share(c: Context, text: String) {
        val i = Intent(Intent.ACTION_SEND)
        i.type = "text/plain"
        i.putExtra(Intent.EXTRA_TEXT, text)
        c.startActivity(Intent.createChooser(i, "Share"))
    }

    fun copy(c: Context, text: String) {
        val cm = c.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("PrayMate", text))
        toast(c, "Copied")
    }

    fun dateTime(millis: Long): String =
        SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))

    fun askPin(a: Activity, title: String, onOk: () -> Unit, onCancel: () -> Unit = {}) {
        val et = EditText(a)
        et.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        et.hint = "PIN"
        AlertDialog.Builder(a)
            .setTitle(title)
            .setView(et)
            .setPositiveButton("OK") { _, _ ->
                if (et.text.toString() == Store.pin(a)) {
                    onOk()
                } else {
                    toast(a, "Wrong PIN")
                    onCancel()
                }
            }
            .setNegativeButton("Cancel") { _, _ -> onCancel() }
            .setOnCancelListener { onCancel() }
            .show()
    }
}
