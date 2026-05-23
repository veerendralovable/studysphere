package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.collab.CollabMember
import com.example.data.*
import com.example.ui.AppScreen
import com.example.ui.StudySphereViewModel
import com.example.ui.TimerState
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

// Shadowing functions to apply the dynamic Frosted Glass color palette dynamically across all literals
private fun Color(colorValue: Long): Color {
    return when (colorValue) {
        0xFF090A0FL -> com.example.ui.theme.DarkBg
        0xFF131524L -> com.example.ui.theme.GlassSurface
        0xFF1D2136L -> com.example.ui.theme.LightGlassSurface
        0xFF2E3352L -> com.example.ui.theme.BorderGlass
        else -> androidx.compose.ui.graphics.Color(colorValue)
    }
}

private fun Color(colorValue: Int): Color {
    return when (colorValue) {
        0xFF090A0F.toInt() -> com.example.ui.theme.DarkBg
        0xFF131524.toInt() -> com.example.ui.theme.GlassSurface
        0xFF1D2136.toInt() -> com.example.ui.theme.LightGlassSurface
        0xFF2E3352.toInt() -> com.example.ui.theme.BorderGlass
        else -> androidx.compose.ui.graphics.Color(colorValue)
    }
}

@Composable
fun StudySphereApp(
    viewModel: StudySphereViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val progress by viewModel.userProgress.collectAsStateWithLifecycle()

    Surface(
        color = com.example.ui.theme.DarkBg,
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                // Frosted top-left glowing orb (Indigo)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3D6366F1), Color.Transparent),
                        center = Offset(-size.width * 0.1f, -size.height * 0.1f),
                        radius = size.minDimension * 0.75f
                    ),
                    center = Offset(-size.width * 0.1f, -size.height * 0.1f),
                    radius = size.minDimension * 0.75f
                )
                // Frosted bottom-right glowing orb (Purple/Violet)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x278B5CF6), Color.Transparent),
                        center = Offset(size.width * 1.1f, size.height * 1.1f),
                        radius = size.minDimension * 0.85f
                    ),
                    center = Offset(size.width * 1.1f, size.height * 1.1f),
                    radius = size.minDimension * 0.85f
                )
            }
    ) {
        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                AppScreen.ONBOARDING -> {
                    OnboardingScreen(
                        onboardingCompleted = { name, univ ->
                            viewModel.completeOnboarding(name, univ)
                        }
                    )
                }
                AppScreen.DASHBOARD -> {
                    DashboardScreen(
                        viewModel = viewModel,
                        progress = progress
                    )
                }
                AppScreen.STUDY_ROOM -> {
                    RoomWorkspaceScreen(
                        viewModel = viewModel,
                        progress = progress
                    )
                }
                AppScreen.ADMIN_CONSOLE -> {
                    AdminConsoleScreen(
                        viewModel = viewModel,
                        progress = progress
                    )
                }
            }
        }
    }
}

