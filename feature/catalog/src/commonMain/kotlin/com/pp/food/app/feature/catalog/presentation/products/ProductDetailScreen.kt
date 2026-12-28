package com.pp.food.app.feature.catalog.presentation.products

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Inventory2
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
import coil3.compose.LocalPlatformContext
import com.pp.food.app.domain.catalog.ChainAvailability
import com.pp.food.app.domain.product.Product
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
import com.pp.food.app.ui.components.FoodPrimaryButton
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.foodBottomBarClearance
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.components.withFoodBottomBarInset
import com.pp.food.app.ui.image.productDetailImageRequest
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: Long,
    onBack: () -> Unit,
    onSetAddress: () -> Unit,
    viewModel: ProductDetailViewModel = koinViewModel { parametersOf(productId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()
    val listState = rememberLazyListState()
    val title = state.product?.name ?: "Продукт"

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                ProductDetailStore.Label.SetAddress -> onSetAddress()
            }
        }
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = title,
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        when {
            state.isLoading -> {
                FoodLoadingState(
                    modifier = Modifier
                        .padding(innerPadding)
                        .foodBottomBarClearance(),
                )
            }
            state.error != null -> {
                FoodErrorState(
                    message = state.error.orEmpty(),
                    onRetry = { viewModel.onIntent(ProductDetailStore.Intent.Retry) },
                    modifier = Modifier
                        .padding(innerPadding)
                        .foodBottomBarClearance(),
                )
            }
            state.notFound || state.product == null -> {
                FoodEmptyState(
                    title = "Продукт не найден",
                    message = "Возможно, каталог обновился. Вернитесь назад.",
                    icon = Icons.Outlined.Inventory2,
                    modifier = Modifier
                        .padding(innerPadding)
                        .foodBottomBarClearance(),
                )
            }
            else -> {
                ProductDetailContent(
                    product = state.product!!,
                    marks = state.marks,
                    addressRequired = state.addressRequired,
                    onSetAddress = {
                        viewModel.onIntent(ProductDetailStore.Intent.SetAddress)
                    },
                    contentPadding = innerPadding,
                    listState = listState,
                )
            }
        }
    }
}

@Composable
private fun ProductDetailContent(
    product: Product,
    marks: List<ChainAvailability>,
    addressRequired: Boolean,
    onSetAddress: () -> Unit,
    contentPadding: PaddingValues,
    listState: LazyListState,
) {
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val context = LocalPlatformContext.current
    val imageRequest = productDetailImageRequest(context, product.imageUrl)
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(
            start = spacing.lg,
            end = spacing.lg,
            top = spacing.md,
            bottom = spacing.xl,
        ).withFoodBottomBarInset(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.2f)
                    .clip(FoodTheme.shapes.md)
                    .background(colors.secondaryMuted),
                contentAlignment = Alignment.Center,
            ) {
                if (imageRequest != null) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = product.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(spacing.md),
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
        item {
            Text(
                text = product.name,
                style = FoodTypography.headlineSmall,
                color = colors.onBackground,
            )
        }
        if (addressRequired) {
            item {
                Text(
                    text = "Чтобы увидеть, есть ли товар в Евроопт и Евроопт Супер, укажите адрес доставки.",
                    style = FoodTypography.bodyMedium,
                    color = colors.onSurface,
                )
            }
            item {
                FoodPrimaryButton(
                    text = "Указать адрес",
                    onClick = onSetAddress,
                )
            }
        } else {
            item { ChainMarks(marks = marks) }
        }
        val price = productPriceLabel(product)
        if (price.isNotEmpty()) {
            item { DetailRow(label = "Цена", value = price) }
        }
        item {
            DetailRow(label = "Категория", value = product.category)
        }
        product.brand?.let { brand ->
            item { DetailRow(label = "Бренд", value = brand) }
        }
        if (
            product.kcal != null ||
            product.proteinG != null ||
            product.fatG != null ||
            product.carbsG != null
        ) {
            item {
                Text(
                    text = "КБЖУ",
                    style = FoodTypography.titleMedium,
                    color = colors.onBackground,
                )
            }
            product.kcal?.let { item { DetailRow(label = "Ккал", value = it) } }
            product.proteinG?.let { item { DetailRow(label = "Белки, г", value = it) } }
            product.fatG?.let { item { DetailRow(label = "Жиры, г", value = it) } }
            product.carbsG?.let { item { DetailRow(label = "Углеводы, г", value = it) } }
        }
        product.netWeightG?.let { weight ->
            item { DetailRow(label = "Вес, г", value = weight) }
        }
        product.packText?.let { pack ->
            item { DetailRow(label = "Фасовка", value = pack) }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
    ) {
        Text(
            text = label,
            style = FoodTypography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        Text(
            text = value,
            style = FoodTypography.bodyLarge,
            color = colors.onSurface,
        )
    }
}
