package com.locallocket.customer.data.repository

import com.locallocket.customer.data.api.LocalLocketApi
import com.locallocket.customer.data.model.CreateOrderRequest
import com.locallocket.customer.data.model.OrderResponse
import com.locallocket.customer.domain.repository.OrderRepository
import com.locallocket.customer.util.ErrorParser
import com.locallocket.customer.util.Resource
import retrofit2.Response
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val api: LocalLocketApi
) : OrderRepository {

    override suspend fun createOrder(request: CreateOrderRequest): Resource<OrderResponse> {
        return try {
            val response = api.createOrder(request)
            if (response.isSuccessful) {
                response.body()?.let { order ->
                    Resource.Success(order)
                } ?: Resource.Error("Failed to create order")
            } else {
                val errorMessage = parseErrorResponse(response)
                Resource.Error("Order creation failed: $errorMessage")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message ?: "Unknown error"}")
        }
    }

    override suspend fun getOrders(): Resource<List<OrderResponse>> {
        return try {
            val response = api.getOrders()
            when {
                response.isSuccessful -> {
                    val pagedResponse = response.body()
                    if (pagedResponse != null) {
                        Resource.Success(pagedResponse.content)
                    } else {
                        Resource.Error("No orders found")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load orders: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message ?: "Unknown error"}")
        }
    }

    override suspend fun getOrders(page: Int, size: Int): Resource<List<OrderResponse>> {
        return try {
            val response = api.getOrders(page, size)
            when {
                response.isSuccessful -> {
                    val pagedResponse = response.body()
                    if (pagedResponse != null) {
                        Resource.Success(pagedResponse.content)
                    } else {
                        Resource.Error("No orders found")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load orders: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message ?: "Unknown error"}")
        }
    }

    override suspend fun getOrderById(orderId: Long): Resource<OrderResponse> {
        return try {
            val response = api.getOrderById(orderId)
            when {
                response.isSuccessful -> {
                    val order = response.body()
                    if (order != null) {
                        Resource.Success(order)
                    } else {
                        Resource.Error("Order not found")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load order: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message ?: "Unknown error"}")
        }
    }

    // Helper function to parse error responses
    private fun parseErrorResponse(response: Response<*>): String {
        return try {
            response.errorBody()?.string()?.let { errorBody ->
                ErrorParser.parseError(errorBody)
            } ?: "Unknown server error"
        } catch (e: Exception) {
            "Error parsing server response"
        }
    }
}
