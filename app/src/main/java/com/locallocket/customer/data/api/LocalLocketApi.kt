package com.locallocket.customer.data.api

import com.locallocket.customer.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface LocalLocketApi {

    // Authentication
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("api/customer/products/{productId}")
    suspend fun getProductById(@Path("productId") productId: Long): Response<Product>

    // Cart
    @GET("api/customer/cart")
    suspend fun getCart(): Response<CartResponse>

    @POST("api/customer/cart/add")
    suspend fun addToCart(@Body request: AddToCartRequest): Response<CartResponse>

    @PUT("api/customer/cart/update/{itemId}")
    suspend fun updateCartItem(
        @Path("itemId") itemId: Long,
        @Body request: AddToCartRequest
    ): Response<CartResponse>

    @DELETE("api/customer/cart/remove/{itemId}")
    suspend fun removeFromCart(@Path("itemId") itemId: Long): Response<CartResponse>

    @DELETE("api/customer/cart/clear")
    suspend fun clearCart(): Response<Unit>

    // Orders
    @POST("api/customer/orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<OrderResponse>

    @GET("api/customer/orders")
    suspend fun getOrders(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<PageResponse<OrderResponse>>  // This might also be paginated

    @GET("api/customer/orders/{orderId}")
    suspend fun getOrderById(@Path("orderId") orderId: Long): Response<OrderResponse>

    @GET("api/customer/vendors/nearby")  // Fixed: Added "api/" prefix
    suspend fun getNearbyVendors(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("radius") radius: Int = 500000
    ): PagedResponse<Vendor>

    @GET("api/customer/vendors/{id}")  // Fixed: Added "api/" prefix
    suspend fun getVendorById(
        @Path("id") vendorId: Long
    ): Vendor

    @GET("api/customer/vendors/{id}/products")  // Fixed: Added "api/" prefix
    suspend fun getVendorProducts(
        @Path("id") vendorId: Long
    ): PagedResponse<Product>

//    @GET("api/customer/products/{productId}")
//    suspend fun getProductById(@Path("productId") productId: Long): Response<Product>

    companion object {
        const val BASE_URL = "https://locallocket-backend-1.onrender.com/"
//        const val BASE_URL = "http://192.168.29.127:8080/"
    }
}
