package com.smartservicehub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartservicehub.ui.components.StandardBackground

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Description

@Composable
fun TypingBubble() {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val dotScales = (0..2).map { index ->
        infiniteTransition.animateValue(
            initialValue = 0.5f,
            targetValue = 1f,
            typeConverter = Float.VectorConverter,
            animationSpec = infiniteRepeatable(
                animation = tween(600, delayMillis = index * 150),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot$index"
        )
    }

    Row(
        modifier = Modifier
            .padding(8.dp)
            .background(Color(0xFF1E293B), RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dotScales.forEach { scale ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        alpha = scale.value
                    }
                    .background(Color(0xFF00C6FF), androidx.compose.foundation.shape.CircleShape)
            )
        }
    }
}

@Composable
fun ChatBubble(message: com.smartservicehub.data.models.ai.ChatMessage) {
    val isUser = message.isUser
    val boxAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    val columnAlignment = if (isUser) Alignment.End else Alignment.Start
    val bubbleColor = if (isUser) Color(0xFF5865F2) else Color(0xFF1E293B)
    val textColor = Color.White
    
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .align(boxAlignment)
                .fillMaxWidth(0.85f)
        ) {
            Row(
                modifier = Modifier.align(columnAlignment),
                verticalAlignment = Alignment.Bottom
            ) {
                if (!isUser) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF00C6FF), Color(0xFF0072FF))), 
                                androidx.compose.foundation.shape.CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                }
                
                Surface(
                    color = bubbleColor,
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 20.dp
                    ),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Column {
                        if (message.imageUri != null) {
                            AsyncImage(
                                model = message.imageUri,
                                contentDescription = "Shared image",
                                modifier = Modifier
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .widthIn(max = 280.dp)
                                    .heightIn(max = 400.dp),
                                contentScale = ContentScale.Inside
                            )
                        }
                        
                        SelectionContainer {
                            Text(
                                text = message.text,
                                color = textColor,
                                modifier = Modifier.padding(12.dp),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentOption(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(8.dp)
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            color = color.copy(alpha = 0.2f),
            shape = androidx.compose.foundation.shape.CircleShape,
            border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
            }
        }
        Text(label, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: com.smartservicehub.ui.viewmodel.ChatViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var messageText by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showAttachments by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Launchers
    val speechLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
            val spokenText = results?.get(0)
            if (!spokenText.isNullOrBlank()) {
                messageText = spokenText
            }
        }
    }
    
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            // Save bitmap to temporary file to get a URI
            val bytes = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, bytes)
            val path = android.provider.MediaStore.Images.Media.insertImage(context.contentResolver, bitmap, "CapturedImage_${System.currentTimeMillis()}", null)
            if (path != null) {
                viewModel.sendImageMessage(path)
            }
        }
    }
    
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
         if (uri != null) {
            viewModel.sendImageMessage(uri.toString())
         }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) { cameraLauncher.launch(null) }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
             val intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            }
            try { speechLauncher.launch(intent) } catch (e: Exception) {}
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.isLoading) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(if (uiState.isLoading) uiState.messages.size else uiState.messages.size - 1)
        }
    }

    StandardBackground(starCount = 50) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ANAMIKA HUB AI ACTIVE", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).background(Color.Green, androidx.compose.foundation.shape.CircleShape))
                                Spacer(Modifier.width(4.dp))
                                Text(uiState.selectedProvider.displayName, fontSize = 12.sp, color = Color.Green, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBackIosNew, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showMenu = true }) { Icon(Icons.Default.MoreVert, null, tint = Color.White) }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.background(Color(0xFF1E293B))
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Badshah", color = Color.White) },
                                    onClick = { viewModel.switchProvider(com.smartservicehub.data.models.ai.AiProvider.BADSHAH); showMenu = false },
                                    leadingIcon = { Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700)) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Ankita", color = Color.White) },
                                    onClick = { viewModel.switchProvider(com.smartservicehub.data.models.ai.AiProvider.ANKITA); showMenu = false },
                                    leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFF00C6FF)) }
                                )
                                HorizontalDivider(color = Color.Gray.copy(alpha = 0.5f))
                                DropdownMenuItem(
                                    text = { Text("Clear Chat", color = Color.Red) },
                                    onClick = { viewModel.clearChat(); showMenu = false },
                                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                                )
                            }
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = padding.calculateTopPadding()) // Only take top padding from scaffold
            ) {
                // Chat List
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.messages) { message -> ChatBubble(message) }
                    
                    if (uiState.isLoading) {
                        item { TypingBubble() }
                    }
                    
                    if (uiState.error != null) {
                        item {
                            Surface(
                                color = Color.Red.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(16.dp).fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.error!!,
                                    color = Color.Red,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                if (showAttachments) {
                    Surface(
                        color = Color(0xFF0F172A),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            AttachmentOption(Icons.Default.PhotoCamera, "Camera", Color(0xFF5865F2)) {
                                val permission = android.Manifest.permission.CAMERA
                                if (androidx.core.content.ContextCompat.checkSelfPermission(context, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED) cameraLauncher.launch(null) else cameraPermissionLauncher.launch(permission)
                                showAttachments = false
                            }
                            AttachmentOption(Icons.Default.Image, "Gallery", Color(0xFF00C6FF)) {
                                galleryLauncher.launch("image/*")
                                showAttachments = false
                            }
                            AttachmentOption(Icons.Default.Description, "Doc", Color(0xFFFFD700)) {
                                galleryLauncher.launch("application/pdf")
                                showAttachments = false
                            }
                        }
                    }
                }

                if (showEmojiPicker) {
                    Surface(
                        color = Color(0xFF0F172A),
                        modifier = Modifier.fillMaxWidth().height(250.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Emojis", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            val emojis = listOf("😀", "😂", "😍", "👍", "🔥", "🙏", "❤️", "✨", "🚀", "🎉", "😎", "🤔", "🙌", "😊", "🤩", "💡", "✅", "❌")
                            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(6),
                                contentPadding = PaddingValues(4.dp)
                            ) {
                                items(emojis.size) { index ->
                                    Text(
                                        text = emojis[index],
                                        fontSize = 28.sp,
                                        modifier = Modifier.clickable {
                                            messageText += emojis[index]
                                        }.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Input Area Container - Attached to bottom/keyboard
                Surface(
                    color = Color.Black.copy(alpha = 0.2f), // Very subtle background to see wallpaper
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding() // Keep above nav bar when keyboard is down
                        .imePadding(), // Pushes up with keyboard
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Emoji Face Icon (Left)
                        IconButton(onClick = { 
                            showEmojiPicker = !showEmojiPicker
                            showAttachments = false 
                        }) {
                            Icon(
                                Icons.Default.SentimentSatisfiedAlt, 
                                null, 
                                tint = if(showEmojiPicker) Color(0xFF00C6FF) else Color.White.copy(alpha = 0.7f), 
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        // Message Pill
                        TextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            placeholder = { Text("Message...", color = Color.Gray) },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(30.dp)),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF0F172A),
                                unfocusedContainerColor = Color(0xFF0F172A),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = Color(0xFF00C6FF)
                            ),
                            shape = RoundedCornerShape(30.dp),
                            maxLines = 4,
                            trailingIcon = {
                                IconButton(onClick = { 
                                    showAttachments = !showAttachments
                                    showEmojiPicker = false
                                }) {
                                    Icon(
                                        Icons.Default.AttachFile, // Paperclip instead of +
                                        "Attach", 
                                        tint = if(showAttachments) Color(0xFF00C6FF) else Color.White.copy(alpha = 0.6f), 
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        )
                        
                        Spacer(Modifier.width(8.dp))
                        
                        // Send/Mic Button (Green Circle)
                        val isTextEmpty = messageText.isBlank()
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFF00C853), androidx.compose.foundation.shape.CircleShape)
                                .clickable {
                                    if (!isTextEmpty) {
                                        viewModel.sendMessage(messageText)
                                        messageText = ""
                                    } else {
                                        val permission = android.Manifest.permission.RECORD_AUDIO
                                        if (androidx.core.content.ContextCompat.checkSelfPermission(context, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                             val intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            }
                                            try { speechLauncher.launch(intent) } catch (e: Exception) {}
                                        } else audioPermissionLauncher.launch(permission)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isTextEmpty) Icons.Default.Mic else Icons.AutoMirrored.Filled.Send, 
                                contentDescription = null, 
                                tint = if (isTextEmpty) Color.White else Color.Black, // Black arrow on green as per screenshot
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
