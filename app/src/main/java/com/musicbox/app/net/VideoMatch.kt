package com.musicbox.app.net

/** Чи це саме те відео, що на скріні: порівнюємо назву й канал з результатами пошуку YouTube. */
object VideoMatch {
    private val APOSTROPHES = Regex("['’ʼ`]")
    private val SPLIT = Regex("[^\\p{L}\\p{N}]+")
    private val CUT = Regex("(\\.{2,}|…)\\s*$")

    private fun words(s: String): List<String> =
        APOSTROPHES.replace(s.lowercase().replace('ё', 'е'), "").split(SPLIT).filter { it.isNotEmpty() }

    /** Найкращий збіг із результатів (title to channel) або -1, якщо жоден не схожий достатньо. */
    fun best(results: List<Pair<String, String>>, title: String, channel: String): Int {
        val cut = CUT.containsMatchIn(title)   // назву обрізано екраном
        val want = words(title)
        if (want.isEmpty()) return -1
        val wantChannel = words(CUT.replace(channel, "")).joinToString("")
        var index = -1
        var top = 0.0
        for ((i, r) in results.withIndex()) {
            val have = words(r.first)
            if (have.isEmpty()) continue
            val left = have.toMutableList()
            var hit = 0
            for ((n, w) in want.withIndex()) {
                var at = left.indexOf(w)
                if (at < 0 && cut && n == want.lastIndex) at = left.indexOfFirst { it.startsWith(w) }
                if (at >= 0) {
                    left.removeAt(at)
                    hit++
                }
            }
            val found = hit.toDouble() / want.size          // скільки слів зі скріна є в назві
            val exact = hit.toDouble() / have.size          // чи нема в назві багато зайвого
            val ch = words(r.second).joinToString("")
            val sameChannel = wantChannel.length > 1 && ch.length > 1 && (ch.contains(wantChannel) || wantChannel.contains(ch))
            val fits = if (sameChannel) found >= 0.75 else found >= 0.9 && (cut || exact >= 0.7)
            if (!fits) continue
            val score = (if (sameChannel) 2.0 else 0.0) + found + exact
            if (score > top) {
                top = score
                index = i
            }
        }
        return index
    }
}
