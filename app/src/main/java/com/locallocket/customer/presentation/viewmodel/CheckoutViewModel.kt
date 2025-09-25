package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.model.CartResponse
import com.locallocket.customer.data.model.CreateOrderRequest
import com.locallocket.customer.data.model.OrderResponse
import com.locallocket.customer.domain.repository.CartRepository
import com.locallocket.customer.domain.repository.OrderRepository
import com.locallocket.customer.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CheckoutState(
    val isLoading: Boolean = false,
    val cart: CartResponse? = null,
    val isCreatingOrder: Boolean = false, // Changed from isPlacingOrder
    val orderCreated: Boolean = false,
    val createdOrder: OrderResponse? = null,
    val error: String? = null,
    val validationErrors: Map<String, String> = emptyMap() // Add validation errors
)

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CheckoutState())
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    fun loadCheckoutData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = cartRepository.getCart()) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        cart = result.data,
                        isLoading = false,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true)
                }
            }
        }
    }

    fun createOrder(
        deliveryAddress: String,
        customerPhone: String,
        specialInstructions: String? = null,
        paymentMethod: String = "COD"
    ) {
        viewModelScope.launch {
            // Validate inputs before creating order
            val validationErrors = validateOrderInputs(deliveryAddress, customerPhone)

            if (validationErrors.isNotEmpty()) {
                _state.value = _state.value.copy(validationErrors = validationErrors)
                return@launch
            }

            _state.value = _state.value.copy(
                isCreatingOrder = true,
                error = null,
                validationErrors = emptyMap()
            )

            val request = CreateOrderRequest(
                deliveryAddress = deliveryAddress.trim(),
                customerPhone = customerPhone.trim(),
                specialInstructions = specialInstructions?.takeIf { it.isNotBlank() },
                paymentMethod = paymentMethod // Add this field
            )

            when (val result = orderRepository.createOrder(request)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isCreatingOrder = false,
                        orderCreated = true,
                        createdOrder = result.data,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isCreatingOrder = false,
                        error = "Failed to place order: ${result.message}"
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isCreatingOrder = true)
                }
            }
        }
    }

    private fun validateOrderInputs(
        deliveryAddress: String,
        customerPhone: String
    ): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        // Validate delivery address
        when {
            deliveryAddress.isBlank() -> {
                errors["address"] = "Delivery address is required"
            }
            deliveryAddress.trim().length < 10 -> {
                errors["address"] = "Please provide a complete delivery address (minimum 10 characters)"
            }
        }

        // Validate phone number
        val phoneError = validatePhoneNumber(customerPhone)
        if (phoneError != null) {
            errors["phone"] = phoneError
        }

        return errors
    }

    private fun validatePhoneNumber(phone: String): String? {
        return when {
            phone.isBlank() -> "Mobile number is required"
            phone.length < 10 -> "Mobile number must be 10 digits"
            phone.length > 10 -> "Mobile number cannot exceed 10 digits"
            !phone.all { it.isDigit() } -> "Mobile number should contain only digits"
            !isValidIndianMobileNumber(phone) -> "Please enter a valid Indian mobile number"
            else -> null
        }
    }

    private fun isValidIndianMobileNumber(phone: String): Boolean {
        if (phone.length != 10) return false

        // Indian mobile numbers start with 6, 7, 8, or 9
        val validStartDigits = listOf('6', '7', '8', '9')
        return phone.first() in validStartDigits
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearValidationErrors() {
        _state.value = _state.value.copy(validationErrors = emptyMap())
    }

    fun clearOrderCreated() {
        _state.value = _state.value.copy(orderCreated = false)
    }

    // Additional helper methods
    fun refreshCart() {
        loadCheckoutData()
    }

    fun getFormattedTotal(): String {
        return _state.value.cart?.totalAmount?.toString() ?: "0.00"
    }

    fun getItemCount(): Int {
        return _state.value.cart?.totalItems ?: 0
    }

    fun getVendorName(): String {
        return _state.value.cart?.vendorShopName ?: "Vendor"
    }

    // Pre-fill phone number if available from user profile
    fun getStoredPhoneNumber(): String {
        // You can implement this to get phone from user profile
        // For now, return empty string
        return ""
    }

    // Validate individual field (for real-time validation)
    fun validateField(fieldName: String, value: String): String? {
        return when (fieldName) {
            "phone" -> validatePhoneNumber(value)
            "address" -> when {
                value.isBlank() -> "Delivery address is required"
                value.trim().length < 10 -> "Please provide a complete address"
                else -> null
            }
            else -> null
        }
    }
}






//package com.locallocket.customer.presentation.viewmodel
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.locallocket.customer.data.model.CartResponse
//import com.locallocket.customer.data.model.CreateOrderRequest
//import com.locallocket.customer.data.model.OrderResponse
//import com.locallocket.customer.domain.repository.CartRepository
//import com.locallocket.customer.domain.repository.OrderRepository
//import com.locallocket.customer.util.Resource
//import dagger.hilt.android.lifecycle.HiltViewModel
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.launch
//import javax.inject.Inject
//
//data class CheckoutState(
//    val isLoading: Boolean = false,
//    val cart: CartResponse? = null,
//    val isPlacingOrder: Boolean = false,
//    val orderCreated: Boolean = false,
//    val createdOrder: OrderResponse? = null,
//    val error: String? = null
//)
//
//@HiltViewModel
//class CheckoutViewModel @Inject constructor(
//    private val cartRepository: CartRepository,
//    private val orderRepository: OrderRepository
//) : ViewModel() {
//
//    private val _state = MutableStateFlow(CheckoutState())
//    val state: StateFlow<CheckoutState> = _state.asStateFlow()
//
//    fun loadCheckoutData() {
//        viewModelScope.launch {
//            _state.value = _state.value.copy(isLoading = true)
//
//            when (val result = cartRepository.getCart()) {
//                is Resource.Success -> {
//                    _state.value = _state.value.copy(
//                        cart = result.data,
//                        isLoading = false,
//                        error = null
//                    )
//                }
//                is Resource.Error -> {
//                    _state.value = _state.value.copy(
//                        isLoading = false,
//                        error = result.message
//                    )
//                }
//                is Resource.Loading -> {
//                    _state.value = _state.value.copy(isLoading = true)
//                }
//            }
//        }
//    }
//
//    fun placeOrder(
//        deliveryAddress: String,
//        customerPhone: String,
//        specialInstructions: String? = null,
//        paymentMethod: String = "UPI"
//    ) {
//        viewModelScope.launch {
//            _state.value = _state.value.copy(isPlacingOrder = true)
//
//            val request = CreateOrderRequest(
//                deliveryAddress = deliveryAddress,
//                customerPhone = customerPhone,
//                specialInstructions = specialInstructions
//            )
//
//            when (val result = orderRepository.createOrder(request)) {
//                is Resource.Success -> {
//                    _state.value = _state.value.copy(
//                        isPlacingOrder = false,
//                        orderCreated = true,
//                        createdOrder = result.data,
//                        error = null
//                    )
//                }
//                is Resource.Error -> {
//                    _state.value = _state.value.copy(
//                        isPlacingOrder = false,
//                        error = result.message
//                    )
//                }
//                is Resource.Loading -> {}
//            }
//        }
//    }
//
//    fun clearError() {
//        _state.value = _state.value.copy(error = null)
//    }
//}
