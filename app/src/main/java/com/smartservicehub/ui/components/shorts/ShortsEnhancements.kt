package com.smartservicehub.ui.shorts

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

@Composable
fun ShortsCommentsSection(
    videoId: String,
    comments: List<ShortComment>,
    onAddComment: (String) -> Unit,
    onLikeComment: (String) -> Unit,
    isVisible: Boolean
) {
    var newComment by remember { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(300, easing = FastOutSlowInEasing)
        ) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Comments (${comments.size})",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    IconButton(
                        onClick = { /* Close comments */ },
                        modifier = Modifier
                            .background(
                                Color.White.copy(alpha = 0.1f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Comments List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(comments) { comment ->
                        CommentItem(
                            comment = comment,
                            onLike = { 
                                onLikeComment(comment.id)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Add Comment
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=40",
                        contentDescription = "Profile",
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                    )
                    
                    OutlinedTextField(
                        value = newComment,
                        onValueChange = { newComment = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Add a comment...", color = Color.Gray) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.1f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color(0xFF00C9FF),
                            unfocusedIndicatorColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    
                    IconButton(
                        onClick = {
                            if (newComment.isNotBlank()) {
                                onAddComment(newComment)
                                newComment = ""
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                        modifier = Modifier
                            .background(
                                Color(0xFF00C9FF),
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CommentItem(
    comment: ShortComment,
    onLike: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = comment.userProfileImage,
            contentDescription = comment.username,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )
        
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = comment.username,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = comment.timestamp,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = comment.text,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 18.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clickable { onLike() }
                        .padding(4.dp)
                ) {
                    Icon(
                        if (comment.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (comment.isLiked) Color.Red else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${comment.likes}",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
                
                Text(
                    text = "Reply",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { /* Reply */ }
                )
            }
        }
    }
}

@Composable
fun CreatorProfileSection(
    creator: ShortCreator,
    onProfileClick: (String) -> Unit,
    onFollow: (String) -> Unit,
    onShare: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var isFollowed by remember { mutableStateOf(creator.isFollowing) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.clickable { 
                        onProfileClick(creator.id)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                ) {
                    AsyncImage(
                        model = creator.profileImage,
                        contentDescription = creator.username,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                    
                    Column {
                        Text(
                            text = creator.username,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${creator.followers} followers",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { 
                            isFollowed = !isFollowed
                            onFollow(creator.id)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowed) Color.Gray else Color(0xFF00C9FF),
                            contentColor = if (isFollowed) Color.White else Color.Black
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (isFollowed) "Following" else "Follow",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    IconButton(
                        onClick = { 
                            onShare()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        modifier = Modifier
                            .background(
                                Color.White.copy(alpha = 0.1f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = creator.bio,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun WishlistButton(
    isSaved: Boolean,
    onSaveToggle: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isSaved) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "wishlist_scale"
    )
    
    Box(
        modifier = Modifier
            .size(56.dp)
            .background(
                Color.Black.copy(alpha = 0.3f),
                CircleShape
            )
            .clickable { 
                onSaveToggle()
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = if (isSaved) "Saved" else "Save to wishlist",
            tint = if (isSaved) Color(0xFF00C9FF) else Color.White,
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
        )
    }
}

@Composable
fun EnhancedLikeButton(
    likes: Int,
    isLiked: Boolean,
    onLike: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var showHeartAnimation by remember { mutableStateOf(false) }
    
    LaunchedEffect(isLiked) {
        if (isLiked) {
            showHeartAnimation = true
            delay(1000)
            showHeartAnimation = false
        }
    }
    
    Box(contentAlignment = Alignment.Center) {
        // Floating Heart Animation
        if (showHeartAnimation) {
            var animationProgress by remember { mutableStateOf(0f) }
            
            LaunchedEffect(Unit) {
                animationProgress = 1f
            }
            
            Icon(
                Icons.Default.Favorite,
                contentDescription = null,
                tint = Color.Red,
                modifier = Modifier
                    .size(80.dp)
                    .graphicsLayer {
                        alpha = 1f - animationProgress
                        translationY = -100f * animationProgress
                        scaleX = 1f + animationProgress
                        scaleY = 1f + animationProgress
                    }
            )
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clickable { 
                    onLike()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                .padding(8.dp)
        ) {
            Icon(
                if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isLiked) "Liked" else "Like",
                tint = if (isLiked) Color.Red else Color.White,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = formatLikesCount(likes),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatLikesCount(count: Int): String {
    return when {
        count >= 1000000 -> "${count / 1000000}M"
        count >= 1000 -> "${count / 1000}K"
        else -> count.toString()
    }
}

data class ShortComment(
    val id: String,
    val username: String,
    val userProfileImage: String,
    val text: String,
    val timestamp: String,
    val likes: Int,
    val isLiked: Boolean
)

data class ShortCreator(
    val id: String,
    val username: String,
    val profileImage: String,
    val bio: String,
    val followers: Int,
    val isFollowing: Boolean
)
