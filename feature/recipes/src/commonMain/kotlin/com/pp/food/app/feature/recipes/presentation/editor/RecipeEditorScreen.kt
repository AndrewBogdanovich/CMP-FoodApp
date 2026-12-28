package com.pp.food.app.feature.recipes.presentation.editor

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
import com.pp.food.app.ui.components.FoodPrimaryButton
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
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeEditorScreen(
    recipeId: Long?,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
    onOpenProductDetail: (Long) -> Unit,
    viewModel: RecipeEditorViewModel = koinViewModel { parametersOf(recipeId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow
        .collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()
    val listState = rememberLazyListState()
    val categoryScrollState = rememberScrollState()
    val pickerListState = rememberLazyListState()
    val pickerChipsScrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val title = if (recipeId == null) "Новый рецепт" else "Редактирование"

    fun dismissKeyboard() {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                is RecipeEditorStore.Label.Saved -> onSaved(label.recipeId)
                RecipeEditorStore.Label.Close -> onBack()
            }
        }
    }

    // Predictive back recomposes this screen at STARTED. The sheet is a dialog
    // and cancels that gesture if it appears before the screen is RESUMED.
    if (state.pickerVisible && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
        ProductPickerBottomSheet(
            state = state,
            listState = pickerListState,
            chipsScrollState = pickerChipsScrollState,
            onIntent = viewModel::onIntent,
            onOpenProductDetail = onOpenProductDetail,
        )
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = title,
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = {
                    dismissKeyboard()
                    onBack()
                },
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
                    onRetry = onBack,
                    modifier = Modifier
                        .padding(innerPadding)
                        .foodBottomBarClearance(),
                )
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                        .pointerInput(Unit) {
                            detectTapGestures {
                                dismissKeyboard()
                            }
                        },
                    contentPadding = PaddingValues(spacing.lg).withFoodBottomBarInset(),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    item {
                        FoodTextField(
                            value = state.title,
                            onValueChange = {
                                viewModel.onIntent(RecipeEditorStore.Intent.TitleChanged(it))
                            },
                            label = "Название",
                        )
                    }
                    item {
                        FoodTextField(
                            value = state.description,
                            onValueChange = {
                                viewModel.onIntent(RecipeEditorStore.Intent.DescriptionChanged(it))
                            },
                            label = "Описание (необязательно)",
                            singleLine = false,
                        )
                    }
                    item {
                        Text(
                            text = "Категория",
                            style = FoodTypography.titleMedium,
                            color = colors.onBackground,
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(categoryScrollState),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (state.culinaryCategories.isEmpty()) {
                                Text(
                                    text = "Нет категорий каталога — сначала загрузите рецепты",
                                    style = FoodTypography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            } else {
                                state.culinaryCategories.forEach { category ->
                                    MetaChip(
                                        text = category,
                                        selected = state.category == category,
                                        onClick = {
                                            viewModel.onIntent(
                                                RecipeEditorStore.Intent.CategorySelected(category),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Продукты",
                                style = FoodTypography.titleMedium,
                                color = colors.onBackground,
                            )
                            TextButton(
                                onClick = {
                                    dismissKeyboard()
                                    viewModel.onIntent(RecipeEditorStore.Intent.OpenProductPicker)
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                )
                                Text(text = "Добавить")
                            }
                        }
                    }
                    if (state.selectedProducts.isEmpty()) {
                        item {
                            Text(
                                text = "Выберите хотя бы один продукт из справочника",
                                style = FoodTypography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    } else {
                        itemsIndexed(
                            state.selectedProducts,
                            key = { _, product -> product.id },
                        ) { _, product ->
                            FoodCard(accentColor = colors.tertiary) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product.name,
                                            style = FoodTypography.titleMedium,
                                            color = colors.onSurface,
                                        )
                                        if (product.category.isNotBlank()) {
                                            Text(
                                                text = product.category,
                                                style = FoodTypography.bodySmall,
                                                color = colors.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.onIntent(
                                                RecipeEditorStore.Intent.RemoveProduct(product.id),
                                            )
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Удалить продукт",
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Шаги",
                                style = FoodTypography.titleMedium,
                                color = colors.onBackground,
                            )
                            IconButton(
                                onClick = {
                                    viewModel.onIntent(RecipeEditorStore.Intent.AddStep)
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Добавить шаг",
                                )
                            }
                        }
                    }
                    itemsIndexed(state.steps, key = { index, _ -> "step-$index" }) { index, step ->
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Шаг ${index + 1}",
                                    style = FoodTypography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                if (state.steps.size > 1) {
                                    IconButton(
                                        onClick = {
                                            viewModel.onIntent(
                                                RecipeEditorStore.Intent.RemoveStep(index),
                                            )
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Удалить шаг",
                                        )
                                    }
                                }
                            }
                            FoodTextField(
                                value = step,
                                onValueChange = {
                                    viewModel.onIntent(
                                        RecipeEditorStore.Intent.StepChanged(index, it),
                                    )
                                },
                                label = "Описание шага",
                                singleLine = false,
                            )
                        }
                    }
                    if (state.validationMessage != null) {
                        item {
                            Text(
                                text = state.validationMessage.orEmpty(),
                                style = FoodTypography.bodyMedium,
                                color = colors.error,
                            )
                        }
                    }
                    item {
                        FoodPrimaryButton(
                            text = if (state.isSaving) "Сохранение…" else "Сохранить",
                            onClick = {
                                dismissKeyboard()
                                viewModel.onIntent(RecipeEditorStore.Intent.Save)
                            },
                            enabled = !state.isSaving,
                        )
                    }
                }
            }
        }
    }
}
