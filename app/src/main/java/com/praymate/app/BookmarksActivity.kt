package com.praymate.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle

/** Saved verses. Tap to read in context, hold to remove. */
class BookmarksActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
    }

    override fun onResume() {
        super.onResume()
        Ui.withBible(this) { render() }
    }

    private fun render() {
        val tr = Store.translation(this)
        val root = Ui.column(this)
        root.addView(Ui.header(this, "Bookmarks"))
        val keys = Store.bookmarks(this)
        if (keys.isEmpty()) {
            root.addView(
                Ui.text(
                    this,
                    "No bookmarks yet. Open the Bible, tap a verse and choose Bookmark.",
                    14f, Ui.MUTED, false, 20
                )
            )
        } else {
            root.addView(Ui.text(this, "Tap to read in context. Hold to remove.", 13f, Ui.MUTED, false, 8))
        }
        for (key in keys) {
            val p = key.split(":")
            if (p.size != 3) continue
            val b = p[0].toIntOrNull() ?: continue
            val ch = p[1].toIntOrNull() ?: continue
            val v = p[2].toIntOrNull() ?: continue
            val text = Bible.text(this, tr).verse(b, ch, v)
            val card = Ui.card(this)
            card.addView(Ui.text(this, Bible.refText(b, ch, v, v), 15f, Ui.GOLD, true))
            card.addView(Ui.text(this, text, 16f, Ui.TEXT, false, 6))
            card.setOnClickListener {
                startActivity(
                    Intent(this, BibleActivity::class.java)
                        .putExtra("book", b).putExtra("chapter", ch).putExtra("verse", v)
                )
            }
            card.setOnLongClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Remove bookmark?")
                    .setMessage(Bible.refText(b, ch, v, v))
                    .setPositiveButton("Remove") { _, _ ->
                        Store.toggleBookmark(this, key)
                        render()
                    }
                    .setNegativeButton("Keep", null)
                    .show()
                true
            }
            root.addView(card)
        }
        setContentView(Ui.page(this, root))
    }
}
