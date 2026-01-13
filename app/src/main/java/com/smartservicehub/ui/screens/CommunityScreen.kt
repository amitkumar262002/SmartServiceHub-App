package com.smartservicehub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smartservicehub.data.model.CommunityPost
import com.smartservicehub.ui.components.StandardBackground
import com.smartservicehub.ui.viewmodel.CommunityViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    onBack: () -> Unit,
    viewModel: CommunityViewModel = hiltViewModel()
) {
    val posts by viewModel.posts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showPostDialog by remember { mutableStateOf(false) }
    var postText by remember { mutableStateOf("") }

    StandardBackground(starCount = 80) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Global Community", fontWeight = FontWeight.Black, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBackIosNew, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showPostDialog = true },
                    containerColor = Color(0xFFff9f1c),
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, null)
                }
            }
        ) { padding ->
            if (isLoading && posts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFff9f1c))
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        CommunityIntroCard()
                    }
                    
                    items(posts) { post ->
                        CommunityPostItem(
                            post = post,
                            onLike = { viewModel.likePost(post.id) }
                        )
                    }
                    
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showPostDialog) {
        AlertDialog(
            onDismissRequest = { showPostDialog = false },
            containerColor = Color(0xFF161922),
            title = { Text("New Post", color = Color.White, fontWeight = FontWeight.Black) },
            text = {
                OutlinedTextField(
                    value = postText,
                    onValueChange = { postText = it },
                    placeholder = { Text("What's on your mind?", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFff9f1c)
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (postText.isNotBlank()) {
                            viewModel.addPost(postText)
                            postText = ""
                            showPostDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFff9f1c))
                ) {
                    Text("Post")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun CommunityIntroCard() {
    Surface(
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFFff9f1c), Color(0xFFff5e00)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Public, null, tint = Color.White)
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text("SmartService Forums", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
                Text("Chat with 5000+ active users globally", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun CommunityPostItem(post: CommunityPost, onLike: () -> Unit) {
    Surface(
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (post.userImage.isNotEmpty()) {
                    AsyncImage(
                        model = post.userImage,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.Gray.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(post.userName.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(post.userName, color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                        Spacer(Modifier.width(8.dp))
                        
                        var isFollowing by remember { mutableStateOf(false) }
                        Text(
                            if (isFollowing) "• Following" else "• Follow",
                            color = if (isFollowing) Color.Gray else Color(0xFF00C9FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { isFollowing = !isFollowing }
                        )
                    }
                    Text(
                        SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(post.timestamp)),
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            Text(post.content, color = Color.White, fontSize = 15.sp, lineHeight = 22.sp)
            
            if (post.imageUrl != null) {
                Spacer(Modifier.height(12.dp))
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            
            Spacer(Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable { onLike() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (post.likes > 0) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        null,
                        tint = if (post.likes > 0) Color.Red else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("${post.likes} Likes", color = Color.Gray, fontSize = 12.sp)
                }
                
                Spacer(Modifier.width(24.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ChatBubbleOutline, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${post.comments.size}", color = Color.Gray, fontSize = 12.sp)
                }
                
                Spacer(Modifier.width(24.dp))
                
                val context = androidx.compose.ui.platform.LocalContext.current
                Row(
                    modifier = Modifier.clickable { 
                        val intent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, "Check out this post from ${post.userName} on SmartServiceHub: ${post.content}")
                            type = "text/plain"
                        }
                        context.startActivity(android.content.Intent.createChooser(intent, "Share post"))
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Share, null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}
