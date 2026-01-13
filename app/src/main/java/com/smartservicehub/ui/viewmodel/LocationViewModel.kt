package com.smartservicehub.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

data class LocationData(
    val latitude: Double = 28.6139, // Default to Delhi
    val longitude: Double = 77.2090,
    val address: String = "",
    val landmark: String = "",
    val city: String = "",
    val state: String = "",
    val displayAddress: String = "Detecting your location..."
)

class LocationViewModel : ViewModel() {
    var locationData = mutableStateOf(LocationData())
        private set
    
    var isLoading = mutableStateOf(false)
        private set
    
    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun updateAddress(address: String) {
        locationData.value = locationData.value.copy(address = address)
    }

    fun updateLandmark(landmark: String) {
        locationData.value = locationData.value.copy(landmark = landmark)
    }

    fun updateLocation(lat: Double, lng: Double, context: Context?) {
        locationData.value = locationData.value.copy(
            latitude = lat,
            longitude = lng
        )
        if (context != null) {
            reverseGeocode(context, lat, lng)
        }
    }

    private fun reverseGeocode(context: Context, lat: Double, lng: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val featureName = addr.featureName // House number or Building name
                    val thoroughfare = addr.thoroughfare // Street name
                    val subLocality = addr.subLocality // Area
                    val locality = addr.locality // City
                    
                    val displayAddr = buildString {
                        if (subLocality != null) append("$subLocality, ")
                        if (locality != null) append(locality)
                    }

                    locationData.value = locationData.value.copy(
                        displayAddress = displayAddr,
                        landmark = thoroughfare ?: "",
                        city = locality ?: "",
                        state = addr.adminArea ?: ""
                    )
                }
            } catch (e: Exception) {
                locationData.value = locationData.value.copy(
                    displayAddress = "Location picked ($lat, $lng)"
                )
            }
        }
    }

    fun getCurrentLocation(context: Context, onSuccess: (Double, Double) -> Unit) {
        isLoading.value = true
        errorMessage.value = null

        val fusedLocationClient: FusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(context)

        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            errorMessage.value = "Location permission not granted"
            isLoading.value = false
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                isLoading.value = false
                location?.let {
                    updateLocation(it.latitude, it.longitude, context)
                    onSuccess(it.latitude, it.longitude)
                } ?: run {
                    errorMessage.value = "Unable to get location. Is GPS on?"
                }
            }
            .addOnFailureListener { e ->
                isLoading.value = false
                errorMessage.value = "Error: ${e.message}"
            }
    }

    fun saveLocation(): String {
        val fullAddress = buildString {
            if (locationData.value.address.isNotBlank()) {
                append(locationData.value.address)
            }
            if (locationData.value.landmark.isNotBlank()) {
                if (isNotEmpty()) append(", ")
                append(locationData.value.landmark)
            }
            if (locationData.value.displayAddress.isNotBlank()) {
                if (isNotEmpty()) append(", ")
                append(locationData.value.displayAddress)
            }
        }
        return fullAddress
    }
}
