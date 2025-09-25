package com.locallocket.customer.data.repository

import com.locallocket.customer.data.api.LocalLocketApi
import com.locallocket.customer.data.local.TokenManager
import com.locallocket.customer.data.model.AuthResponse
import com.locallocket.customer.data.model.LoginRequest
import com.locallocket.customer.data.model.RegisterRequest
import com.locallocket.customer.domain.repository.AuthRepository
import com.locallocket.customer.util.ErrorParser
import com.locallocket.customer.util.Resource
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: LocalLocketApi,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(request: LoginRequest): Resource<AuthResponse> {
        return try {
            val response = api.login(request)
            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    tokenManager.saveToken(
                        token = authResponse.token,
                        userId = authResponse.user.id.toString(),
                        userName = authResponse.user.fullName
                    )
                    Resource.Success(authResponse)
                } ?: Resource.Error("Empty response from server")
            } else {
                val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                Resource.Error("Login failed: $errorMessage")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun register(request: RegisterRequest): Resource<AuthResponse> {
        return try {
            val response = api.register(request)
            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    tokenManager.saveToken(
                        token = authResponse.token,
                        userId = authResponse.user.id.toString(),
                        userName = authResponse.user.fullName
                    )
                    Resource.Success(authResponse)
                } ?: Resource.Error("Empty response from server")
            } else {
                val errorMessage = ErrorParser.parseError(response.errorBody()?.string())
                Resource.Error("Registration failed: $errorMessage")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.localizedMessage ?: e.message}")
        }
    }

    override suspend fun logout() {
        tokenManager.clearToken()
    }
}