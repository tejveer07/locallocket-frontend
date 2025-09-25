package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.model.RegisterRequest
import com.locallocket.customer.domain.repository.AuthRepository
import com.locallocket.customer.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _registerState = MutableStateFlow(RegisterState())
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()

    fun register(
        fullName: String,
        email: String,
        phoneNumber: String,
        password: String,
        address: String
    ) {
        viewModelScope.launch {
            _registerState.value = RegisterState(isLoading = true)

            val request = RegisterRequest(
                fullName = fullName,
                email = email,
                phoneNumber = phoneNumber,
                password = password,
                address = address
            )

            when (val result = authRepository.register(request)) {
                is Resource.Success -> {
                    _registerState.value = RegisterState(isSuccess = true)
                }
                is Resource.Error -> {
                    _registerState.value = RegisterState(error = result.message)
                }
                is Resource.Loading -> {
                    _registerState.value = RegisterState(isLoading = true)
                }
            }
        }
    }

    fun clearError() {
        _registerState.value = _registerState.value.copy(error = null)
    }
}
