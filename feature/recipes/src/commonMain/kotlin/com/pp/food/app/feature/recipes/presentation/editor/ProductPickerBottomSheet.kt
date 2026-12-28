package com.pp.food.app.feature.recipes.presentation.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import com.pp.food.app.domain.product.Product
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.components.FoodCoverBottomBar
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
import com.pp.food.app.ui.components.FoodPrimaryButton
import com.pp.food.app.ui.components.FoodTextField
import com.pp.food.app.ui.components.MetaChip
import com.pp.food.app.ui.image.productListImageRequest
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductPickerBottomSheet(
    state: RecipeEditorStore.State,
    listState: LazyListState,
    chipsScrollState: ScrollState,
    onIntent: (RecipeEditorStore.Intent) -> Unit,
    onOpenProductDetail: (Long) -> Unit,
) {
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedIds = state.selectedProducts.map { it.id }.toSet()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun dismissKeyboard() {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    FoodCoverBottomBar()
    ModalBottomSheet(
        onDismissRequest = {
            dismissKeyboard()
            onIntent(RecipeEditorStore.Intent.CloseProductPicker)
        },
        sheetState = sheetState,
        containerColor = colors.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = spacing.lg)
                .padding(bottom = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Text(
                text = "Продукты",
                style = FoodTypography.titleLarge,
                color = colors.onBackground,
            )
            FoodTextField(
                value = state.pickerQuery,
                onValueChange = {
                    onIntent(RecipeEditorStore.Intent.PickerQueryChanged(it))
                },
                label = "Поиск",
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(chipsScrollState),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetaChip(
                    text = "Все",
                    selected = state.pickerCategory == null,
                    onClick = {
                        onIntent(RecipeEditorStore.Intent.PickerCategorySelected(null))
                    },
                )
                state.pickerCategories.forEach { category ->
                    MetaChip(
                        text = category,
                        selected = state.pickerCategory == category,
                        onClick = {
                            onIntent(RecipeEditorStore.Intent.PickerCategorySelected(category))
                        },
                    )
                }
            }

            // Do not attach tap-dismiss to an ancestor of Search — that steals caret/focus
            // on iOS CMP. Dismiss only from non-field chrome / row interaction / Done.
            when {
                state.pickerError != null -> {
                    FoodErrorState(
                        message = state.pickerError.orEmpty(),
                        onRetry = { onIntent(RecipeEditorStore.Intent.OpenProductPicker) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectTapGestures { dismissKeyboard() }
                            },
                    )
                }
                state.pickerLoading && state.pickerProducts.isEmpty() -> {
                    FoodLoadingState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = spacing.xxl * 2)
                            .pointerInput(Unit) {
                                detectTapGestures { dismissKeyboard() }
                            },
                    )
                }
                state.pickerProducts.isEmpty() -> {
                    FoodEmptyState(
                        title = "Ничего не найдено",
                        message = "Попробуйте другой запрос или категорию",
                        icon = Icons.Outlined.SearchOff,
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectTapGestures { dismissKeyboard() }
                            },
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = spacing.xxl * 12),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        contentPadding = PaddingValues(bottom = spacing.md),
                    ) {
                        items(state.pickerProducts, key = { it.id }) { product ->
                            ProductPickRow(
                                product = product,
                                selected = product.id in selectedIds,
                                onToggle = {
                                    dismissKeyboard()
                                    onIntent(RecipeEditorStore.Intent.ToggleProduct(product))
                                },
                                onOpenDetail = {
                                    dismissKeyboard()
                                    onOpenProductDetail(product.id)
                                },
                            )
                        }
                    }
                }
            }

            FoodPrimaryButton(
                text = "Готово",
                onClick = {
                    dismissKeyboard()
                    onIntent(RecipeEditorStore.Intent.CloseProductPicker)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ProductPickRow(
    product: Product,
    selected: Boolean,
    onToggle: () -> Unit,
    onOpenDetail: () -> Unit,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    val context = LocalPlatformContext.current
    val imageRequest = productListImageRequest(context, product.imageUrl)
    FoodCard(
        accentColor = if (selected) colors.primary else colors.outline,
        onClick = onToggle,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(spacing.thumb)
                    .clip(FoodTheme.shapes.sm)
                    .background(colors.secondaryMuted),
                contentAlignment = Alignment.Center,
            ) {
                if (imageRequest != null) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = product.name,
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
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = colors.primary,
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
