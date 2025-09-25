package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.local.LocationPreferences
import com.locallocket.customer.util.LocationData
import com.locallocket.customer.util.LocationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LocationSelectionState(
    val isLoading: Boolean = false,
    val searchResults: List<LocationData> = emptyList(),
    val popularLocations: List<LocationData> = emptyList(),
    val searchQuery: String = "",
    val selectedLocation: LocationData? = null,
    val error: String? = null
)

@HiltViewModel
class LocationSelectionViewModel @Inject constructor(
    private val locationManager: LocationManager,
    private val locationPreferences: LocationPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(LocationSelectionState())
    val state: StateFlow<LocationSelectionState> = _state.asStateFlow()

    init {
        loadPopularLocations()
        loadSavedLocation()
    }

    private fun loadPopularLocations() {
        _state.value = _state.value.copy(
            popularLocations = locationManager.getPopularLocations()
        )
    }

    private fun loadSavedLocation() {
        viewModelScope.launch {
            val savedLocation = locationPreferences.getSelectedLocation()
            _state.value = _state.value.copy(selectedLocation = savedLocation)
        }
    }

    fun searchLocations(query: String) {
        _state.value = _state.value.copy(searchQuery = query)

        if (query.isBlank()) {
            _state.value = _state.value.copy(searchResults = emptyList())
            return
        }

        if (query.length < 3) return // Start searching after 3 characters

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            try {
                val results = locationManager.searchLocations(query)
                _state.value = _state.value.copy(
                    searchResults = results,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to search locations: ${e.message}"
                )
            }
        }
    }

    fun selectCurrentLocation() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            try {
                val currentLocation = locationManager.getCurrentLocation()
                if (currentLocation != null) {
                    val address = locationManager.getAddressFromLocation(
                        currentLocation.latitude,
                        currentLocation.longitude
                    )

                    val locationWithAddress = currentLocation.copy(
                        address = address,
                        isCurrentLocation = true
                    )

                    saveAndSelectLocation(locationWithAddress)
                } else {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Failed to get current location"
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to get current location: ${e.message}"
                )
            }
        }
    }

    fun selectLocation(location: LocationData) {
        saveAndSelectLocation(location)
    }

    private fun saveAndSelectLocation(location: LocationData) {
        viewModelScope.launch {
            try {
                locationPreferences.saveSelectedLocation(location)
                _state.value = _state.value.copy(
                    selectedLocation = location,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to save location: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
