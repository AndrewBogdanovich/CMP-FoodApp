package com.pp.food.app.ui.components

import androidx.compose.runtime.Composable

/** True when the device asks for less see-through chrome. */
@Composable
expect fun rememberFoodReduceTransparency(): Boolean
