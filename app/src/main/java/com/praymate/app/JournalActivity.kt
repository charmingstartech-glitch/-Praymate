package com.praymate.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.WindowManager
import android.widget.EditText

/** A private prayer journal kept on the phone. */
class JournalActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        render()
        val ref = intent.getStringExtra("ref")
        if (ref != null) editor(ref)
    }

    private fun render() {
        val root = Ui.column(this)
        root.addView(Ui.header(this, "Prayer journal"))
        root.addView(Ui.button(this, "+ New entry", true) { editor("") })

        val entries = Store.journal(this)
        if (entries.isEmpty()) {
            root.addView(
                Ui.text(
                    this,
                    "Write down prayers, thanks and what God is teaching you. Entries stay on this phone.",
                    14f, Ui.MUTED, false, 20
                )
            )
        }
        for (e in entries) {
            val card = Ui.card(this)
            val head = if (e.ref.isEmpty()) Ui.dateTime(e.time) else Ui.dateTime(e.time) + "  ·  " + e.ref
            card.addView(Ui.text(this, head, 12f, Ui.GOLD, true))
            card.addView(Ui.text(this, e.text, 16f, Ui.TEXT, false, 6))
            card.setOnClickListener { entryActions(e) }
            root.addView(card)
        }
        setContentView(Ui.page(this, root))
    }

    private fun editor(ref: String) {
        val et = EditText(this)
        et.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
            InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        et.minLines = 4
        et.gravity = android.view.Gravity.TOP
        et.hint = if (ref.isEmpty()) "Write your prayer or thoughts…" else "Thoughts on $ref…"
        AlertDialog.Builder(this)
            .setTitle(if (ref.isEmpty()) "New entry" else ref)
            .setView(et)
            .setPositiveButton("Save") { _, _ ->
                val text = et.text.toString().trim()
                if (text.isNotEmpty()) {
                    Store.addJournal(this, ref, text)
                    render()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun entryActions(e: JournalEntry) {
        AlertDialog.Builder(this)
            .setTitle(Ui.dateTime(e.time))
            .setMessage(e.text)
            .setPositiveButton("Share") { _, _ -> Ui.share(this, e.text) }
            .setNegativeButton("Delete") { _, _ -> confirmDelete(e) }
            .setNeutralButton("Close", null)
            .show()
    }

    private fun confirmDelete(e: JournalEntry) {
        AlertDialog.Builder(this)
            .setTitle("Delete this entry?")
            .setPositiveButton("Delete") { _, _ ->
                Store.deleteJournal(this, e.time)
                render()
            }
            .setNegativeButton("Keep it", null)
            .show()
    }
}
