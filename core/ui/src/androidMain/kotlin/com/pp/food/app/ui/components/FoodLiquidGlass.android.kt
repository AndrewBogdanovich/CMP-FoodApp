package com.pp.food.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun rememberFoodLiquidGlassAvailable(): Boolean = false

@Composable
actual fun FoodLiquidGlassNavigationBar(
    items: List<FoodNavItem>,
    modifier: Modifier,
) {
    // Android keeps the shared Compose glass bar.
}
