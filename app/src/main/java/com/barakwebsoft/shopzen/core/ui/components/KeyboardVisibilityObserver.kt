package com.barakwebsoft.shopzen.core.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity

/**
 * Reusable Compose helper observing soft IME keyboard visibility.
 *
 * Employs [WindowInsets.ime] and [LocalDensity] to detect whether the soft keyboard
 * is open without requiring ViewTreeObserver reflection or legacy window callbacks.
 */
@Composable
fun rememberIsKeyboardVisible(): Boolean {
    val density = LocalDensity.current
    return WindowInsets.ime.getBottom(density) > 0
}
