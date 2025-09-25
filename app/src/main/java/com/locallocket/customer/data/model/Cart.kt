package com.locallocket.customer.data.model

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

data class CartResponse(
    @SerializedName("id") val id: Long?,
    @SerializedName("userId") val userId: Long,
    @SerializedName("vendorId") val vendorId: Long?,
    @SerializedName("vendorShopName") val vendorShopName: String?,
    @SerializedName("items") val items: List<CartItem>,
    @SerializedName("subtotal") val subtotal: BigDecimal,
    @SerializedName("platformFee") val platformFee: BigDecimal,
    @SerializedName("deliveryFee") val deliveryFee: BigDecimal,
    @SerializedName("totalAmount") val totalAmount: BigDecimal,
    @SerializedName("totalItems") val totalItems: Int
)

data class CartItem(
    @SerializedName("id") val id: Long?,
    @SerializedName("productId") val productId: Long,
    @SerializedName("productName") val productName: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("priceAtTime") val priceAtTime: BigDecimal,
    @SerializedName("totalPrice") val totalPrice: BigDecimal,
    @SerializedName("productAvailable") val productAvailable: Boolean,
    @SerializedName("productImageUrl") val productImageUrl: String?
)

data class AddToCartRequest(
    @SerializedName("productId") val productId: Long,
    @SerializedName("quantity") val quantity: Int
)
