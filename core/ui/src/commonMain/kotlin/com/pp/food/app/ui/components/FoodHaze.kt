package com.pp.food.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Stable
class FoodHazeState internal constructor(
    internal val hazeState: HazeState,
)

@Composable
fun rememberFoodHazeState(): FoodHazeState {
    val hazeState = rememberHazeState()
    return remember(hazeState) { FoodHazeState(hazeState) }
}

fun Modifier.foodHazeSource(state: FoodHazeState): Modifier = hazeSource(state.hazeState)
