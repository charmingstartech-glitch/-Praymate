package com.praymate.app

import android.app.Activity
import android.os.Bundle

/** Streaks, daily counts and milestone badges. */
class StatsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val c = this
        val root = Ui.column(c)
        root.addView(Ui.header(c, "Your progress"))

        val top = Ui.card(c)
        top.addView(Ui.text(c, "🔥 ${Store.streak(c)} day streak", 24f, Ui.TEXT, true))
        top.addView(Ui.text(c, "Best streak: ${Store.bestStreak(c)} days", 14f, Ui.MUTED, false, 4))
        top.addView(Ui.text(c, "Prayers and readings: ${Store.prayersTotal(c)}", 16f, Ui.TEXT, false, 12))
        top.addView(
            Ui.text(c, "Times you chose prayer over scrolling: ${Store.resisted(c)}", 16f, Ui.TEXT, false, 6)
        )
        root.addView(top)

        val week = Ui.card(c)
        week.addView(Ui.text(c, "Last 7 days", 18f, Ui.GOLD, true))
        for (d in 0..6) {
            val n = Store.countDaysAgo(c, d)
            val bar = if (n == 0) "–" else "█".repeat(minOf(n, 20))
            val label = if (d == 0) "Today" else Store.dayLabel(d)
            week.addView(Ui.text(c, "$label   $bar  ${if (n == 0) "" else n.toString()}", 15f, Ui.TEXT, false, 8))
        }
        root.addView(week)

        val badges = Ui.card(c)
        badges.addView(Ui.text(c, "Streak badges", 18f, Ui.GOLD, true))
        val best = Store.bestStreak(c)
        for (m in Store.BADGES) {
            val got = best >= m
            val line = (if (got) "🏅 " else "🔒 ") + "$m-day streak"
            badges.addView(Ui.text(c, line, 15f, if (got) Ui.TEXT else Ui.MUTED, got, 8))
        }
        root.addView(badges)

        setContentView(Ui.page(c, root))
    }
}
