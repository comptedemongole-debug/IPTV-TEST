package com.perso.iptv

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Rapport de lecture : décodeur choisi (matériel ou logiciel), format Dolby Vision / HDR, erreurs réseau (code HTTP),
 * coupures, images perdues, sous-alimentation du son… C'est ce qui permet de trouver la VRAIE cause d'une saccade
 * (serveur, réseau, décodeur de la TV…) au lieu de deviner. Consultable dans Réglages > Rapport de lecture.
 */
object PlayLog {
    private val lines = ArrayDeque<String>()
    private val fmt = SimpleDateFormat("HH:mm:ss", Locale.FRANCE)

    var version by mutableStateOf(0)
        private set

    @Synchronized
    fun add(msg: String) {
        lines.addLast(fmt.format(Date()) + "  " + msg)
        while (lines.size > 400) lines.removeFirst()
        version++
    }

    @Synchronized
    fun tail(n: Int): String {
        if (lines.isEmpty()) return "(rien pour l'instant : lance un film puis reviens ici)"
        return lines.toList().takeLast(n).joinToString("\n")
    }

    @Synchronized
    fun save(ctx: Context) {
        try {
            File(ctx.filesDir, "playlog.txt").writeText(lines.joinToString("\n"))
        } catch (e: Exception) { /* ignoré */ }
    }

    @Synchronized
    fun load(ctx: Context) {
        if (lines.isNotEmpty()) return
        try {
            val f = File(ctx.filesDir, "playlog.txt")
            if (f.exists()) f.readLines().takeLast(400).forEach { lines.addLast(it) }
            version++
        } catch (e: Exception) { /* ignoré */ }
    }

    @Synchronized
    fun clear(ctx: Context) {
        lines.clear()
        try { File(ctx.filesDir, "playlog.txt").delete() } catch (e: Exception) { /* ignoré */ }
        version++
    }
}
