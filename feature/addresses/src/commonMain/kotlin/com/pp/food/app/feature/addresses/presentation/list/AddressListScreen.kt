package com.pp.food.app.feature.addresses.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodPrimaryButton
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.NutritionPill
import com.pp.food.app.ui.components.foodBottomBarClearance
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.components.withFoodBottomBarInset
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressListScreen(
    onOpenPicker: () -> Unit,
    onNavigateHome: () -> Unit,
    viewModel: AddressListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()
    val listState = rememberLazyListState()

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                AddressListStore.Label.OpenPicker -> onOpenPicker()
                AddressListStore.Label.NavigateHome -> onNavigateHome()
            }
        }
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = "Адреса",
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        if (state.addresses.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .foodBottomBarClearance(),
            ) {
                FoodEmptyState(
                    title = "Нет адресов",
                    message = "Добавьте адрес доставки, чтобы видеть товары магазинов",
                    icon = Icons.Outlined.Place,
                    action = {
                        FoodPrimaryButton(
                            text = "Добавить адрес",
                            onClick = { viewModel.onIntent(AddressListStore.Intent.AddAddress) },
                            icon = Icons.Filled.AddLocationAlt,
                        )
                    },
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(spacing.lg).withFoodBottomBarInset(),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                if (state.canAdd) {
                    item {
                        FoodPrimaryButton(
                            text = "Добавить адрес",
                            onClick = { viewModel.onIntent(AddressListStore.Intent.AddAddress) },
                            icon = Icons.Filled.AddLocationAlt,
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "Достигнут лимит 10 адресов",
                            style = FoodTypography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                items(state.addresses, key = { it.id }) { address ->
                    FoodCard(
                        accentColor = if (address.isActive) colors.primary else colors.outline,
                        onClick = {
                            viewModel.onIntent(AddressListStore.Intent.SelectActive(address.id))
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = address.displayLine(),
                                    style = FoodTypography.titleMedium,
                                    color = colors.onSurface,
                                )
                                if (address.isActive) {
                                    NutritionPill(
                                        text = "Активный",
                                        modifier = Modifier.padding(top = spacing.sm),
                                    )
                                }
                            }
                            TextButton(
                                onClick = {
                                    viewModel.onIntent(AddressListStore.Intent.Delete(address.id))
                                },
                            ) {
                                Text("Удалить")
                            }
                        }
                    }
                }
                state.error?.let { error ->
                    item {
                        Text(error, color = colors.error, style = FoodTypography.bodyMedium)
                    }
                }
            }
        }
    }
}
