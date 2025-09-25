package com.locallocket.customer.data.model

import com.google.gson.annotations.SerializedName

data class Vendor(
    @SerializedName("id") val id: Long,
    @SerializedName("shopName") val shopName: String,
    @SerializedName("description") val description: String?,
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("isActive") val isActive: Boolean,
    @SerializedName("distance") val distance: Double? = null,
    @SerializedName("totalProducts") val totalProducts: Int? = null,

    // Fields not in your backend but needed for HomeScreen compatibility
    val fullName: String = "Vendor Owner",
    val email: String = "contact@vendor.com",
    val phoneNumber: String = "Not available"
)
