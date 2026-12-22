package com.praymate.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Book list, chapter list, reader and search in one screen. */
class BibleActivity : Activity() {

    private var screen = "books"
    private var book = 0
    private var chapter = 1
    private var direct = false
    private var lastQuery = ""

    private val markColor = Color.parseColor("#33E8C170")
    private val focusColor = Color.parseColor("#66E8C170")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val startBook = intent.getIntExtra("book", -1)
        if (startBook in Bible.BOOKS.indices) {
            direct = true
            val ch = intent.getIntExtra("chapter", 1)
            val v = intent.getIntExtra("verse", 0)
            Ui.withBible(this) { showRead(startBook, ch, v) }
        } else if (intent.getBooleanExtra("search", false)) {
            Ui.withBible(this) { showSearch() }
        } else {
            Ui.withBible(this) { showBooks() }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when (screen) {
            "read" -> goBackFromRead()
            "chapters" -> showBooks()
            "search" -> showBooks()
            else -> super.onBackPressed()
        }
    }

    private fun goBackFromRead() {
        if (direct) finish() else showChapters(book)
    }

    private fun baseColumn(): LinearLayout {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Ui.BG)
        val pad = Ui.dp(this, 20)
        root.setPadding(pad, Ui.dp(this, 24), pad, Ui.dp(this, 12))
        return root
    }

    private fun trLabel(): String = Store.translation(this).uppercase() + " ▾"

    private fun pickTranslation(after: () -> Unit) {
        val ids = Bible.TRANSLATIONS.keys.toList()
        val names = Bible.TRANSLATIONS.values.toTypedArray()
        val cur = ids.indexOf(Store.translation(this))
        AlertDialog.Builder(this)
            .setTitle("Bible version")
            .setSingleChoiceItems(names, cur) { d, which ->
                Store.setTranslation(this, ids[which])
                d.dismiss()
                Ui.withBible(this) { after() }
            }
            .show()
    }

    // ---------- books ----------

    private fun showBooks() {
        screen = "books"
        val root = baseColumn()
        root.addView(Ui.header(this, "Bible"))
        val row = Ui.hrow(this)
        row.addView(Ui.rowButton(this, "🔎 Search") { showSearch() })
        row.addView(Ui.rowButton(this, trLabel()) { pickTranslation { showBooks() } })
        root.addView(row)

        val list = LinearLayout(this)
        list.orientation = LinearLayout.VERTICAL
        list.addView(Ui.text(this, "Old Testament", 13f, Ui.MUTED, false, 16))
        for (i in Bible.BOOKS.indices) {
            if (i == Bible.OT_COUNT) list.addView(Ui.text(this, "New Testament", 13f, Ui.MUTED, false, 22))
            val tv = Ui.text(this, Bible.BOOKS[i], 18f, Ui.TEXT)
            tv.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12))
            val idx = i
            tv.setOnClickListener { showChapters(idx) }
            list.addView(tv)
        }
        val sv = ScrollView(this)
        sv.addView(list)
        root.addView(sv, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    // ---------- chapters ----------

    private fun showChapters(b: Int) {
        screen = "chapters"
        book = b
        val n = Bible.chapterCount(this, Store.translation(this), b)
        val root = baseColumn()
        root.addView(Ui.header(this, Bible.BOOKS[b]) { showBooks() })
        root.addView(Ui.text(this, "Choose a chapter", 13f, Ui.MUTED, false, 8))

        val grid = LinearLayout(this)
        grid.orientation = LinearLayout.VERTICAL
        var rowL: LinearLayout? = null
        for (ch in 1..n) {
            if ((ch - 1) % 5 == 0) {
                rowL = Ui.hrow(this)
                grid.addView(rowL)
            }
            val number = ch
            rowL?.addView(Ui.rowButton(this, "$ch") { showRead(b, number, 0) })
        }
        // fill the last row so the buttons keep their size
        val rest = n % 5
        if (rest != 0) {
            for (k in 0 until (5 - rest)) {
                val sp = android.view.View(this)
                sp.layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                rowL?.addView(sp)
            }
        }
        val sv = ScrollView(this)
        sv.addView(grid)
        root.addView(sv, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    // ---------- reading ----------

    private fun neighbor(b: Int, ch: Int, dir: Int): Pair<Int, Int>? {
        val tr = Store.translation(this)
        if (dir < 0) {
            if (ch > 1) return Pair(b, ch - 1)
            if (b > 0) return Pair(b - 1, Bible.chapterCount(this, tr, b - 1))
            return null
        }
        if (ch < Bible.chapterCount(this, tr, b)) return Pair(b, ch + 1)
        if (b < Bible.BOOKS.size - 1) return Pair(b + 1, 1)
        return null
    }

    private fun showRead(b: Int, ch: Int, highlight: Int) {
        screen = "read"
        book = b
        chapter = ch
        Store.setLastPos(this, b, ch)
        val tr = Store.translation(this)
        val verses = Bible.chapter(this, tr, b, ch)
        val prev = neighbor(b, ch, -1)
        val next = neighbor(b, ch, 1)

        val root = baseColumn()
        root.addView(Ui.header(this, "${Bible.BOOKS[b]} $ch") { goBackFromRead() })
        val nav = Ui.hrow(this)
        nav.addView(Ui.rowButton(this, "‹ Prev") {
            if (prev != null) showRead(prev.first, prev.second, 0)
        })
        nav.addView(Ui.rowButton(this, trLabel()) { pickTranslation { showRead(b, ch, highlight) } })
        nav.addView(Ui.rowButton(this, "Next ›") {
            if (next != null) showRead(next.first, next.second, 0)
        })
        root.addView(nav)

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 24))
        val marks = Store.bookmarks(this).toSet()
        var target: TextView? = null

        if (verses.isEmpty()) {
            col.addView(Ui.text(this, "This chapter is not available in this version.", 16f, Ui.MUTED, false, 20))
        }
        for (i in verses.indices) {
            val t = verses[i]
            if (t.isEmpty()) continue
            val n = i + 1
            val sb = SpannableStringBuilder()
            sb.append("$n ")
            sb.setSpan(ForegroundColorSpan(Ui.GOLD), 0, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.setSpan(RelativeSizeSpan(0.75f), 0, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.setSpan(StyleSpan(Typeface.BOLD), 0, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.append(t)
            val tv = TextView(this)
            tv.text = sb
            tv.textSize = 18f
            tv.setTextColor(Ui.TEXT)
            tv.setLineSpacing(0f, 1.3f)
            tv.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6))
            val key = "$b:$ch:$n"
            if (key in marks) tv.setBackgroundColor(markColor)
            if (n == highlight) {
                tv.setBackgroundColor(focusColor)
                target = tv
            }
            tv.setOnClickListener { verseActions(b, ch, n, t) }
            col.addView(tv)
        }

        val foot = Ui.hrow(this)
        foot.addView(Ui.rowButton(this, "‹ Previous chapter") {
            if (prev != null) showRead(prev.first, prev.second, 0)
        })
        foot.addView(Ui.rowButton(this, "Next chapter ›") {
            if (next != null) showRead(next.first, next.second, 0)
        })
        col.addView(foot)
        col.addView(Ui.text(this, "Tap a verse to bookmark, copy or share it.", 12f, Ui.MUTED, false, 14))

        val sv = ScrollView(this)
        sv.addView(col)
        root.addView(sv, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        val tgt = target
        if (tgt != null) {
            sv.post { sv.scrollTo(0, maxOf(0, tgt.top - Ui.dp(this, 40))) }
        }
    }

    private fun verseActions(b: Int, ch: Int, v: Int, text: String) {
        val key = "$b:$ch:$v"
        val marked = Store.isBookmarked(this, key)
        val ref = Bible.refText(b, ch, v, v)
        val items = arrayOf(if (marked) "Remove bookmark" else "Bookmark", "Copy", "Share", "Add to journal")
        AlertDialog.Builder(this)
            .setTitle(ref)
            .setItems(items) { _, which ->
                val full = "“$text”\n— $ref (${Store.translation(this).uppercase()})"
                when (which) {
                    0 -> {
                        Store.toggleBookmark(this, key)
                        showRead(b, ch, v)
                    }
                    1 -> Ui.copy(this, full)
                    2 -> Ui.share(this, full)
                    3 -> startActivity(
                        Intent(this, JournalActivity::class.java).putExtra("ref", ref)
                    )
                }
            }
            .show()
    }

    // ---------- search ----------

    private fun showSearch() {
        screen = "search"
        val root = baseColumn()
        root.addView(Ui.header(this, "Search") { showBooks() })

        val et = EditText(this)
        et.hint = "A word, phrase or reference (John 3:16)"
        et.setHintTextColor(Ui.MUTED)
        et.setTextColor(Ui.TEXT)
        et.setSingleLine(true)
        et.imeOptions = EditorInfo.IME_ACTION_SEARCH
        et.setText(lastQuery)
        root.addView(et, LinearLayout.LayoutParams(-1, -2))

        val results = LinearLayout(this)
        results.orientation = LinearLayout.VERTICAL

        root.addView(Ui.button(this, "Search", true) { runSearch(et, results) })
        et.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch(et, results)
                true
            } else {
                false
            }
        }

        val sv = ScrollView(this)
        sv.addView(results)
        root.addView(sv, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun runSearch(et: EditText, results: LinearLayout) {
        val q = et.text.toString().trim()
        if (q.isEmpty()) return
        lastQuery = q
        val tr = Store.translation(this)

        val ref = Refs.parse(q)
        if (ref != null && ref.chapter in 1..Bible.chapterCount(this, tr, ref.book)) {
            showRead(ref.book, ref.chapter, ref.from)
            return
        }

        results.removeAllViews()
        results.addView(Ui.text(this, "Searching…", 14f, Ui.MUTED, false, 12))
        val app = applicationContext
        Thread {
            val hits = Bible.search(app, tr, q, 150)
            runOnUiThread {
                if (!isFinishing && screen == "search") showResults(results, hits)
            }
        }.start()
    }

    private fun showResults(results: LinearLayout, hits: List<Hit>) {
        results.removeAllViews()
        if (hits.isEmpty()) {
            results.addView(Ui.text(this, "No verses found.", 15f, Ui.MUTED, false, 12))
            return
        }
        val note = if (hits.size >= 150) "Showing the first 150 results" else "${hits.size} results"
        results.addView(Ui.text(this, note, 13f, Ui.MUTED, false, 12))
        for (h in hits) {
            val ref = Bible.refText(h.book, h.chapter, h.verse, h.verse)
            val sb = SpannableStringBuilder()
            sb.append(ref)
            sb.setSpan(ForegroundColorSpan(Ui.GOLD), 0, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.setSpan(StyleSpan(Typeface.BOLD), 0, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sb.append("  ")
            sb.append(h.text)
            val tv = TextView(this)
            tv.text = sb
            tv.textSize = 16f
            tv.setTextColor(Ui.TEXT)
            tv.setLineSpacing(0f, 1.2f)
            tv.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10))
            tv.setOnClickListener { showRead(h.book, h.chapter, h.verse) }
            results.addView(tv)
        }
    }
}
