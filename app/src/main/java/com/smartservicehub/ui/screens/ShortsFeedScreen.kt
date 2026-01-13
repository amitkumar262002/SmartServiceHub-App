package com.smartservicehub.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smartservicehub.data.models.ShortVideo
import com.smartservicehub.ui.components.shorts.VideoPlayer
import com.smartservicehub.ui.viewmodel.ShortsViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ShortsFeedScreen(
    onBack: () -> Unit = {},
    onProfileClick: (String) -> Unit = {},
    viewModel: ShortsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFFFBF00))
        }
    } else {
        val pagerState = rememberPagerState(pageCount = { uiState.videos.size })
        
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { uiState.videos[it].id }
            ) { page ->
                ShortVideoItem(
                    video = uiState.videos[page],
                    isActive = pagerState.currentPage == page,
                    onLike = { viewModel.toggleLike(uiState.videos[page].id) },
                    onSave = { viewModel.toggleSave(uiState.videos[page].id) },
                    onFollow = { viewModel.toggleFollow(uiState.videos[page].username) }
                )
            }
            
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Shorts",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                )
                IconButton(onClick = { /* Camera */ }) {
                    Icon(Icons.Outlined.PhotoCamera, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
fun ShortVideoItem(
    video: ShortVideo,
    isActive: Boolean,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onFollow: () -> Unit
) {
    var showBigHeart by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (!video.isLiked) onLike()
                        showBigHeart = true
                        scope.launch {
                            delay(800)
                            showBigHeart = false
                        }
                    }
                )
            }
    ) {
        VideoPlayer(
            videoUrl = video.videoUrl,
            isPlaying = isActive,
            modifier = Modifier.fillMaxSize()
        )

        // Bottom Overlay Gradient (Premium Instagram Style)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                        startY = 1200f
                    )
                )
        )

        // Content Container
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 12.dp)
        ) {
            // Left Info (Bottom Left)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.8f)
                    .padding(start = 16.dp, bottom = 40.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = video.profileImage,
                        contentDescription = null,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Gray.copy(alpha = 0.2f)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        video.username,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        color = if (video.isFollowing) Color.Transparent else Color.White.copy(alpha = 0.2f),
                        border = if (video.isFollowing) androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)) else null,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { onFollow() }
                    ) {
                        Text(
                            if (video.isFollowing) "Following" else "Follow",
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                Text(
                    video.description,
                    color = Color.White,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
                
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        video.musicName,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Right Actions (Bottom Right)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 20.dp, end = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Like
                ActionIcon(
                    icon = if (video.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    label = formatCount(video.likes),
                    tint = if (video.isLiked) Color.Red else Color.White,
                    onClick = onLike
                )
                
                // Comments
                ActionIcon(
                    icon = Icons.Outlined.ModeComment,
                    label = formatCount(video.comments),
                    onClick = { /* Open Comments Bottom Sheet */ }
                )
                
                // Share
                ActionIcon(
                    icon = Icons.Outlined.Share,
                    label = formatCount(video.shares),
                    onClick = { /* Share dialog */ }
                )
                
                // Save
                IconButton(onClick = onSave) {
                    Icon(
                        if (video.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        null,
                        tint = if (video.isSaved) Color(0xFFFFBF00) else Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                
                // Music Disc
                MusicDisc(video.profileImage)
            }
        }
        
        // Big Heart Scale Animation (Double Tap)
        if (showBigHeart) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                var heartAlpha by remember { mutableStateOf(1f) }
                var heartScale by remember { mutableStateOf(0f) }
                
                LaunchedEffect(Unit) {
                    heartScale = 1.5f
                    delay(500)
                    heartAlpha = 0f
                }
                
                Icon(
                    Icons.Filled.Favorite,
                    null,
                    tint = Color.Red.copy(alpha = 0.9f),
                    modifier = Modifier
                        .size(100.dp)
                        .graphicsLayer {
                            scaleX = heartScale
                            scaleY = heartScale
                            alpha = heartAlpha
                        }
                )
            }
        }

        // Bottom Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.BottomCenter)
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.35f) // Mocking real-time progress
                    .fillMaxHeight()
                    .background(Color.White)
            )
        }
    }
}

fun formatCount(count: Int): String {
    return when {
        count >= 1000000 -> "${(count / 1000000.0).format(1)}M"
        count >= 1000 -> "${(count / 1000.0).format(1)}K"
        else -> count.toString()
    }
}

fun Double.format(digits: Int) = "%.${digits}f".format(this)

@Composable
fun ActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(32.dp))
        }
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun MusicDisc(profileImage: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "disc_anim")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Surface(
        modifier = Modifier
            .size(44.dp)
            .graphicsLayer { rotationZ = rotation },
        shape = CircleShape,
        color = Color.Black,
        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = profileImage,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}
