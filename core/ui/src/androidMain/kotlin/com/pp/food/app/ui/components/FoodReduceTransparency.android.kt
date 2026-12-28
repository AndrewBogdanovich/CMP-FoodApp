package com.pp.food.app.ui.components

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberFoodReduceTransparency(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Secure.getInt(
                context.contentResolver,
                "disable_window_blurs",
                0,
            ) == 1
        } catch (_: Exception) {
            false
        }
    }
}
