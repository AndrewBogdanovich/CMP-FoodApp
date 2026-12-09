package com.pp.food.app.image

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.crossfade
import okio.Path

/**
 * Minimal Coil strategy: keep decoded bitmaps in memory and downloaded files on disk
 * under the app cache directory (not system temp). Offline-first is not a goal —
 * this only avoids re-downloading the same product images during a session / across
 * short app restarts.
 */
expect fun coilDiskCacheDirectory(context: PlatformContext): Path

private const val DISK_CACHE_MAX_BYTES = 64L * 1024L * 1024L // 64 MB
private const val MEMORY_CACHE_PERCENT = 0.25

fun installAppImageLoader() {
    SingletonImageLoader.setSafe { context ->
        ImageLoader.Builder(context)
            .crossfade(true)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, percent = MEMORY_CACHE_PERCENT)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(coilDiskCacheDirectory(context))
                    .maxSizeBytes(DISK_CACHE_MAX_BYTES)
                    .build()
            }
            .build()
    }
}
