package com.locallocket.customer.data.repository

import com.locallocket.customer.data.api.LocalLocketApi
import com.locallocket.customer.data.model.AddToCartRequest
import com.locallocket.customer.data.model.CartResponse
import com.locallocket.customer.domain.repository.CartRepository
import com.locallocket.customer.util.ErrorParser
import com.locallocket.customer.util.Resource
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val api: LocalLocketApi
) : CartRepository {

    override suspend fun getCart(): Resource<CartResponse> {
        return try {
            val response = api.getCart()
            if (response.isSuccessful) {
                response.body()?.let { cart ->
                    Resource.Success(cart)
                } ?: Resource.Error("Cart is empty")
            } else {
                val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                Resource.Error("Failed to load cart: $errorMessage")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun addToCart(request: AddToCartRequest): Resource<CartResponse> {
        return try {
            val response = api.addToCart(request)
            if (response.isSuccessful) {
                response.body()?.let { cart ->
                    Resource.Success(cart)
                } ?: Resource.Error("Failed to add item to cart")
            } else {
                val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                Resource.Error("Failed to add to cart: $errorMessage")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun updateCartItem(itemId: Long, request: AddToCartRequest): Resource<CartResponse> {
        return try {
            val response = api.updateCartItem(itemId, request)
            if (response.isSuccessful) {
                response.body()?.let { cart ->
                    Resource.Success(cart)
                } ?: Resource.Error("Failed to update cart item")
            } else {
                val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                Resource.Error("Failed to update cart: $errorMessage")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun removeFromCart(itemId: Long): Resource<CartResponse> {
        return try {
            val response = api.removeFromCart(itemId)
            if (response.isSuccessful) {
                response.body()?.let { cart ->
                    Resource.Success(cart)
                } ?: Resource.Error("Item removed from cart")
            } else {
                val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                Resource.Error("Failed to remove from cart: $errorMessage")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun clearCart(): Resource<Unit> {
        return try {
            val response = api.clearCart()
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                Resource.Error("Failed to clear cart: $errorMessage")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }
}
