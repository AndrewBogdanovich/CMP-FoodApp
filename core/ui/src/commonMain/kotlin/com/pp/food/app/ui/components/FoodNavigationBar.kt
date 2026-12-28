package com.pp.food.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

internal val FoodNavigationBarContentHeight = 56.dp

data class FoodNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun FoodNavigationBar(
    items: List<FoodNavItem>,
    hazeState: FoodHazeState,
    modifier: Modifier = Modifier,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    val shapes = FoodTheme.shapes
    val reduceTransparency = rememberFoodReduceTransparency()
    val liquidGlassAvailable = rememberFoodLiquidGlassAvailable()
    val covered = LocalFoodBottomBarCover.current.covered
    val blurAvailable = hazeState.hazeState.blurEnabled && HazeDefaults.blurEnabled()
    val useDenseFill = reduceTransparency || !blurAvailable
    val denseFill = colors.surface.copy(alpha = if (colors.isLight) 0.96f else 0.94f)
    val glassStyle = HazeMaterials.thin(containerColor = colors.surface)
    val barModifier = modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = spacing.md, vertical = spacing.xs)

    if (liquidGlassAvailable && !reduceTransparency) {
        if (covered) {
            Spacer(barModifier.height(FoodNavigationBarContentHeight))
        } else {
            FoodLiquidGlassNavigationBar(
                items = items,
                modifier = barModifier,
            )
        }
        return
    }

    NavigationBar(
        modifier = barModifier
            .height(FoodNavigationBarContentHeight)
            .clip(shapes.xl)
            .then(
                if (useDenseFill) {
                    Modifier.background(denseFill)
                } else {
                    Modifier.hazeEffect(
                        state = hazeState.hazeState,
                        style = glassStyle,
                    )
                },
            )
            .border(
                width = spacing.hairline,
                color = colors.outlineSubtle,
                shape = shapes.xl,
            ),
        containerColor = Color.Transparent,
        contentColor = colors.onBackground,
        tonalElevation = FoodTheme.elevation.none,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        items.forEach { item ->
            FoodNavigationBarItem(item)
        }
    }
}

@Composable
private fun RowScope.FoodNavigationBarItem(item: FoodNavItem) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    val contentColor = if (item.selected) colors.primary else colors.onSurfaceVariant
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = item.selected,
                onClick = item.onClick,
                role = Role.Tab,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .clip(FoodTheme.shapes.pill)
                .background(if (item.selected) colors.primaryMuted else Color.Transparent)
                .padding(horizontal = spacing.sm, vertical = spacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (item.selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = item.label,
                style = FoodTypography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
    }
}
