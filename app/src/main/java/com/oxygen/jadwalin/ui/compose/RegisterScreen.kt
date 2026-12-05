package com.oxygen.jadwalin.ui.compose

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegisterScreen(
    onRegister: (String, String, String) -> Unit,
    onNavigateToLogin: () -> Unit,
    isLoading: Boolean = false
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val colors = JadwalinTheme.colors

    fun validateAndSubmit() {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPass = password.trim()

        var isValid = true

        if (trimmedName.length < 2) {
            nameError = "Nama lengkap minimal 2 karakter"
            isValid = false
        } else {
            nameError = null
        }

        if (trimmedEmail.isEmpty()) {
            emailError = "Email wajib diisi"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            emailError = "Format email tidak valid (contoh: user@gmail.com)"
            isValid = false
        } else {
            emailError = null
        }

        if (trimmedPass.length < 6) {
            passwordError = "Password minimal 6 karakter"
            isValid = false
        } else {
            passwordError = null
        }

        if (isValid) {
            onRegister(trimmedName, trimmedEmail, trimmedPass)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp).background(JadwalinTheme.gradient))

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))
            
            Text(text = "Buat Akun", style = MaterialTheme.typography.displaySmall, color = Color.White, fontWeight = FontWeight.Bold)
            Text(text = "Daftar untuk mulai menjadwalkan", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.8f))
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = JadwalinShapes.Card,
                colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { 
                            name = it
                            if (nameError != null) nameError = null
                        },
                        label = { Text("Nama Lengkap") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = JadwalinShapes.Input,
                        leadingIcon = { Icon(Icons.Rounded.Person, null) },
                        isError = nameError != null,
                        supportingText = nameError?.let { err -> { Text(err, color = colors.error) } },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.divider,
                            errorBorderColor = colors.error
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { 
                            email = it
                            if (emailError != null) emailError = null
                        },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = JadwalinShapes.Input,
                        leadingIcon = { Icon(Icons.Rounded.Email, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = emailError != null,
                        supportingText = emailError?.let { err -> { Text(err, color = colors.error) } },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.divider,
                            errorBorderColor = colors.error
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { 
                            password = it
                            if (passwordError != null) passwordError = null
                        },
                        label = { Text("Password (Min. 6 Karakter)") },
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
                            unfocusedBorderColor = colors.divider,
                            errorBorderColor = colors.error
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    
                    Button(
                        onClick = { validateAndSubmit() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = JadwalinShapes.Button,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text(text = "Daftar Akun", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            TextButton(onClick = onNavigateToLogin) {
                Text(text = "Sudah punya akun? Masuk", color = colors.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
