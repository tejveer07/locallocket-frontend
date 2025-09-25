package com.locallocket.customer.data.repository

import com.locallocket.customer.data.api.LocalLocketApi
import com.locallocket.customer.data.model.Product
import com.locallocket.customer.domain.repository.ProductRepository
import com.locallocket.customer.util.ErrorParser
import com.locallocket.customer.util.Resource
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: LocalLocketApi
) : ProductRepository {

    override suspend fun getVendorProducts(vendorId: Long): Resource<List<Product>> {
        return try {
            // API returns PagedResponse<Product> directly
            val pagedResponse = api.getVendorProducts(vendorId)

            if (pagedResponse.content.isNotEmpty()) {
                // Filter only active products from the content list
                val activeProducts = pagedResponse.content.filter { it.isActive }
                if (activeProducts.isNotEmpty()) {
                    Resource.Success(activeProducts)
                } else {
                    Resource.Error("No active products found for this vendor")
                }
            } else {
                Resource.Error("No products found for this vendor")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message ?: "Unknown error"}")
        }
    }

    override suspend fun getProductById(productId: Long): Resource<Product> {
        return try {
            // Note: API returns Response<Product>, so we need response handling
            val response = api.getProductById(productId)
            when {
                response.isSuccessful -> {
                    val product = response.body()
                    if (product != null) {
                        if (product.isActive) {
                            Resource.Success(product)
                        } else {
                            Resource.Error("Product is no longer available")
                        }
                    } else {
                        Resource.Error("Product not found")
                    }
                }
                else -> {
                    val errorMessage = parseErrorResponse(response)
                    Resource.Error("Failed to load product: $errorMessage")
                }
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message ?: "Unknown error"}")
        }
    }

    override suspend fun searchProducts(vendorId: Long, query: String): Resource<List<Product>> {
        return try {
            // Note: API returns PagedResponse<Product> directly, not Response<PagedResponse<Product>>
            val pagedResponse = api.getVendorProducts(vendorId)

            if (pagedResponse.content.isNotEmpty()) {
                val filteredProducts = pagedResponse.content.filter { product ->
                    product.isActive && (
                            product.name.contains(query, ignoreCase = true) ||
                                    (product.description?.contains(query, ignoreCase = true) == true)
                            )
                }
                if (filteredProducts.isNotEmpty()) {
                    Resource.Success(filteredProducts)
                } else {
                    Resource.Error("No matching products found")
                }
            } else {
                Resource.Error("No products found for search")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message ?: "Unknown error"}")
        }
    }

    // Helper function to parse error responses (only for Response<T> types)
    private fun parseErrorResponse(response: retrofit2.Response<*>): String {
        return try {
            response.errorBody()?.string()?.let { errorBody ->
                ErrorParser.parseError(errorBody)
            } ?: "Unknown server error"
        } catch (e: Exception) {
            "Error parsing server response"
        }
    }
}
