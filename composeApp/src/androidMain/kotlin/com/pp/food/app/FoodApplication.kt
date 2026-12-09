package com.pp.food.app

import android.app.Application
import com.pp.food.app.di.initKoin
import com.pp.food.app.di.platformModule
import com.pp.food.app.image.installAppImageLoader
import org.koin.android.ext.koin.androidContext

class FoodApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        installAppImageLoader()
        initKoin(platformModule()) {
            androidContext(this@FoodApplication)
        }
    }
}
