package com.oxygen.jadwalin.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("api/auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<AuthResponse>

    @POST("api/auth/resend-otp")
    suspend fun resendOtp(@Body request: ResendOtpRequest): Response<BaseResponse<Unit>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<BaseResponse<Unit>>

    @POST("api/auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<BaseResponse<Unit>>
}

data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val email: String?
)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val token: String? = null,
    val user: UserRemote? = null,
    val data: AuthData? = null
) {
    fun getTokenValue(): String? = token ?: data?.token
    fun getUserValue(): UserRemote? = user ?: data?.user
}

data class AuthData(
    val user: UserRemote,
    val token: String
)

data class UserRemote(
    val id: Int,
    val email: String,
    val name: String
)

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val email: String, val password: String, val name: String)
data class VerifyOtpRequest(val email: String, val otp: String)
data class ResendOtpRequest(val email: String)
data class ForgotPasswordRequest(val email: String)
data class ResetPasswordRequest(val email: String, val otp: String, val newPassword: String)
