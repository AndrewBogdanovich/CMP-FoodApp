package com.pp.food.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** True when this device can show the system Liquid Glass look. */
@Composable
expect fun rememberFoodLiquidGlassAvailable(): Boolean

/**
 * Native floating bar with the system Liquid Glass material.
 * Call only when [rememberFoodLiquidGlassAvailable] is true.
 */
@Composable
expect fun FoodLiquidGlassNavigationBar(
    items: List<FoodNavItem>,
    modifier: Modifier = Modifier,
)
