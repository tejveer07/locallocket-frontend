package com.locallocket.customer.data.repository

import com.locallocket.customer.data.api.LocalLocketApi
import com.locallocket.customer.data.model.Product
import com.locallocket.customer.data.model.Vendor
//import com.locallocket.customer.data.remote.VendorApiService
import com.locallocket.customer.domain.repository.VendorRepository
import com.locallocket.customer.util.Resource
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VendorRepositoryImpl @Inject constructor(
    private val apiService: LocalLocketApi
) : VendorRepository {

    override suspend fun getNearbyVendors(
        latitude: Double,
        longitude: Double,
        radius: Int
    ): Resource<List<Vendor>> {
        return try {
            val radiusMeters = (radius * 1000).toInt() // Convert km to meters
            val response = apiService.getNearbyVendors(latitude, longitude, radiusMeters)

            // Handle paginated response - extract content
            val vendors = response.content.map { vendor ->
                vendor.copy(
                    // Add any missing fields for compatibility
                    fullName = "Vendor Owner",
                    email = "contact@${vendor.shopName.replace(" ", "").lowercase()}.com",
                    phoneNumber = "Contact for details"
                )
            }

            Resource.Success(vendors)
        } catch (e: HttpException) {
            Resource.Error(
                message = when (e.code()) {
                    404 -> "No vendors found in this area"
                    500 -> "Server error. Please try again later"
                    else -> "Failed to load vendors: ${e.message()}"
                }
            )
        } catch (e: IOException) {
            Resource.Error("Network error. Please check your connection")
        } catch (e: Exception) {
            Resource.Error("An unexpected error occurred: ${e.localizedMessage}")
        }
    }

    override suspend fun getVendorById(vendorId: Long): Resource<Vendor> {
        return try {
            val vendor = apiService.getVendorById(vendorId)

            // Add missing fields for compatibility
            val completeVendor = vendor.copy(
                fullName = "Vendor Owner",
                email = "contact@${vendor.shopName.replace(" ", "").lowercase()}.com",
                phoneNumber = "Contact for details"
            )

            Resource.Success(completeVendor)
        } catch (e: HttpException) {
            Resource.Error(
                message = when (e.code()) {
                    404 -> "Vendor not found"
                    500 -> "Server error. Please try again later"
                    else -> "Failed to load vendor: ${e.message()}"
                }
            )
        } catch (e: IOException) {
            Resource.Error("Network error. Please check your connection")
        } catch (e: Exception) {
            Resource.Error("An unexpected error occurred: ${e.localizedMessage}")
        }
    }

    override suspend fun getVendorProducts(vendorId: Long): Resource<List<Product>> {
        return try {
            val response = apiService.getVendorProducts(vendorId)

            // Extract products from paginated response
            val products = response.content

            Resource.Success(products)
        } catch (e: HttpException) {
            Resource.Error(
                message = when (e.code()) {
                    404 -> "No products found for this vendor"
                    500 -> "Server error. Please try again later"
                    else -> "Failed to load products: ${e.message()}"
                }
            )
        } catch (e: IOException) {
            Resource.Error("Network error. Please check your connection")
        } catch (e: Exception) {
            Resource.Error("An unexpected error occurred: ${e.localizedMessage}")
        }
    }

    override suspend fun searchVendors(
        query: String,
        latitude: Double,
        longitude: Double,
        radius: Int
    ): Resource<List<Vendor>> {
        return try {
            // For now, get nearby vendors and filter by query
            // You can add a dedicated search endpoint later
            val nearbyResult = getNearbyVendors(latitude, longitude, radius)

            when (nearbyResult) {
                is Resource.Success -> {
                    val filteredVendors = nearbyResult.data?.filter { vendor ->
                        vendor.shopName.contains(query, ignoreCase = true) ||
                                vendor.address.contains(query, ignoreCase = true) ||
                                vendor.description?.contains(query, ignoreCase = true) == true
                    } ?: emptyList()

                    Resource.Success(filteredVendors)
                }
                is Resource.Error -> nearbyResult
                is Resource.Loading -> Resource.Loading()
            }
        } catch (e: Exception) {
            Resource.Error("Search failed: ${e.localizedMessage}")
        }
    }
}
