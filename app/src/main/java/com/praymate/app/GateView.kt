package com.praymate.app

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

/** Full-screen prayer screen shown over a guarded app. */
class GateView(
    ctx: Context,
    pkg: String,
    private val onAmen: () -> Unit,
    private val onHome: () -> Unit
) : FrameLayout(ctx) {

    private val handler = Handler(Looper.getMainLooper())
    private var seconds = Store.holdSeconds(ctx)
    private lateinit var amen: Button
    private val appName: String = Store.SOCIAL[pkg] ?: "this app"

    private val countdown = object : Runnable {
        override fun run() {
            if (seconds > 0) {
                amen.text = "Reading… $seconds"
                seconds--
                handler.postDelayed(this, 1000)
            } else {
                amen.text = "Amen — continue to $appName"
                amen.isEnabled = true
                amen.alpha = 1f
            }
        }
    }

    init {
        setBackgroundColor(Ui.BG)
        isFocusable = true
        isFocusableInTouchMode = true

        val v = Verses.next(ctx)
        val col = LinearLayout(ctx)
        col.orientation = LinearLayout.VERTICAL
        col.gravity = Gravity.CENTER_VERTICAL
        val p = Ui.dp(ctx, 24)
        col.setPadding(p, Ui.dp(ctx, 56), p, p)

        col.addView(Ui.text(ctx, "Before you open $appName", 14f, Ui.MUTED))
        col.addView(Ui.text(ctx, "Take a moment with God", 26f, Ui.GOLD, true, 4))
        col.addView(Ui.text(ctx, "“${v.text}”", 20f, Ui.TEXT, false, 28))
        col.addView(Ui.text(ctx, "— ${v.ref}", 15f, Ui.GOLD, true, 10))
        col.addView(Ui.text(ctx, "Prayer point", 13f, Ui.MUTED, false, 28))
        col.addView(Ui.text(ctx, v.prayer, 17f, Ui.TEXT, false, 4))

        amen = Ui.button(ctx, "Amen", true) {
            Store.recordPrayer(ctx)
            onAmen()
        }
        amen.isEnabled = false
        amen.alpha = 0.5f
        val lp = amen.layoutParams as LinearLayout.LayoutParams
        lp.topMargin = Ui.dp(ctx, 32)
        col.addView(amen)
        col.addView(Ui.button(ctx, "Not now — take me home", false) {
            Store.recordResisted(ctx)
            onHome()
        })

        val sv = ScrollView(ctx)
        sv.isFillViewport = true
        sv.addView(col, ViewGroup.LayoutParams(-1, -2))
        addView(sv, LayoutParams(-1, -1))
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        requestFocus()
        seconds = Store.holdSeconds(context)
        handler.post(countdown)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null)
        super.onDetachedFromWindow()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_UP) onHome()
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}
