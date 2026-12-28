package com.pp.food.app.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Measured floating-bar height plus the system navigation inset.
 * Recalculated in the current composition when the bar is measured.
 * Defaults to 0.dp when no bar is published.
 */
val LocalFoodBottomBarInset = compositionLocalOf { 0.dp }
