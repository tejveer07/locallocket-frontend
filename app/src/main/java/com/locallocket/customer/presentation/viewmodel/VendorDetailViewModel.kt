package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.model.Product
import com.locallocket.customer.data.model.Vendor
import com.locallocket.customer.domain.repository.VendorRepository
import com.locallocket.customer.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VendorDetailViewModel @Inject constructor(
    private val vendorRepository: VendorRepository
) : ViewModel() {

    private val _state = MutableStateFlow(VendorDetailState())
    val state: StateFlow<VendorDetailState> = _state.asStateFlow()

    fun loadVendorDetails(vendorId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            // Load vendor details
            when (val vendorResult = vendorRepository.getVendorById(vendorId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        vendor = vendorResult.data,
                        isLoading = false
                    )

                    // Load vendor products
                    loadVendorProducts(vendorId)
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = vendorResult.message
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true)
                }
            }
        }
    }

    private fun loadVendorProducts(vendorId: Long) {
        viewModelScope.launch {
            when (val productsResult = vendorRepository.getVendorProducts(vendorId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        products = productsResult.data ?: emptyList(),
                        isProductsLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isProductsLoading = false,
                        productsError = productsResult.message
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isProductsLoading = true)
                }
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null, productsError = null)
    }
}

data class VendorDetailState(
    val vendor: Vendor? = null,
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isProductsLoading: Boolean = false,
    val error: String? = null,
    val productsError: String? = null
)




