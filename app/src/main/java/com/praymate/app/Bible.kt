package com.praymate.app

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

class Hit(val book: Int, val chapter: Int, val verse: Int, val text: String)

/** One loaded translation. Verse numbers start at 1; an empty string means "no such verse". */
class BibleText(private val d: List<List<List<String>>>) {

    fun chapterCount(book: Int): Int = if (book in d.indices) d[book].size else 0

    fun chapter(book: Int, chapter: Int): List<String> {
        if (book !in d.indices) return emptyList()
        val ch = d[book]
        return if (chapter in 1..ch.size) ch[chapter - 1] else emptyList()
    }

    fun verse(book: Int, chapter: Int, verse: Int): String {
        val vs = chapter(book, chapter)
        return if (verse in 1..vs.size) vs[verse - 1] else ""
    }

    /** Joined text of verses from..to, or "" if any verse is missing. */
    fun passage(book: Int, chapter: Int, from: Int, to: Int): String {
        if (from < 1 || to < from) return ""
        val parts = ArrayList<String>()
        for (v in from..to) {
            val t = verse(book, chapter, v)
            if (t.isEmpty()) return ""
            parts.add(t)
        }
        return parts.joinToString(" ")
    }

    fun search(query: String, limit: Int): List<Hit> {
        val words = query.lowercase().split(' ').filter { it.isNotBlank() }
        val out = ArrayList<Hit>()
        if (words.isEmpty()) return out
        for (b in d.indices) {
            val chapters = d[b]
            for (ch in chapters.indices) {
                val vs = chapters[ch]
                for (v in vs.indices) {
                    val t = vs[v]
                    if (t.isEmpty()) continue
                    val low = t.lowercase()
                    if (words.all { low.contains(it) }) {
                        out.add(Hit(b, ch + 1, v + 1, t))
                        if (out.size >= limit) return out
                    }
                }
            }
        }
        return out
    }
}

object Bible {
    val BOOKS: List<String> = listOf(
        "Genesis", "Exodus", "Leviticus", "Numbers", "Deuteronomy", "Joshua", "Judges", "Ruth",
        "1 Samuel", "2 Samuel", "1 Kings", "2 Kings", "1 Chronicles", "2 Chronicles", "Ezra",
        "Nehemiah", "Esther", "Job", "Psalms", "Proverbs", "Ecclesiastes", "Song of Solomon",
        "Isaiah", "Jeremiah", "Lamentations", "Ezekiel", "Daniel", "Hosea", "Joel", "Amos",
        "Obadiah", "Jonah", "Micah", "Nahum", "Habakkuk", "Zephaniah", "Haggai", "Zechariah",
        "Malachi", "Matthew", "Mark", "Luke", "John", "Acts", "Romans", "1 Corinthians",
        "2 Corinthians", "Galatians", "Ephesians", "Philippians", "Colossians",
        "1 Thessalonians", "2 Thessalonians", "1 Timothy", "2 Timothy", "Titus", "Philemon",
        "Hebrews", "James", "1 Peter", "2 Peter", "1 John", "2 John", "3 John", "Jude",
        "Revelation"
    )
    const val OT_COUNT = 39
    const val PSALMS = 18

    val TRANSLATIONS: Map<String, String> = linkedMapOf(
        "kjv" to "King James Version (KJV)",
        "asv" to "American Standard Version (ASV)",
        "bbe" to "Bible in Basic English (BBE)"
    )

    private val cache = HashMap<String, BibleText>()

    fun parse(reader: BufferedReader): BibleText {
        val books = ArrayList<ArrayList<ArrayList<String>>>()
        for (i in BOOKS.indices) books.add(ArrayList())
        var line = reader.readLine()
        while (line != null) {
            val p = line.split('|', limit = 4)
            if (p.size == 4) {
                val b = p[0].toIntOrNull()
                val ch = p[1].toIntOrNull()
                val v = p[2].toIntOrNull()
                if (b != null && ch != null && v != null && b in BOOKS.indices && ch >= 1 && v >= 1) {
                    val chapters = books[b]
                    while (chapters.size < ch) chapters.add(ArrayList())
                    val verses = chapters[ch - 1]
                    while (verses.size < v) verses.add("")
                    verses[v - 1] = p[3]
                }
            }
            line = reader.readLine()
        }
        return BibleText(books)
    }

    private fun idOf(tr: String): String = if (TRANSLATIONS.containsKey(tr)) tr else "kjv"

    fun isLoaded(tr: String): Boolean = synchronized(this) { cache.containsKey(idOf(tr)) }

    fun text(c: Context, tr: String): BibleText = synchronized(this) {
        val id = idOf(tr)
        val have = cache[id]
        if (have != null) return have
        val reader = BufferedReader(
            InputStreamReader(c.applicationContext.assets.open("bible/$id.txt"), Charsets.UTF_8),
            64 * 1024
        )
        try {
            val t = parse(reader)
            cache[id] = t
            return t
        } finally {
            reader.close()
        }
    }

    fun preload(c: Context, tr: String) {
        text(c, tr)
    }

    fun chapterCount(c: Context, tr: String, book: Int): Int = text(c, tr).chapterCount(book)

    fun chapter(c: Context, tr: String, book: Int, chapter: Int): List<String> =
        text(c, tr).chapter(book, chapter)

    /** Passage in the chosen translation; falls back to the KJV if a verse is missing there. */
    fun passage(c: Context, tr: String, book: Int, chapter: Int, from: Int, to: Int): String {
        val s = text(c, tr).passage(book, chapter, from, to)
        if (s.isNotEmpty() || idOf(tr) == "kjv") return s
        return text(c, "kjv").passage(book, chapter, from, to)
    }

    fun search(c: Context, tr: String, query: String, limit: Int): List<Hit> =
        text(c, tr).search(query, limit)

    fun bookName(book: Int): String = if (book in BOOKS.indices) BOOKS[book] else ""

    /** "John 3:16", "Psalm 23:1-3". */
    fun refText(book: Int, chapter: Int, from: Int, to: Int): String {
        val name = if (book == PSALMS) "Psalm" else bookName(book)
        if (from < 1) return "$name $chapter"
        return if (to > from) "$name $chapter:$from-$to" else "$name $chapter:$from"
    }
}