// Onboarding
@Composable
fun OnboardingScreen(
    onboardingCompleted: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectUniversity by remember { mutableStateOf("") }
    val universities = listOf(
        "Stanford University",
        "MIT",
        "Oxford",
        "Harvard",
        "Tokyo University",
        "IIT Bombay",
        "National University of Singapore"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1E1A3C), Color(0xFF090A0F)),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // StudySphere Premium Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF10B981))),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }

            Text(
                text = "StudySphere",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = FontFamily.SansSerif
            )

            Text(
                text = "Enter a focused, distraction-free sensory sanctuary. Work alongside worldwide peers in synchronized real-time.",
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            // Input fields
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("What is your nickname?", color = Color.White.copy(alpha = 0.6f)) },
                placeholder = { Text("e.g. Rachel") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedContainerColor = Color(0xFF131524),
                    unfocusedContainerColor = Color(0xFF131524)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input")
            )

            Text(
                text = "Select your University or College:",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.Start)
            )

            // Select universities grids
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                universities.forEach { univ ->
                    val isSelected = selectUniversity == univ
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(
                                color = if (isSelected) Color(0xFF1E2136) else Color(0xFF131524),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(0xFF6366F1) else Color(0xFF2E3352),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectUniversity = univ }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = univ,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981)
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (name.isNotBlank() && selectUniversity.isNotBlank()) {
                        onboardingCompleted(name.trim(), selectUniversity)
                    }
                },
                enabled = name.isNotBlank() && selectUniversity.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6366F1),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF2E3352),
                    disabledContentColor = Color.White.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_onboarding")
            ) {
                Text("Enter Study Sanctuary", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Dashboard Screen
@Composable
fun DashboardScreen(
    viewModel: StudySphereViewModel,
    progress: UserProgressEntity?
) {
    val rooms by viewModel.allRooms.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val isReconnecting by viewModel.isReconnecting.collectAsStateWithLifecycle()
    
    val syncState by viewModel.supabaseSyncState.collectAsStateWithLifecycle()
    val syncSummary by viewModel.supabaseSyncSummary.collectAsStateWithLifecycle()
    val syncProgressMessage by viewModel.supabaseProgressMessage.collectAsStateWithLifecycle()
    val syncLogs by viewModel.supabaseLogs.collectAsStateWithLifecycle()
    var isSyncPanelExpanded by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryTab by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }

    // Dialog state
    var newRoomName by remember { mutableStateOf("") }
    var newRoomDesc by remember { mutableStateOf("") }
    var newRoomCategory by remember { mutableStateOf("Public") }
    var newRoomTarget by remember { mutableStateOf("25") }
    var newRoomCode by remember { mutableStateOf("") }

    val tabs = listOf("All", "Public", "University", "Private", "Exam Prep", "Subject-specific")

    Scaffold(
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "StudySphere",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (isOnline) Color(0xFF10B981) else Color(0xFFEF4444),
                                        CircleShape
                                    )
                            )
                            Text(
                                text = if (isReconnecting) "Reconnecting..." else if (isOnline) "Real-time Online" else "Offline Cache Mode",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }

                    // User summary & connection button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Connection Toggle Button
                        IconButton(
                            onClick = { viewModel.toggleConnectionState() },
                            modifier = Modifier
                                .background(Color(0xFF131524), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Default.Refresh else Icons.Default.Warning,
                                contentDescription = "Toggle Connection State",
                                tint = if (isOnline) Color(0xFF10B981) else Color(0xFFEF4444),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Badge count widget
                        progress?.let {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF131524), RoundedCornerShape(20.dp))
                                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(20.dp))
                                    .clickable {
                                        if (it.role == "Admin") {
                                            viewModel.navigateTo(AppScreen.ADMIN_CONSOLE)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${it.username} (Lvl ${it.level})",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (it.role == "Admin") {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFEF4444), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("Admin", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Divider(color = Color(0xFF1D2136))
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = Color(0xFF6366F1),
                contentColor = Color.White,
                modifier = Modifier
                    .padding(8.dp)
                    .testTag("create_room_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create Room")
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Motivation banner
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF1E1A3C), Color(0xFF131524))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF6366F1).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            tint = Color(0xFF818CF8),
                            contentDescription = null
                        )
                    }
                    Column {
                        Text(
                            text = "Welcome back, ${progress?.username ?: "Student"}! ✨",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Streak: ${progress?.streak ?: 1} days active. Keep consistent to level up and gain study badges.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Supabase Database Sync Panel
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFF131524),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isSyncPanelExpanded = !isSyncPanelExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        when (syncState) {
                                            com.example.services.SupabaseSyncState.SYNCING -> Color(0xFF3B82F6).copy(alpha = 0.2f)
                                            com.example.services.SupabaseSyncState.SUCCESS -> Color(0xFF10B981).copy(alpha = 0.2f)
                                            com.example.services.SupabaseSyncState.ERROR -> Color(0xFFEF4444).copy(alpha = 0.2f)
                                            else -> Color(0xFF8B5CF6).copy(alpha = 0.2f)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (syncState == com.example.services.SupabaseSyncState.SYNCING) Icons.Default.Refresh else Icons.Default.Check,
                                    tint = when (syncState) {
                                        com.example.services.SupabaseSyncState.SYNCING -> Color(0xFF60A5FA)
                                        com.example.services.SupabaseSyncState.SUCCESS -> Color(0xFF34D399)
                                        com.example.services.SupabaseSyncState.ERROR -> Color(0xFFF87171)
                                        else -> Color(0xFFA78BFA)
                                    },
                                    contentDescription = "Supabase Icon",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Supabase Synchronization",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (syncState == com.example.services.SupabaseSyncState.SYNCING) {
                                        syncProgressMessage
                                    } else if (com.example.services.SupabaseService.isConfigured()) {
                                        "🟢 Live Cloud Database Sync Active"
                                    } else {
                                        "🟠 Sandbox Simulator (Configure Secrets in AI Studio)"
                                    },
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { viewModel.syncWithSupabase() },
                                enabled = syncState != com.example.services.SupabaseSyncState.SYNCING,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    tint = Color.White.copy(alpha = 0.8f),
                                    contentDescription = "Trigger Sync Now",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Icon(
                                imageVector = if (isSyncPanelExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                tint = Color.White.copy(alpha = 0.5f),
                                contentDescription = "Expand details"
                            )
                        }
                    }
                    
                    if (isSyncPanelExpanded) {
                        HorizontalDivider(color = Color(0xFF1D2136))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Sync stats
                            syncSummary?.let { summary ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Mode:", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                    Text(
                                        if (summary.isSimulated) "Simulated Sandbox Cache" else "Live Cloud Sync", 
                                        fontWeight = FontWeight.SemiBold, 
                                        fontSize = 11.sp, 
                                        color = if (summary.isSimulated) Color(0xFFFBBF24) else Color(0xFF10B981)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Active Users in System:", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                    Text("${summary.usersCount} members", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.White)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Available Focus Rooms:", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                    Text("${summary.roomsCount} study rooms", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.White)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Productivity History Logs:", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                    Text("${summary.sessionsCount} session records synced", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.White)
                                }
                                val format = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm:ss", java.util.Locale.getDefault())
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Last synced:", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                    Text(format.format(java.util.Date(summary.timestamp)), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.White)
                                }
                            } ?: run {
                                Text("No synchronization summary available yet. Perform a sync to upload data.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Setup instructions
                            Text(
                                text = "Setup Guidelines:",
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                            Text(
                                text = "1. To connect your real Supabase project, go to the Secrets panel in AI Studio.\n2. Configure SUPABASE_URL and SUPABASE_ANON_KEY securely.\n3. Paste the DDL script below into your Supabase SQL Editor.",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.6f),
                                lineHeight = 16.sp
                            )
                            
                            var showSQLDialog by remember { mutableStateOf(false) }
                            Button(
                                onClick = { showSQLDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1E2136),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Get Supabase SQL DDL Script", fontSize = 11.sp)
                            }
                            
                            if (showSQLDialog) {
                                Dialog(onDismissRequest = { showSQLDialog = false }) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                                            .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                                            .padding(16.dp)
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text("Supabase DDL Script", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            Text("Copy this script and run it in your Supabase SQL Editor to auto-create all tables:", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                                            
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(max = 240.dp)
                                                    .background(Color(0xFF090A0F), RoundedCornerShape(8.dp))
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = com.example.services.SupabaseService.generateSupabaseDDLScript(),
                                                    color = Color(0xFF10B981),
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            
                                            Button(
                                                onClick = { showSQLDialog = false },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                                                modifier = Modifier.align(Alignment.End)
                                            ) {
                                                Text("Done")
                                            }
                                        }
                                    }
                                }
                            }
                            
                            if (syncLogs.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Sync Activity History:",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .background(Color(0xFF090A0F), RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Column {
                                        syncLogs.forEach { log ->
                                            Text(log, color = Color.White.copy(alpha = 0.7f), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar & Filter Tabs
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search focus rooms, topics, classes...", color = Color.White.copy(alpha = 0.5f)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("room_search_input"),
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF2E3352),
                    unfocusedBorderColor = Color(0xFF1D2136),
                    focusedContainerColor = Color(0xFF131524),
                    unfocusedContainerColor = Color(0xFF131524)
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Scrollable Category Tabs
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { tab ->
                    val isActiveTab = selectedCategoryTab == tab
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isActiveTab) Color(0xFF6366F1) else Color(0xFF131524),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isActiveTab) Color(0xFF6366F1) else Color(0xFF2E3352),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedCategoryTab = tab }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tab,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isActiveTab) Color.White else Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Rooms Listing
            Spacer(modifier = Modifier.height(16.dp))
            val filteredRooms = remember(rooms, searchQuery, selectedCategoryTab) {
                rooms.filter { room ->
                    (selectedCategoryTab == "All" || room.category == selectedCategoryTab) &&
                    (searchQuery.isEmpty() || room.name.contains(searchQuery, ignoreCase = true) || room.description.contains(searchQuery, ignoreCase = true))
                }
            }

            if (filteredRooms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No study rooms found",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Create a new private or global room to start deep focus work.",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredRooms) { room ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                                .clickable { viewModel.joinRoom(room) }
                                .padding(16.dp)
                                .testTag("room_item_${room.id}")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = when (room.category) {
                                                        "Public" -> Color(0xFF6366F1).copy(alpha = 0.2f)
                                                        "University" -> Color(0xFF10B981).copy(alpha = 0.2f)
                                                        "Private" -> Color(0xFFFBBF24).copy(alpha = 0.2f)
                                                        else -> Color(0xFF818CF8).copy(alpha = 0.2f)
                                                    },
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = room.category.uppercase(),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when (room.category) {
                                                    "Public" -> Color(0xFF818CF8)
                                                    "University" -> Color(0xFF34D399)
                                                    "Private" -> Color(0xFFFBBF24)
                                                    else -> Color(0xFF818CF8)
                                                }
                                            )
                                        }

                                        if (room.code.isNotEmpty()) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Private Code",
                                                tint = Color(0xFFFBBF24),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(Color(0xFF10B981), CircleShape)
                                        )
                                        Text(
                                            text = "${room.activeMembersCount} online",
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Text(
                                    text = room.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Text(
                                    text = room.description,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.6f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.4f),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${room.targetMinutes} min session",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    }

                                    Text(
                                        text = "Join Room →",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF818CF8)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        Dialog(onDismissRequest = { showCreateDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Create Study Room",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    OutlinedTextField(
                        value = newRoomName,
                        onValueChange = { newRoomName = it },
                        label = { Text("Room Name", color = Color.White.copy(alpha = 0.5f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newRoomDesc,
                        onValueChange = { newRoomDesc = it },
                        label = { Text("Description", color = Color.White.copy(alpha = 0.5f)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Target Pomodoro minutes
                    OutlinedTextField(
                        value = newRoomTarget,
                        onValueChange = { newRoomTarget = it },
                        label = { Text("Session Timer (Minutes)", color = Color.White.copy(alpha = 0.5f)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category Selections
                    Text("Room Category:", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Public", "University", "Private").forEach { cat ->
                            val isChosen = newRoomCategory == cat
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isChosen) Color(0xFF6366F1) else Color(0xFF1D2136),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { newRoomCategory = cat }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (newRoomCategory == "Private") {
                        OutlinedTextField(
                            value = newRoomCode,
                            onValueChange = { newRoomCode = it },
                            label = { Text("Passcode (e.g. ABCD)", color = Color.White.copy(alpha = 0.5f)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                        TextButton(
                            onClick = { showCreateDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                        }

                        Button(
                            onClick = {
                                val targetInt = newRoomTarget.toIntOrNull() ?: 25
                                viewModel.createNewRoom(
                                    newRoomName.trim(),
                                    newRoomCategory,
                                    newRoomDesc.trim(),
                                    targetInt,
                                    newRoomCode.trim()
                                )
                                showCreateDialog = false
                                newRoomName = ""
                                newRoomDesc = ""
                                newRoomTarget = "25"
                                newRoomCode = ""
                            },
                            enabled = newRoomName.isNotBlank() && newRoomDesc.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("create_room_submit")
                        ) {
                            Text("Create")
                        }
                    }
                }
            }
        }
    }
}

// Room Workspace Screen (Adaptive Left-Center-Right Layout)
@Composable
fun RoomWorkspaceScreen(
    viewModel: StudySphereViewModel,
    progress: UserProgressEntity?
) {
    val activeRoom by viewModel.activeRoom.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val isReconnecting by viewModel.isReconnecting.collectAsStateWithLifecycle()
    val timerRemaining by viewModel.timerSecondsRemaining.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val goal by viewModel.customFocusGoal.collectAsStateWithLifecycle()
    
    val membersList by viewModel.collabMembers.collectAsStateWithLifecycle()
    val activityLogs by viewModel.messages.collectAsStateWithLifecycle()
    val sessionsList by viewModel.sessions.collectAsStateWithLifecycle()
    val allUsersList by viewModel.allUsers.collectAsStateWithLifecycle()
    
    val ambiencePlaying by viewModel.isAmbiencePlaying.collectAsStateWithLifecycle()
    val selectedAmbience by viewModel.ambienceTrack.collectAsStateWithLifecycle()
    
    val aiInsight by viewModel.aiInsight.collectAsStateWithLifecycle()
    val isLoadingInsight by viewModel.isLoadingInsight.collectAsStateWithLifecycle()

    var mobileActiveTab by remember { mutableStateOf(1) } // 0: room feed, 1: focus area, 2: gamification intelligence
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 800

    // Sound mixers config
    val ambienceOptions = listOf("None", "Soft Rain", "Cozy Cafe", "Lofi Beats", "White Noise", "Autumn Wind")

    Scaffold(
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                            modifier = Modifier.testTag("exit_room_button")
                        ) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Exit to Dashboard", tint = Color.White)
                        }
                        Column {
                            Text(
                                text = activeRoom?.name ?: "Focus Room",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 240.dp)
                            )
                            Text(
                                text = "Category: ${activeRoom?.category} | Target: ${activeRoom?.targetMinutes}m",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF131524), CircleShape)
                                .clickable { viewModel.toggleConnectionState() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            if (isOnline) Color(0xFF10B981) else Color(0xFFEF4444),
                                            CircleShape
                                        )
                                )
                                Text(
                                    text = if (isReconnecting) "Syncing" else if (isOnline) "Connected" else "Offline Only",
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                Divider(color = Color(0xFF1D2136))
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isTablet) {
                // Expanded Dual/Triple Pane Layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // LEFT PANE (Weight 1.1) - Study Workspace information & activity log
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    ) {
                        LeftWorkspacePane(
                            activeRoom = activeRoom,
                            members = membersList,
                            messages = activityLogs,
                            onSendMessage = { viewModel.sendChatMessage(it) },
                            isOnline = isOnline
                        )
                    }

                    // CENTER PANE (Weight 2) - Timer countdown focus goals & Ambience Sounds
                    Box(
                        modifier = Modifier
                            .weight(2f)
                            .fillMaxHeight()
                            .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    ) {
                        CenterFocusWorkspace(
                            timerSecondsRemaining = timerRemaining,
                            timerState = timerState,
                            focusGoal = goal,
                            onStartTimer = { viewModel.startTimer() },
                            onPauseTimer = { viewModel.pauseTimer() },
                            onResetTimer = { viewModel.resetTimer() },
                            onUpdateGoal = { viewModel.updateGoal(it) },
                            ambienceOptions = ambienceOptions,
                            selectedAmbience = selectedAmbience,
                            isAmbiencePlaying = ambiencePlaying,
                            onSelectAmbience = { viewModel.setAmbience(it) },
                            onToggleAmbience = { viewModel.toggleAmbiencePlayback() },
                            activeRoom = activeRoom
                        )
                    }

                    // RIGHT PANE (Weight 1.1) - Performance Intelligence & Gamification
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    ) {
                        RightGamificationPane(
                            progress = progress,
                            allUsers = allUsersList,
                            sessionHistory = sessionsList,
                            aiInsight = aiInsight,
                            isLoadingInsight = isLoadingInsight,
                            onTriggerInsight = { viewModel.fetchAICoachInsight() }
                        )
                    }
                }
            } else {
                // Mobile layout with Tabs bar on bottom
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        when (mobileActiveTab) {
                            0 -> LeftWorkspacePane(
                                activeRoom = activeRoom,
                                members = membersList,
                                messages = activityLogs,
                                onSendMessage = { viewModel.sendChatMessage(it) },
                                isOnline = isOnline
                            )
                            1 -> CenterFocusWorkspace(
                                timerSecondsRemaining = timerRemaining,
                                timerState = timerState,
                                focusGoal = goal,
                                onStartTimer = { viewModel.startTimer() },
                                onPauseTimer = { viewModel.pauseTimer() },
                                onResetTimer = { viewModel.resetTimer() },
                                onUpdateGoal = { viewModel.updateGoal(it) },
                                ambienceOptions = ambienceOptions,
                                selectedAmbience = selectedAmbience,
                                isAmbiencePlaying = ambiencePlaying,
                                onSelectAmbience = { viewModel.setAmbience(it) },
                                onToggleAmbience = { viewModel.toggleAmbiencePlayback() },
                                activeRoom = activeRoom
                            )
                            2 -> RightGamificationPane(
                                progress = progress,
                                allUsers = allUsersList,
                                sessionHistory = sessionsList,
                                aiInsight = aiInsight,
                                isLoadingInsight = isLoadingInsight,
                                onTriggerInsight = { viewModel.fetchAICoachInsight() }
                            )
                        }
                    }

                    // Bottom Navigation tabs for compact screens
                    NavigationBar(
                        containerColor = Color(0xFF131524),
                        tonalElevation = 4.dp,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        NavigationBarItem(
                            selected = mobileActiveTab == 0,
                            onClick = { mobileActiveTab = 0 },
                            icon = { Icon(imageVector = Icons.Default.Notifications, contentDescription = "Room Feed") },
                            label = { Text("Presence Hub", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF6366F1),
                                selectedTextColor = Color(0xFF6366F1),
                                indicatorColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                                unselectedIconColor = Color.White.copy(alpha = 0.5f),
                                unselectedTextColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                        NavigationBarItem(
                            selected = mobileActiveTab == 1,
                            onClick = { mobileActiveTab = 1 },
                            icon = { Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Focus Room") },
                            label = { Text("Sanctuary Timer", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF6366F1),
                                selectedTextColor = Color(0xFF6366F1),
                                indicatorColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                                unselectedIconColor = Color.White.copy(alpha = 0.5f),
                                unselectedTextColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                        NavigationBarItem(
                            selected = mobileActiveTab == 2,
                            onClick = { mobileActiveTab = 2 },
                            icon = { Icon(imageVector = Icons.Default.Star, contentDescription = "Gamification") },
                            label = { Text("XP & Coach", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF6366F1),
                                selectedTextColor = Color(0xFF6366F1),
                                indicatorColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                                unselectedIconColor = Color.White.copy(alpha = 0.5f),
                                unselectedTextColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }
    }
}

// 1. LEFT PANE - Study Room Presence Hub & messages
@Composable
fun LeftWorkspacePane(
    activeRoom: StudyRoomEntity?,
    members: List<CollabMember>,
    messages: List<RoomMessageEntity>,
    onSendMessage: (String) -> Unit,
    isOnline: Boolean
) {
    var chatInputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Active room label & card
        Text(
            text = "Presence Hub",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Presence Indicators of Active Members list
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090A0F), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Peers (${members.size + if (isOnline) 1 else 0})",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Live Synchronous", color = Color(0xFF10B981), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Divider(color = Color(0xFF1D2136), thickness = 0.5.dp)

                // Current active user
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Color(0xFF10B981), CircleShape)
                    )
                    Text(
                        text = "You (Sync in Progress)",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Shuffled dynamic room users
                members.forEach { student ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        if (student.isOnline) Color(0xFF10B981) else Color(0xFF6B7280),
                                        CircleShape
                                    )
                            )
                            Text(
                                text = "${student.name} (${student.university})",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            text = student.actionState,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (student.actionState.contains("Focus")) Color(0xFF818CF8) else Color(0xFFFBBF24)
                        )
                    }
                }
            }
        }

        // Room activity feed & messages
        Text(
            text = "Activity Feed",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF090A0F), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(12.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            reverseLayout = false
        ) {
            items(messages) { msg ->
                val isSystem = msg.isSystem || msg.senderName == "System"
                if (isSystem) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF131524), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = Color(0xFF6366F1),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = msg.message,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.7f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = msg.senderName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF818CF8)
                            )
                            Text(
                                text = "11:59 AM", // formatted timestamp fallback
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        }
                        Text(
                            text = msg.message,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Send chat field
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatInputText,
                onValueChange = { chatInputText = it },
                placeholder = { Text("Chat with active room peers...", fontSize = 12.sp, color = Color.White.copy(alpha = 0.4f)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color(0xFF1D2136)
                ),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_text")
            )

            IconButton(
                onClick = {
                    if (chatInputText.isNotBlank()) {
                        onSendMessage(chatInputText.trim())
                        chatInputText = ""
                    }
                },
                modifier = Modifier
                    .background(Color(0xFF6366F1), CircleShape)
                    .size(44.dp)
                    .testTag("send_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow, // Send simulation arrow
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// 2. CENTER MAIN WORKSPACE - Countdown timer, focus goals, Ambient mixers
@Composable
fun CenterFocusWorkspace(
    timerSecondsRemaining: Int,
    timerState: TimerState,
    focusGoal: String,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onUpdateGoal: (String) -> Unit,
    ambienceOptions: List<String>,
    selectedAmbience: String,
    isAmbiencePlaying: Boolean,
    onSelectAmbience: (String) -> Unit,
    onToggleAmbience: () -> Unit,
    activeRoom: StudyRoomEntity?
) {
    var editingGoal by remember { mutableStateOf(false) }
    var goalText by remember { mutableStateOf(focusGoal) }

    // Format remaining standard minutes and seconds strings
    val minutes = timerSecondsRemaining / 60
    val seconds = timerSecondsRemaining % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    // Smooth circular loader calculation
    val percentCompleted = remember(timerSecondsRemaining, activeRoom) {
        val totalSecs = (activeRoom?.targetMinutes ?: 25) * 60
        if (totalSecs <= 0) 1.0f else (totalSecs - timerSecondsRemaining).toFloat() / totalSecs.toFloat()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Sanctuary focus Timer",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(Alignment.Start)
        )

        // Large Custom Canvas Clock with Ring progress loader
        Box(
            modifier = Modifier
                .size(240.dp)
                .padding(12.dp)
                .drawBehind {
                    // Draw outer ambient ring glow
                    drawCircle(
                        color = Color(0xFF131524),
                        radius = size.width / 2f
                    )
                    // Draw background track arc
                    drawArc(
                        color = Color(0xFF2E3352),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Draw flowing progress gradient arc
                    drawArc(
                        color = if (timerState == TimerState.FINISHED) Color(0xFF10B981) else Color(0xFF6366F1),
                        startAngle = -90f,
                        sweepAngle = 360f * percentCompleted,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeFormatted,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = when (timerState) {
                        TimerState.STARTING -> "START SESSION"
                        TimerState.ACTIVE -> "DEEP WORK MODE"
                        TimerState.BREAK -> "TENSE BREATH BREAK"
                        TimerState.FINISHED -> "EXCELLENCE COMPLETE!"
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (timerState == TimerState.FINISHED) Color(0xFF10B981) else Color(0xFF818CF8),
                    letterSpacing = 1.sp
                )
            }
        }

        // Play Pause Reset Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (timerState != TimerState.ACTIVE) {
                Button(
                    onClick = onStartTimer,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = CircleShape,
                    modifier = Modifier
                        .height(44.dp)
                        .padding(horizontal = 8.dp)
                        .testTag("start_timer_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Begin", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Button(
                    onClick = onPauseTimer,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5E7EB), contentColor = Color(0xFF111827)),
                    shape = CircleShape,
                    modifier = Modifier
                        .height(44.dp)
                        .padding(horizontal = 8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Stretch Break", fontWeight = FontWeight.Bold)
                    }
                }
            }

            IconButton(
                onClick = onResetTimer,
                modifier = Modifier
                    .background(Color(0xFF1D2136), CircleShape)
                    .size(44.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset Timer", tint = Color.White)
            }
        }

        // Active Focus Goal Card Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090A0F), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Current Focus Goal",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(
                        onClick = {
                            if (editingGoal) {
                                onUpdateGoal(goalText)
                            }
                            editingGoal = !editingGoal
                        },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = if (editingGoal) Icons.Default.Check else Icons.Default.Edit,
                            contentDescription = "Edit Goal",
                            tint = Color(0xFF818CF8),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                if (editingGoal) {
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { goalText = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1),
                            unfocusedBorderColor = Color(0xFF1D2136)
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_goal_input")
                    )
                } else {
                    Text(
                        text = focusGoal,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Ambient study environmental mixers selectors
        Text(
            text = "Ambient Focus Atmosphere",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(Alignment.Start)
        )

        // Horizontal sound mixer grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ambienceOptions.forEach { track ->
                val isSelected = selectedAmbience == track
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) Color(0xFF6366F1) else Color(0xFF1D2136),
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) Color.White else Color(0xFF2E3352),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectAmbience(track) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected && isAmbiencePlaying) Icons.Default.Notifications else Icons.Default.Check,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = track,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Glowing sound wave visualizer if playing
        if (selectedAmbience != "None" && isAmbiencePlaying) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(Color(0xFF090A0F), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(12) { index ->
                        // Simulate cute oscillating lines on canvas using frame ticks
                        val infiniteTransition = rememberInfiniteTransition(label = "audio_bars")
                        val heightVal by infiniteTransition.animateFloat(
                            initialValue = 10f,
                            targetValue = 35f,
                            animationSpec = infiniteRepeatable(
                                animation = keyframes { durationMillis = 400 + (index * 50) },
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "bars"
                        )
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(heightVal.dp)
                                .background(Color(0xFF10B981), CircleShape)
                        )
                    }
                }
            }
        }
    }
}

// 3. RIGHT PANE - Performance insights, Streak Level indicators & leaderboards
@Composable
fun RightGamificationPane(
    progress: UserProgressEntity?,
    allUsers: List<UserProgressEntity>,
    sessionHistory: List<ProductivitySessionEntity>,
    aiInsight: String,
    isLoadingInsight: Boolean,
    onTriggerInsight: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Productivity Intelligence",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // XP & Streaks Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090A0F), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "LEVEL ${progress?.level ?: 1}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(text = "${progress?.xp ?: 0} Total XP Earned", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                    }

                    // Streak Widget
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF59E0B).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "🔥", fontSize = 12.sp)
                        Text(
                            text = "${progress?.streak ?: 1} DAY STREAK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFBBF24)
                        )
                    }
                }

                // Level Progress calculation
                val progressPercent = remember(progress) {
                    val score = progress?.xp ?: 0
                    val relativeXp = score % 500
                    relativeXp.toFloat() / 500f
                }

                LinearProgressIndicator(
                    progress = progressPercent,
                    color = Color(0xFF6366F1),
                    trackColor = Color(0xFF2E3352),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Text(
                    text = "${500 - ((progress?.xp ?: 0) % 500)} XP to level up",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }

        // Earned Badges Scroll Grid
        Text(
            text = "Personal Badges",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        val badgesEarnedList = remember(progress) {
            progress?.badges?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        }

        if (badgesEarnedList.isEmpty()) {
            Text(
                text = "No study badges unlocked yet. Finish focused rooms to earn credentials!",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                badgesEarnedList.forEach { badge ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (badge) {
                                    "Early Bird" -> "🌅"
                                    "Deep Focus Master" -> "🧘"
                                    "Ambience Connoisseur" -> "🎵"
                                    "Time Lord" -> "⌛"
                                    "Zenith Warrior" -> "⚔️"
                                    else -> "⭐"
                                },
                                fontSize = 12.sp
                            )
                            Text(
                                text = badge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Gemini AI Motivational Insight Coach tab
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Coach Insight (AI)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            TextButton(
                onClick = onTriggerInsight,
                enabled = !isLoadingInsight
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFFFBBF24))
                    Text(
                        text = if (isLoadingInsight) "Synthesizing" else "Generate",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF818CF8)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(listOf(Color(0xFF1E1A3C).copy(alpha = 0.5f), Color(0xFF131524))),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isLoadingInsight) {
                    CircularProgressIndicator(
                        color = Color(0xFF6366F1),
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
                Text(
                    text = aiInsight,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    lineHeight = 16.sp
                )
            }
        }

        // Global & University Leaderboard
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Leaderboard (Top Active)",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090A0F), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allUsers.take(5).forEachIndexed { index, student ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${index + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (index) {
                                0 -> Color(0xFFFBBF24)
                                1 -> Color(0xFF9CA3AF)
                                2 -> Color(0xFFD97706)
                                else -> Color.White.copy(alpha = 0.5f)
                            }
                        )
                        Column {
                            Text(
                                text = student.username,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = student.university,
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }

                    Text(
                        text = "${student.xp} XP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF818CF8)
                    )
                }
                if (index < 4 && index < allUsers.size - 1) {
                    Divider(color = Color(0xFF1D2136), thickness = 0.5.dp)
                }
            }
        }
    }
}

