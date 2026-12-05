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
import androidx.navigation.fragment.findNavController
import com.oxygen.jadwalin.R
import com.oxygen.jadwalin.data.local.AppDatabase
import com.oxygen.jadwalin.data.local.AppPreferences
import com.oxygen.jadwalin.data.remote.AuthApi
import com.oxygen.jadwalin.data.remote.JadwalApi
import com.oxygen.jadwalin.data.remote.NetworkClient
import com.oxygen.jadwalin.data.repository.AuthRepository
import com.oxygen.jadwalin.data.repository.JadwalRepository
import com.oxygen.jadwalin.ui.compose.JadwalinTheme
import com.oxygen.jadwalin.ui.compose.OtpVerificationScreen
import com.oxygen.jadwalin.ui.compose.RegisterScreen
import com.oxygen.jadwalin.ui.viewmodel.*

class RegisterFragment : Fragment() {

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

        return ComposeView(requireContext()).apply {
            setContent {
                val authState by viewModel.authState.collectAsState()
                var pendingOtpEmail by remember { mutableStateOf<String?>(null) }

                JadwalinTheme {
                    val currentEmail = pendingOtpEmail
                    if (currentEmail == null) {
                        RegisterScreen(
                            onRegister = { name, email, pass ->
                                viewModel.register(email, pass, name)
                            },
                            onNavigateToLogin = { findNavController().popBackStack() },
                            isLoading = authState is AuthState.Loading
                        )
                    } else {
                        OtpVerificationScreen(
                            email = currentEmail,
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
                                pendingOtpEmail = null
                                viewModel.resetState()
                            },
                            isLoading = authState is AuthState.Loading
                        )
                    }
                }

                LaunchedEffect(authState) {
                    when (val state = authState) {
                        is AuthState.RegisterPendingOtp -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                            pendingOtpEmail = state.email
                        }
                        is AuthState.VerifySuccess -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                            jadwalVm.syncData()
                            findNavController().navigate(R.id.action_registerFragment_to_berandaFragment)
                        }
                        is AuthState.ResendOtpSuccess -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        }
                        is AuthState.Success -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                            jadwalVm.syncData()
                            findNavController().navigate(R.id.action_registerFragment_to_berandaFragment)
                        }
                        is AuthState.Error -> {
                            Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                            // Jika error (misalnya email sudah terdaftar), tetap di RegisterScreen
                            if (pendingOtpEmail == null) {
                                viewModel.resetState()
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}
