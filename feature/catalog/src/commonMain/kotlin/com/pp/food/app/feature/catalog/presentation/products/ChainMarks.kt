package com.pp.food.app.feature.catalog.presentation.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pp.food.app.domain.catalog.ChainAvailability
import com.pp.food.app.domain.catalog.ChainMark
import com.pp.food.app.domain.catalog.RetailPlaceSlug
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography

@Composable
internal fun ChainMarks(
    marks: List<ChainAvailability>,
    modifier: Modifier = Modifier,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
    ) {
        RetailPlaceSlug.entries.forEach { chain ->
            val mark = marks.find { availability -> availability.chain == chain }?.mark
            val word = when (mark) {
                ChainMark.Available -> "есть"
                ChainMark.Unavailable -> "нет"
                ChainMark.Unknown -> "неизвестно"
                null -> "…"
            }
            val color = when (mark) {
                ChainMark.Available -> colors.primary
                ChainMark.Unknown -> colors.error
                ChainMark.Unavailable, null -> colors.onSurfaceVariant
            }
            Text(
                text = "${chain.label()} · $word",
                style = FoodTypography.bodySmall,
                color = color,
            )
        }
    }
}

private fun RetailPlaceSlug.label(): String =
    when (this) {
        RetailPlaceSlug.Evroopt -> "Евроопт"
        RetailPlaceSlug.EvrooptSuper -> "Евроопт Супер"
    }
