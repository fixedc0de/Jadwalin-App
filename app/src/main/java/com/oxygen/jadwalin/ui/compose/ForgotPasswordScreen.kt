package com.oxygen.jadwalin.ui.compose

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun ForgotPasswordScreen(
    initialEmail: String = "",
    isOtpSent: Boolean = false,
    onRequestOtp: (String) -> Unit,
    onResetPassword: (email: String, otp: String, newPass: String) -> Unit,
    onBackToLogin: () -> Unit,
    isLoading: Boolean = false
) {
    var email by remember { mutableStateOf(initialEmail) }
    var otpCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var timerSeconds by remember { mutableIntStateOf(60) }

    val colors = JadwalinTheme.colors

    LaunchedEffect(isOtpSent) {
        if (isOtpSent) {
            timerSeconds = 60
        }
    }

    LaunchedEffect(timerSeconds) {
        if (isOtpSent && timerSeconds > 0) {
            delay(1000L)
            timerSeconds -= 1
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Box(modifier = Modifier.fillMaxWidth().height(240.dp).background(JadwalinTheme.gradient))

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToLogin) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isOtpSent) "Reset Password" else "Lupa Password",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isOtpSent) "Masukkan OTP & buat password baru Anda" else "Masukkan email untuk menerima kode reset",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = JadwalinShapes.Card,
                colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isOtpSent) {
                        // STEP 1: INPUT EMAIL
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                if (emailError != null) emailError = null
                            },
                            label = { Text("Email Terdaftar") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = JadwalinShapes.Input,
                            leadingIcon = { Icon(Icons.Rounded.MarkEmailRead, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            isError = emailError != null,
                            supportingText = emailError?.let { err -> { Text(err, color = colors.error) } },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.divider
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                val trimmed = email.trim()
                                if (trimmed.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
                                    emailError = "Format email tidak valid"
                                } else {
                                    emailError = null
                                    onRequestOtp(trimmed)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = JadwalinShapes.Button,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                            } else {
                                Text(text = "Kirim Kode Reset OTP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    } else {
                        // STEP 2: INPUT OTP & NEW PASSWORD
                        Surface(
                            color = colors.pillBackground,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Kode dikirim ke $email",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { input ->
                                if (input.length <= 6 && input.all { it.isDigit() }) {
                                    otpCode = input
                                }
                            },
                            label = { Text("Kode OTP (6 Digit)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = JadwalinShapes.Input,
                            leadingIcon = { Icon(Icons.Rounded.Pin, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.divider
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                if (passwordError != null) passwordError = null
                            },
                            label = { Text("Password Baru (Min. 6 Karakter)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = JadwalinShapes.Input,
                            visualTransformation = PasswordVisualTransformation(),
                            leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            isError = passwordError != null,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.divider
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                if (passwordError != null) passwordError = null
                            },
                            label = { Text("Konfirmasi Password Baru") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = JadwalinShapes.Input,
                            visualTransformation = PasswordVisualTransformation(),
                            leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            isError = passwordError != null,
                            supportingText = passwordError?.let { err -> { Text(err, color = colors.error) } },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.divider
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                when {
                                    otpCode.trim().length != 6 -> {
                                        passwordError = "Kode OTP harus 6 digit"
                                    }
                                    newPassword.trim().length < 6 -> {
                                        passwordError = "Password minimal 6 karakter"
                                    }
                                    newPassword.trim() != confirmPassword.trim() -> {
                                        passwordError = "Konfirmasi password tidak cocok"
                                    }
                                    else -> {
                                        passwordError = null
                                        onResetPassword(email.trim(), otpCode.trim(), newPassword.trim())
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = JadwalinShapes.Button,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            enabled = !isLoading && otpCode.length == 6 && newPassword.isNotEmpty()
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                            } else {
                                Text(text = "Simpan Password Baru", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (timerSeconds > 0) {
                            Text(
                                text = "Kirim ulang OTP dalam $timerSeconds detik",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        } else {
                            TextButton(
                                onClick = {
                                    onRequestOtp(email.trim())
                                },
                                enabled = !isLoading
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Kirim Ulang OTP", color = colors.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = onBackToLogin) {
                Text(text = "Kembali ke Halaman Login", color = colors.textSecondary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
