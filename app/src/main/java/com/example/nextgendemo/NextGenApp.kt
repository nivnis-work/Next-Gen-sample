package com.example.nextgendemo

import android.app.Application
import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NextGenApp : Application() {

    companion object {
        private const val TAG = "NextGenApp"
        // Test App ID - Replace with your real App ID for production
        private const val APP_ID = "ca-app-pub-3940256099942544~3347511713"
    }

    private val backgroundScope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        initializeMobileAds()
    }

    private fun initializeMobileAds() {
        backgroundScope.launch {
            Log.d(TAG, "Initializing Mobile Ads SDK...")
            MobileAds.initialize(
                this@NextGenApp,
                InitializationConfig.Builder(APP_ID).build()
            ) { status ->
                Log.d(TAG, "Mobile Ads SDK initialized. Status: $status")
            }
        }
    }
}
