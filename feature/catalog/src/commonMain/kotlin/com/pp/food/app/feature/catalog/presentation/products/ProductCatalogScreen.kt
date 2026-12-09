package com.pp.food.app.feature.catalog.presentation.products

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import com.pp.food.app.domain.product.Product
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTextField
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.MetaChip
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.image.productListImageRequest
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductCatalogScreen(
    onBack: () -> Unit,
    onOpenProduct: (Long) -> Unit,
    viewModel: ProductCatalogViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                is ProductCatalogStore.Label.OpenProduct -> onOpenProduct(label.productId)
            }
        }
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = "Продукты",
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
                    viewModel.onIntent(ProductCatalogStore.Intent.QueryChanged(it))
                },
                label = "Поиск",
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetaChip(
                    text = "Все",
                    selected = state.selectedCategory == null,
                    onClick = {
                        viewModel.onIntent(ProductCatalogStore.Intent.CategorySelected(null))
                    },
                )
                state.categories.forEach { category ->
                    MetaChip(
                        text = category,
                        selected = state.selectedCategory == category,
                        onClick = {
                            viewModel.onIntent(
                                ProductCatalogStore.Intent.CategorySelected(category),
                            )
                        },
                    )
                }
            }

            when {
                state.error != null -> {
                    FoodErrorState(
                        message = state.error.orEmpty(),
                        onRetry = { viewModel.onIntent(ProductCatalogStore.Intent.Retry) },
                    )
                }
                state.isLoading && state.products.isEmpty() -> {
                    FoodLoadingState()
                }
                state.products.isEmpty() -> {
                    FoodEmptyState(
                        title = "Ничего не найдено",
                        message = "Попробуйте другой запрос или категорию",
                        icon = Icons.Outlined.SearchOff,
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        contentPadding = PaddingValues(bottom = spacing.xl),
                    ) {
                        items(state.products, key = { it.id }) { product ->
                            ProductCatalogRow(
                                product = product,
                                onOpenDetail = {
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

@Composable
private fun ProductCatalogRow(
    product: Product,
    onOpenDetail: () -> Unit,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    FoodCard(
        accentColor = colors.outline,
        onClick = onOpenDetail,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductThumb(
                imageUrl = product.imageUrl,
                contentDescription = product.name,
            )
            Spacer(Modifier.width(spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = FoodTypography.titleMedium,
                    color = colors.onSurface,
                )
                Text(
                    text = product.category,
                    style = FoodTypography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = spacing.xxs),
                )
            }
            IconButton(onClick = onOpenDetail) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Открыть продукт",
                    tint = colors.primary,
                )
            }
        }
    }
}

@Composable
internal fun ProductThumb(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    val context = LocalPlatformContext.current
    val request = productListImageRequest(context, imageUrl)
    Box(
        modifier = modifier
            .size(spacing.thumb)
            .clip(FoodTheme.shapes.sm)
            .background(colors.secondaryMuted),
        contentAlignment = Alignment.Center,
    ) {
        if (request != null) {
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(spacing.thumb),
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Inventory2,
                contentDescription = null,
                tint = colors.onSecondaryMuted,
            )
        }
    }
}
