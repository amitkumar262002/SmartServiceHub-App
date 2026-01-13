package com.smartservicehub.app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.smartservicehub.R
import com.smartservicehub.shared.ui.components.*

@Composable
fun LoginScreen(
        onLoginClick: (String, String) -> Unit,
        onSignupNavigate: () -> Unit,
        onGoogleLoginClick: () -> Unit,
        isLoading: Boolean = false
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthLayout(
            title = "Welcome Back",
            subtitle = "Sign in to access premium services",
            logoRes = R.drawable.logo_ssh
    ) {
        CyberTextField(value = email, onValueChange = { email = it }, label = "Email Address")

        Spacer(modifier = Modifier.height(16.dp))

        CyberTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                isPassword = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        CyberButton(
                text = "Initiate Connection",
                onClick = { onLoginClick(email, password) },
                isLoading = isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
                onClick = onGoogleLoginClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.DarkGray)
        ) { Text("Sign in with Google", color = Color.White) }

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(onClick = onSignupNavigate) {
            Text("Don't have an account? Register Now", color = Color(0xFF10D5C2))
        }
    }
}
