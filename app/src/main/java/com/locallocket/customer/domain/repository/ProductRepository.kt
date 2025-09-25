package com.locallocket.customer.domain.repository

import com.locallocket.customer.data.model.Product
import com.locallocket.customer.util.Resource

interface ProductRepository {
    suspend fun getVendorProducts(vendorId: Long): Resource<List<Product>>
    suspend fun getProductById(productId: Long): Resource<Product>
    suspend fun searchProducts(vendorId: Long, query: String): Resource<List<Product>>
}
