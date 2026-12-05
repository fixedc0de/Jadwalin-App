package com.oxygen.jadwalin.data.repository

import android.content.Context
import android.util.Log
import com.oxygen.jadwalin.data.local.AppPreferences
import com.oxygen.jadwalin.data.local.JadwalDao
import com.oxygen.jadwalin.data.remote.AuthApi
import com.oxygen.jadwalin.data.remote.ForgotPasswordRequest
import com.oxygen.jadwalin.data.remote.LoginRequest
import com.oxygen.jadwalin.data.remote.RegisterRequest
import com.oxygen.jadwalin.data.remote.ResendOtpRequest
import com.oxygen.jadwalin.data.remote.ResetPasswordRequest
import com.oxygen.jadwalin.data.remote.VerifyOtpRequest
import com.oxygen.jadwalin.util.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONObject

sealed class AuthResult {
    data class Success(val message: String, val email: String? = null) : AuthResult()
    data class UnverifiedEmail(val email: String, val message: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AuthRepository(
    private val api: AuthApi,
    private val prefs: AppPreferences,
    private val dao: JadwalDao? = null,
    private val context: Context? = null
) {
    
    val userName: Flow<String> = prefs.userNameFlow
    val userEmail: Flow<String> = prefs.userEmailFlow

    suspend fun login(email: String, pass: String): AuthResult {
        val cleanEmail = email.trim()
        val cleanPass = pass.trim()
        return try {
            val resp = api.login(LoginRequest(cleanEmail, cleanPass))
            if (resp.isSuccessful) {
                val body = resp.body()
                val token = body?.getTokenValue()
                val user = body?.getUserValue()

                if (!token.isNullOrEmpty() && user != null) {
                    prefs.saveToken(token)
                    prefs.saveUserName(user.name)
                    prefs.saveUserEmail(user.email)
                    return AuthResult.Success(body.message.ifEmpty { "Login Berhasil" })
                }
                AuthResult.Error(body?.message ?: "Login gagal, token tidak valid")
            } else {
                val errorMsg = parseErrorMessage(resp.errorBody()?.string())
                if (resp.code() == 403) {
                    AuthResult.UnverifiedEmail(cleanEmail, errorMsg)
                } else {
                    AuthResult.Error(errorMsg)
                }
            }
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Terjadi kesalahan jaringan")
        }
    }

    suspend fun register(email: String, pass: String, name: String): AuthResult {
        val cleanEmail = email.trim()
        val cleanPass = pass.trim()
        val cleanName = name.trim()

        return try {
            val resp = api.register(RegisterRequest(cleanEmail, cleanPass, cleanName))
            if (resp.isSuccessful) {
                val body = resp.body()
                val returnedEmail = body?.email ?: cleanEmail
                AuthResult.Success(
                    message = body?.message ?: "Registrasi berhasil. Silakan periksa kode OTP di email Anda.",
                    email = returnedEmail
                )
            } else {
                val errorMsg = parseErrorMessage(resp.errorBody()?.string())
                if (resp.code() == 409 || errorMsg.contains("terdaftar", ignoreCase = true)) {
                    AuthResult.Error("Email '$cleanEmail' sudah terdaftar. Silakan gunakan email lain atau masuk ke akun Anda.")
                } else {
                    AuthResult.Error(errorMsg)
                }
            }
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Terjadi kesalahan jaringan saat registrasi")
        }
    }

    suspend fun verifyOtp(email: String, otp: String): AuthResult {
        val cleanEmail = email.trim()
        val cleanOtp = otp.trim()

        return try {
            val resp = api.verifyOtp(VerifyOtpRequest(cleanEmail, cleanOtp))
            if (resp.isSuccessful) {
                val body = resp.body()
                val token = body?.getTokenValue()
                val user = body?.getUserValue()

                if (!token.isNullOrEmpty() && user != null) {
                    prefs.saveToken(token)
                    prefs.saveUserName(user.name)
                    prefs.saveUserEmail(user.email)
                    return AuthResult.Success(body.message.ifEmpty { "Verifikasi OTP Berhasil" }, email = user.email)
                }
                AuthResult.Error(body?.message ?: "Verifikasi OTP gagal")
            } else {
                val errorMsg = parseErrorMessage(resp.errorBody()?.string())
                AuthResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Terjadi kesalahan jaringan saat verifikasi OTP")
        }
    }

    suspend fun resendOtp(email: String): AuthResult {
        val cleanEmail = email.trim()

        return try {
            val resp = api.resendOtp(ResendOtpRequest(cleanEmail))
            if (resp.isSuccessful) {
                val body = resp.body()
                AuthResult.Success(body?.message ?: "Kode OTP baru telah dikirimkan ke email Anda", email = cleanEmail)
            } else {
                val errorMsg = parseErrorMessage(resp.errorBody()?.string())
                AuthResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Gagal mengirim ulang OTP")
        }
    }

    suspend fun forgotPassword(email: String): AuthResult {
        val cleanEmail = email.trim()
        return try {
            val resp = api.forgotPassword(ForgotPasswordRequest(cleanEmail))
            if (resp.isSuccessful) {
                val body = resp.body()
                AuthResult.Success(body?.message ?: "Kode OTP reset password telah dikirimkan ke email Anda", email = cleanEmail)
            } else {
                val errorMsg = parseErrorMessage(resp.errorBody()?.string())
                AuthResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Gagal mengirimkan kode reset password")
        }
    }

    suspend fun resetPassword(email: String, otp: String, newPass: String): AuthResult {
        val cleanEmail = email.trim()
        val cleanOtp = otp.trim()
        val cleanPass = newPass.trim()
        return try {
            val resp = api.resetPassword(ResetPasswordRequest(cleanEmail, cleanOtp, cleanPass))
            if (resp.isSuccessful) {
                val body = resp.body()
                AuthResult.Success(body?.message ?: "Password Anda berhasil diperbarui. Silakan login.")
            } else {
                val errorMsg = parseErrorMessage(resp.errorBody()?.string())
                AuthResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            AuthResult.Error(e.message ?: "Gagal memperbarui password")
        }
    }

    suspend fun logout() {
        try {
            if (dao != null && context != null) {
                val localList = dao.getAllJadwal().first()
                localList.forEach { jadwal ->
                    AlarmScheduler.cancelAlarm(context, jadwal.id)
                }
                dao.deleteAllJadwal()
                Log.d("LOGOUT_DEBUG", "Semua alarm dibatalkan dan database lokal dibersihkan.")
            }
        } catch (e: Exception) {
            Log.e("LOGOUT_DEBUG", "Gagal membersihkan data lokal saat logout: ${e.message}")
        }
        prefs.clearAll()
    }

    private fun parseErrorMessage(jsonStr: String?): String {
        if (jsonStr.isNullOrEmpty()) return "Terjadi kesalahan pada server"
        return try {
            val obj = JSONObject(jsonStr)
            obj.optString("message", "Terjadi kesalahan pada server")
        } catch (_: Exception) {
            "Terjadi kesalahan pada server"
        }
    }
}
