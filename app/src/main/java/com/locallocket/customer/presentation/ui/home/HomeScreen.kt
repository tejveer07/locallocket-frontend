package com.locallocket.customer.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.locallocket.customer.presentation.ui.home.components.*
import com.locallocket.customer.presentation.viewmodel.HomeViewModel

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(
    onNavigateToVendor: (Long) -> Unit,
    onNavigateToCart: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToLocationSelection: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val homeState by viewModel.homeState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Pull to refresh state
    val pullRefreshState = rememberPullRefreshState(
        refreshing = homeState.isLoading,
        onRefresh = { viewModel.refreshVendors() }
    )

    // Location permission
    val locationPermissionState = rememberPermissionState(
        android.Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(homeState.isLocationPermissionRequired) {
        if (homeState.isLocationPermissionRequired) {
            if (locationPermissionState.status.isGranted) {
                viewModel.onLocationPermissionGranted()
            } else {
                locationPermissionState.launchPermissionRequest()
            }
        }
    }

    LaunchedEffect(locationPermissionState.status) {
        if (locationPermissionState.status.isGranted && homeState.isLocationPermissionRequired) {
            viewModel.onLocationPermissionGranted()
        } else if (!locationPermissionState.status.isGranted && !locationPermissionState.status.shouldShowRationale) {
            viewModel.onLocationPermissionDenied()
        }
    }

    LaunchedEffect(homeState.error) {
        homeState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                userName = homeState.userName,
                greetingMessage = viewModel.getGreetingMessage(),
                onNavigateToProfile = onNavigateToProfile
            )
        },
        floatingActionButton = {
            // Cart FAB - only show if cart has items (you'll implement this later)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Orders FAB
                FloatingActionButton(
                    onClick = onNavigateToOrders,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        Icons.Default.ListAlt,
                        contentDescription = "My Orders",
                        tint = Color.White
                    )
                }

                // Cart FAB
                FloatingActionButton(
                    onClick = onNavigateToCart,
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = "Cart",
                        tint = Color.White
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pullRefresh(pullRefreshState)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp) // Space for FAB
            ) {
                // Search Bar
                item {
                    SearchBar(
                        query = homeState.searchQuery,
                        onQueryChange = viewModel::searchVendors,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Location Banner
                item {
                    LocationBanner(
                        currentLocation = homeState.currentLocation?.address ?: "Select your location",
                        onRefreshLocation = { viewModel.useCurrentLocation() },
                        onSelectLocation = onNavigateToLocationSelection,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Content
                when {
                    homeState.isLoading && homeState.vendors.isEmpty() -> {
                        item {
                            LoadingVendorsState()
                        }
                    }

                    homeState.filteredVendors.isEmpty() && homeState.searchQuery.isNotEmpty() -> {
                        item {
                            EmptyVendorsState(
                                title = "No vendors found",
                                subtitle = "Try searching with different keywords or check your spelling",
                                onRetry = { viewModel.searchVendors("") }
                            )
                        }
                    }

                    homeState.vendors.isEmpty() && !homeState.isLoading -> {
                        item {
                            EmptyVendorsState(
                                title = "No vendors nearby",
                                subtitle = "We're working to bring more vendors to your area. Try refreshing or check back later.",
                                onRetry = { viewModel.refreshVendors() }
                            )
                        }
                    }

                    else -> {
                        item {
                            VendorsSectionHeader(
                                count = homeState.filteredVendors.size,
                                isSearchActive = homeState.searchQuery.isNotEmpty()
                            )
                        }

                        items(homeState.filteredVendors) { vendor ->
                            VendorCard(
                                vendor = vendor,
                                onClick = { onNavigateToVendor(vendor.id) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }

            // Pull refresh indicator
            PullRefreshIndicator(
                refreshing = homeState.isLoading,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                backgroundColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    userName: String?,
    greetingMessage: String,
    onNavigateToProfile: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = greetingMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = userName?.let { "Welcome back, ${it.split(" ").first()}" } ?: "Welcome to LocalLocket",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }

            // Profile Avatar
            Card(
                onClick = onNavigateToProfile,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.2f)
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VendorsSectionHeader(
    count: Int,
    isSearchActive: Boolean
) {
    Text(
        text = if (isSearchActive) "Search Results ($count)" else "Nearby Vendors ($count)",
        style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}
