package com.locallocket.customer.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.locallocket.customer.util.LocationData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.locationDataStore: DataStore<Preferences> by preferencesDataStore(name = "location_preferences")

@Singleton
class LocationPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val selectedLatitudeKey = doublePreferencesKey("selected_latitude")
    private val selectedLongitudeKey = doublePreferencesKey("selected_longitude")
    private val selectedAddressKey = stringPreferencesKey("selected_address")
    private val selectedCityKey = stringPreferencesKey("selected_city")
    private val isCurrentLocationKey = stringPreferencesKey("is_current_location")

    suspend fun saveSelectedLocation(location: LocationData) {
        context.locationDataStore.edit { preferences ->
            preferences[selectedLatitudeKey] = location.latitude
            preferences[selectedLongitudeKey] = location.longitude
            preferences[selectedAddressKey] = location.address ?: ""
            preferences[selectedCityKey] = location.city ?: ""
            preferences[isCurrentLocationKey] = location.isCurrentLocation.toString()
        }
    }

    suspend fun getSelectedLocation(): LocationData? {
        val preferences = context.locationDataStore.data.first()
        val latitude = preferences[selectedLatitudeKey] ?: return null
        val longitude = preferences[selectedLongitudeKey] ?: return null

        return LocationData(
            latitude = latitude,
            longitude = longitude,
            address = preferences[selectedAddressKey],
            city = preferences[selectedCityKey],
            isCurrentLocation = preferences[isCurrentLocationKey]?.toBoolean() ?: false
        )
    }

    val selectedLocationFlow: Flow<LocationData?> = context.locationDataStore.data.map { preferences ->
        val latitude = preferences[selectedLatitudeKey] ?: return@map null
        val longitude = preferences[selectedLongitudeKey] ?: return@map null

        LocationData(
            latitude = latitude,
            longitude = longitude,
            address = preferences[selectedAddressKey],
            city = preferences[selectedCityKey],
            isCurrentLocation = preferences[isCurrentLocationKey]?.toBoolean() ?: false
        )
    }

    suspend fun clearSelectedLocation() {
        context.locationDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
