package com.locallocket.customer.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val city: String? = null,
    val isCurrentLocation: Boolean = false
)

data class SavedLocation(
    val id: String,
    val name: String, // "Home", "Work", "Custom"
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean = false
)

@Singleton
class LocationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val geocoder = if (Geocoder.isPresent()) Geocoder(context, Locale.getDefault()) else null

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationData? {
        if (!hasLocationPermission()) return null

        return suspendCancellableCoroutine { continuation ->
            val cancellationTokenSource = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { location: Location? ->
                if (location != null) {
                    continuation.resume(
                        LocationData(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            isCurrentLocation = true
                        )
                    )
                } else {
                    continuation.resume(null)
                }
            }.addOnFailureListener {
                continuation.resume(null)
            }

            continuation.invokeOnCancellation {
                cancellationTokenSource.cancel()
            }
        }
    }

    // Get address from coordinates
    suspend fun getAddressFromLocation(latitude: Double, longitude: Double): String? {
        return withContext(Dispatchers.IO) {
            try {
                geocoder?.getFromLocation(latitude, longitude, 1)?.firstOrNull()?.let { address ->
                    buildString {
                        if (address.featureName != null) append("${address.featureName}, ")
                        if (address.locality != null) append("${address.locality}, ")
                        if (address.adminArea != null) append(address.adminArea)
                    }.takeIf { it.isNotBlank() } ?: "Unknown Location"
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    // Search for locations by query
    suspend fun searchLocations(query: String): List<LocationData> {
        return withContext(Dispatchers.IO) {
            try {
                geocoder?.getFromLocationName(query, 5)?.map { address ->
                    LocationData(
                        latitude = address.latitude,
                        longitude = address.longitude,
                        address = buildAddressString(address),
                        city = address.locality
                    )
                } ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    private fun buildAddressString(address: Address): String {
        return buildString {
            if (address.featureName != null && address.featureName != address.locality) {
                append("${address.featureName}, ")
            }
            if (address.locality != null) append("${address.locality}, ")
            if (address.adminArea != null) append(address.adminArea)
        }.takeIf { it.isNotBlank() } ?: "Unknown Location"
    }

    // Predefined locations for India
    fun getPopularLocations(): List<LocationData> {
        return listOf(
            LocationData(28.6139, 77.2090, "New Delhi, Delhi", "Delhi"),
            LocationData(19.0760, 72.8777, "Mumbai, Maharashtra", "Mumbai"),
            LocationData(12.9716, 77.5946, "Bangalore, Karnataka", "Bangalore"),
            LocationData(13.0827, 80.2707, "Chennai, Tamil Nadu", "Chennai"),
            LocationData(22.5726, 88.3639, "Kolkata, West Bengal", "Kolkata"),
            LocationData(17.3850, 78.4867, "Hyderabad, Telangana", "Hyderabad"),
            LocationData(18.5204, 73.8567, "Pune, Maharashtra", "Pune"),
            LocationData(26.9124, 75.7873, "Jaipur, Rajasthan", "Jaipur")
        )
    }

    // Default location (Delhi) if GPS fails
    fun getDefaultLocation(): LocationData {
        return LocationData(
            latitude = 28.6139,
            longitude = 77.2090,
            address = "Delhi, India",
            city = "Delhi"
        )
    }
}
