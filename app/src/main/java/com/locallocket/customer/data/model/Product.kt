package com.locallocket.customer.data.model

import com.google.gson.annotations.SerializedName

data class Product(
    @SerializedName("id") val id: Long,
    @SerializedName("vendorId") val vendorId: Long,
    @SerializedName("vendorShopName") val vendorShopName: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("price") val price: Double,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("stock") val stock: Int,
    @SerializedName("isActive") val isActive: Boolean
)
