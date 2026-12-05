package com.oxygen.jadwalin.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.oxygen.jadwalin.R
import com.oxygen.jadwalin.data.local.AppDatabase
import com.oxygen.jadwalin.data.local.AppPreferences
import com.oxygen.jadwalin.data.remote.AuthApi
import com.oxygen.jadwalin.data.remote.JadwalApi
import com.oxygen.jadwalin.data.remote.NetworkClient
import com.oxygen.jadwalin.data.repository.AuthRepository
import com.oxygen.jadwalin.data.repository.JadwalRepository
import com.oxygen.jadwalin.ui.compose.ForgotPasswordScreen
import com.oxygen.jadwalin.ui.compose.JadwalinTheme
import com.oxygen.jadwalin.ui.compose.LoginScreen
import com.oxygen.jadwalin.ui.compose.OtpVerificationScreen
import com.oxygen.jadwalin.ui.viewmodel.AuthState
import com.oxygen.jadwalin.ui.viewmodel.AuthViewModel
import com.oxygen.jadwalin.ui.viewmodel.AuthViewModelFactory
import com.oxygen.jadwalin.ui.viewmodel.JadwalViewModel
import com.oxygen.jadwalin.ui.viewmodel.JadwalViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private lateinit var viewModel: AuthViewModel
    private val jadwalVm: JadwalViewModel by activityViewModels {
        val d = AppDatabase.getDatabase(requireContext()).jadwalDao()
        val api = NetworkClient.getRetrofit(requireContext()).create(JadwalApi::class.java)
        JadwalViewModelFactory(JadwalRepository(d, api))
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val api = NetworkClient.getRetrofit(requireContext()).create(AuthApi::class.java)
        val prefs = AppPreferences(requireContext())
        val repo = AuthRepository(api, prefs)
        viewModel = ViewModelProvider(this, AuthViewModelFactory(repo))[AuthViewModel::class.java]

        // Cek jika sudah login
        viewLifecycleOwner.lifecycleScope.launch {
            val token = prefs.tokenFlow.first()
            if (!token.isNullOrEmpty()) {
                findNavController().navigate(R.id.action_loginFragment_to_berandaFragment)
            }
        }

        return ComposeView(requireContext()).apply {
            setContent {
                val authState by viewModel.authState.collectAsState()
                var unverifiedEmail by remember { mutableStateOf<String?>(null) }
                
                var isForgotPasswordMode by remember { mutableStateOf(false) }
                var forgotPasswordEmail by remember { mutableStateOf("") }
                var isForgotPasswordOtpSent by remember { mutableStateOf(false) }

                JadwalinTheme {
                    val currentUnverified = unverifiedEmail
                    if (isForgotPasswordMode) {
                        ForgotPasswordScreen(
                            initialEmail = forgotPasswordEmail,
                            isOtpSent = isForgotPasswordOtpSent,
                            onRequestOtp = { email ->
                                forgotPasswordEmail = email
                                viewModel.forgotPassword(email)
                            },
                            onResetPassword = { email, otp, newPass ->
                                viewModel.resetPassword(email, otp, newPass)
                            },
                            onBackToLogin = {
                                isForgotPasswordMode = false
                                isForgotPasswordOtpSent = false
                                viewModel.resetState()
                            },
                            isLoading = authState is AuthState.Loading
                        )
                    } else if (currentUnverified != null) {
                        OtpVerificationScreen(
                            email = currentUnverified,
                            onVerifyOtp = { email, otp ->
                                if (otp.length == 6) {
                                    viewModel.verifyOtp(email, otp)
                                } else {
                                    Toast.makeText(context, "Kode OTP harus 6 digit", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onResendOtp = { email ->
                                viewModel.resendOtp(email)
                            },
                            onBackToLogin = {
                                unverifiedEmail = null
                                viewModel.resetState()
                            },
                            isLoading = authState is AuthState.Loading
                        )
                    } else {
                        LoginScreen(
                            onLogin = { email, pass -> 
                                if (email.isNotEmpty() && pass.isNotEmpty()) {
                                    viewModel.login(email, pass)
                                } else {
                                    Toast.makeText(context, "Harap isi semua field", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onNavigateToRegister = { findNavController().navigate(R.id.action_loginFragment_to_registerFragment) },
                            onNavigateToForgotPassword = {
                                isForgotPasswordMode = true
                                isForgotPasswordOtpSent = false
                                viewModel.resetState()
                            },
                            isLoading = authState is AuthState.Loading
                        )
                    }
                }

                LaunchedEffect(authState) {
                    when (val state = authState) {
                        is AuthState.Success -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                            jadwalVm.syncData()
                            findNavController().navigate(R.id.action_loginFragment_to_berandaFragment)
                        }
                        is AuthState.VerifySuccess -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                            jadwalVm.syncData()
                            findNavController().navigate(R.id.action_loginFragment_to_berandaFragment)
                        }
                        is AuthState.ForgotPasswordOtpSent -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                            isForgotPasswordOtpSent = true
                            forgotPasswordEmail = state.email
                        }
                        is AuthState.ResetPasswordSuccess -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                            isForgotPasswordMode = false
                            isForgotPasswordOtpSent = false
                            viewModel.resetState()
                        }
                        is AuthState.UnverifiedEmailError -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                            unverifiedEmail = state.email
                            viewModel.resendOtp(state.email)
                        }
                        is AuthState.ResendOtpSuccess -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        }
                        is AuthState.Error -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}
