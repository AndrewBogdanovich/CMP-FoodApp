package com.pp.food.app.data.recipe

import com.pp.food.app.data.db.Recipe as RecipeRow
import com.pp.food.app.data.db.Recipe_ingredient as IngredientRow
import com.pp.food.app.data.db.Recipe_step as StepRow
import com.pp.food.app.domain.recipe.Recipe
import com.pp.food.app.domain.recipe.RecipeIngredient
import com.pp.food.app.domain.recipe.RecipeNutrition
import com.pp.food.app.domain.recipe.RecipeStep

internal fun RecipeRow.toDomain(): Recipe =
    Recipe(
        id = id,
        sourceKey = source_key,
        title = title,
        category = category,
        description = description,
        isUser = is_user != 0L,
        nutrition = RecipeNutrition(
            kcal = kcal,
            protein = protein,
            fat = fat,
            carbs = carbs,
        ),
        sourcePage = source_page?.toInt(),
    )

internal fun IngredientRow.toDomain(
    productUnavailable: Boolean = false,
): RecipeIngredient =
    RecipeIngredient(
        id = id,
        recipeId = recipe_id,
        position = position.toInt(),
        text = text,
        productId = product_id,
        productUnavailable = productUnavailable,
    )

internal fun StepRow.toDomain(): RecipeStep =
    RecipeStep(
        id = id,
        recipeId = recipe_id,
        position = position.toInt(),
        text = text,
    )
