package com.smartservicehub

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import dagger.hilt.android.HiltAndroidApp
import android.util.Log

@HiltAndroidApp
class SmartServiceHubApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        try {
            // Updated to the correct Android App ID from your google-services.json
            val options = FirebaseOptions.Builder()
                .setApiKey("AIzaSyDjSez732ZZST3wUv0LMLm6BoHHmJ7daaw")
                .setApplicationId("1:954904583700:android:340e4f88414995acca8110") 
                .setProjectId("smartservicehub-d6fe6")
                .setStorageBucket("smartservicehub-d6fe6.firebasestorage.app")
                .setGcmSenderId("954904583700")
                .build()

            // Initialize or re-initialize with the specific config
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this, options)
                Log.d("SmartServiceHubApp", "Firebase initialized with Android config")
            } else {
                Log.d("SmartServiceHubApp", "Firebase already initialized by plugin")
            }
        } catch (e: Exception) {
            Log.e("SmartServiceHubApp", "Failed to initialize Firebase: ${e.message}")
        }
    }
}
