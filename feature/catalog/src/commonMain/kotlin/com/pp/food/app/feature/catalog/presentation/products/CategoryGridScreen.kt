package com.pp.food.app.feature.catalog.presentation.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTextField
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.foodBottomBarClearance
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.components.withFoodBottomBarInset
import com.pp.food.app.ui.theme.FoodTheme
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryGridScreen(
    category: String,
    onBack: () -> Unit,
    onOpenProduct: (Long) -> Unit,
    viewModel: CategoryGridViewModel = koinViewModel { parametersOf(category) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val scrollBehavior = rememberFoodAppBarScrollBehavior()
    val gridState = rememberLazyGridState()
    val pending = state.query != state.appliedQuery
    val showLoading = state.error == null && (state.isLoading || pending)

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                is CategoryGridStore.Label.OpenProduct -> onOpenProduct(label.productId)
            }
        }
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = state.category,
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            FoodTextField(
                value = state.query,
                onValueChange = {
                    viewModel.onIntent(CategoryGridStore.Intent.QueryChanged(it))
                },
                label = "Поиск",
                modifier = Modifier.fillMaxWidth(),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when {
                    state.error != null -> {
                        FoodErrorState(
                            message = state.error.orEmpty(),
                            onRetry = { viewModel.onIntent(CategoryGridStore.Intent.Retry) },
                            modifier = Modifier.foodBottomBarClearance(),
                        )
                    }
                    showLoading -> FoodLoadingState(modifier = Modifier.foodBottomBarClearance())
                    state.products.isEmpty() -> {
                        FoodEmptyState(
                            title = "Ничего не найдено",
                            icon = Icons.Outlined.SearchOff,
                            modifier = Modifier.foodBottomBarClearance(),
                        )
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = CatalogGridMinSize),
                            state = gridState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(spacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            contentPadding = PaddingValues(bottom = spacing.xl).withFoodBottomBarInset(),
                        ) {
                            items(
                                items = state.products,
                                key = { product -> product.id },
                            ) { product ->
                                CatalogProductTile(
                                    product = product,
                                    onClick = {
                                        viewModel.onIntent(
                                            CategoryGridStore.Intent.OpenProduct(product.id),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
