package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.local.LocationPreferences
import com.locallocket.customer.data.local.TokenManager
import com.locallocket.customer.data.model.Vendor
import com.locallocket.customer.domain.repository.VendorRepository
import com.locallocket.customer.util.LocationData
import com.locallocket.customer.util.LocationManager
import com.locallocket.customer.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val isLoading: Boolean = false,
    val vendors: List<Vendor> = emptyList(),
    val filteredVendors: List<Vendor> = emptyList(),
    val currentLocation: LocationData? = null,
    val userName: String? = null,
    val searchQuery: String = "",
    val error: String? = null,
    val isLocationPermissionRequired: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val vendorRepository: VendorRepository,
    private val locationManager: LocationManager,
    private val locationPreferences: LocationPreferences,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _homeState = MutableStateFlow(HomeState())
    val homeState: StateFlow<HomeState> = _homeState.asStateFlow()

    init {
        loadUserInfo()
        observeSelectedLocation()
    }

    private fun loadUserInfo() {
        viewModelScope.launch {
            tokenManager.userNameFlow.collect { userName ->
                _homeState.value = _homeState.value.copy(userName = userName)
            }
        }
    }

    // Observe location changes from LocationPreferences
    private fun observeSelectedLocation() {
        viewModelScope.launch {
            locationPreferences.selectedLocationFlow.collect { savedLocation ->
                if (savedLocation != null) {
                    _homeState.value = _homeState.value.copy(currentLocation = savedLocation)
                    loadVendors(savedLocation.latitude, savedLocation.longitude)
                } else {
                    checkLocationAndLoadVendors()
                }
            }
        }
    }

    private fun checkLocationAndLoadVendors() {
        viewModelScope.launch {
            if (locationManager.hasLocationPermission()) {
                getCurrentLocationAndLoadVendors()
            } else {
                _homeState.value = _homeState.value.copy(
                    isLocationPermissionRequired = true
                )
                loadVendorsWithDefaultLocation()
            }
        }
    }

    fun onLocationPermissionGranted() {
        _homeState.value = _homeState.value.copy(isLocationPermissionRequired = false)
        getCurrentLocationAndLoadVendors()
    }

    fun onLocationPermissionDenied() {
        _homeState.value = _homeState.value.copy(isLocationPermissionRequired = false)
        loadVendorsWithDefaultLocation()
    }

    private fun getCurrentLocationAndLoadVendors() {
        viewModelScope.launch {
            _homeState.value = _homeState.value.copy(isLoading = true)

            val location = locationManager.getCurrentLocation()
            if (location != null) {
                val address = locationManager.getAddressFromLocation(location.latitude, location.longitude)
                val locationWithAddress = location.copy(
                    address = address,
                    isCurrentLocation = true
                )

                // Save current location as selected
                locationPreferences.saveSelectedLocation(locationWithAddress)

                _homeState.value = _homeState.value.copy(currentLocation = locationWithAddress)
                loadVendors(locationWithAddress.latitude, locationWithAddress.longitude)
            } else {
                loadVendorsWithDefaultLocation()
            }
        }
    }

    private fun loadVendorsWithDefaultLocation() {
        viewModelScope.launch {
            val defaultLocation = locationManager.getDefaultLocation()
            locationPreferences.saveSelectedLocation(defaultLocation)

            _homeState.value = _homeState.value.copy(
                currentLocation = defaultLocation,
                isLoading = true
            )
            loadVendors(defaultLocation.latitude, defaultLocation.longitude)
        }
    }

    // FIXED: Main method to load vendors
    private suspend fun loadVendors(latitude: Double, longitude: Double) {
        when (val result = vendorRepository.getNearbyVendors(latitude, longitude,5000)) { // 5km radius
            is Resource.Success -> {
                val vendors = result.data ?: emptyList()
                _homeState.value = _homeState.value.copy(
                    vendors = vendors,
                    filteredVendors = filterVendors(vendors, _homeState.value.searchQuery),
                    isLoading = false,
                    error = null
                )
            }
            is Resource.Error -> {
                _homeState.value = _homeState.value.copy(
                    isLoading = false,
                    error = result.message
                )
            }
            is Resource.Loading -> {
                _homeState.value = _homeState.value.copy(isLoading = true)
            }
        }
    }

    // FIXED: Search functionality
    fun searchVendors(query: String) {
        _homeState.value = _homeState.value.copy(
            searchQuery = query,
            filteredVendors = filterVendors(_homeState.value.vendors, query)
        )
    }

    // FIXED: Safe filtering function
    private fun filterVendors(vendors: List<Vendor>, query: String): List<Vendor> {
        if (query.isBlank()) return vendors

        val lowerQuery = query.lowercase().trim()

        return vendors.filter { vendor ->
            // NULL SAFE filtering
            val shopName = vendor.shopName.lowercase()
            val address = vendor.address.lowercase()
            val fullName = vendor.fullName?.lowercase() ?: ""

            shopName.contains(lowerQuery) ||
                    address.contains(lowerQuery) ||
                    fullName.contains(lowerQuery)
        }
    }

    // FIXED: Refresh vendors method
    fun refreshVendors() {
        val location = _homeState.value.currentLocation
        if (location != null) {
            viewModelScope.launch {
                loadVendors(location.latitude, location.longitude)
            }
        } else {
            checkLocationAndLoadVendors()
        }
    }

    // Force refresh current GPS location
    fun useCurrentLocation() {
        getCurrentLocationAndLoadVendors()
    }

    fun clearError() {
        _homeState.value = _homeState.value.copy(error = null)
    }

    fun getGreetingMessage(): String {
        val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when (currentHour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
    }
}
