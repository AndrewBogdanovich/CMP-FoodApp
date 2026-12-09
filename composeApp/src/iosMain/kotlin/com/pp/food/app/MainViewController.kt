package com.pp.food.app

import androidx.compose.ui.window.ComposeUIViewController
import com.pp.food.app.di.initKoin
import com.pp.food.app.di.platformModule
import com.pp.food.app.image.installAppImageLoader

private val appInitializer by lazy {
    installAppImageLoader()
    initKoin(platformModule())
}

fun MainViewController() = ComposeUIViewController {
    appInitializer
    App()
}
