package com.pp.food.app.feature.catalog.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.pp.food.app.domain.catalog.CatalogStoreCard
import com.pp.food.app.domain.catalog.RetailPlaceSlug
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogHomeScreen(
    onOpenStore: (RetailPlaceSlug) -> Unit,
    onOpenProductCatalog: () -> Unit,
    viewModel: CatalogHomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                is CatalogHomeStore.Label.OpenStore -> onOpenStore(label.slug)
                CatalogHomeStore.Label.OpenProductCatalog -> onOpenProductCatalog()
            }
        }
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = "Каталог",
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = spacing.lg,
                end = spacing.lg,
                top = spacing.md,
                bottom = spacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            item {
                FoodCard(
                    accentColor = colors.primary,
                    onClick = {
                        viewModel.onIntent(CatalogHomeStore.Intent.OpenProductCatalog)
                    },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(spacing.thumb)
                                .clip(FoodTheme.shapes.sm)
                                .background(colors.primaryMuted),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = colors.onPrimaryMuted,
                            )
                        }
                        Spacer(Modifier.width(spacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Продукты",
                                style = FoodTypography.titleLarge,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(spacing.xs))
                            Text(
                                text = "Справочник для рецептов",
                                style = FoodTypography.bodyMedium,
                                color = colors.primary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = colors.primary,
                        )
                    }
                }
            }
            if (state.cards.isEmpty()) {
                item {
                    FoodEmptyState(
                        title = "Нет магазинов",
                        message = "Список магазинов пока пуст",
                        icon = Icons.Outlined.Storefront,
                    )
                }
            } else {
                items(
                    items = state.cards,
                    key = { it.slug.value },
                ) { card ->
                    StoreCard(
                        card = card,
                        onClick = {
                            viewModel.onIntent(CatalogHomeStore.Intent.OpenStore(card.slug))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreCard(
    card: CatalogStoreCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    FoodCard(
        modifier = modifier,
        accentColor = colors.secondary,
        onClick = onClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .size(spacing.thumb)
                    .clip(FoodTheme.shapes.sm)
                    .background(colors.secondaryMuted),
                contentAlignment = Alignment.Center,
            ) {
                if (card.imageUrl != null) {
                    AsyncImage(
                        model = card.imageUrl,
                        contentDescription = card.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(spacing.thumb),
                    )
                } else {
                    Text(
                        text = card.title.take(1),
                        style = FoodTypography.headlineSmall,
                        color = colors.onSecondaryMuted,
                    )
                }
            }
            Spacer(Modifier.width(spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.title,
                    style = FoodTypography.titleLarge,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(spacing.xs))
                Text(
                    text = "Смотреть товары",
                    style = FoodTypography.bodyMedium,
                    color = colors.secondary,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = colors.secondary,
            )
        }
    }
}
