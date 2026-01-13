package com.smartservicehub.provider.service

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.smartservicehub.data.repository.OrderRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LocationTrackingService : Service() {

    @Inject lateinit var orderRepository: OrderRepository

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var currentOrderId: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
        startForeground(1, createNotification("Starting tracking..."))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        currentOrderId = intent?.getStringExtra("orderId")
        startLocationUpdates()
        return START_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        val locationRequest =
                LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
                        .setMinUpdateIntervalMillis(2000)
                        .build()

        locationCallback =
                object : LocationCallback() {
                    override fun onLocationResult(locationResult: LocationResult) {
                        locationResult.lastLocation?.let { location ->
                            currentOrderId?.let { id ->
                                serviceScope.launch {
                                    orderRepository.updateProviderLocation(
                                            orderId = id,
                                            latitude = location.latitude,
                                            longitude = location.longitude
                                    )
                                }
                            }
                        }
                    }
                }

        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
        )
    }

    private fun createNotificationChannel() {
        val channel =
                NotificationChannel(
                        "tracking_channel",
                        "Location Tracking",
                        NotificationManager.IMPORTANCE_LOW
                )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun createNotification(content: String) =
            NotificationCompat.Builder(this, "tracking_channel")
                    .setContentTitle("Active Delivery")
                    .setContentText(content)
                    .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                    .build()

    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}
