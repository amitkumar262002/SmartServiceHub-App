package com.smartservicehub.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartservicehub.shared.theme.AppYellow
import com.smartservicehub.ui.components.StandardBackground
import com.smartservicehub.ui.viewmodel.SignUpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onBackToLogin: () -> Unit,
    onSignUpSuccess: () -> Unit,
    viewModel: SignUpViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentStep by remember { mutableStateOf(0) }
    
    // Form fields
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }
    
    val states = listOf(
        "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh",
        "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka",
        "Kerala", "Madhya Pradesh", "Maharashtra", "Manipur", "Meghalaya", "Mizoram",
        "Nagaland", "Odisha", "Punjab", "Rajasthan", "Sikkim", "Tamil Nadu",
        "Telangana", "Tripura", "Uttar Pradesh", "Uttarakhand", "West Bengal",
        "Delhi", "Jammu and Kashmir", "Ladakh"
    )
    
    StandardBackground(starCount = 100) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { 
                        Text(
                            "Create Account",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackToLogin) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1A1A1A).copy(alpha = 0.95f)
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Progress indicator
                LinearProgressIndicator(
                    progress = { (currentStep + 1) / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = AppYellow,
                    trackColor = Color.Gray.copy(alpha = 0.3f)
                )
                
                Spacer(Modifier.height(8.dp))
                
                Text(
                    "Step ${currentStep + 1} of 3",
                    color = AppYellow,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(Modifier.height(32.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1A1A1A).copy(alpha = 0.9f)
                    ),
                    border = BorderStroke(1.dp, AppYellow.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        when (currentStep) {
                            0 -> {
                                // Step 1: Personal Information
                                Text(
                                    "Personal Information",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(24.dp))
                                
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("Full Name *", color = Color.Gray) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Person, null, tint = AppYellow)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = AppYellow,
                                        unfocusedIndicatorColor = Color.Gray
                                    )
                                )
                                
                                Spacer(Modifier.height(16.dp))
                                
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email Address *", color = Color.Gray) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Email, null, tint = AppYellow)
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = AppYellow,
                                        unfocusedIndicatorColor = Color.Gray
                                    )
                                )
                                
                                Spacer(Modifier.height(16.dp))
                                
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { if (it.length <= 10) phone = it },
                                    label = { Text("Phone Number *", color = Color.Gray) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Phone, null, tint = AppYellow)
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = AppYellow,
                                        unfocusedIndicatorColor = Color.Gray
                                    )
                                )
                            }
                            
                            1 -> {
                                // Step 2: Address Details
                                Text(
                                    "Address Details",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(24.dp))
                                
                                OutlinedTextField(
                                    value = address,
                                    onValueChange = { address = it },
                                    label = { Text("Complete Address *", color = Color.Gray) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Home, null, tint = AppYellow)
                                    },
                                    minLines = 2,
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = AppYellow,
                                        unfocusedIndicatorColor = Color.Gray
                                    )
                                )
                                
                                Spacer(Modifier.height(16.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = city,
                                        onValueChange = { city = it },
                                        label = { Text("City *", color = Color.Gray) },
                                        leadingIcon = {
                                            Icon(Icons.Default.LocationCity, null, tint = AppYellow)
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = TextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = AppYellow,
                                            unfocusedIndicatorColor = Color.Gray
                                        )
                                    )
                                    
                                    OutlinedTextField(
                                        value = pinCode,
                                        onValueChange = { if (it.length <= 6) pinCode = it },
                                        label = { Text("PIN *", color = Color.Gray) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Pin, null, tint = AppYellow)
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        colors = TextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = AppYellow,
                                            unfocusedIndicatorColor = Color.Gray
                                        )
                                    )
                                }
                                
                                Spacer(Modifier.height(16.dp))
                                
                                var expanded by remember { mutableStateOf(false) }
                                
                                ExposedDropdownMenuBox(
                                    expanded = expanded,
                                    onExpandedChange = { expanded = !expanded }
                                ) {
                                    OutlinedTextField(
                                        value = state,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("State *", color = Color.Gray) },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        colors = TextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = AppYellow,
                                            unfocusedIndicatorColor = Color.Gray
                                        )
                                    )
                                    
                                    ExposedDropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false },
                                        modifier = Modifier.background(Color(0xFF1A1A1A))
                                    ) {
                                        states.forEach { stateName ->
                                            DropdownMenuItem(
                                                text = { Text(stateName, color = Color.White) },
                                                onClick = {
                                                    state = stateName
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            
                            2 -> {
                                // Step 3: Security & Confirmation
                                Text(
                                    "Security Setup",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(24.dp))
                                
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text("Password *", color = Color.Gray) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Lock, null, tint = AppYellow)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                null,
                                                tint = Color.Gray
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = AppYellow,
                                        unfocusedIndicatorColor = Color.Gray
                                    )
                                )
                                
                                Spacer(Modifier.height(16.dp))
                                
                                OutlinedTextField(
                                    value = confirmPassword,
                                    onValueChange = { confirmPassword = it },
                                    label = { Text("Confirm Password *", color = Color.Gray) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Lock, null, tint = AppYellow)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                            Icon(
                                                if (showConfirmPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                null,
                                                tint = Color.Gray
                                            )
                                        }
                                    },
                                    visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = AppYellow,
                                        unfocusedIndicatorColor = Color.Gray
                                    )
                                )
                                
                                if (password.isNotEmpty()) {
                                    Spacer(Modifier.height(12.dp))
                                    PasswordStrengthIndicator(password)
                                }
                                
                                Spacer(Modifier.height(24.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = acceptedTerms,
                                        onCheckedChange = { acceptedTerms = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = AppYellow,
                                            uncheckedColor = Color.Gray
                                        )
                                    )
                                    Text(
                                        "I accept the Terms & Conditions and Privacy Policy",
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        
                        // Error message
                        if (uiState.error != null) {
                            Spacer(Modifier.height(16.dp))
                            Surface(
                                color = Color.Red.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Error,
                                        null,
                                        tint = Color.Red,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        uiState.error ?: "",
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        
                        Spacer(Modifier.height(24.dp))
                        
                        // Navigation buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (currentStep > 0) {
                                OutlinedButton(
                                    onClick = { currentStep-- },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = AppYellow
                                    ),
                                    border = BorderStroke(1.dp, AppYellow)
                                ) {
                                    Icon(Icons.Default.ArrowBack, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Back")
                                }
                            }
                            
                            Button(
                                onClick = {
                                    if (currentStep < 2) {
                                        // Validate current step
                                        val isValid = when (currentStep) {
                                            0 -> fullName.isNotBlank() && email.isNotBlank() && phone.length == 10
                                            1 -> address.isNotBlank() && city.isNotBlank() && state.isNotBlank() && pinCode.length == 6
                                            else -> true
                                        }
                                        
                                        if (isValid) {
                                            currentStep++
                                        } else {
                                            viewModel.setError("Please fill all required fields")
                                        }
                                    } else {
                                        // Final signup
                                        if (password.length >= 6 && password == confirmPassword && acceptedTerms) {
                                            viewModel.signUp(
                                                email = email,
                                                password = password,
                                                fullName = fullName,
                                                phone = phone,
                                                address = address,
                                                city = city,
                                                state = state,
                                                pinCode = pinCode
                                            )
                                        } else {
                                            viewModel.setError(
                                                when {
                                                    password.length < 6 -> "Password must be at least 6 characters"
                                                    password != confirmPassword -> "Passwords do not match"
                                                    !acceptedTerms -> "Please accept Terms & Conditions"
                                                    else -> "Please check all fields"
                                                }
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppYellow
                                ),
                                enabled = !uiState.isLoading
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.Black
                                    )
                                } else {
                                    Text(
                                        if (currentStep < 2) "Next" else "Create Account",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        if (currentStep < 2) Icons.Default.ArrowForward else Icons.Default.Check,
                                        null,
                                        tint = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Success callback
    LaunchedEffect(uiState.isSignUpSuccess) {
        if (uiState.isSignUpSuccess) {
            onSignUpSuccess()
        }
    }
}

@Composable
fun PasswordStrengthIndicator(password: String) {
    val strength = calculatePasswordStrength(password)
    val color = when {
        strength < 30 -> Color.Red
        strength < 60 -> Color(0xFFFF9800)
        else -> Color(0xFF00C853)
    }
    val label = when {
        strength < 30 -> "Weak"
        strength < 60 -> "Medium"
        else -> "Strong"
    }
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Password Strength:", color = Color.Gray, fontSize = 12.sp)
            Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { strength / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = Color.Gray.copy(alpha = 0.3f)
        )
    }
}

fun calculatePasswordStrength(password: String): Int {
    var strength = 0
    if (password.length >= 6) strength += 20
    if (password.length >= 8) strength += 20
    if (password.any { it.isUpperCase() }) strength += 20
    if (password.any { it.isLowerCase() }) strength += 20
    if (password.any { it.isDigit() }) strength += 10
    if (password.any { !it.isLetterOrDigit() }) strength += 10
    return strength.coerceAtMost(100)
}
