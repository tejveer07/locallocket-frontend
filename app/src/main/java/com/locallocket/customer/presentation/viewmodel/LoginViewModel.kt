package com.locallocket.customer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.locallocket.customer.data.model.LoginRequest
import com.locallocket.customer.domain.repository.AuthRepository
import com.locallocket.customer.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    fun login(emailOrPhone: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState(isLoading = true)

            when (val result = authRepository.login(LoginRequest(emailOrPhone, password))) {
                is Resource.Success -> {
                    _loginState.value = LoginState(isSuccess = true)
                }
                is Resource.Error -> {
                    _loginState.value = LoginState(error = result.message)
                }
                is Resource.Loading -> {
                    _loginState.value = LoginState(isLoading = true)
                }
            }
        }
    }

    fun clearError() {
        _loginState.value = _loginState.value.copy(error = null)
    }
}
