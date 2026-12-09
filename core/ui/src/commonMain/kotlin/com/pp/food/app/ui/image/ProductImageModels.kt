package com.pp.food.app.ui.image

import coil3.PlatformContext
import coil3.request.ImageRequest
import coil3.size.Size

private const val LIST_THUMB_PX = 192

/**
 * Shared Coil request helpers for product images.
 *
 * Disk cache key is always the URL so list thumbnails and detail share the same
 * downloaded file. Memory keys differ by decode size so list scrapes don't keep
 * full-resolution bitmaps.
 */
fun productListImageRequest(
    context: PlatformContext,
    imageUrl: String?,
): ImageRequest? = productImageRequest(
    context = context,
    imageUrl = imageUrl,
    sizePx = LIST_THUMB_PX,
)

fun productDetailImageRequest(
    context: PlatformContext,
    imageUrl: String?,
): ImageRequest? = productImageRequest(
    context = context,
    imageUrl = imageUrl,
    sizePx = null,
)

private fun productImageRequest(
    context: PlatformContext,
    imageUrl: String?,
    sizePx: Int?,
): ImageRequest? {
    val url = imageUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return ImageRequest.Builder(context)
        .data(url)
        .diskCacheKey(url)
        .memoryCacheKey(if (sizePx != null) "$url@$sizePx" else url)
        .apply {
            if (sizePx != null) {
                size(Size(sizePx, sizePx))
            }
        }
        .build()
}
