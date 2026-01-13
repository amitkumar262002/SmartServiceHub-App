package com.smartservicehub.ui.screens.shorts

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartservicehub.ui.viewmodel.ShortsUploadViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortsUploadScreen(
    onBack: () -> Unit,
    viewModel: ShortsUploadViewModel = hiltViewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var serviceId by remember { mutableStateOf("") }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedVideoUri = uri
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upload Short", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0A12))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFF0A0A12))
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.DarkGray, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                if (selectedVideoUri == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { launcher.launch("video/*") }) {
                            Icon(Icons.Default.Add, contentDescription = "Select Video", tint = Color.White, modifier = Modifier.size(48.dp))
                        }
                        Text("Select Video", color = Color.White)
                    }
                } else {
                    Text("Video Selected", color = Color.Green)
                    Button(onClick = { launcher.launch("video/*") }, modifier = Modifier.align(Alignment.BottomCenter)) {
                        Text("Change Video")
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(unfocusedTextColor = Color.White, focusedTextColor = Color.White)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(unfocusedTextColor = Color.White, focusedTextColor = Color.White)
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Service Price (₹)") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(unfocusedTextColor = Color.White, focusedTextColor = Color.White)
            )

            OutlinedTextField(
                value = serviceId,
                onValueChange = { serviceId = it },
                label = { Text("Service ID") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(unfocusedTextColor = Color.White, focusedTextColor = Color.White)
            )

            if (uiState.isUploading) {
                LinearProgressIndicator(
                    progress = uiState.uploadProgress / 100f,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Uploading... ${uiState.uploadProgress.toInt()}%", color = Color.White)
            }

            Button(
                onClick = {
                    selectedVideoUri?.let {
                        viewModel.uploadShort(
                            videoUri = it,
                            title = title,
                            description = description,
                            price = price.toDoubleOrNull() ?: 0.0,
                            serviceId = serviceId
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedVideoUri != null && title.isNotEmpty() && !uiState.isUploading
            ) {
                Text(if (uiState.isUploading) "Uploading..." else "Publish Short")
            }

            if (uiState.error != null) {
                Text(uiState.error!!, color = Color.Red)
            }
        }
    }
}