//package com.locallocket.customer.presentation.viewmodel
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.locallocket.customer.data.model.AddToCartRequest
//import com.locallocket.customer.data.model.CartResponse
//import com.locallocket.customer.data.model.Product
//import com.locallocket.customer.data.model.Vendor
//import com.locallocket.customer.domain.repository.CartRepository
//import com.locallocket.customer.domain.repository.ProductRepository
//import com.locallocket.customer.domain.repository.VendorRepository
//import com.locallocket.customer.util.Resource
//import dagger.hilt.android.lifecycle.HiltViewModel
//import kotlinx.coroutines.async
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.launch
//import javax.inject.Inject
//
//data class VendorDetailState(
//    val isLoading: Boolean = false,
//    val vendor: Vendor? = null,
//    val products: List<Product> = emptyList(),
//    val filteredProducts: List<Product> = emptyList(),
//    val cart: CartResponse? = null,
//    val searchQuery: String = "",
//    val selectedCategory: String = "All",
//    val categories: List<String> = listOf("All"),
//    val error: String? = null,
//    val cartUpdateLoading: Set<Long> = emptySet(),
//    val showCartConflictDialog: Boolean = false,
//    val conflictVendorName: String? = null
//)
//
//@HiltViewModel
//class VendorDetailViewModel @Inject constructor(
//    private val vendorRepository: VendorRepository,
//    private val productRepository: ProductRepository,
//    private val cartRepository: CartRepository
//) : ViewModel() {
//
//    private val _state = MutableStateFlow(VendorDetailState())
//    val state: StateFlow<VendorDetailState> = _state.asStateFlow()
//
//    private val _products = MutableStateFlow<List<Product>>(emptyList())
//    private val _searchQuery = MutableStateFlow("")
//    private val _selectedCategory = MutableStateFlow("All")
//
//    fun loadVendorDetails(vendorId: Long) {
//        viewModelScope.launch {
//            _state.value = _state.value.copy(isLoading = true)
//
//            // Load vendor details and products in parallel
//            val vendorDeferred = async { vendorRepository.getVendorById(vendorId) }
//            val productsDeferred = async { productRepository.getVendorProducts(vendorId) }
//            val cartDeferred = async { cartRepository.getCart() }
//
//            val vendorResult = vendorDeferred.await()
//            val productsResult = productsDeferred.await()
//            val cartResult = cartDeferred.await()
//
//            when (vendorResult) {
//                is Resource.Success -> {
//                    _state.value = _state.value.copy(vendor = vendorResult.data)
//                }
//                is Resource.Error -> {
//                    _state.value = _state.value.copy(error = vendorResult.message)
//                }
//                is Resource.Loading -> {}
//            }
//
//            when (productsResult) {
//                is Resource.Success -> {
//                    val products = productsResult.data ?: emptyList()
//                    _products.value = products
//
//                    // Extract categories from products
//                    val categories = listOf("All") + products.mapNotNull {
//                        extractCategory(it.name)
//                    }.distinct().sorted()
//
//                    _state.value = _state.value.copy(
//                        products = products,
//                        categories = categories
//                    )
//                    updateFilteredProducts()
//                }
//                is Resource.Error -> {
//                    _state.value = _state.value.copy(error = productsResult.message)
//                }
//                is Resource.Loading -> {}
//            }
//
//            // Load cart (don't show error if cart is empty)
//            when (cartResult) {
//                is Resource.Success -> {
//                    _state.value = _state.value.copy(cart = cartResult.data)
//                }
//                is Resource.Error -> {
//                    // Cart might be empty, that's okay
//                    _state.value = _state.value.copy(cart = null)
//                }
//                is Resource.Loading -> {}
//            }
//
//            _state.value = _state.value.copy(isLoading = false)
//        }
//    }
//
//    fun searchProducts(query: String) {
//        _searchQuery.value = query
//        _state.value = _state.value.copy(searchQuery = query)
//        updateFilteredProducts()
//    }
//
//    fun selectCategory(category: String) {
//        _selectedCategory.value = category
//        _state.value = _state.value.copy(selectedCategory = category)
//        updateFilteredProducts()
//    }
//
//    private fun updateFilteredProducts() {
//        val query = _searchQuery.value
//        val category = _selectedCategory.value
//        val products = _products.value
//
//        val filteredProducts = products.filter { product ->
//            val matchesSearch = if (query.isBlank()) {
//                true
//            } else {
//                product.name.contains(query, ignoreCase = true) ||
//                        product.description?.contains(query, ignoreCase = true) == true
//            }
//
//            val matchesCategory = if (category == "All") {
//                true
//            } else {
//                extractCategory(product.name) == category
//            }
//
//            matchesSearch && matchesCategory
//        }
//
//        _state.value = _state.value.copy(filteredProducts = filteredProducts)
//    }
//
//    fun addToCart(productId: Long, quantity: Int = 1) {
//        viewModelScope.launch {
//            val currentCart = _state.value.cart
//            val vendor = _state.value.vendor ?: return@launch
//
//            // Check for vendor conflict
//            if (currentCart != null && currentCart.vendorId != null && currentCart.vendorId != vendor.id) {
//                _state.value = _state.value.copy(
//                    showCartConflictDialog = true,
//                    conflictVendorName = currentCart.vendorShopName
//                )
//                return@launch
//            }
//
//            // Add loading state for this product
//            val currentLoadingItems = _state.value.cartUpdateLoading
//            _state.value = _state.value.copy(
//                cartUpdateLoading = currentLoadingItems + productId
//            )
//
//            val request = AddToCartRequest(productId, quantity)
//
//            when (val result = cartRepository.addToCart(request)) {
//                is Resource.Success -> {
//                    _state.value = _state.value.copy(
//                        cart = result.data,
//                        cartUpdateLoading = currentLoadingItems - productId
//                    )
//                }
//                is Resource.Error -> {
//                    _state.value = _state.value.copy(
//                        error = result.message,
//                        cartUpdateLoading = currentLoadingItems - productId
//                    )
//                }
//                is Resource.Loading -> {}
//            }
//        }
//    }
//
//    fun clearCartAndAddProduct(productId: Long, quantity: Int = 1) {
//        viewModelScope.launch {
//            // First clear the cart
//            when (cartRepository.clearCart()) {
//                is Resource.Success -> {
//                    // Then add the new product
//                    addToCart(productId, quantity)
//                    dismissCartConflictDialog()
//                }
//                is Resource.Error -> {
//                    _state.value = _state.value.copy(error = "Failed to clear cart")
//                    dismissCartConflictDialog()
//                }
//                is Resource.Loading -> {}
//            }
//        }
//    }
//
//    fun dismissCartConflictDialog() {
//        _state.value = _state.value.copy(
//            showCartConflictDialog = false,
//            conflictVendorName = null
//        )
//    }
//
//    fun refreshData() {
//        val vendorId = _state.value.vendor?.id
//        if (vendorId != null) {
//            loadVendorDetails(vendorId)
//        }
//    }
//
//    fun clearError() {
//        _state.value = _state.value.copy(error = null)
//    }
//
//    // Helper function to extract category from product name
//    private fun extractCategory(productName: String): String? {
//        val lowerName = productName.lowercase()
//        return when {
//            lowerName.contains("tomato") || lowerName.contains("onion") ||
//                    lowerName.contains("potato") || lowerName.contains("carrot") -> "Vegetables"
//            lowerName.contains("apple") || lowerName.contains("banana") ||
//                    lowerName.contains("orange") || lowerName.contains("mango") -> "Fruits"
//            lowerName.contains("milk") || lowerName.contains("butter") ||
//                    lowerName.contains("cheese") || lowerName.contains("yogurt") -> "Dairy"
//            lowerName.contains("rice") || lowerName.contains("wheat") ||
//                    lowerName.contains("dal") || lowerName.contains("flour") -> "Grains"
//            lowerName.contains("oil") || lowerName.contains("ghee") ||
//                    lowerName.contains("spice") || lowerName.contains("salt") -> "Cooking"
//            else -> "Others"
//        }
//    }
//}
