package com.pp.food.app.feature.catalog.presentation.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.domain.product.Product
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTextField
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.MetaChip
import com.pp.food.app.ui.components.foodBottomBarClearance
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.components.withFoodBottomBarInset
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

private val CategoryCardBodyHeight = 48.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductCatalogScreen(
    onOpenCategory: (String) -> Unit,
    onOpenProduct: (Long) -> Unit,
    viewModel: ProductCatalogViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val scrollBehavior = rememberFoodAppBarScrollBehavior()
    val gridState = rememberLazyGridState()
    val browsing = state.query.isBlank()
    val searchPending = !browsing && state.searchQueryApplied != state.query
    val showLoading = state.error == null && (
        (browsing && state.isLoading && state.categories.isEmpty()) || searchPending
        )
    val showEmpty = state.error == null && !showLoading && (
        (browsing && state.categories.isEmpty()) ||
            (!browsing && state.searchResults.isEmpty())
        )

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                is ProductCatalogStore.Label.OpenCategory -> onOpenCategory(label.category)
                is ProductCatalogStore.Label.OpenProduct -> onOpenProduct(label.productId)
            }
        }
    }
    var seenBrowsing by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(browsing) {
        val previous = seenBrowsing
        seenBrowsing = browsing
        if (previous != null && previous != browsing) {
            gridState.scrollToItem(0)
        }
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = "Продукты",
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
                    viewModel.onIntent(ProductCatalogStore.Intent.QueryChanged(it))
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
                            onRetry = { viewModel.onIntent(ProductCatalogStore.Intent.Retry) },
                            modifier = Modifier.foodBottomBarClearance(),
                        )
                    }
                    showLoading -> FoodLoadingState(modifier = Modifier.foodBottomBarClearance())
                    showEmpty -> {
                        FoodEmptyState(
                            title = "Ничего не найдено",
                            message = "Попробуйте другой запрос или категорию",
                            icon = Icons.Outlined.SearchOff,
                            modifier = Modifier.foodBottomBarClearance(),
                        )
                    }
                    else -> {
                        val previews = state.previews.associateBy { it.category }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = CatalogGridMinSize),
                            modifier = Modifier.fillMaxSize(),
                            state = gridState,
                            verticalArrangement = Arrangement.spacedBy(spacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            contentPadding = PaddingValues(bottom = spacing.xl).withFoodBottomBarInset(),
                        ) {
                            if (browsing) {
                                items(
                                    items = state.categories,
                                    key = { category -> "$CardKeyPrefix$category" },
                                ) { category ->
                                    CategoryCard(
                                        category = category,
                                        onClick = {
                                            viewModel.onIntent(
                                                ProductCatalogStore.Intent.OpenCategory(category),
                                            )
                                        },
                                    )
                                }
                                state.categories.forEach { category ->
                                    item(
                                        key = "$HeaderKeyPrefix$category",
                                        span = { GridItemSpan(maxLineSpan) },
                                    ) {
                                        CategorySectionHeader(
                                            category = category,
                                            onOpenAll = {
                                                viewModel.onIntent(
                                                    ProductCatalogStore.Intent.OpenCategory(category),
                                                )
                                            },
                                        )
                                    }
                                    item(
                                        key = "$RowKeyPrefix$category",
                                        span = { GridItemSpan(maxLineSpan) },
                                    ) {
                                        CategoryPreviewRow(
                                            category = category,
                                            products = previews[category]?.products.orEmpty(),
                                            onOpenProduct = { productId ->
                                                viewModel.onIntent(
                                                    ProductCatalogStore.Intent.OpenProduct(productId),
                                                )
                                            },
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = state.searchResults,
                                    key = { product -> product.id },
                                ) { product ->
                                    CatalogProductTile(
                                        product = product,
                                        onClick = {
                                            viewModel.onIntent(
                                                ProductCatalogStore.Intent.OpenProduct(product.id),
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
}

@Composable
private fun CategoryCard(
    category: String,
    onClick: () -> Unit,
) {
    val colors = FoodTheme.colors
    FoodCard(
        accentColor = colors.outline,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(CategoryCardBodyHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = category,
                style = FoodTypography.titleMedium,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CategorySectionHeader(
    category: String,
    onOpenAll: () -> Unit,
) {
    val colors = FoodTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = category,
            style = FoodTypography.titleLarge,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        MetaChip(
            text = "Все",
            selected = false,
            onClick = onOpenAll,
            trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        )
    }
}

@Composable
private fun CategoryPreviewRow(
    category: String,
    products: List<Product>,
    onOpenProduct: (Long) -> Unit,
) {
    val spacing = FoodTheme.spacing
    val rowState = rememberSaveable(category, saver = LazyListState.Saver) {
        LazyListState()
    }
    LazyRow(
        state = rowState,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        contentPadding = PaddingValues(bottom = spacing.xs),
    ) {
        items(products, key = { it.id }) { product ->
            Box(modifier = Modifier.width(CatalogPreviewTileWidth)) {
                CatalogProductTile(
                    product = product,
                    onClick = { onOpenProduct(product.id) },
                )
            }
        }
    }
}

private const val CardKeyPrefix = "card-"
private const val HeaderKeyPrefix = "header-"
private const val RowKeyPrefix = "row-"
