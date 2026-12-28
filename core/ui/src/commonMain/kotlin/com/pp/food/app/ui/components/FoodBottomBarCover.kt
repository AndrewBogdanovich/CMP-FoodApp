package com.pp.food.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * Counts covering sheets and dialogs so a native bar overlay can hide
 * while those overlays cover the screen.
 */
@Stable
class FoodBottomBarCoverState {
    var coverCount by mutableIntStateOf(0)
        private set

    val covered: Boolean
        get() = coverCount > 0

    fun cover() {
        coverCount += 1
    }

    fun uncover() {
        if (coverCount > 0) {
            coverCount -= 1
        }
    }
}

val LocalFoodBottomBarCover = compositionLocalOf { FoodBottomBarCoverState() }

/** Hide the native bottom-bar overlay for as long as this composable stays in the tree. */
@Composable
fun FoodCoverBottomBar() {
    val coverState = LocalFoodBottomBarCover.current
    DisposableEffect(coverState) {
        coverState.cover()
        onDispose { coverState.uncover() }
    }
}
