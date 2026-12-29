package com.perso.iptv

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Densité de l'accueil Films / Séries : 0 = confortable, 1 = dense, 2 = très dense. */
object UiPrefs {
    var density by mutableStateOf(1)
}
