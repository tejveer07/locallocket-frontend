package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.model.Product
import com.locallocket.customer.domain.repository.ProductRepository
import com.locallocket.customer.domain.repository.CartRepository
import com.locallocket.customer.data.model.AddToCartRequest
import com.locallocket.customer.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductDetailState(
    val product: Product? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAddingToCart: Boolean = false,
    val addToCartSuccess: Boolean = false
)

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProductDetailState())
    val state: StateFlow<ProductDetailState> = _state.asStateFlow()

    fun loadProduct(productId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = productRepository.getProductById(productId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        product = result.data,
                        isLoading = false
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isLoading = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true)
                }
            }
        }
    }

    fun addToCart(productId: Long, quantity: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isAddingToCart = true)

            val request = AddToCartRequest(productId = productId, quantity = quantity)
            when (val result = cartRepository.addToCart(request)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isAddingToCart = false,
                        addToCartSuccess = true
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message,
                        isAddingToCart = false
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isAddingToCart = true)
                }
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearAddToCartSuccess() {
        _state.value = _state.value.copy(addToCartSuccess = false)
    }
}
