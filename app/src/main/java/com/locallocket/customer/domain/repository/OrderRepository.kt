package com.locallocket.customer.domain.repository

import com.locallocket.customer.data.model.CreateOrderRequest
import com.locallocket.customer.data.model.OrderResponse
import com.locallocket.customer.util.Resource

interface OrderRepository {
    suspend fun createOrder(request: CreateOrderRequest): Resource<OrderResponse>

    // Add the missing methods that your implementation uses
    suspend fun getOrders(): Resource<List<OrderResponse>>

    suspend fun getOrderById(orderId: Long): Resource<OrderResponse>

    // Optional: Keep the paginated version for future use
    suspend fun getOrders(page: Int = 0, size: Int = 20): Resource<List<OrderResponse>>
}
