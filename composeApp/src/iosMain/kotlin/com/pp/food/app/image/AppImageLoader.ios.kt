package com.pp.food.app.image

import coil3.PlatformContext
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual fun coilDiskCacheDirectory(context: PlatformContext): Path {
    val caches = NSFileManager.defaultManager.URLsForDirectory(
        directory = NSCachesDirectory,
        inDomains = NSUserDomainMask,
    ).first() as NSURL
    val dir = caches.URLByAppendingPathComponent("coil_images")
        ?: error("Unable to resolve coil_images cache directory")
    NSFileManager.defaultManager.createDirectoryAtURL(
        url = dir,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    return dir.path?.toPath() ?: error("coil_images cache path is null")
}
