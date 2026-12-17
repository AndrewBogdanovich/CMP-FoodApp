package com.pp.food.app.feature.catalog.presentation.products

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import com.pp.food.app.domain.product.Product
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.image.productListImageRequest
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography

/** Adaptive catalog grids stay at or above this cell size. */
internal val CatalogGridMinSize = 160.dp

/**
 * Horizontal preview tiles sit in a [androidx.compose.foundation.lazy.LazyRow], whose max width
 * is unbounded. [FoodCard] always fills max width, so the tile needs a finite width.
 */
internal val CatalogPreviewTileWidth = CatalogGridMinSize

private val ProductImageHeight = 96.dp
private val ProductNameHeight = 48.dp
private val ProductFactHeight = 20.dp

@Composable
internal fun CatalogProductTile(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    FoodCard(
        modifier = modifier,
        accentColor = colors.outline,
        onClick = onClick,
    ) {
        Column {
            ProductTileImage(
                imageUrl = product.imageUrl,
                contentDescription = product.name,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = spacing.sm)
                    .height(ProductNameHeight),
                contentAlignment = Alignment.TopStart,
            ) {
                Text(
                    text = product.name,
                    style = FoodTypography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ProductFactHeight),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = productQuantityLabel(product),
                    style = FoodTypography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ProductFactHeight),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = productPriceLabel(product),
                    style = FoodTypography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ProductTileImage(
    imageUrl: String?,
    contentDescription: String,
) {
    val colors = FoodTheme.colors
    val context = LocalPlatformContext.current
    val request = productListImageRequest(context, imageUrl)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ProductImageHeight)
            .clip(FoodTheme.shapes.sm)
            .background(colors.secondaryMuted),
        contentAlignment = Alignment.Center,
    ) {
        if (request != null) {
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(ProductImageHeight),
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Inventory2,
                contentDescription = null,
                tint = colors.onSecondaryMuted,
                modifier = Modifier.size(FoodTheme.spacing.iconLg),
            )
        }
    }
}
