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

data class OrderDetailState(
    val order: OrderResponse? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrderDetailState())
    val state: StateFlow<OrderDetailState> = _state.asStateFlow()

    private var trackingJob: Job? = null

    fun loadOrderDetail(orderId: Long) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            when (val result = orderRepository.getOrderById(orderId)) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        order = result.data,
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

    fun startOrderTracking(orderId: Long) {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            while (true) {
                delay(15000) // Poll every 15 seconds for active orders
                val currentOrder = _state.value.order
                if (currentOrder?.status in listOf("PENDING", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY")) {
                    loadOrderDetail(orderId)
                } else {
                    break // Stop tracking if order is completed
                }
            }
        }
    }

    fun stopOrderTracking() {
        trackingJob?.cancel()
        trackingJob = null
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    override fun onCleared() {
        super.onCleared()
        stopOrderTracking()
    }
}