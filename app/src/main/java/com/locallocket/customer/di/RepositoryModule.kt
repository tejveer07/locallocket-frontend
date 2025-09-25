package com.locallocket.customer.di

import com.locallocket.customer.data.repository.AuthRepositoryImpl
import com.locallocket.customer.data.repository.CartRepositoryImpl
import com.locallocket.customer.data.repository.OrderRepositoryImpl
import com.locallocket.customer.data.repository.ProductRepositoryImpl
import com.locallocket.customer.data.repository.VendorRepositoryImpl
import com.locallocket.customer.domain.repository.AuthRepository
import com.locallocket.customer.domain.repository.CartRepository
import com.locallocket.customer.domain.repository.OrderRepository
import com.locallocket.customer.domain.repository.ProductRepository
import com.locallocket.customer.domain.repository.VendorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindVendorRepository(
        vendorRepositoryImpl: VendorRepositoryImpl
    ): VendorRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        productRepositoryImpl: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        cartRepositoryImpl: CartRepositoryImpl
    ): CartRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        orderRepositoryImpl: OrderRepositoryImpl
    ): OrderRepository
}
