package com.smartservicehub.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smartservicehub.shared.theme.AppGreen
import com.smartservicehub.shared.theme.AppYellow
import com.smartservicehub.shared.theme.DarkCardBG
import com.smartservicehub.ui.components.StandardBackground
import com.smartservicehub.ui.viewmodel.AuthViewModel

private val CardBg = DarkCardBG

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
        onLogout: () -> Unit,
        onNavigate: (String) -> Unit,
        viewModel: AuthViewModel = hiltViewModel()
) {
    val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser

    StandardBackground(starCount = 100) {
        Scaffold(containerColor = Color.Transparent) { padding ->
            Column(
                    modifier =
                            Modifier.padding(padding)
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
            ) {
                ProfileHeaderSection(firebaseUser)
                TierAndStreakRow()
                StatsGrid()

                ProfileSectionTitle("VERIFIED PROFESSIONALS")
                RecentProsCarousel()

                ProfileCompletenessCard()

                ProfileMenuSection("ENTERPRISE ACCOUNT") {
                    ProfileMenuOption(Icons.Default.Person, "Identity Verification") {}
                    ProfileMenuOption(Icons.Default.Inventory2, "Secure Document Vault") {}
                    ProfileMenuOption(Icons.Default.Security, "Encryption Settings") {}
                    ProfileMenuOption(Icons.Default.PinDrop, "Operation Zones") {}
                }

                ProfileMenuSection("PREFERENCES") {
                    ProfileMenuOption(
                            Icons.Default.Notifications,
                            "Priority Alerts",
                            toggle = true,
                            initialToggleState = true
                    ) {}
                    ProfileMenuOption(Icons.Default.Language, "Interface Language") {}
                }

                ProfileMenuSection("SUPPORT") {
                    ProfileMenuOption(Icons.Default.HeadsetMic, "Enterprise Support") {}
                    ProfileMenuOption(
                            Icons.Default.Logout,
                            "Deauthorize Access",
                            isDestructive = true
                    ) {
                        viewModel.logout()
                        onLogout()
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun ProfileHeaderSection(user: com.google.firebase.auth.FirebaseUser?) {
    Column(
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(
                    modifier = Modifier.size(110.dp),
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(3.dp, AppYellow),
                    color = CardBg
            ) {
                AsyncImage(
                        model = user?.photoUrl
                                        ?: "https://ui-avatars.com/api/?name=${user?.displayName ?: "User"}&background=00CC00&color=FFBF00",
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                )
            }
            Surface(
                    modifier = Modifier.size(30.dp),
                    shape = CircleShape,
                    color = AppYellow,
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color.Black)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                            Icons.Default.Verified,
                            null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
                user?.displayName?.uppercase() ?: "ENTERPRISE USER",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 1.sp
        )
        Text(
                user?.email ?: "ID: SMART-SH-9122",
                fontSize = 11.sp,
                color = AppYellow,
                fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TierAndStreakRow() {
    Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProfileStatCard(
                Icons.Default.Whatshot,
                "ACTIVITY",
                "12 DAYS",
                AppYellow,
                Modifier.weight(1f)
        )
        ProfileStatCard(Icons.Default.Diamond, "TIER", "PREMIUM", AppGreen, Modifier.weight(1f))
    }
}

@Composable
fun ProfileStatCard(
        icon: ImageVector,
        label: String,
        value: String,
        color: Color,
        modifier: Modifier
) {
    Card(
            modifier = modifier,
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBg.copy(alpha = 0.8f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                        label,
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black
                )
                Text(value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun StatsGrid() {
    Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MiniStat("BOOKED", "24", Modifier.weight(1f))
        MiniStat("RATING", "4.9", Modifier.weight(1f))
        MiniStat("CREDITS", "₹450", Modifier.weight(1f))
    }
}

@Composable
fun MiniStat(label: String, value: String, modifier: Modifier) {
    Card(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f))
    ) {
        Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = AppYellow, fontWeight = FontWeight.Black, fontSize = 16.sp)
            Text(
                    label,
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun RecentProsCarousel() {
    LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(5) {
            Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = CardBg,
                    border =
                            androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    AppYellow.copy(alpha = 0.3f)
                            )
            ) {
                AsyncImage(
                        model = "https://i.pravatar.cc/150?u=pro_$it",
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
fun ProfileCompletenessCard() {
    Card(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppYellow.copy(alpha = 0.05f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, AppYellow.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
                    progress = { 0.85f },
                    modifier = Modifier.size(40.dp),
                    color = AppYellow,
                    strokeWidth = 5.dp,
                    trackColor = Color.White.copy(alpha = 0.1f)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                        "NETWORK REPUTATION",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                )
                Text(
                        "Complete 2 more tasks for Level 5",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp
                )
            }
            Icon(Icons.Default.KeyboardArrowRight, null, tint = AppYellow)
        }
    }
}

@Composable
fun ProfileSectionTitle(title: String) {
    Text(
            title,
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
            letterSpacing = 1.sp
    )
}

@Composable
fun ProfileMenuSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(
                title,
                color = AppYellow,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg.copy(alpha = 0.8f)),
                border =
                        androidx.compose.foundation.BorderStroke(
                                1.dp,
                                Color.White.copy(alpha = 0.05f)
                        )
        ) { Column { content() } }
    }
}

@Composable
fun ProfileMenuOption(
        icon: ImageVector,
        title: String,
        isDestructive: Boolean = false,
        toggle: Boolean = false,
        initialToggleState: Boolean = false,
        onClick: () -> Unit
) {
    var checked by remember { mutableStateOf(initialToggleState) }
    ListItem(
            headlineContent = {
                Text(
                        title,
                        color = if (isDestructive) Color.Red else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                )
            },
            leadingContent = {
                Icon(
                        icon,
                        null,
                        tint = if (isDestructive) Color.Red else AppYellow,
                        modifier = Modifier.size(18.dp)
                )
            },
            trailingContent = {
                if (toggle) {
                    Switch(
                            checked = checked,
                            onCheckedChange = {
                                checked = it
                                onClick()
                            },
                            colors =
                                    SwitchDefaults.colors(
                                            checkedThumbColor = Color.Black,
                                            checkedTrackColor = AppYellow
                                    )
                    )
                } else if (!isDestructive) {
                    Icon(
                            Icons.Default.ChevronRight,
                            null,
                            tint = Color.White.copy(alpha = 0.1f),
                            modifier = Modifier.size(16.dp)
                    )
                }
            },
            modifier =
                    Modifier.clickable {
                        if (!toggle) onClick()
                        else {
                            checked = !checked
                            onClick()
                        }
                    },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}
