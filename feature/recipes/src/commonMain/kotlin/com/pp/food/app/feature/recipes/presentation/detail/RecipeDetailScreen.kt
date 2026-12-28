package com.pp.food.app.feature.recipes.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.domain.recipe.RecipeIngredient
import com.pp.food.app.domain.recipe.RecipeNutrition
import com.pp.food.app.domain.recipe.RecipeStep
import com.pp.food.app.ui.components.FoodCoverBottomBar
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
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
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: RecipeDetailViewModel = koinViewModel { parametersOf(recipeId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val title = state.detail?.recipe?.title ?: "Рецепт"
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()
    val listState = rememberLazyListState()
    val isUser = state.detail?.recipe?.isUser == true

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                is RecipeDetailStore.Label.OpenEdit -> onEdit(label.recipeId)
                RecipeDetailStore.Label.Deleted -> onBack()
            }
        }
    }

    if (state.showDeleteConfirm) {
        FoodCoverBottomBar()
        AlertDialog(
            onDismissRequest = {
                viewModel.onIntent(RecipeDetailStore.Intent.CancelDelete)
            },
            title = { Text("Удалить рецепт?") },
            text = { Text("Рецепт будет удалён без возможности восстановления.") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.onIntent(RecipeDetailStore.Intent.ConfirmDelete) },
                    enabled = !state.isDeleting,
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.onIntent(RecipeDetailStore.Intent.CancelDelete) },
                ) {
                    Text("Отмена")
                }
            },
        )
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = title,
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onBack,
                scrollBehavior = scrollBehavior,
                actions = {
                    if (isUser) {
                        IconButton(
                            onClick = { viewModel.onIntent(RecipeDetailStore.Intent.Edit) },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Редактировать",
                            )
                        }
                        IconButton(
                            onClick = {
                                viewModel.onIntent(RecipeDetailStore.Intent.RequestDelete)
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Удалить",
                            )
                        }
                    }
                },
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
                    onRetry = { viewModel.onIntent(RecipeDetailStore.Intent.Retry) },
                    modifier = Modifier
                        .padding(innerPadding)
                        .foodBottomBarClearance(),
                )
            }
            state.detail != null -> {
                val detail = state.detail!!
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(spacing.lg).withFoodBottomBarInset(),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    item {
                        Text(
                            text = detail.recipe.category,
                            style = FoodTypography.labelMedium,
                            color = colors.tertiary,
                        )
                    }
                    val description = detail.recipe.description
                    if (!description.isNullOrBlank()) {
                        item {
                            Text(
                                text = description,
                                style = FoodTypography.bodyLarge,
                                color = colors.onSurface,
                            )
                        }
                    }
                    if (!detail.recipe.isUser) {
                        item {
                            NutritionPill(text = formatNutrition(detail.recipe.nutrition))
                        }
                    }
                    item {
                        Text(
                            text = if (detail.recipe.isUser) "Продукты" else "Ингредиенты",
                            style = FoodTypography.titleLarge,
                            color = colors.primary,
                        )
                    }
                    items(detail.ingredients, key = { it.id }) { ingredient ->
                        IngredientRow(ingredient)
                    }
                    item {
                        Text(
                            text = "Приготовление",
                            style = FoodTypography.titleLarge,
                            color = colors.primary,
                            modifier = Modifier.padding(top = spacing.sm),
                        )
                    }
                    items(detail.steps, key = { it.id }) { step ->
                        StepRow(step)
                    }
                }
            }
        }
    }
}

@Composable
private fun IngredientRow(ingredient: RecipeIngredient) {
    val colors = FoodTheme.colors
    val label = if (ingredient.productUnavailable) {
        "• ${ingredient.text} (нет в справочнике)"
    } else {
        "• ${ingredient.text}"
    }
    Text(
        text = label,
        style = FoodTypography.bodyLarge,
        color = if (ingredient.productUnavailable) {
            colors.onSurfaceVariant
        } else {
            colors.onSurface
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun StepRow(step: RecipeStep) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Text(
            text = "${step.position + 1}.",
            style = FoodTypography.bodyLarge,
            color = colors.tertiary,
        )
        Text(
            text = step.text,
            style = FoodTypography.bodyLarge,
            color = colors.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun formatNutrition(nutrition: RecipeNutrition): String {
    val kcal = formatNutritionValue(nutrition.kcal)
    val protein = formatNutritionValue(nutrition.protein)
    val fat = formatNutritionValue(nutrition.fat)
    val carbs = formatNutritionValue(nutrition.carbs)
    return "$kcal ккал · Б $protein · Ж $fat · У $carbs"
}

private fun formatNutritionValue(value: Double?): String {
    if (value == null) return "—"
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        value.toString()
    }
}
