package com.patrageous.doggomode

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object WeatherService {
    private const val API_KEY = "7fbfb2c52ebcc7fc0d60bc0650ff22a9" // <-- IMPORTANT: Replace with your API key

    @Serializable
    data class WeatherResponse(
        @SerialName("main")
        val main: Main
    )

    @Serializable
    data class Main(
        @SerialName("temp")
        val temp: Double
    )

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { isLenient = true; ignoreUnknownKeys = true })
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getLastLocation(context: Context): Location? {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        return suspendCancellableCoroutine { continuation ->
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                continuation.resume(location)
            }.addOnFailureListener { e ->
                continuation.resumeWithException(e)
            }
        }
    }

    suspend fun getWeather(context: Context): WeatherResponse {
        val location = getLastLocation(context)
        val lat = location?.latitude ?: 47.6062 // Default to Seattle if location not found
        val lon = location?.longitude ?: -122.3321
        val url = "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&appid=$API_KEY"
        return client.get(url).body()
    }
}
