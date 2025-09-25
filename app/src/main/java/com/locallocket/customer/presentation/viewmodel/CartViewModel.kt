package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.model.AddToCartRequest
import com.locallocket.customer.data.model.CartResponse
import com.locallocket.customer.domain.repository.CartRepository
import com.locallocket.customer.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartState(
    val isLoading: Boolean = false,
    val cart: CartResponse? = null,
    val error: String? = null,
    val updatingItemIds: Set<Long> = emptySet(),
    val isCheckingOut: Boolean = false
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CartState())
    val state: StateFlow<CartState> = _state.asStateFlow()

    init {
        loadCart()
    }

    fun loadCart() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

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
                        cart = null,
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

    fun updateItemQuantity(itemId: Long, productId: Long, quantity: Int) {
        if (quantity <= 0) {
            removeItem(itemId)
            return
        }

        viewModelScope.launch {
            val currentUpdating = _state.value.updatingItemIds
            _state.value = _state.value.copy(updatingItemIds = currentUpdating + itemId)

            val request = AddToCartRequest(productId, quantity)

            when (val result = cartRepository.updateCartItem(itemId, request)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        cart = result.data,
                        updatingItemIds = currentUpdating - itemId,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        updatingItemIds = currentUpdating - itemId,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun removeItem(itemId: Long) {
        viewModelScope.launch {
            val currentUpdating = _state.value.updatingItemIds
            _state.value = _state.value.copy(updatingItemIds = currentUpdating + itemId)

            when (val result = cartRepository.removeFromCart(itemId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        cart = result.data,
                        updatingItemIds = currentUpdating - itemId,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        updatingItemIds = currentUpdating - itemId,
                        error = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            when (val result = cartRepository.clearCart()) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        cart = null,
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
                is Resource.Loading -> {}
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun refreshCart() {
        loadCart()
    }
}
