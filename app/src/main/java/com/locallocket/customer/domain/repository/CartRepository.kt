package com.locallocket.customer.domain.repository

import com.locallocket.customer.data.model.AddToCartRequest
import com.locallocket.customer.data.model.CartResponse
import com.locallocket.customer.util.Resource

interface CartRepository {
    suspend fun getCart(): Resource<CartResponse>
    suspend fun addToCart(request: AddToCartRequest): Resource<CartResponse>
    suspend fun updateCartItem(itemId: Long, request: AddToCartRequest): Resource<CartResponse>
    suspend fun removeFromCart(itemId: Long): Resource<CartResponse>
    suspend fun clearCart(): Resource<Unit>
}
