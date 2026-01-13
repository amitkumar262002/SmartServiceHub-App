package com.smartservicehub.provider.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.smartservicehub.provider.R
import com.smartservicehub.shared.ui.components.*

@Composable
fun ProviderLoginScreen(
        onLoginClick: (String, String) -> Unit,
        onSignupNavigate: () -> Unit,
        onGoogleLoginClick: () -> Unit,
        isLoading: Boolean = false
) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }

        // Provider Color: Orange
        val providerColor = Color(0xFFFF6B35)

        AuthLayout(
                title = "Provider Access",
                subtitle = "Manage your business and job requests",
                logoRes = android.R.drawable.stat_sys_warning
        ) {
                CyberTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Provider Email"
                )

                Spacer(modifier = Modifier.height(16.dp))

                CyberTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Master Password",
                        isPassword = true
                )

                Spacer(modifier = Modifier.height(32.dp))

                CyberButton(
                        text = "Enter Dashboard",
                        onClick = { onLoginClick(email, password) },
                        color = providerColor,
                        isLoading = isLoading
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                        onClick = onGoogleLoginClick,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.DarkGray)
                ) { Text("Provider Google Auth", color = Color.White) }

                Spacer(modifier = Modifier.height(24.dp))

                TextButton(onClick = onSignupNavigate) {
                        Text("New Provider? Apply for Onboarding", color = providerColor)
                }
        }
}
