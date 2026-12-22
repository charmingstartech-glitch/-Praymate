package com.praymate.app

class Ref(val book: Int, val chapter: Int, val from: Int, val to: Int)

/** Understands typed references such as "John 3:16", "1 cor 13" or "Psalm 23:1-3". */
object Refs {
    private val PATTERN = Regex("^(\\d?\\s?[A-Za-z][A-Za-z ]*?)\\s*(\\d+)(?::(\\d+)(?:-(\\d+))?)?$")

    private val ALIASES: Map<String, Int> = mapOf(
        "jn" to 42, "mt" to 39, "mk" to 40, "lk" to 41,
        "ps" to 18, "psalm" to 18, "song" to 21, "songofsongs" to 21, "revelations" to 65
    )

    private val KEYS: List<String> by lazy { Bible.BOOKS.map { norm(it) } }

    private fun norm(s: String): String = s.lowercase().filter { it.isLetterOrDigit() }

    private fun findBook(name: String): Int {
        val n = norm(name)
        if (n.length < 2) return -1
        val alias = ALIASES[n]
        if (alias != null) return alias
        val exact = KEYS.indexOf(n)
        if (exact >= 0) return exact
        for (i in KEYS.indices) {
            if (KEYS[i].startsWith(n)) return i
        }
        return -1
    }

    fun parse(input: String): Ref? {
        val s = input.trim().replace(".", "")
        val m = PATTERN.find(s) ?: return null
        val book = findBook(m.groupValues[1])
        if (book < 0) return null
        val ch = m.groupValues[2].toIntOrNull() ?: return null
        val from = m.groupValues[3].toIntOrNull() ?: 0
        val to = m.groupValues[4].toIntOrNull() ?: from
        return Ref(book, ch, from, if (to < from) from else to)
    }
}
