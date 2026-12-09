package com.pp.food.app.image

import android.content.Context
import coil3.PlatformContext
import okio.Path
import okio.Path.Companion.toOkioPath

actual fun coilDiskCacheDirectory(context: PlatformContext): Path {
    val dir = (context as Context).cacheDir.resolve("coil_images")
    if (!dir.exists()) {
        dir.mkdirs()
    }
    return dir.toOkioPath()
}
