package com.locallocket.customer.domain.repository

import com.locallocket.customer.data.model.AuthResponse
import com.locallocket.customer.data.model.LoginRequest
import com.locallocket.customer.data.model.RegisterRequest
import com.locallocket.customer.util.Resource

interface AuthRepository {
    suspend fun login(request: LoginRequest): Resource<AuthResponse>
    suspend fun register(request: RegisterRequest): Resource<AuthResponse>
    suspend fun logout()
}
