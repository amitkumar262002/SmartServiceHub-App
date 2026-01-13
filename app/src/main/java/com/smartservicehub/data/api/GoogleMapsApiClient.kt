package com.smartservicehub.data.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GoogleMapsApiClient {
    private const val RAPIDAPI_KEY = "91d6344a7dmsh8596dbd36c5582ep1d9ff3jsn1465c64fb76e"
    private const val RAPIDAPI_HOST_PLACES = "google-map-places-new-v2.p.rapidapi.com"
    private const val RAPIDAPI_HOST_DATA = "maps-data.p.rapidapi.com"
    
    suspend fun searchPlaces(
        query: String,
        latitude: Double,
        longitude: Double
    ): Result<List<PlaceResult>> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://google-map-places-new-v2.p.rapidapi.com/v1/places:autocomplete")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-Goog-FieldMask", "*")
            connection.setRequestProperty("x-rapidapi-host", RAPIDAPI_HOST_PLACES)
            connection.setRequestProperty("x-rapidapi-key", RAPIDAPI_KEY)
            connection.doOutput = true
            
            val requestBody = """
                {
                    "input": "$query",
                    "locationBias": {
                        "circle": {
                            "center": {
                                "latitude": $latitude,
                                "longitude": $longitude
                            },
                            "radius": 10000
                        }
                    },
                    "includedPrimaryTypes": [],
                    "includedRegionCodes": [],
                    "languageCode": "en",
                    "regionCode": "IN",
                    "origin": {
                        "latitude": $latitude,
                        "longitude": $longitude
                    },
                    "inputOffset": 0,
                    "includeQueryPredictions": true,
                    "sessionToken": ""
                }
            """.trimIndent()
            
            connection.outputStream.use { it.write(requestBody.toByteArray()) }
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val places = parsePlacesResponse(response)
                Result.success(places)
            } else {
                Result.failure(Exception("API Error: $responseCode"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun parsePlacesResponse(response: String): List<PlaceResult> {
        val places = mutableListOf<PlaceResult>()
        try {
            val json = JSONObject(response)
            val suggestions = json.optJSONArray("suggestions") ?: return places
            
            for (i in 0 until suggestions.length()) {
                val suggestion = suggestions.getJSONObject(i)
                val placePrediction = suggestion.optJSONObject("placePrediction") ?: continue
                
                places.add(
                    PlaceResult(
                        name = placePrediction.optString("text", "Unknown Place"),
                        address = placePrediction.optString("secondaryText", ""),
                        placeId = placePrediction.optString("placeId", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return places
    }
    
    suspend fun getPlaceReview(reviewId: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://maps-data.p.rapidapi.com/review.php?review_id=$reviewId")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "GET"
            connection.setRequestProperty("x-rapidapi-host", RAPIDAPI_HOST_DATA)
            connection.setRequestProperty("x-rapidapi-key", RAPIDAPI_KEY)
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                Result.success(response)
            } else {
                Result.failure(Exception("API Error: $responseCode"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class PlaceResult(
    val name: String,
    val address: String,
    val placeId: String
)
