package com.praymate.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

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
}
