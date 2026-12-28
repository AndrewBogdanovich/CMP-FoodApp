package com.pp.food.app.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.domain.settings.ThemeMode
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.SettingsOptionRow
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.components.withFoodBottomBarInset
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()
    val scrollState = rememberScrollState()

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = "Настройки",
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(PaddingValues(spacing.lg).withFoodBottomBarInset()),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Text(
                text = "Тема оформления",
                style = FoodTypography.titleMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(bottom = spacing.xs),
            )
            SettingsOptionRow(
                title = "Системная",
                subtitle = "Следовать за устройством",
                icon = Icons.Filled.BrightnessAuto,
                selected = state.themeMode == ThemeMode.System,
                onClick = { viewModel.onIntent(SettingsStore.Intent.SelectTheme(ThemeMode.System)) },
            )
            SettingsOptionRow(
                title = "Светлая",
                subtitle = "Тёплый paper и ink navy",
                icon = Icons.Filled.LightMode,
                selected = state.themeMode == ThemeMode.Light,
                onClick = { viewModel.onIntent(SettingsStore.Intent.SelectTheme(ThemeMode.Light)) },
            )
            SettingsOptionRow(
                title = "Тёмная",
                subtitle = "Мягкий charcoal с light ink",
                icon = Icons.Filled.DarkMode,
                selected = state.themeMode == ThemeMode.Dark,
                onClick = { viewModel.onIntent(SettingsStore.Intent.SelectTheme(ThemeMode.Dark)) },
            )
        }
    }
}
