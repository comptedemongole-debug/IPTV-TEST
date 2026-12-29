package com.perso.iptv

import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap

/**
 * Recherche rapide : les noms sont « nettoyés » une seule fois (minuscules, sans accents), puis chaque lettre tapée
 * ne fait plus que comparer des textes courts. Tolère une faute de frappe sur les mots de 4 lettres et plus.
 */
object SearchIndex {
    private val rMarks = Regex("\\p{Mn}+")
    private val rOther = Regex("[^\\p{L}\\p{N}]+")
    private val cache = ConcurrentHashMap<String, Pair<List<Item>, Array<String>>>()

    fun norm(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(rMarks, "").lowercase().replace(rOther, " ").trim()

    private fun names(kind: String, all: List<Item>): Array<String> {
        val c = cache[kind]
        if (c != null && c.first === all) return c.second
        val n = Array(all.size) { " " + norm(all[it].name) }
        cache[kind] = all to n
        return n
    }

    /** Au plus [limit] résultats, les meilleurs d'abord : début du titre, début d'un mot, contient, puis faute de frappe. */
    fun find(kind: String, all: List<Item>, query: String, limit: Int, keep: (Item) -> Boolean, alive: () -> Unit): List<Item> {
        val q = norm(query)
        if (q.isEmpty() || all.isEmpty()) return emptyList()
        val n = names(kind, all)
        val words = q.split(' ')
        val start = ArrayList<Item>()
        val word = ArrayList<Item>()
        val inside = ArrayList<Item>()
        for (i in all.indices) {
            if (i % 2000 == 0) alive()
            val s = n[i]
            if (s.startsWith(" $q")) {
                if (start.size < limit && keep(all[i])) start.add(all[i])
            } else if (words.all { s.contains(" $it") }) {
                if (word.size < limit && keep(all[i])) word.add(all[i])
            } else if (q.length >= 2 && words.all { s.contains(it) }) {
                if (inside.size < limit && keep(all[i])) inside.add(all[i])
            }
            if (start.size >= limit) break
        }
        val out = ArrayList<Item>(start)
        out.addAll(word)
        out.addAll(inside)
        // tolérance aux fautes : seulement quand il y a peu de résultats (c'est plus coûteux)
        if (out.size < 12 && q.length >= 4) {
            val seen = out.mapTo(HashSet<String>()) { it.id }
            var added = 0
            for (i in all.indices) {
                if (i % 500 == 0) alive()
                if (added >= 40) break
                val it = all[i]
                if (it.id !in seen && fuzzy(words, n[i]) && keep(it)) {
                    out.add(it)
                    added++
                }
            }
        }
        return if (out.size > limit) out.subList(0, limit) else out
    }

    /** Chaque mot tapé doit ressembler au début d'un mot du titre (1 faute, 2 à partir de 8 lettres). */
    private fun fuzzy(words: List<String>, name: String): Boolean {
        val tw = name.trim().split(' ')
        return words.all { w ->
            if (w.length < 4) name.contains(" $w")
            else {
                val max = if (w.length >= 8) 2 else 1
                tw.any { t -> t.length >= w.length - max && prefixDistance(w, t) <= max }
            }
        }
    }

    /** Distance d'édition entre le mot tapé et le meilleur début du mot du titre. */
    private fun prefixDistance(a: String, b: String): Int {
        val m = minOf(b.length, a.length + 2)
        var prev = IntArray(m + 1) { it }
        var cur = IntArray(m + 1)
        for (i in 1..a.length) {
            cur[0] = i
            for (j in 1..m) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            }
            val t = prev
            prev = cur
            cur = t
        }
        var best = Int.MAX_VALUE
        for (v in prev) if (v < best) best = v
        return best
    }
}
