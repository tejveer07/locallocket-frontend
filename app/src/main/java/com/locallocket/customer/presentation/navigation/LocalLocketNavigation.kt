package com.locallocket.customer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.locallocket.customer.presentation.ui.auth.LoginScreen
import com.locallocket.customer.presentation.ui.auth.RegisterScreen
import com.locallocket.customer.presentation.ui.auth.WelcomeScreen
import com.locallocket.customer.presentation.ui.cart.CartScreen
import com.locallocket.customer.presentation.ui.cart.CheckoutScreen
import com.locallocket.customer.presentation.ui.home.HomeScreen
import com.locallocket.customer.presentation.ui.location.LocationSelectionScreen
import com.locallocket.customer.presentation.ui.product.ProductDetailScreen
import com.locallocket.customer.presentation.ui.profile.OrderDetailScreen
import com.locallocket.customer.presentation.ui.profile.OrderHistoryScreen
import com.locallocket.customer.presentation.ui.profile.OrdersScreen
import com.locallocket.customer.presentation.ui.profile.ProfileScreen
import com.locallocket.customer.presentation.ui.splash.SplashScreen
import com.locallocket.customer.presentation.ui.vendor.VendorDetailScreen
import com.locallocket.customer.presentation.viewmodel.SplashViewModel

@Composable
fun LocalLocketNavigation(navController: NavHostController) {
    val splashViewModel: SplashViewModel = hiltViewModel()
    val splashState by splashViewModel.splashState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(
                splashState = splashState,
                onNavigateToWelcome = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Authentication Screens
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        // Main App Screens
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToVendor = { vendorId ->
                    navController.navigate(Screen.VendorDetail.createRoute(vendorId))
                },
                onNavigateToCart = { navController.navigate(Screen.Cart.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToLocationSelection = {
                    navController.navigate(Screen.LocationSelection.route)
                },
                onNavigateToOrders = { navController.navigate("orders") }
            )
        }

        composable("orders") {
            OrdersScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToOrderDetail = { orderId ->
                    navController.navigate(Screen.OrderDetail.createRoute(orderId))
                }
            )
        }

        // Location Selection Screen
        composable(Screen.LocationSelection.route) {
            LocationSelectionScreen(
                onLocationSelected = { location ->
                    // Location will be handled by the ViewModel
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            Screen.VendorDetail.route,
            arguments = listOf(navArgument("vendorId") { type = NavType.LongType })
        ) { backStackEntry ->
            val vendorId = backStackEntry.arguments?.getLong("vendorId") ?: 0L
            VendorDetailScreen(
                vendorId = vendorId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToProduct = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                onNavigateToCart = { navController.navigate(Screen.Cart.route) }
            )
        }

        composable(
            Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            ProductDetailScreen(
                productId = productId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Cart.route) {
            CartScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCheckout = { navController.navigate(Screen.Checkout.route) }
            )
        }

        composable(Screen.Checkout.route) {
            CheckoutScreen(
                onNavigateBack = { navController.popBackStack() },
                onOrderPlaced = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToOrderHistory = { navController.navigate(Screen.OrderHistory.route) },
                onLogout = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.OrderHistory.route) {
            OrderHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToOrderDetail = { orderId ->
                    navController.navigate(Screen.OrderDetail.createRoute(orderId))
                }
            )
        }

        composable(
            Screen.OrderDetail.route,
            arguments = listOf(navArgument("orderId") { type = NavType.LongType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getLong("orderId") ?: 0L
            OrderDetailScreen(  // Fix: This was showing ProfileScreen before
                orderId = orderId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
