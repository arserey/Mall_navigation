package com.example.mall_navigation

import android.app.Application
import com.example.mall_navigation.network.RetrofitClient

class MallApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init(this)
    }
}