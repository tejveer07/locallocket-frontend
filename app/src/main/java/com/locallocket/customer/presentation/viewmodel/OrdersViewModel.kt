// Create: presentation/viewmodel/OrdersViewModel.kt
package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.model.OrderResponse
import com.locallocket.customer.domain.repository.OrderRepository
import com.locallocket.customer.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrdersState(
    val orders: List<OrderResponse> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrdersState())
    val state: StateFlow<OrdersState> = _state.asStateFlow()

    private var pollingJob: Job? = null

    fun loadOrders() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = orderRepository.getOrders()) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        orders = result.data ?: emptyList(),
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

    fun startOrderStatusPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(30000) // Poll every 30 seconds
                if (_state.value.orders.any { it.status in listOf("PENDING", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY") }) {
                    loadOrders()
                }
            }
        }
    }

    fun stopOrderStatusPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    override fun onCleared() {
        super.onCleared()
        stopOrderStatusPolling()
    }
}
