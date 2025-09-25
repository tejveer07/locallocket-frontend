package com.locallocket.customer.data.model

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal
import java.time.LocalDateTime

data class OrderResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("orderNumber") val orderNumber: String,
    @SerializedName("userId") val userId: Long,
    @SerializedName("customerName") val customerName: String,
    @SerializedName("customerPhone") val customerPhone: String,
    @SerializedName("vendorId") val vendorId: Long,
    @SerializedName("vendorShopName") val vendorShopName: String,
    @SerializedName("vendorAddress") val vendorAddress: String,
    @SerializedName("items") val items: List<OrderItem>,
    @SerializedName("status") val status: String,
    @SerializedName("subtotal") val subtotal: BigDecimal,
    @SerializedName("platformFee") val platformFee: BigDecimal,
    @SerializedName("deliveryFee") val deliveryFee: BigDecimal,
    @SerializedName("totalAmount") val totalAmount: BigDecimal,
    @SerializedName("deliveryAddress") val deliveryAddress: String,
    @SerializedName("specialInstructions") val specialInstructions: String?,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("totalItems") val totalItems: Int
)

data class OrderItem(
    @SerializedName("id") val id: Long,
    @SerializedName("productId") val productId: Long,
    @SerializedName("productName") val productName: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("priceAtTime") val priceAtTime: BigDecimal,
    @SerializedName("totalPrice") val totalPrice: BigDecimal
)

data class CreateOrderRequest(
    @SerializedName("deliveryAddress") val deliveryAddress: String,
    @SerializedName("customerPhone") val customerPhone: String,
    @SerializedName("deliveryLatitude") val deliveryLatitude: Double? = null,
    @SerializedName("deliveryLongitude") val deliveryLongitude: Double? = null,
    @SerializedName("specialInstructions") val specialInstructions: String? = null,
    @SerializedName("paymentMethod") val paymentMethod: String = "COD"
)