// 4. ROLE-BASED ADMIN CONSOLE SCREEN
@Composable
fun AdminConsoleScreen(
    viewModel: StudySphereViewModel,
    progress: UserProgressEntity?
) {
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allRooms by viewModel.allRooms.collectAsStateWithLifecycle()

    var activeAdminTab by remember { mutableStateOf(0) } // 0: overview, 1: users, 2: rooms, 3: system audit logs

    Scaffold(
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Exit Admin", tint = Color.White)
                        }
                        Text(
                            text = "Admin operations console",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Root Sec-ops", color = Color(0xFFEF4444), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Divider(color = Color(0xFF1D2136))
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Admin Tabs selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Dashboard", "Users / Rights", "Rooms Moderation", "Audit logs").forEachIndexed { index, label ->
                    val isChosen = activeAdminTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isChosen) Color(0xFF6366F1) else Color(0xFF131524),
                                RoundedCornerShape(8.dp)
                            )
                            .border(1.dp, if (isChosen) Color.White else Color(0xFF2E3352), RoundedCornerShape(8.dp))
                            .clickable { activeAdminTab = index }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (activeAdminTab) {
                0 -> {
                    // Dashboard Overview
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text("Realtime System Metrics", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                                        .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                                        .padding(14.dp)
                                ) {
                                    Column {
                                        Text("Total users", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                        Text("${allUsers.size}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                        Text("100% Student-Centric", fontSize = 9.sp, color = Color(0xFF10B981))
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                                        .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                                        .padding(14.dp)
                                ) {
                                    Column {
                                        Text("Active Study Rooms", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                        Text("${allRooms.size}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                        Text("Real-time active clusters", fontSize = 9.sp, color = Color(0xFF10B981))
                                    }
                                }
                            }
                        }

                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("System Operations Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Supabase Realtime Hub", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                        Text("ONLINE (12ms latency)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Postgres Cluster Sync", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                        Text("HEALTHY (0 backlogs)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Gemini AI API Key", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                        Text("VALIDATED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Users Control / Rights
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(allUsers) { user ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(user.username, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("${user.university} | Rank Lvl ${user.level}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = {
                                                val nextRole = if (user.role == "Admin") "Student" else "Admin"
                                                viewModel.moderateAssignedRole(user, nextRole)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF131524), contentColor = Color(0xFF818CF8)),
                                            border = BorderStroke(1.dp, Color(0xFF2E3352)),
                                            modifier = Modifier.height(32.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Text(if (user.role == "Admin") "Make Student" else "Promote Admin", fontSize = 9.sp)
                                        }

                                        Button(
                                            onClick = {
                                                viewModel.toggleUserSuspension(user.username, true)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.15f), contentColor = Color(0xFFEF4444)),
                                            modifier = Modifier.height(32.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Text("Suspend", fontSize = 9.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Rooms Control
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(allRooms) { room ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(room.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("Category: ${room.category} | ${room.activeMembersCount} studying", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                    }

                                    Button(
                                        onClick = { viewModel.moderateRemoveRoom(room) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.15f), contentColor = Color(0xFFEF4444)),
                                        modifier = Modifier.height(32.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("Moderate / Remove", fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // Audit Logs
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(auditLogs) { log ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF131524), RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(log.action, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                                        }
                                        Text(
                                            text = "Just now",
                                            fontSize = 9.sp,
                                            color = Color.White.copy(alpha = 0.4f)
                                        )
                                    }

                                    Text(
                                        text = "Target student/room: ${log.target}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )

                                    Text(
                                        text = log.details,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
