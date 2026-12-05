package com.oxygen.jadwalin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oxygen.jadwalin.data.repository.AuthRepository
import com.oxygen.jadwalin.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AuthState {
    data object Idle : AuthState()
    data object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class RegisterPendingOtp(val email: String, val message: String) : AuthState()
    data class VerifySuccess(val message: String) : AuthState()
    data class ResendOtpSuccess(val message: String) : AuthState()
    data class ForgotPasswordOtpSent(val email: String, val message: String) : AuthState()
    data class ResetPasswordSuccess(val message: String) : AuthState()
    data class UnverifiedEmailError(val email: String, val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    val userName: StateFlow<String> = repository.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "User")

    val userEmail: StateFlow<String> = repository.userEmail
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            when (val res = repository.login(email, pass)) {
                is AuthResult.Success -> {
                    _authState.value = AuthState.Success(res.message)
                }
                is AuthResult.UnverifiedEmail -> {
                    _authState.value = AuthState.UnverifiedEmailError(res.email, res.message)
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(res.message)
                }
            }
        }
    }

    fun register(email: String, pass: String, name: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            when (val res = repository.register(email, pass, name)) {
                is AuthResult.Success -> {
                    _authState.value = AuthState.RegisterPendingOtp(
                        email = res.email ?: email,
                        message = res.message
                    )
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(res.message)
                }
                else -> {
                    _authState.value = AuthState.Error("Gagal mendaftarkan akun")
                }
            }
        }
    }

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            when (val res = repository.verifyOtp(email, otp)) {
                is AuthResult.Success -> {
                    _authState.value = AuthState.VerifySuccess(res.message)
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(res.message)
                }
                else -> {
                    _authState.value = AuthState.Error("Gagal memverifikasi OTP")
                }
            }
        }
    }

    fun resendOtp(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            when (val res = repository.resendOtp(email)) {
                is AuthResult.Success -> {
                    _authState.value = AuthState.ResendOtpSuccess(res.message)
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(res.message)
                }
                else -> {
                    _authState.value = AuthState.Error("Gagal mengirim ulang OTP")
                }
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            when (val res = repository.forgotPassword(email)) {
                is AuthResult.Success -> {
                    _authState.value = AuthState.ForgotPasswordOtpSent(
                        email = res.email ?: email,
                        message = res.message
                    )
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(res.message)
                }
                else -> {
                    _authState.value = AuthState.Error("Gagal mengirim kode reset password")
                }
            }
        }
    }

    fun resetPassword(email: String, otp: String, newPass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            when (val res = repository.resetPassword(email, otp, newPass)) {
                is AuthResult.Success -> {
                    _authState.value = AuthState.ResetPasswordSuccess(res.message)
                }
                is AuthResult.Error -> {
                    _authState.value = AuthState.Error(res.message)
                }
                else -> {
                    _authState.value = AuthState.Error("Gagal memperbarui password")
                }
            }
        }
    }

    fun logout(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.logout()
            _authState.value = AuthState.Idle
            onComplete()
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
