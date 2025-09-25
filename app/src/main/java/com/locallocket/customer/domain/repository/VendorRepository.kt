package com.locallocket.customer.domain.repository

import com.locallocket.customer.data.model.Product
import com.locallocket.customer.data.model.Vendor
import com.locallocket.customer.util.Resource

interface VendorRepository {
    suspend fun getNearbyVendors(
        latitude: Double,
        longitude: Double,
        radius: Int  // Changed from Int to Double for km
    ): Resource<List<Vendor>>

    suspend fun getVendorById(vendorId: Long): Resource<Vendor>

    suspend fun getVendorProducts(vendorId: Long): Resource<List<Product>>

    suspend fun searchVendors(
        query: String,
        latitude: Double,
        longitude: Double,
        radius: Int
    ): Resource<List<Vendor>>
}
