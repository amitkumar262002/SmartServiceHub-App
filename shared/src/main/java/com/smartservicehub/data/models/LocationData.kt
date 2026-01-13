package com.smartservicehub.data.models

data class LocationData(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val lat: Double = latitude, // Alias for compatibility
    val lng: Double = longitude, // Alias for compatibility
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val country: String = "India"
)
