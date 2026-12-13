package com.aajli.apeak.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Privacy mode: when hidden, every formatted amount shows [MASK]. It is Compose state, so screens update at once. */
object Privacy {
    const val MASK = "••••"
    var hidden by mutableStateOf(false)
}
