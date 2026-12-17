package com.pp.food.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography

@Composable
fun MetaChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    val shape = FoodTheme.shapes.pill
    val bg = if (selected) colors.primary else colors.surfaceRaised
    val fg = if (selected) colors.onPrimary else colors.onSurfaceVariant
    Row(
        modifier = modifier
            .background(color = bg, shape = shape)
            .border(
                width = spacing.hairline,
                color = if (selected) colors.primary else colors.outline,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(spacing.iconSm),
            )
        }
        Text(
            text = text,
            style = FoodTypography.labelLarge,
            color = fg,
        )
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(spacing.iconSm),
            )
        }
    }
}

@Composable
fun NutritionPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    Text(
        text = text,
        style = FoodTypography.labelMedium,
        color = colors.onSecondaryMuted,
        modifier = modifier
            .background(
                color = colors.secondaryMuted,
                shape = FoodTheme.shapes.pill,
            )
            .padding(horizontal = spacing.sm, vertical = spacing.xs),
    )
}
