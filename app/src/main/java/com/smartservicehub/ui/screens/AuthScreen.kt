package com.smartservicehub.ui.screens

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider
import com.smartservicehub.ui.viewmodel.AuthViewModel
import com.smartservicehub.shared.theme.AppYellow
import com.smartservicehub.shared.theme.AppGreen

// Custom Colors for Premium Enterprise Theme
private val DarkGreen = Color(0xFF006600)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit = {},
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var isLogin by remember { mutableStateOf(true) }
    
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val webClientId = "954904583700-rkp987rjhbgfdnqjljqrrqf8snk25dpc.apps.googleusercontent.com"
    
    val googleSignInOptions = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, googleSignInOptions) }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (idToken != null) {
                    val credential = GoogleAuthProvider.getCredential(idToken, null)
                    viewModel.signInWithGoogle(credential)
                }
            } catch (e: Exception) {
                Log.e("AuthScreen", "Unexpected error during Google sign in", e)
                viewModel.setError("Google Login Error: ${e.localizedMessage}")
            }
        }
    }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            onAuthSuccess()
        }
    }

    // Use the Shared Premium Background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                )
            )
    ) {
        // Decorative Elements (Subtle Gold/Silver)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(AppYellow.copy(alpha = 0.03f), radius = 500f, center = Offset(size.width * 0.8f, -100f))
            drawCircle(Color.White.copy(alpha = 0.02f), radius = 300f, center = Offset(0f, size.height * 0.8f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Premium Logo Header
            Icon(
                imageVector = Icons.Default.Security, 
                contentDescription = null, 
                tint = AppYellow, 
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "SMARTSERVICE",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 2.sp
            )
            Text(
                text = "H U B   E N T E R P R I S E",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AppYellow,
                letterSpacing = 6.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Glassmorphism Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
                color = Color(0xFF1A1A1A).copy(alpha = 0.8f), // Darker, cleaner background
                shadowElevation = 20.dp
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Tab Switcher with better contrast
                    AuthTabSwitcher(isLogin = isLogin, onTabClick = { isLogin = it }, onNavigateToSignUp = onNavigateToSignUp)

                    Spacer(modifier = Modifier.height(32.dp))

                    if (uiState.error != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF330000),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            Text(
                                uiState.error ?: "", 
                                color = Color(0xFFFF6B6B), 
                                fontSize = 12.sp, 
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Email Field
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Identity", color = Color.White.copy(alpha = 0.7f)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = AppYellow) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AppYellow,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            cursorColor = AppYellow,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Field
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Access Code", color = Color.White.copy(alpha = 0.7f)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Key, null, tint = AppYellow) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = Color.Gray)
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AppYellow,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            cursorColor = AppYellow
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    
                    // Advanced Bio-Auth Simulation
                    if (isLogin) {
                        Row(
                            Modifier.fillMaxWidth().padding(bottom = 24.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                             Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { viewModel.loginWithBiometrics() }) {
                                 Icon(Icons.Default.Fingerprint, null, tint = AppYellow.copy(alpha = 0.8f), modifier = Modifier.size(40.dp))
                                 Spacer(Modifier.height(4.dp))
                                 Text("BIOMETRIC", color = AppYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                             }
                             Spacer(Modifier.width(32.dp))
                             Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { viewModel.loginWithBiometrics() }) {
                                 Icon(Icons.Default.Face, null, tint = AppYellow.copy(alpha = 0.8f), modifier = Modifier.size(40.dp))
                                 Spacer(Modifier.height(4.dp))
                                 Text("FACE ID", color = AppYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                             }
                        }
                    }

                    // Primary Button
                    Button(
                        onClick = {
                            if (isLogin) viewModel.login(email, password)
                            else viewModel.signUp(email, password)
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppYellow, contentColor = Color.Black),
                        enabled = !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.Black)
                        } else {
                            Text(if (isLogin) "SECURE LOGIN" else "ESTABLISH ID", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
                        Text(" OR ", color = Color.Gray, fontSize = 12.sp)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedButton(
                        onClick = { 
                            // Try Google Login, if confusing, user can use Bio-Auth
                            try {
                                googleSignInLauncher.launch(googleSignInClient.signInIntent) 
                            } catch (e: Exception) {
                                viewModel.setError("Google Services unavailable.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.AccountCircle, null, tint = Color.White)
                        Spacer(Modifier.width(12.dp))
                        Text("Access with Google", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun AuthTabSwitcher(isLogin: Boolean, onTabClick: (Boolean) -> Unit, onNavigateToSignUp: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, AppYellow.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxHeight().background(if (isLogin) AppYellow else Color.Transparent).clickable { onTabClick(true) },
            contentAlignment = Alignment.Center
        ) {
            Text("LOGIN", color = if (isLogin) Color.Black else AppYellow, fontWeight = FontWeight.Black)
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxHeight().background(Color.Transparent).clickable { onNavigateToSignUp() },
            contentAlignment = Alignment.Center
        ) {
            Text("SIGN UP", color = AppYellow, fontWeight = FontWeight.Black)
        }
    }
}
