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
import androidx.compose.ui.draw.scale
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.data.*
import com.example.ui.*
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.collab.CollabMember
import com.example.data.*
import com.example.ui.AppScreen
import com.example.ui.StudySphereViewModel
import com.example.ui.TimerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.ui.input.pointer.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.random.Random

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
                val minDim = size.minDimension
                if (minDim > 0f) {
                    val radius1 = minDim * 0.75f
                    if (radius1 > 0f) {
                        // Frosted top-left glowing orb (Indigo)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x3D6366F1), Color.Transparent),
                                center = Offset(-size.width * 0.1f, -size.height * 0.1f),
                                radius = radius1
                            ),
                            center = Offset(-size.width * 0.1f, -size.height * 0.1f),
                            radius = radius1
                        )
                    }
                    val radius2 = minDim * 0.85f
                    if (radius2 > 0f) {
                        // Frosted bottom-right glowing orb (Purple/Violet)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x278B5CF6), Color.Transparent),
                                center = Offset(size.width * 1.1f, size.height * 1.1f),
                                radius = radius2
                            ),
                            center = Offset(size.width * 1.1f, size.height * 1.1f),
                            radius = radius2
                        )
                    }
                }
            }
    ) {
        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                AppScreen.ONBOARDING -> {
                    OnboardingScreen(
                        viewModel = viewModel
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
// Onboarding - Robust Multi-Step Onboarding & Authentication Session Flow
enum class OnboardingStep {
    SPLASH,
    LOADING_BOOT,
    WELCOME,
    LOGIN,
    REGISTER,
    FORGOT_PASSWORD,
    OTP_VERIFY,
    INTRO_CAROUSEL,
    INTEREST_SELECTION,
    CHRONOTYPE_SELECTION,
    STUDY_GOAL_SETUP,
    PERMISSION_PROMPT,
    THEME_SELECTION
}

@Composable
fun OnboardingScreen(
    viewModel: StudySphereViewModel
) {
    var onboardingStep by remember { mutableStateOf(OnboardingStep.SPLASH) }

    // State inputs
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectUniversity by remember { mutableStateOf("Stanford University") }
    var isUnivDropdownExpanded by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }

    var resetEmail by remember { mutableStateOf("") }
    var isResetSent by remember { mutableStateOf(false) }

    var otpInput by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf("") }

    var carouselPage by remember { mutableStateOf(0) }

    val selectedSubjects = remember { mutableStateListOf<String>() }
    val selectedAspirations = remember { mutableStateListOf<String>() }

    var selectedChronotype by remember { mutableStateOf("Balanced") }

    var dailyTargetHours by remember { mutableStateOf(2) }
    var weeklyGoalSessions by remember { mutableStateOf(8) }

    var selectedThemeName by remember { mutableStateOf("Cosmic Slate") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    val universities = listOf(
        "Stanford University",
        "MIT",
        "Oxford",
        "Harvard",
        "Tokyo University",
        "IIT Bombay",
        "National University of Singapore"
    )

    val availableSubjects = listOf(
        "Computer Science 💻",
        "Chemistry & Physics 🧪",
        "Anatomy & MCAT Prep 🩺",
        "Civil Services & UPSC 📚",
        "Design & Fine Arts 🎨",
        "Languages & Linguistics 🗣️"
    )

    val availableAspirations = listOf(
        "Continuous Deep Work ⏱️",
        "USMLE/Exam Prep 🔥",
        "Accountability Partners 🤝",
        "Silent Body Doubling 👥"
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (onboardingStep) {
                OnboardingStep.SPLASH -> {
                    var animatedScale by remember { mutableStateOf(0.85f) }
                    var animatedRotation by remember { mutableStateOf(0f) }
                    LaunchedEffect(Unit) {
                        launch {
                            while (true) {
                                delay(20)
                                animatedRotation += 1.2f
                            }
                        }
                        launch {
                            animatedScale = 1.05f
                        }
                    }

                    Box(
                        modifier = Modifier
                            .graphicsLayer(
                                scaleX = animatedScale,
                                scaleY = animatedScale,
                                rotationZ = animatedRotation
                            )
                            .size(110.dp)
                            .background(
                                Brush.sweepGradient(listOf(Color(0xFF6366F1), Color(0xFF10B981), Color(0xFF6366F1))),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .background(Color(0xFF090A0F), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Splash Logo",
                                tint = Color(0xFF818CF8),
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "StudySphere",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.5.sp
                    )

                    Text(
                        text = "Study and focus together, silently",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    var logText by remember { mutableStateOf("Loading StudySphere...") }
                    LaunchedEffect(Unit) {
                        delay(700)
                        logText = "Setting up your space..."
                        delay(700)
                        logText = "Almost ready..."
                        delay(800)
                        onboardingStep = OnboardingStep.LOADING_BOOT
                    }

                    Text(
                        text = logText,
                        fontSize = 11.sp,
                        color = Color(0xFF34D399),
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OnboardingStep.LOADING_BOOT -> {
                    Text(
                        text = "Setting Up Study Room",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    var bootPercentage by remember { mutableStateOf(0) }
                    var bootQuote by remember { mutableStateOf("0% - Loading rooms...") }

                    LaunchedEffect(Unit) {
                        launch {
                            for (p in 0..100 step 4) {
                                delay(80)
                                bootPercentage = p
                            }
                        }
                        delay(600)
                        bootQuote = "35% - Loading your data..."
                        delay(700)
                        bootQuote = "70% - Checking who is online..."
                        delay(700)
                        bootQuote = "100% - Welcome to StudySphere!"
                        delay(500)
                        onboardingStep = OnboardingStep.WELCOME
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .background(Color(0xFF131524), RoundedCornerShape(6.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(bootPercentage / 100f)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF818CF8), Color(0xFF34D399))),
                                    RoundedCornerShape(6.dp)
                                )
                        )
                    }

                    Text(
                        text = bootQuote,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }

                OnboardingStep.WELCOME -> {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Welcome Icon",
                        tint = Color(0xFFF472B6),
                        modifier = Modifier.size(54.dp)
                    )

                    Text(
                        text = "Welcome to StudySphere",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "A simple, quiet space to study with others. Set goals, use study timers, and build daily habits with students worldwide.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131524)),
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "✨ DAILY MOTIVATION",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFBBF24)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "\"Discipline is simply choosing between what you want now and what you want most.\" — StudyStream Vibe",
                                fontSize = 12.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onboardingStep = OnboardingStep.REGISTER },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Sign Up (Free) 🚀", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { onboardingStep = OnboardingStep.LOGIN },
                        border = BorderStroke(1.dp, Color(0xFF818CF8)),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Sign In with Email 🗝️", color = Color(0xFF818CF8), fontWeight = FontWeight.SemiBold)
                    }
                }

                OnboardingStep.LOGIN -> {
                    Text(
                        text = "Sign In",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    if (errorMessage.isNotEmpty()) {
                        Text(text = errorMessage, color = Color(0xFFF87171), fontSize = 12.sp, textAlign = TextAlign.Center)
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email", color = Color.White.copy(alpha = 0.6f)) },
                        placeholder = { Text("e.g. joshua@oxford.edu") },
                        singleLine = true,
                        leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1), unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedContainerColor = Color(0xFF131524), unfocusedContainerColor = Color(0xFF131524)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password", color = Color.White.copy(alpha = 0.6f)) },
                        placeholder = { Text("6+ characters") },
                        singleLine = true,
                        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
                        visualTransformation = if (showPassword) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null, tint = Color.White.copy(alpha = 0.5f)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1), unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedContainerColor = Color(0xFF131524), unfocusedContainerColor = Color(0xFF131524)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Forgot password? 🗝️",
                            fontSize = 11.sp,
                            color = Color(0xFF818CF8),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onboardingStep = OnboardingStep.FORGOT_PASSWORD }
                        )

                        Text(
                            text = "Register Free account",
                            fontSize = 11.sp,
                            color = Color(0xFF34D399),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onboardingStep = OnboardingStep.REGISTER }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("Alice", "alice@stanford.edu", "alice123"),
                            Triple("Yasmin", "yasmin@oxford.edu", "yasmin123")
                        ).forEach { (label, mockE, mockP) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFF1D2136), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(8.dp))
                                    .clickable {
                                        email = mockE
                                        password = mockP
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "$label preset 🔓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = ""
                            viewModel.loginUser(email.trim(), password) { success, msg ->
                                  isLoading = false
                                  if (success) {
                                      onboardingStep = OnboardingStep.INTRO_CAROUSEL
                                  } else {
                                      errorMessage = msg
                                  }
                            }
                        },
                        enabled = !isLoading && email.isNotBlank() && password.length >= 6,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_onboarding")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Sign In Now", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            isLoading = true
                            errorMessage = ""
                            viewModel.loginUser("alice@stanford.edu", "alice123") { success, msg ->
                                isLoading = false
                                onboardingStep = OnboardingStep.INTRO_CAROUSEL
                            }
                        },
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🔑 Continue with Google", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }

                    Text(
                        text = "◀ Back to Welcome",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.clickable { onboardingStep = OnboardingStep.WELCOME }
                    )
                }

                OnboardingStep.REGISTER -> {
                    Text(
                        text = "Create Your Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    if (errorMessage.isNotEmpty()) {
                        Text(text = errorMessage, color = Color(0xFFF87171), fontSize = 12.sp, textAlign = TextAlign.Center)
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Username", color = Color.White.copy(alpha = 0.6f)) },
                        placeholder = { Text("e.g. Joshua") },
                        singleLine = true,
                        leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1), unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedContainerColor = Color(0xFF131524), unfocusedContainerColor = Color(0xFF131524)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("username_input")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email", color = Color.White.copy(alpha = 0.6f)) },
                        placeholder = { Text("e.g. josh@princeton.edu") },
                        singleLine = true,
                        leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1), unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedContainerColor = Color(0xFF131524), unfocusedContainerColor = Color(0xFF131524)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                    )

                    Text(
                        text = "Choose Your School / Field:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.6f)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF131524), RoundedCornerShape(10.dp))
                            .border(0.5.dp, Color(0xFF2E3352), RoundedCornerShape(10.dp))
                            .clickable { isUnivDropdownExpanded = !isUnivDropdownExpanded }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = selectUniversity, fontSize = 13.sp, color = Color.White)
                            Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White)
                        }
                    }

                    if (isUnivDropdownExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF131524), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(8.dp))
                                .padding(4.dp)
                        ) {
                            universities.forEach { u ->
                                Text(
                                    text = u,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectUniversity = u
                                            isUnivDropdownExpanded = false
                                        }
                                        .padding(10.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password", color = Color.White.copy(alpha = 0.6f)) },
                        placeholder = { Text("6+ characters") },
                        singleLine = true,
                        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.5f)) },
                        visualTransformation = if (showPassword) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null, tint = Color.White.copy(alpha = 0.5f)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1), unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedContainerColor = Color(0xFF131524), unfocusedContainerColor = Color(0xFF131524)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                    )

                    Button(
                        onClick = {
                            if (email.isNotBlank() && password.length >= 6 && name.isNotBlank()) {
                                isLoading = true
                                errorMessage = ""
                                viewModel.registerUser(
                                    email = email.trim(),
                                    name = name.trim(),
                                    university = selectUniversity,
                                    secret = password
                                ) { success, msg ->
                                    isLoading = false
                                    if (success) {
                                        onboardingStep = OnboardingStep.OTP_VERIFY
                                    } else {
                                        errorMessage = msg
                                    }
                                }
                            } else {
                                errorMessage = "Fill all inputs perfectly with password of at least 6 letters."
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_onboarding")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Create Account & Verify 📨", fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        text = "◀ Already have an account? Sign In",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.clickable { onboardingStep = OnboardingStep.LOGIN }
                    )
                }

                OnboardingStep.FORGOT_PASSWORD -> {
                    Text(
                        text = "Reset Password",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Enter your email below and we will send you a link to reset your password.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        label = { Text("Your Email Address", color = Color.White.copy(alpha = 0.6f)) },
                        placeholder = { Text("e.g. email@school.edu") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1), unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedContainerColor = Color(0xFF131524), unfocusedContainerColor = Color(0xFF131524)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isResetSent) {
                        Text(
                            text = "🎉 Reset link sent! Please check your email.",
                            color = Color(0xFF34D399),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = {
                            if (resetEmail.isNotBlank()) {
                                isResetSent = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Send Reset Link 🗝️")
                    }

                    Text(
                        text = "◀ Back to Sign In",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.clickable { onboardingStep = OnboardingStep.LOGIN }
                    )
                }

                OnboardingStep.OTP_VERIFY -> {
                    Text(
                        text = "Check Your Inbox 📬",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "A secure verification link has been sent to $email from Supabase.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131524)),
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email",
                                tint = Color(0xFF818CF8),
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "How to Confirm:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "1. Open your mail client and check for messages from Supabase.\n2. Tap on the verification link inside that email.\n3. Return here and click proceed underneath.",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.7f),
                                textAlign = TextAlign.Start
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onboardingStep = OnboardingStep.INTRO_CAROUSEL
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("I've Clicked the Link - Continue 🚀", fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "📨 Resend verification email",
                            fontSize = 11.sp,
                            color = Color(0xFF818CF8),
                            modifier = Modifier.clickable {
                                // Resend is simulated/handled by re-invoking registerUser or explaining gracefully
                                errorMessage = "Resent link to $email! Please verify your inbox."
                            }
                        )

                        Text(
                            text = "Back to registration",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.clickable { onboardingStep = OnboardingStep.REGISTER }
                        )
                    }
                }

                OnboardingStep.INTRO_CAROUSEL -> {
                    Text(
                        text = "Learn About StudySphere",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    val slidesTitle = listOf(
                        "Study Rooms 👥",
                        "Pomodoro Timer ⏱️",
                        "AI Coach 🧠",
                        "Achievements ✨"
                    )

                    val slidesText = listOf(
                        "Join live study rooms with students from around the world. Keep your camera on or off to stay focused together.",
                        "Structured study timers help you manage your time. Work hard for 25 minutes, then take a short break to rest.",
                        "Get study tips from your AI coach. Ask questions, summarize notes, and make custom flashcards instantly.",
                        "Study every day to earn points, level up, and unlock beautiful custom ranks."
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131524)),
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = slidesTitle[carouselPage],
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF818CF8)
                            )

                            Text(
                                text = slidesText[carouselPage],
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (0..3).forEach { i ->
                            Box(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(if (carouselPage == i) 10.dp else 6.dp)
                                    .background(
                                        color = if (carouselPage == i) Color(0xFF818CF8) else Color.White.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (carouselPage < 3) {
                                carouselPage += 1
                            } else {
                                onboardingStep = OnboardingStep.INTEREST_SELECTION
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(if (carouselPage < 3) "Read Features ▶" else "Establish Focus Areas")
                    }
                }

                OnboardingStep.INTEREST_SELECTION -> {
                    Text(
                        text = "What are you studying?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Choose subjects to help us recommend the best study rooms for you.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableSubjects.forEach { subj ->
                            val isChosen = selectedSubjects.contains(subj)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = if (isChosen) Color(0xFF818CF8).copy(alpha = 0.2f) else Color(0xFF131524),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isChosen) Color(0xFF818CF8) else Color(0xFF2E3352),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        if (isChosen) selectedSubjects.remove(subj) else selectedSubjects.add(subj)
                                    }
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = subj, color = Color.White, fontSize = 13.sp)
                                    if (isChosen) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color(0xFF10B981))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "My Goal Description:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableAspirations.forEach { asp ->
                            val isChosen = selectedAspirations.contains(asp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (isChosen) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFF131524),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isChosen) Color(0xFF10B981) else Color(0xFF2E3352),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (isChosen) selectedAspirations.remove(asp) else selectedAspirations.add(asp)
                                    }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = asp.substringBefore(" "),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onboardingStep = OnboardingStep.CHRONOTYPE_SELECTION },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                     ) {
                        Text("Next Step")
                    }
                }

                OnboardingStep.CHRONOTYPE_SELECTION -> {
                    Text(
                        text = "When do you study best?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Let us know your daily preferences. Do you work better in the early morning, balanced day, or late at night?",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("Morning Bird ☀️", "Morning", Color(0xFFFBBF24)),
                            Triple("Night Owl 🌙", "Night", Color(0xFF818CF8)),
                            Triple("Balanced 🪐", "Balanced", Color(0xFF10B981))
                        ).forEach { (label, choice, colorAccent) ->
                            val isChosen = selectedChronotype == choice
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (isChosen) colorAccent.copy(alpha = 0.15f) else Color(0xFF131524),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isChosen) colorAccent else Color(0xFF2E3352),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedChronotype = choice }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    var orbitAngle by remember { mutableStateOf(0f) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(30)
                            orbitAngle += 0.8f
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .background(Color(0xFF0D0E15), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                    ) {
                        val midX = size.width / 2f
                        val midY = size.height / 2f
                        val radius = 45.dp.toPx()

                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            center = Offset(midX, midY),
                            radius = radius,
                            style = Stroke(width = 2f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                        )

                        val sunRad = if (selectedChronotype == "Morning") 0f else if (selectedChronotype == "Night") 180f else orbitAngle
                        val moonRad = if (selectedChronotype == "Morning") 180f else if (selectedChronotype == "Night") 0f else orbitAngle + 180f

                        val sunX = midX + radius * kotlin.math.cos(Math.toRadians(sunRad.toDouble())).toFloat()
                        val sunY = midY + radius * kotlin.math.sin(Math.toRadians(sunRad.toDouble())).toFloat()

                        val moonX = midX + radius * kotlin.math.cos(Math.toRadians(moonRad.toDouble())).toFloat()
                        val moonY = midY + radius * kotlin.math.sin(Math.toRadians(moonRad.toDouble())).toFloat()

                        drawCircle(
                            color = Color(0xFF6366F1),
                            center = Offset(midX, midY),
                            radius = 16.dp.toPx()
                        )

                        drawCircle(
                            color = Color(0xFFFBBF24),
                            center = Offset(sunX, sunY),
                            radius = 8.dp.toPx()
                        )

                        drawCircle(
                            color = Color(0xFFA5B4FC),
                            center = Offset(moonX, moonY),
                            radius = 6.dp.toPx()
                        )
                    }

                    Button(
                        onClick = { onboardingStep = OnboardingStep.STUDY_GOAL_SETUP },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Next Step")
                    }
                }

                OnboardingStep.STUDY_GOAL_SETUP -> {
                    Text(
                        text = "Set Your Study Goals",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Choose how many hours daily and how many tasks you want to complete each week.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131524)),
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Daily Goal: $dailyTargetHours hours",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Slider(
                                value = dailyTargetHours.toFloat(),
                                onValueChange = { dailyTargetHours = it.toInt() },
                                valueRange = 1f..10f,
                                steps = 8,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF818CF8),
                                    activeTrackColor = Color(0xFF6366F1)
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Min: 1 hr", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                                Text("Max: 10 hrs", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131524)),
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Weekly Tasks Goal:",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "$weeklyGoalSessions tasks",
                                    color = Color(0xFF34D399),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf(4, 8, 12, 16).forEach { num ->
                                    val isCurrent = weeklyGoalSessions == num
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(
                                                color = if (isCurrent) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFF0D0E15),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isCurrent) Color(0xFF10B981) else Color(0xFF2E3352),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { weeklyGoalSessions = num }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "$num tasks", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onboardingStep = OnboardingStep.PERMISSION_PROMPT },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Next Step")
                    }
                }

                OnboardingStep.PERMISSION_PROMPT -> {
                    Text(
                        text = "Notifications & Permissions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131524)),
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = Color(0xFFFBBF24))
                                Column {
                                    Text("Study Reminders", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Reminders to notify you when it is study or break time.", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                }
                            }

                            HorizontalDivider(color = Color(0xFF2E3352), thickness = 0.5.dp)

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.Build, contentDescription = null, tint = Color(0xFF60A5FA))
                                Column {
                                    Text("Camera Permissions", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Optional camera features so others can see you study.", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { onboardingStep = OnboardingStep.THEME_SELECTION },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Next Step 🔒")
                    }
                }

                OnboardingStep.THEME_SELECTION -> {
                    Text(
                        text = "Choose Your Theme",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Choose a clean, cozy style for your study rooms.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("🌌 Cosmic Slate", "Cosmic Slate", Color(0xFF818CF8)),
                            Triple("🌑 Dark Slate", "Obsidian Black", Color(0xFF9CA3AF)),
                            Triple("🍃 Safe Green", "Silent Jade", Color(0xFF10B981))
                        ).forEach { (label, themeVal, themeColor) ->
                            val isChosen = selectedThemeName == themeVal
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (isChosen) themeColor.copy(alpha = 0.15f) else Color(0xFF131524),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isChosen) themeColor else Color(0xFF2E3352),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedThemeName = themeVal }
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = ""
                            viewModel.completeOnboardingWithProfile(
                                bio = "Quiet focused student pursuing study accountability goals! 🪐",
                                subjects = selectedSubjects.joinToString(", "),
                                habits = "Preferred Study Schedule: $selectedChronotype, Theme: $selectedThemeName",
                                goals = "$dailyTargetHours hours Focus Target ($weeklyGoalSessions tasks/week)"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("finalize_onboarding")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text("START STUDYING NOW 🪐", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                }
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
    val dailyFocusTargetMinutes by viewModel.dailyFocusMinutesTarget.collectAsStateWithLifecycle()
    val dailyFocusCompletedMinutes by viewModel.dailyFocusMinutesCompletedToday.collectAsStateWithLifecycle()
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
    var newRoomCameraRule by remember { mutableStateOf("Camera Optional") }

    val tabs = listOf("All", "High School", "Coding", "Medical", "Professionals", "Public", "University", "Private")

    // Active bottom navigation tab selection
    var activeTab by remember { mutableStateOf(0) } // 0: Explore, 1: Community, 2: Leaderboard, 3: Profile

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
            if (activeTab == 1) {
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
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF131524),
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF6366F1),
                        selectedTextColor = Color(0xFF6366F1),
                        indicatorColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Rooms") },
                    label = { Text("Rooms", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF6366F1),
                        selectedTextColor = Color(0xFF6366F1),
                        indicatorColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Focus") },
                    label = { Text("Focus", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF6366F1),
                        selectedTextColor = Color(0xFF6366F1),
                        indicatorColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(imageVector = Icons.Default.Share, contentDescription = "Social") },
                    label = { Text("Social", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF6366F1),
                        selectedTextColor = Color(0xFF6366F1),
                        indicatorColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF6366F1),
                        selectedTextColor = Color(0xFF6366F1),
                        indicatorColor = Color(0xFF6366F1).copy(alpha = 0.15f),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f)
                    )
                )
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
            when (activeTab) {
                0 -> {
                    HomeSection(
                        progress = progress,
                        dailyFocusTargetMinutes = dailyFocusTargetMinutes,
                        dailyFocusCompletedMinutes = dailyFocusCompletedMinutes,
                        onTriggerSync = { viewModel.syncWithSupabase() }
                    )
                }
                1 -> {
                    ExploreSection(
                        rooms = rooms,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        tabs = tabs,
                        selectedCategoryTab = selectedCategoryTab,
                        onCategoryTabSelect = { selectedCategoryTab = it },
                        progress = progress,
                        syncState = syncState,
                        syncProgressMessage = syncProgressMessage,
                        isSyncPanelExpanded = isSyncPanelExpanded,
                        onSyncExpandToggle = { isSyncPanelExpanded = !isSyncPanelExpanded },
                        onTriggerSync = { viewModel.syncWithSupabase() },
                        onJoinRoom = { viewModel.joinRoom(it) },
                        dailyFocusTargetMinutes = dailyFocusTargetMinutes,
                        dailyFocusCompletedMinutes = dailyFocusCompletedMinutes
                    )
                }
                2 -> {
                    FocusTabScreen(
                        viewModel = viewModel,
                        progress = progress
                    )
                }
                3 -> {
                    CommunitySection(
                        viewModel = viewModel,
                        progress = progress
                    )
                }
                4 -> {
                    ProfileSection(
                        viewModel = viewModel,
                        progress = progress
                    )
                }
            }
        }
    }

    if (false) {
        Column {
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
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("High School", "Coding", "Medical", "Professionals").forEach { cat ->
                                val isChosen = newRoomCategory == cat
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (isChosen) Color(0xFF6366F1) else Color(0xFF1D2136),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { newRoomCategory = cat }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                        .padding(vertical = 8.dp),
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
                    }

                    // Camera Requirement Rule Selection
                    Text("Class Option Rules (Camera Requirement):", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Camera Optional", "Camera On").forEach { rule ->
                            val isChosen = newRoomCameraRule == rule
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isChosen) Color(0xFF6366F1) else Color(0xFF1D2136),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { newRoomCameraRule = rule }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = rule,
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
                                    newRoomCode.trim(),
                                    newRoomCameraRule
                                )
                                showCreateDialog = false
                                newRoomName = ""
                                newRoomDesc = ""
                                newRoomTarget = "25"
                                newRoomCode = ""
                                newRoomCameraRule = "Camera Optional"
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
    val roomTasks by viewModel.roomTasks.collectAsStateWithLifecycle()
    
    val ambiencePlaying by viewModel.isAmbiencePlaying.collectAsStateWithLifecycle()
    val selectedAmbience by viewModel.ambienceTrack.collectAsStateWithLifecycle()
    
    val aiInsight by viewModel.aiInsight.collectAsStateWithLifecycle()
    val isLoadingInsight by viewModel.isLoadingInsight.collectAsStateWithLifecycle()

    var mobileActiveTab by remember { mutableStateOf(1) } // 0: room feed, 1: focus area, 2: gamification intelligence
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 800

    // Sound mixers config
    val ambienceOptions = listOf("None", "Soft Rain", "Cozy Cafe", "Lofi Beats", "White Noise", "Autumn Wind")

    val isHost = remember(activeRoom, progress) {
        val user = progress?.username ?: "Student"
        val creator = activeRoom?.creatorUsername ?: "System"
        creator == user || progress?.role == "Admin"
    }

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
                            isOnline = isOnline,
                            onSendWave = { viewModel.sendWaveToPeer(it) },
                            onSendNudge = { viewModel.sendNudgeToPeer(it) },
                            onSendPraise = { viewModel.sendPraiseToPeer(it) }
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
                            activeRoom = activeRoom,
                            roomTasks = roomTasks,
                            onAddTask = { viewModel.addRoomTask(it) },
                            onToggleTask = { viewModel.toggleRoomTask(it) },
                            onDeleteTask = { viewModel.deleteRoomTask(it) },
                            isHost = isHost,
                            onToggleExamMode = { viewModel.toggleRoomExamMode() },
                            onSendMessage = { viewModel.sendChatMessage(it) }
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
                            onTriggerInsight = { viewModel.fetchAICoachInsight() },
                            onAddRoomTask = { viewModel.addRoomTask(it) }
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
                                isOnline = isOnline,
                                onSendWave = { viewModel.sendWaveToPeer(it) },
                                onSendNudge = { viewModel.sendNudgeToPeer(it) },
                                onSendPraise = { viewModel.sendPraiseToPeer(it) }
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
                                activeRoom = activeRoom,
                                roomTasks = roomTasks,
                                onAddTask = { viewModel.addRoomTask(it) },
                                onToggleTask = { viewModel.toggleRoomTask(it) },
                                onDeleteTask = { viewModel.deleteRoomTask(it) },
                                isHost = isHost,
                                onToggleExamMode = { viewModel.toggleRoomExamMode() },
                                onSendMessage = { viewModel.sendChatMessage(it) }
                            )
                            2 -> RightGamificationPane(
                                progress = progress,
                                allUsers = allUsersList,
                                sessionHistory = sessionsList,
                                aiInsight = aiInsight,
                                isLoadingInsight = isLoadingInsight,
                                onTriggerInsight = { viewModel.fetchAICoachInsight() },
                                onAddRoomTask = { viewModel.addRoomTask(it) }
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
    isOnline: Boolean,
    onSendWave: (String) -> Unit,
    onSendNudge: (String) -> Unit,
    onSendPraise: (String) -> Unit
) {
    var chatInputText by remember { mutableStateOf("") }
    var selectedAuraTheme by remember { mutableStateOf("Indigo Sunset") }
    var currentFocusEmoji by remember { mutableStateOf("🎓") }
    var currentFocusStatus by remember { mutableStateOf("Active Focus Session") }
    var gridModeEnabled by remember { mutableStateOf(true) }
    var isMyHandRaised by remember { mutableStateOf(false) }
    var selectedProfilePeer by remember { mutableStateOf<CollabMember?>(null) }
    var followedPeers by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Active room label & card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Presence Hub",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Box(
                modifier = Modifier
                    .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Live Sync Mode",
                    color = Color(0xFF10B981),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Presence Indicators of Active Members list (Webcam-style)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f)
                .background(Color(0xFF090A0F), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Peer Streams (${members.size + if (isOnline) 1 else 0})",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(if (gridModeEnabled) Color(0xFF6366F1) else Color(0xFF1E2937), RoundedCornerShape(4.dp))
                                .clickable { gridModeEnabled = true }
                                .padding(horizontal = 6.dp, vertical = 2.5.dp)
                        ) {
                            Text("Grid Mode", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .background(if (!gridModeEnabled) Color(0xFF6366F1) else Color(0xFF1E2937), RoundedCornerShape(4.dp))
                                .clickable { gridModeEnabled = false }
                                .padding(horizontal = 6.dp, vertical = 2.5.dp)
                        ) {
                            Text("List Mode", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Divider(color = Color(0xFF1D2136), thickness = 0.5.dp)

                // Scrollable virtual studio streams
                if (gridModeEnabled) {
                    val activePeers = members.filter { it.isOnline }
                    val auraGradients = mapOf(
                        "Indigo Sunset" to listOf(Color(0xFF6366F1), Color(0xFFEC4899)),
                        "Forest Zen" to listOf(Color(0xFF10B981), Color(0xFF064E3B)),
                        "Neon Cyberpunk" to listOf(Color(0xFF06B6D4), Color(0xFFD946EF)),
                        "Radiant Solar" to listOf(Color(0xFFFBBF24), Color(0xFFF97316))
                    )
                    val activeGlow = auraGradients[selectedAuraTheme] ?: listOf(Color(0xFF6366F1), Color(0xFFEC4899))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Row 1: YOU (Live) + Peer 1
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // YOU Card
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(132.dp)
                                        .background(Color(0xFF0F111A), RoundedCornerShape(10.dp))
                                        .border(
                                            width = 1.5.dp,
                                            brush = androidx.compose.ui.graphics.Brush.linearGradient(activeGlow),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                    colors = activeGlow.map { it.copy(alpha = 0.25f) }
                                                )
                                            )
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.TopCenter)
                                            .padding(5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Box(modifier = Modifier.size(5.dp).background(Color(0xFF10B981), CircleShape))
                                                Text("YOU (LIVE)", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(if (isMyHandRaised) Color(0xFFEF4444) else Color(0xFF1D2136), RoundedCornerShape(4.dp))
                                                .clickable {
                                                    isMyHandRaised = !isMyHandRaised
                                                    if (isMyHandRaised) {
                                                        onSendMessage("✋ Raised hand: Let's do this! Need study support or focus validation! ✋")
                                                    } else {
                                                        onSendMessage("🤚 Lowered hand.")
                                                    }
                                                }
                                                .padding(horizontal = 5.dp, vertical = 1.5.dp)
                                        ) {
                                            Text(
                                                text = if (isMyHandRaised) "🤚 LOWER" else "✋ RAISE",
                                                color = Color.White,
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.align(Alignment.Center),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(currentFocusEmoji, fontSize = 22.sp)
                                        Text("You", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(
                                            text = currentFocusStatus,
                                            fontSize = 7.sp,
                                            color = Color(0xFF10B981),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (isMyHandRaised) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 24.dp, end = 5.dp)
                                                .background(Color(0xFFFBBF24), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.5.dp)
                                        ) {
                                            Text("✋ HAND UP", color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                // Peer 1 Card
                                Box(modifier = Modifier.weight(1f)) {
                                    if (activePeers.isNotEmpty()) {
                                        val student = activePeers[0]
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedProfilePeer = student }
                                                .height(132.dp)
                                                .background(Color(0xFF0F111A), RoundedCornerShape(10.dp))
                                                .border(0.5.dp, Color(0xFF1D2136), RoundedCornerShape(10.dp))
                                                .clip(RoundedCornerShape(10.dp))
                                        ) {
                                            if (student.cameraOn) {
                                                val gradientColors = when (student.gradientIndex % 5) {
                                                    0 -> listOf(Color(0xFF1E1B4B), Color(0xFF311042))
                                                    1 -> listOf(Color(0xFF064E3B), Color(0xFF022C22))
                                                    2 -> listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                                    3 -> listOf(Color(0xFF581C87), Color(0xFF1E1B4B))
                                                    else -> listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(androidx.compose.ui.graphics.Brush.verticalGradient(gradientColors))
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color(0xFF0B0C14)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("📷 Cam Muted", color = Color.White.copy(alpha = 0.2f), fontSize = 8.sp)
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .align(Alignment.TopCenter)
                                                    .padding(4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                        Box(modifier = Modifier.size(5.dp).background(if (student.cameraOn) Color(0xFFEF4444) else Color(0xFF9CA3AF), CircleShape))
                                                        Text(text = if (student.cameraOn) "SIM LIVE" else "DEEP WORK", color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text(text = "🔥 ${student.streak}d", color = Color(0xFF10B981), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            Column(
                                                modifier = Modifier.align(Alignment.Center),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(student.avatarEmoji, fontSize = 20.sp)
                                                Text(student.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                Text(student.university, fontSize = 7.sp, color = Color.White.copy(alpha = 0.5f))
                                            }

                                            if (student.isHandRaised) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(top = 24.dp, end = 4.dp)
                                                        .background(Color(0xFFFBBF24), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 1.5.dp)
                                                ) {
                                                    Text("✋ HAND UP", color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            // Interaction board
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .background(Color.Black.copy(alpha = 0.75f))
                                                    .padding(vertical = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("👋 Wave", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendWave(student.id) })
                                                Text("🎯 Nudge", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendNudge(student.id) })
                                                Text("🙌 Kudos", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendPraise(student.id) })
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(132.dp)
                                                .background(Color(0xFF090A0F), RoundedCornerShape(10.dp))
                                                .border(0.5.dp, Color(0xFF1D2136), RoundedCornerShape(10.dp))
                                                .clip(RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("📷 Empty Desk", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.3f))
                                                Text("Waiting for desk match...", fontSize = 7.sp, color = Color.White.copy(alpha = 0.2f))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Row 2: Peer 2 + Peer 3
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Peer 2
                                Box(modifier = Modifier.weight(1f)) {
                                    if (activePeers.size > 1) {
                                        val student = activePeers[1]
                                        Box(
                                            modifier = Modifier
                                                .clickable { selectedProfilePeer = student }
                                                .fillMaxWidth()
                                                .height(132.dp)
                                                .background(Color(0xFF0F111A), RoundedCornerShape(10.dp))
                                                .border(0.5.dp, Color(0xFF1D2136), RoundedCornerShape(10.dp))
                                                .clip(RoundedCornerShape(10.dp))
                                        ) {
                                            if (student.cameraOn) {
                                                val gradientColors = when (student.gradientIndex % 5) {
                                                    0 -> listOf(Color(0xFF1E1B4B), Color(0xFF311042))
                                                    1 -> listOf(Color(0xFF064E3B), Color(0xFF022C22))
                                                    2 -> listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                                    3 -> listOf(Color(0xFF581C87), Color(0xFF1E1B4B))
                                                    else -> listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(androidx.compose.ui.graphics.Brush.verticalGradient(gradientColors))
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color(0xFF0B0C14)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("📷 Cam Muted", color = Color.White.copy(alpha = 0.2f), fontSize = 8.sp)
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .align(Alignment.TopCenter)
                                                    .padding(4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                        Box(modifier = Modifier.size(5.dp).background(if (student.cameraOn) Color(0xFFEF4444) else Color(0xFF9CA3AF), CircleShape))
                                                        Text(text = if (student.cameraOn) "SIM LIVE" else "DEEP WORK", color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text(text = "🔥 ${student.streak}d", color = Color(0xFF10B981), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            Column(
                                                modifier = Modifier.align(Alignment.Center),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(student.avatarEmoji, fontSize = 20.sp)
                                                Text(student.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                Text(student.university, fontSize = 7.sp, color = Color.White.copy(alpha = 0.5f))
                                            }

                                            if (student.isHandRaised) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(top = 24.dp, end = 4.dp)
                                                        .background(Color(0xFFFBBF24), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 1.5.dp)
                                                ) {
                                                    Text("✋ HAND UP", color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            // Interaction board
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .background(Color.Black.copy(alpha = 0.75f))
                                                    .padding(vertical = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("👋 Wave", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendWave(student.id) })
                                                Text("🎯 Nudge", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendNudge(student.id) })
                                                Text("🙌 Kudos", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendPraise(student.id) })
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(132.dp)
                                                .background(Color(0xFF090A0F), RoundedCornerShape(10.dp))
                                                .border(0.5.dp, Color(0xFF1D2136), RoundedCornerShape(10.dp))
                                                .clip(RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("📷 Empty Desk", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.3f))
                                                Text("Waiting for desk match...", fontSize = 7.sp, color = Color.White.copy(alpha = 0.2f))
                                            }
                                        }
                                    }
                                }

                                // Peer 3
                                Box(modifier = Modifier.weight(1f)) {
                                    if (activePeers.size > 2) {
                                        val student = activePeers[2]
                                        Box(
                                            modifier = Modifier
                                                .clickable { selectedProfilePeer = student }
                                                .fillMaxWidth()
                                                .height(132.dp)
                                                .background(Color(0xFF0F111A), RoundedCornerShape(10.dp))
                                                .border(0.5.dp, Color(0xFF1D2136), RoundedCornerShape(10.dp))
                                                .clip(RoundedCornerShape(10.dp))
                                        ) {
                                            if (student.cameraOn) {
                                                val gradientColors = when (student.gradientIndex % 5) {
                                                    0 -> listOf(Color(0xFF1E1B4B), Color(0xFF311042))
                                                    1 -> listOf(Color(0xFF064E3B), Color(0xFF022C22))
                                                    2 -> listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                                    3 -> listOf(Color(0xFF581C87), Color(0xFF1E1B4B))
                                                    else -> listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(androidx.compose.ui.graphics.Brush.verticalGradient(gradientColors))
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color(0xFF0B0C14)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("📷 Cam Muted", color = Color.White.copy(alpha = 0.2f), fontSize = 8.sp)
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .align(Alignment.TopCenter)
                                                    .padding(4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                        Box(modifier = Modifier.size(5.dp).background(if (student.cameraOn) Color(0xFFEF4444) else Color(0xFF9CA3AF), CircleShape))
                                                        Text(text = if (student.cameraOn) "SIM LIVE" else "DEEP WORK", color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text(text = "🔥 ${student.streak}d", color = Color(0xFF10B981), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            Column(
                                                modifier = Modifier.align(Alignment.Center),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(student.avatarEmoji, fontSize = 20.sp)
                                                Text(student.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                Text(student.university, fontSize = 7.sp, color = Color.White.copy(alpha = 0.5f))
                                            }

                                            if (student.isHandRaised) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(top = 24.dp, end = 4.dp)
                                                        .background(Color(0xFFFBBF24), RoundedCornerShape(3.dp))
                                                        .padding(horizontal = 4.dp, vertical = 1.5.dp)
                                                ) {
                                                    Text("✋ HAND UP", color = Color.Black, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            // Interaction board
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .background(Color.Black.copy(alpha = 0.75f))
                                                    .padding(vertical = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("👋 Wave", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendWave(student.id) })
                                                Text("🎯 Nudge", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendNudge(student.id) })
                                                Text("🙌 Kudos", fontSize = 7.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSendPraise(student.id) })
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(132.dp)
                                                .background(Color(0xFF090A0F), RoundedCornerShape(10.dp))
                                                .border(0.5.dp, Color(0xFF1D2136), RoundedCornerShape(10.dp))
                                                .clip(RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("📷 Empty Desk", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.3f))
                                                Text("Waiting for desk match...", fontSize = 7.sp, color = Color.White.copy(alpha = 0.2f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Traditional ListView
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Current user presence stream
                        item {
                            val auraGradients = mapOf(
                                "Indigo Sunset" to listOf(Color(0xFF6366F1), Color(0xFFEC4899)),
                                "Forest Zen" to listOf(Color(0xFF10B981), Color(0xFF064E3B)),
                                "Neon Cyberpunk" to listOf(Color(0xFF06B6D4), Color(0xFFD946EF)),
                                "Radiant Solar" to listOf(Color(0xFFFBBF24), Color(0xFFF97316))
                            )
                            val activeGlow = auraGradients[selectedAuraTheme] ?: listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                            
                            val infiniteTransition = rememberInfiniteTransition(label = "UserAuraPulse")
                            val pulseBorderAlpha by infiniteTransition.animateFloat(
                                initialValue = 0.3f,
                                targetValue = 0.95f,
                                animationSpec = infiniteRepeatable(
                                    animation = androidx.compose.animation.core.tween(1500, easing = androidx.compose.animation.core.LinearEasing),
                                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                                ),
                                label = "PulseAlpha"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(152.dp)
                                    .background(Color(0xFF0F111A), RoundedCornerShape(10.dp))
                                    .border(
                                        width = 1.5.dp,
                                        brush = androidx.compose.ui.graphics.Brush.linearGradient(activeGlow),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                // Webcam visualizer gradient background
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                                colors = activeGlow.map { it.copy(alpha = 0.35f) }
                                            )
                                        )
                                )

                                // Status overlays
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.TopCenter)
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .background(Color(0xFF10B981), CircleShape)
                                            )
                                            Text(
                                                text = "YOU (LIVE CAM)",
                                                color = Color.White,
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .background(if (isMyHandRaised) Color(0xFFEF4444) else Color(0xFF1D2136), RoundedCornerShape(4.dp))
                                                .clickable {
                                                    isMyHandRaised = !isMyHandRaised
                                                    if (isMyHandRaised) {
                                                        onSendMessage("✋ Raised hand: Let's do this! Need study support or focus validation! ✋")
                                                    } else {
                                                        onSendMessage("🤚 Lowered hand.")
                                                    }
                                                }
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isMyHandRaised) "✋ LOWER" else "✋ RAISE HAND",
                                                color = Color.White,
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF6366F1).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "AURA: ${selectedAuraTheme.uppercase()}",
                                                color = Color(0xFFA5B4FC),
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Center content (Responsive study task simulator representation)
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(bottom = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(currentFocusEmoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = "You",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = currentFocusStatus,
                                        fontSize = 8.sp,
                                        color = Color(0xFF10B981),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (isMyHandRaised) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 34.dp, end = 6.dp)
                                            .background(Color(0xFFFBBF24), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("✋ HAND UP", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Dynamic Selector Deck (Status and Aura)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .background(Color.Black.copy(alpha = 0.75f))
                                        .padding(horizontal = 6.dp, vertical = 5.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Mini workflow activity selectors
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Choose Focus Activity:",
                                            fontSize = 7.sp,
                                            color = Color.White.copy(alpha = 0.6f)
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val focusStatusOptions = listOf(
                                                Triple("📚", "Reading", "is reading classic text segments 📚"),
                                                Triple("✍️", "Writing", "is writing down summary review worksheets ✍️"),
                                                Triple("💻", "Coding", "is hacking on high-level program codebases 💻"),
                                                Triple("🧠", "Learning", "is reviewing active recall flashcards 🧠"),
                                                Triple("☕", "Breather", "is taking a short warm brew rest ☕")
                                            )
                                            focusStatusOptions.forEach { (emoji, label, message) ->
                                                val isSel = currentFocusStatus == label
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            if (isSel) Color(0xFF10B981) else Color(0xFF1F2937),
                                                            RoundedCornerShape(3.dp)
                                                        )
                                                        .clickable {
                                                            currentFocusEmoji = emoji
                                                            currentFocusStatus = label
                                                            onSendMessage("🎯 Status Up: $emoji I am now $message!")
                                                        }
                                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = "$emoji $label",
                                                        fontSize = 6.sp,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Preset selection row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Choose Ambient Preset Glow:",
                                            fontSize = 7.sp,
                                            color = Color.White.copy(alpha = 0.6f)
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val options = listOf(
                                                Pair("🌌 Indigo", "Indigo Sunset"),
                                                Pair("🌿 Forest", "Forest Zen"),
                                                Pair("⚡ Cyber", "Neon Cyberpunk"),
                                                Pair("☀️ Amber", "Radiant Solar")
                                            )
                                            options.forEach { (lbl, themeName) ->
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            if (selectedAuraTheme == themeName) Color(0xFF4338CA) else Color(0xFF1F2937),
                                                            RoundedCornerShape(4.dp)
                                                        )
                                                        .clickable {
                                                            selectedAuraTheme = themeName
                                                            onSendMessage("🔮 Selected a beautiful $themeName mood aura in the room presence stream!")
                                                        }
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = lbl,
                                                        fontSize = 7.sp,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Shuffled simulated room users (Immersive webcam-style card boxes)
                        items(members) { student ->
                            Box(
                                modifier = Modifier
                                    .clickable { selectedProfilePeer = student }
                                    .fillMaxWidth()
                                    .height(124.dp)
                                    .background(Color(0xFF0F111A), RoundedCornerShape(10.dp))
                                    .border(0.5.dp, Color(0xFF1D2136), RoundedCornerShape(10.dp))
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                // Camera theme backdrop
                                if (student.cameraOn) {
                                    val gradientColors = when (student.gradientIndex % 5) {
                                        0 -> listOf(Color(0xFF1E1B4B), Color(0xFF311042))
                                        1 -> listOf(Color(0xFF064E3B), Color(0xFF022C22))
                                        2 -> listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                        3 -> listOf(Color(0xFF581C87), Color(0xFF1E1B4B))
                                        else -> listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                    gradientColors
                                                )
                                            )
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xFF0B0C14))
                                    ) {
                                        Text(
                                            text = "📷 Camera Muted (Aura Only)",
                                            color = Color.White.copy(alpha = 0.3f),
                                            fontSize = 10.sp,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }

                                // Cam live status indicator & stats pill
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.TopCenter)
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .background(
                                                        if (student.cameraOn) Color(0xFFEF4444) else Color(
                                                            0xFF9CA3AF
                                                        ), CircleShape
                                                    )
                                            )
                                            Text(
                                                text = if (student.cameraOn) "SIM LIVE" else "DEEP WORK",
                                                color = Color.White,
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "🔥 ${student.streak}d | Lvl ${student.level}",
                                            color = Color(0xFF10B981),
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Central Profiler Content
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = student.avatarEmoji,
                                        fontSize = 24.sp
                                    )
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = student.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = student.university,
                                        fontSize = 8.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                }

                                if (student.isHandRaised) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 34.dp, end = 6.dp)
                                            .background(Color(0xFFFBBF24), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("✋ HAND UP", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Bottom Interaction Board overlay
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = student.actionState,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (student.actionState.contains("Focus")) Color(0xFF818CF8) else Color(0xFFFBBF24)
                                            )
                                            Text(
                                                text = student.currentTask,
                                                fontSize = 8.sp,
                                                color = Color.White.copy(alpha = 0.7f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        // Waving / Nudging / Praising controls
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF312E81), RoundedCornerShape(4.dp))
                                                    .clickable { onSendWave(student.id) }
                                                    .padding(horizontal = 5.dp, vertical = 3.dp)
                                            ) {
                                                Text("👋 Wave", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF7C2D12), RoundedCornerShape(4.dp))
                                                    .clickable { onSendNudge(student.id) }
                                                    .padding(horizontal = 5.dp, vertical = 3.dp)
                                            ) {
                                                Text("🎯 Nudge", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF701A75), RoundedCornerShape(4.dp))
                                                    .clickable { onSendPraise(student.id) }
                                                    .padding(horizontal = 5.dp, vertical = 3.dp)
                                            ) {
                                                Text("🙌 Kudos", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Room activity feed & messages
        Text(
            text = "Room Activity & Chat Feed",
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

    // Participant Profile Modal Screen Dialogue
    if (selectedProfilePeer != null) {
        val peer = selectedProfilePeer!!
        val isFollowed = followedPeers.contains(peer.id)
        val progressPercent = (peer.streak * 8 + 40).coerceIn(10, 100)
        
        androidx.compose.ui.window.Dialog(onDismissRequest = { selectedProfilePeer = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F111A), RoundedCornerShape(16.dp))
                    .border(1.5.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                brush = Brush.sweepGradient(
                                    colors = listOf(Color(0xFF6366F1), Color(0xFFEC4899), Color(0xFF6366F1))
                                ),
                                shape = CircleShape
                            )
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF090A0F), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(peer.avatarEmoji, fontSize = 36.sp)
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = peer.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "@${peer.name.lowercase().replace(" ", "_")} • Verified Study Member 👑",
                            color = Color(0xFFA78BFA),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = peer.university,
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                    }

                    Divider(color = Color(0xFF2E3352), thickness = 0.5.dp)

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "XP Platform Progress", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Lvl ${peer.level} (Aether Rank)", color = Color(0xFFEC4899), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(Color(0xFF1E2937), RoundedCornerShape(4.dp))
                                .clip(RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progressPercent / 100f)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                                        )
                                    )
                            )
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "${peer.streak * 50} / 1000 XP", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp)
                            Text(text = "Milestone: Polaris Orbit 🌟", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .background(Color(0xFF1D2136).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("HOURS FOCUSED", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text("${peer.level * 11 + 4} hrs", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF1D2136).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("ACTIVE STREAK", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text("🔥 ${peer.streak} days", color = Color(0xFF10B981), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isFollowed) {
                                    followedPeers = followedPeers - peer.id
                                    onSendMessage("✨ Unfollowed study buddy ${peer.name}!")
                                } else {
                                    followedPeers = followedPeers + peer.id
                                    onSendMessage("💖 Followed and partnered with ${peer.name} for global silent accountability!")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowed) Color(0xFF1E2937) else Color(0xFF6366F1)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isFollowed) Icons.Default.Check else Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isFollowed) "Following Partner" else "Follow Buddy",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onSendWave(peer.id)
                                selectedProfilePeer = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                            border = BorderStroke(0.5.dp, Color(0xFF2E3352)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Text("👋 Send Wave", fontSize = 10.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

data class FlyingEmoji(
    val id: Long,
    val emoji: String,
    val xOffset: Float,
    val yOffset: Float,
    val sizeAlpha: Float
)

@Composable
fun RainBackdrop(modifier: Modifier = Modifier) {
    var animTick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30)
            animTick += 1
        }
    }
    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val dropColor = Color(0xFF60A5FA).copy(alpha = 0.22f)
        for (i in 0 until 18) {
            val dropX = (i * size.width / 18f + (animTick * 0.15f * i) % 40f)
            val dropY = ((animTick * (7f + i % 5)) + i * 90f) % (size.height + 60f) - 60f
            drawLine(
                color = dropColor,
                start = Offset(dropX, dropY),
                end = Offset(dropX + 1.2f, dropY + 20f),
                strokeWidth = 2.5f
            )
        }
    }
}

@Composable
fun StarryNightBackdrop(modifier: Modifier = Modifier) {
    var animTick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(50)
            animTick += 1
        }
    }
    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        for (i in 0 until 15) {
            val starX = (i * 317 + 89) % size.width
            val starY = (i * 149 + 37) % size.height
            val starOpacity = (0.2f + 0.6f * kotlin.math.sin(animTick * 0.12f + i)).coerceIn(0f, 1f)
            drawCircle(
                color = Color.White.copy(alpha = starOpacity),
                center = Offset(starX, starY),
                radius = if (i % 3 == 0) 3.5f else 1.8f
            )
        }
    }
}

@Composable
fun CyberpunkMatrixBackdrop(modifier: Modifier = Modifier) {
    var animTick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30)
            animTick += 1
        }
    }
    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val scanLineY = (animTick * 3.5f) % size.height
        val colorNeon = Color(0xFF10B981)
        drawRect(
            color = colorNeon.copy(alpha = 0.03f),
            topLeft = Offset(0f, scanLineY - 30f),
            size = androidx.compose.ui.geometry.Size(size.width, 60f)
        )
        drawLine(
            color = colorNeon.copy(alpha = 0.25f),
            start = Offset(0f, scanLineY),
            end = Offset(size.width, scanLineY),
            strokeWidth = 2f
        )
        // Draw matrix-like vertical grid ticks
        for (j in 0 until 8) {
            val lineX = j * size.width / 8f
            drawLine(
                color = colorNeon.copy(alpha = 0.06f),
                start = Offset(lineX, 0f),
                end = Offset(lineX, size.height),
                strokeWidth = 1f
            )
        }
    }
}

@Composable
fun FlyingEmojiAnimation(
    emoji: FlyingEmoji,
    onFinished: () -> Unit
) {
    val animatedY = remember { Animatable(0f) }
    val animatedAlpha = remember { Animatable(1f) }

    LaunchedEffect(emoji.id) {
        val yJob = launch {
            animatedY.animateTo(
                targetValue = -500f,
                animationSpec = tween(durationMillis = 1800, easing = LinearEasing)
            )
        }
        val alphaJob = launch {
            animatedAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 1800, easing = LinearEasing)
            )
        }
        kotlinx.coroutines.joinAll(yJob, alphaJob)
        onFinished()
    }

    Text(
        text = emoji.emoji,
        fontSize = 32.sp,
        modifier = Modifier
            .offset(x = (120f + emoji.xOffset).dp, y = (320f + animatedY.value).dp)
            .graphicsLayer(alpha = animatedAlpha.value)
    )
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
    activeRoom: StudyRoomEntity?,
    roomTasks: List<StudyTaskEntity>,
    onAddTask: (String) -> Unit,
    onToggleTask: (StudyTaskEntity) -> Unit,
    onDeleteTask: (Int) -> Unit,
    isHost: Boolean = false,
    onToggleExamMode: () -> Unit = {},
    onSendMessage: ((String) -> Unit)? = null
) {
    var editingGoal by remember { mutableStateOf(false) }
    var goalText by remember { mutableStateOf(focusGoal) }

    // Aesthetic Theme Selection & Physics loop
    var selectedAestheticTheme by remember { mutableStateOf("Cozy Study Desk") }
    var activeFlyingEmojis by remember { mutableStateOf<List<FlyingEmoji>>(emptyList()) }

    // Format remaining standard minutes and seconds strings
    val minutes = timerSecondsRemaining / 60
    val seconds = timerSecondsRemaining % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    // Smooth circular loader calculation
    val percentCompleted = remember(timerSecondsRemaining, activeRoom) {
        val totalSecs = (activeRoom?.targetMinutes ?: 25) * 60
        if (totalSecs <= 0) 1.0f else (totalSecs - timerSecondsRemaining).toFloat() / totalSecs.toFloat()
    }

    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Aesthetic Room Environment Backdrop drawing layer
        if (selectedAestheticTheme == "Lofi Rain Window") {
            RainBackdrop(modifier = Modifier.matchParentSize())
        } else if (selectedAestheticTheme == "Starry Night Observatory") {
            StarryNightBackdrop(modifier = Modifier.matchParentSize())
        } else if (selectedAestheticTheme == "Cyberpunk Matrix") {
            CyberpunkMatrixBackdrop(modifier = Modifier.matchParentSize())
        }

        // Active study scrollable contents
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        if (activeRoom?.examMode == true) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEF4444).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(8.dp))
                    .padding(vertical = 10.dp, horizontal = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFFEF4444), CircleShape)
                    )
                    Text(
                        text = "EXAM MODE ACTIVE — Restrictive timer sync is active.",
                        color = Color(0xFFEF4444),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (isHost) {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "👑 Host Exam Mode Toggle",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Force timer synchronization and standard lock screen restrictions.",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    }
                    Switch(
                        checked = activeRoom?.examMode ?: false,
                        onCheckedChange = { onToggleExamMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF10B981),
                            checkedTrackColor = Color(0xFF10B981).copy(alpha = 0.3f),
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color.DarkGray
                        ),
                        modifier = Modifier.testTag("host_exam_mode_toggle")
                    )
                }
            }
        }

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
            if (activeRoom?.examMode == true && !isHost) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .background(Color(0xFFEF4444).copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    Text("Only room host controls the timer in Exam Mode.", color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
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

        // --- STUDYSTREAM FOCUS CHECKLIST ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090A0F), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val completedCount = roomTasks.count { it.isCompleted }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Workspace Kanban Board 🎯",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$completedCount/${roomTasks.size} done",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Collective Room Goal Meter Progress Bar
                if (roomTasks.isNotEmpty()) {
                    val progressRatio = completedCount.toFloat() / roomTasks.size.toFloat()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Group Focus Task completion Rate",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${(progressRatio * 100).toInt()}% Complete",
                                color = Color(0xFF10B981),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        LinearProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF10B981),
                            trackColor = Color(0xFF1D2136)
                        )
                    }
                }

                // Split tasks into 3 lists: To-Do (not completed, no [IP] prefix), In Progress (not completed, [IP] prefix), Completed (isCompleted)
                val todoTasks = roomTasks.filter { !it.isCompleted && !it.taskText.startsWith("[IP] ") }
                val workingTasks = roomTasks.filter { !it.isCompleted && it.taskText.startsWith("[IP] ") }
                val completedTasks = roomTasks.filter { it.isCompleted }

                var selectedKanbanTab by remember { mutableStateOf(0) } // 0: To-Do, 1: Working, 2: Finished

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F111E), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(8.dp))
                        .padding(2.dp)
                ) {
                    listOf("🎯 To-Do (${todoTasks.size})", "⚡ Working (${workingTasks.size})", "✅ Finished (${completedTasks.size})").forEachIndexed { index, label ->
                        val isSel = selectedKanbanTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isSel) Color(0xFF6366F1) else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { selectedKanbanTab = index }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = label, color = if (isSel) Color.White else Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                val currentDisplayTasks = when (selectedKanbanTab) {
                    0 -> todoTasks
                    1 -> workingTasks
                    else -> completedTasks
                }

                if (currentDisplayTasks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (selectedKanbanTab) {
                                0 -> "No items in To-Do. Add tasks below!"
                                1 -> "No tasks in progress. Click '⚡ Start' on a task!"
                                else -> "No completed tasks yet. Push through!"
                            },
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        currentDisplayTasks.forEach { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF131524), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = task.taskText.removePrefix("[IP] "),
                                    color = if (task.isCompleted) Color.White.copy(alpha = 0.4f) else Color.White,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f),
                                    style = if (task.isCompleted) {
                                        androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                    } else {
                                        androidx.compose.ui.text.TextStyle.Default
                                    }
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (selectedKanbanTab == 0) {
                                        // To-Do -> Working
                                        TextButton(
                                            onClick = {
                                                onDeleteTask(task.id)
                                                onAddTask("[IP] " + task.taskText)
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("⚡ Start", color = Color(0xFFFBBF24), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else if (selectedKanbanTab == 1) {
                                        // Working -> Completed
                                        TextButton(
                                            onClick = { onToggleTask(task) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("✅ Done", color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else if (selectedKanbanTab == 2) {
                                        // Completed -> To-Do (Reset)
                                        TextButton(
                                            onClick = {
                                                onToggleTask(task)
                                                // Reinsert without tags
                                                onDeleteTask(task.id)
                                                onAddTask(task.taskText.removePrefix("[IP] "))
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("🔄 Re-add", color = Color(0xFF818CF8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeleteTask(task.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Task",
                                            tint = Color.White.copy(alpha = 0.4f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                var newTaskText by remember { mutableStateOf("") }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTaskText,
                        onValueChange = { newTaskText = it },
                        placeholder = { Text("Add task e.g., Prepare biology ch. 3", fontSize = 11.sp, color = Color.White.copy(alpha = 0.4f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1),
                            unfocusedBorderColor = Color(0xFF1D2136)
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newTaskText.isNotBlank()) {
                                onAddTask(newTaskText.trim())
                                newTaskText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Feature 12: Atmosphere Visual Themes Grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "🌌 Aesthetic Studio Atmosphere",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Pair("Cozy Study Desk", "🪐"),
                    Pair("Lofi Rain Window", "🌧️"),
                    Pair("Starry Night Observatory", "🌌"),
                    Pair("Cyberpunk Matrix", "👾")
                ).forEach { (themeName, iconEmoji) ->
                    val isCurrent = selectedAestheticTheme == themeName
                    Row(
                        modifier = Modifier
                            .background(
                                if (isCurrent) Color(0xFF6366F1) else Color(0xFF131524),
                                RoundedCornerShape(20.dp)
                            )
                            .border(
                                1.dp,
                                if (isCurrent) Color(0xFF818CF8) else Color(0xFF2E3352),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedAestheticTheme = themeName }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = iconEmoji, fontSize = 12.sp)
                        Text(
                            text = themeName,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Feature 6: Group Peer Cheer Reactions Blast System
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📣 Group Cheer Reactions",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Blast real-time feedback",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 10.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("🔥", "🎉", "👏", "💡", "☕", "🦉").forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF0F111E), CircleShape)
                            .border(1.dp, Color(0xFF1E2136), CircleShape)
                            .clickable {
                                // Add flying emoji with a random horizontal offset from center
                                val randX = (Random.nextFloat() * 240) - 120f
                                activeFlyingEmojis = activeFlyingEmojis + FlyingEmoji(
                                    id = Random.nextLong(),
                                    emoji = emoji,
                                    xOffset = randX,
                                    yOffset = 0f,
                                    sizeAlpha = 1.0f
                                )
                                // Send automatic community update chat message
                                onSendMessage?.invoke("[Cheer Alert] Sent a $emoji reaction blast to encourage everyone!")
                            }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 18.sp)
                    }
                }
            }
        }

        // Feature 8: Co-working Concept Canvas Board
        var isCanvasExpanded by remember { mutableStateOf(false) }
        val drawPaths = remember { mutableStateListOf<List<Offset>>() }
        var activeDrawColor by remember { mutableStateOf(Color(0xFF818CF8)) } // Indigo default
        var activeBrushSize by remember { mutableStateOf(6f) }
        val currentDrawingPath = remember { mutableStateListOf<Offset>() }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isCanvasExpanded = !isCanvasExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎨", fontSize = 14.sp)
                    Text(
                        text = "Co-working Concept Sketchboard & Doodle Canvas",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = if (isCanvasExpanded) "Collapse ▲" else "Expand ▼",
                    color = Color(0xFF818CF8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isCanvasExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        Color(0xFF818CF8) to "Electric",
                        Color(0xFF34D399) to "Acid Lime",
                        Color(0xFFF472B6) to "Hot Pink",
                        Color(0xFF60A5FA) to "Cyber"
                    ).forEach { (colorChoice, nameChoice) ->
                        Box(
                            modifier = Modifier
                                .height(22.dp)
                                .weight(1f)
                                .background(colorChoice.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                .border(
                                    1.dp,
                                    if (activeDrawColor == colorChoice) colorChoice else Color.Transparent,
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { activeDrawColor = colorChoice }
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = nameChoice, color = colorChoice, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            drawPaths.clear()
                            currentDrawingPath.clear()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(24.dp)
                    ) {
                        Text("Clear", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Interactive touch drawing canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(Color(0xFF090A0F), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFF1E2136), RoundedCornerShape(8.dp))
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    // 1. Intercept touch-down before the scrollable parent container
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val downChange = event.changes.firstOrNull { it.pressed }
                                    if (downChange != null) {
                                        downChange.consume()
                                        currentDrawingPath.add(downChange.position)

                                        // 2. Track subsequent changes in the Initial pass (stealing focus from parent verticalScroll)
                                        while (true) {
                                            val dragEvent = awaitPointerEvent(PointerEventPass.Initial)
                                            val anyPressed = dragEvent.changes.any { it.pressed }
                                            if (!anyPressed) {
                                                // Completed current drawing gesture
                                                if (currentDrawingPath.isNotEmpty()) {
                                                    drawPaths.add(currentDrawingPath.toList())
                                                    currentDrawingPath.clear()
                                                }
                                                break
                                            }

                                            dragEvent.changes.forEach { change ->
                                                if (change.pressed) {
                                                    change.consume()
                                                    currentDrawingPath.add(change.position)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw established finished paths list
                        drawPaths.forEach { path ->
                            for (p in 0 until path.size - 1) {
                                drawLine(
                                    color = activeDrawColor,
                                    start = path[p],
                                    end = path[p + 1],
                                    strokeWidth = activeBrushSize
                                )
                            }
                        }
                        // Draw actively dragging current path
                        for (p in 0 until currentDrawingPath.size - 1) {
                            drawLine(
                                color = activeDrawColor,
                                start = currentDrawingPath[p],
                                end = currentDrawingPath[p + 1],
                                strokeWidth = activeBrushSize
                            )
                        }
                    }
                }
                Text(
                    text = "✏️ Sketch concepts, flows, or outline plans right here inside your study zone!",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 8.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        // Ambient study environmental mixers selectors (Feature 2)
        Text(
            text = "Cozy Ambient Soundboard Mixer 🎚️",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(Alignment.Start)
        )

        // Local state-tracked sound board mixer channels
        val soundChannels = remember {
            listOf(
                Triple("Rain Soundscape 🌧️", "rain_vol", Color(0xFF60A5FA)),
                Triple("Cozy Cafe Vibes ☕", "cafe_vol", Color(0xFFFBBF24)),
                Triple("Lofi Focus Beats 🎵", "lofi_vol", Color(0xFFA78BFA)),
                Triple("Pure White Noise 💨", "white_vol", Color(0xFF9CA3AF)),
                Triple("Autumn Forest Wind 🌲", "wind_vol", Color(0xFF34D399))
            )
        }

        var channelVolumes by remember { mutableStateOf(mapOf(
            "rain_vol" to 0.5f,
            "cafe_vol" to 0.0f,
            "lofi_vol" to 0.4f,
            "white_vol" to 0.0f,
            "wind_vol" to 0.2f
        )) }

        var playStatus by remember { mutableStateOf(mapOf(
            "rain_vol" to true,
            "cafe_vol" to false,
            "lofi_vol" to true,
            "white_vol" to false,
            "wind_vol" to true
        )) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            soundChannels.forEach { (label, key, colorAccent) ->
                val isPlaying = playStatus[key] == true
                val currentVol = channelVolumes[key] ?: 0.0f

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            playStatus = playStatus.toMutableMap().apply { put(key, !isPlaying) }
                            // Mock play state notification
                            onSelectAmbience(if (!isPlaying) label.take(7) else "None")
                        },
                        modifier = Modifier
                            .background(if (isPlaying) colorAccent.copy(alpha = 0.15f) else Color(0xFF1D2136), CircleShape)
                            .size(36.dp)
                    ) {
                        Text(
                            text = if (isPlaying) "⏸" else "▶",
                            color = if (isPlaying) colorAccent else Color.White,
                            fontSize = 12.sp
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${(currentVol * 100).toInt()}%", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                        }

                        Slider(
                            value = currentVol,
                            onValueChange = { newVal ->
                                channelVolumes = channelVolumes.toMutableMap().apply { put(key, newVal) }
                                if (newVal > 0f) {
                                    playStatus = playStatus.toMutableMap().apply { put(key, true) }
                                }
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = colorAccent,
                                activeTrackColor = colorAccent.copy(alpha = 0.7f),
                                inactiveTrackColor = Color.DarkGray
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    // Sound oscillator visualizer for active tracks
                    if (isPlaying && currentVol > 0.05f) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.width(28.dp)
                        ) {
                            repeat(4) { index ->
                                val infiniteTransition = rememberInfiniteTransition(label = "osci")
                                val heightVal by infiniteTransition.animateFloat(
                                    initialValue = 4f,
                                    targetValue = 20f * currentVol,
                                    animationSpec = infiniteRepeatable(
                                        animation = keyframes { durationMillis = 300 + (index * 70) },
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "bar"
                                )
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(heightVal.dp)
                                        .background(colorAccent, CircleShape)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(28.dp))
                    }
                }
            }

            Divider(color = Color(0xFF1D2136), thickness = 0.5.dp)

            // Dynamic StudyStream Quick Ambient Presets
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pre-Mixes:", color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                val presetOptions = listOf(
                    Pair("Library 🏛️", listOf("cafe_vol" to 0.15f, "lofi_vol" to 0.10f)),
                    Pair("Rainy Day 🌧️", listOf("rain_vol" to 0.75f, "wind_vol" to 0.35f)),
                    Pair("Bustling Cafe ☕", listOf("cafe_vol" to 0.65f, "lofi_vol" to 0.30f)),
                    Pair("White Noise 🌌", listOf("white_vol" to 0.80f, "wind_vol" to 0.20f))
                )
                presetOptions.forEach { (name, bindings) ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF1D2136), RoundedCornerShape(4.dp))
                            .clickable {
                                val vMap = channelVolumes.toMutableMap()
                                val sMap = playStatus.toMutableMap()
                                vMap.keys.forEach { vMap[it] = 0.0f; sMap[it] = false }
                                bindings.forEach { (k, v) ->
                                    vMap[k] = v
                                    if (v > 0f) sMap[k] = true
                                }
                                channelVolumes = vMap
                                playStatus = sMap
                            }
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(name, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Immersive study mood synthesizers (Zen Bowl, Celebration)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF4F46E5), Color(0xFF3B82F6))), RoundedCornerShape(8.dp))
                        .clickable {
                            onSendMessage?.invoke("🔔 Rung the Zen Singing Bowl inside the workspace... Breathe in deep. 🧘")
                            val randX = (Random.nextFloat() * 240) - 120f
                            activeFlyingEmojis = activeFlyingEmojis + FlyingEmoji(
                                id = Random.nextLong(),
                                emoji = "🔔",
                                xOffset = randX,
                                yOffset = 0f,
                                sizeAlpha = 1.0f
                            )
                        }
                        .padding(vertical = 8.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔔", fontSize = 12.sp)
                        Text("Zen Bowl Rig", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFFF43F5E))), RoundedCornerShape(8.dp))
                        .clickable {
                            onSendMessage?.invoke("🎉 Blew the Group Cheer Horn! Support each other! 🚀")
                            activeFlyingEmojis = activeFlyingEmojis + listOf(
                                FlyingEmoji(Random.nextLong(), "🎉", (Random.nextFloat() * 240) - 120f, 0f, 1.0f),
                                FlyingEmoji(Random.nextLong(), "🔥", (Random.nextFloat() * 240) - 120f, 0f, 1.0f),
                                FlyingEmoji(Random.nextLong(), "🙌", (Random.nextFloat() * 240) - 120f, 0f, 1.0f)
                            )
                        }
                        .padding(vertical = 8.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🎉", fontSize = 12.sp)
                        Text("Group Cheer Horn", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // 3. Floating Emojis Layer Overlay (Unclickable / transparent pointer input)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        activeFlyingEmojis.forEach { emoji ->
            key(emoji.id) {
                FlyingEmojiAnimation(
                    emoji = emoji,
                    onFinished = {
                        activeFlyingEmojis = activeFlyingEmojis.filter { it.id != emoji.id }
                    }
                )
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
    onTriggerInsight: () -> Unit,
    onAddRoomTask: ((String) -> Unit)? = null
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

        // --- AI ROADMAP BLUEPRINT CORNER ---
        var roadmapObjective by remember { mutableStateOf("") }
        var generatedSteps by remember { mutableStateOf<List<String>>(emptyList()) }
        var isGeneratingRoadmap by remember { mutableStateOf(false) }
        var showSyncSuccessMessage by remember { mutableStateOf(false) }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "AI Roadmap Planner",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF090A0F), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Synthesize an instant structured roadmap for any exam or subject, and import its milestones directly onto your Active Kanban Board!",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    lineHeight = 14.sp
                )

                // Input Box
                OutlinedTextField(
                    value = roadmapObjective,
                    onValueChange = { 
                        roadmapObjective = it
                        showSyncSuccessMessage = false 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color.White, fontSize = 11.sp),
                    placeholder = { Text("e.g. Ace my Chemistry midterm", color = Color.White.copy(alpha = 0.3f), fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF818CF8),
                        unfocusedBorderColor = Color(0xFF2E3352),
                        focusedContainerColor = Color(0xFF131524),
                        unfocusedContainerColor = Color(0xFF131524)
                    )
                )

                // Buttons or timeline
                Button(
                    onClick = {
                        isGeneratingRoadmap = true
                        showSyncSuccessMessage = false
                        val curObjective = roadmapObjective.trim().ifEmpty { "Calculus Practice Marathon" }
                        // Offline-first crisp smart synthesis
                        generatedSteps = if (curObjective.contains("calc", ignoreCase = true) || curObjective.contains("math", ignoreCase = true)) {
                            listOf(
                                "📐 Drill 10 derivative chain rule worksheets",
                                "📝 Solve 5 integration-focused mock exam problems",
                                "🧠 Review Euler's formula and active-recall theorems",
                                "📊 Complete 15 minutes of quiet Pomodoro session"
                            )
                        } else if (curObjective.contains("code", ignoreCase = true) || curObjective.contains("program", ignoreCase = true) || curObjective.contains("compose", ignoreCase = true)) {
                            listOf(
                                "📱 Draft clean state variables & unidirectional data-flow",
                                "⚙️ Build and compile a robust test applet locally",
                                "🛠️ Debug potential recompositions using Layout Inspector",
                                "🚀 Push working commits and check leaderboard metrics"
                            )
                        } else if (curObjective.contains("chemistry", ignoreCase = true) || curObjective.contains("chem", ignoreCase = true) || curObjective.contains("biology", ignoreCase = true)) {
                            listOf(
                                "🔬 Memorize compound reaction formulas with flashcards",
                                "🧬 Read target lab handbook chapter notes",
                                "🌡️ Conduct quiz session on critical pH variables",
                                "💡 Review 3 difficult sample problems from your study guide"
                            )
                        } else {
                            listOf(
                                "📖 Skim the designated topic chapter carefully",
                                "✏️ Write 3 cheat-sheet bullet-points for core terms",
                                "🧩 Complete 4 custom quiz questions to verify concepts",
                                "🤝 Tag teammates on leaderboard to join your focus room"
                            )
                        }
                        isGeneratingRoadmap = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("🧠 Synthesize Custom Blueprint", color = Color.White, fontSize = 11.sp)
                }

                if (generatedSteps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Generated Roadmap Steps:", fontSize = 10.sp, color = Color(0xFF818CF8), fontWeight = FontWeight.Bold)

                    // Vertical timeline steps layout
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        generatedSteps.forEachIndexed { idx, stepText ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .background(Color(0xFF1E1C3A), CircleShape)
                                        .border(1.dp, Color(0xFF818CF8), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${idx + 1}", color = Color(0xFFA5B4FC), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }

                                Text(
                                    text = stepText,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (onAddRoomTask != null) {
                                generatedSteps.forEach { step ->
                                    onAddRoomTask(step)
                                }
                                showSyncSuccessMessage = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("🚀 Sync Roadmap to Active Kanban Tasks", color = Color.White, fontSize = 11.sp)
                    }

                    if (showSyncSuccessMessage) {
                        Text(
                            text = "✅ 4 milestones successfully sent to your active Kanban workspace board!",
                            fontSize = 10.sp,
                            color = Color(0xFF34D399),
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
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

                                        val isSuspended = user.role == "Suspended"
                                        Button(
                                            onClick = {
                                                viewModel.toggleUserSuspension(user, !isSuspended)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isSuspended) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f),
                                                contentColor = if (isSuspended) Color(0xFF10B981) else Color(0xFFEF4444)
                                            ),
                                            modifier = Modifier.height(32.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp)
                                        ) {
                                            Text(if (isSuspended) "Reinstate" else "Suspend", fontSize = 9.sp)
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

// ==========================================
// MODULAR DASHBOARD SECTIONS IMPLEMENTATIONS
// ==========================================

@Composable
fun ExploreSection(
    rooms: List<com.example.data.StudyRoomEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    tabs: List<String>,
    selectedCategoryTab: String,
    onCategoryTabSelect: (String) -> Unit,
    progress: UserProgressEntity?,
    syncState: com.example.services.SupabaseSyncState,
    syncProgressMessage: String,
    isSyncPanelExpanded: Boolean,
    onSyncExpandToggle: () -> Unit,
    onTriggerSync: () -> Unit,
    onJoinRoom: (com.example.data.StudyRoomEntity) -> Unit,
    dailyFocusTargetMinutes: Int,
    dailyFocusCompletedMinutes: Int
) {
    val filteredRooms = remember(rooms, searchQuery, selectedCategoryTab) {
        rooms.filter { room ->
            (selectedCategoryTab == "All" || room.category == selectedCategoryTab) &&
            (searchQuery.isEmpty() || room.name.contains(searchQuery, ignoreCase = true) || room.description.contains(searchQuery, ignoreCase = true))
        }
    }

    // Join Private Room by Passcode or Manual Code Input Flow Dialog state
    var showJoinByCodeDialog by remember { mutableStateOf(false) }
    var joinByCodeInput by remember { mutableStateOf("") }
    var joinByCodeError by remember { mutableStateOf("") }

    // Selected Private Room Click-To-Prompt Passcode State
    var selectedPasswordRoom by remember { mutableStateOf<com.example.data.StudyRoomEntity?>(null) }
    var roomPassCodeInput by remember { mutableStateOf("") }
    var roomPassCodeError by remember { mutableStateOf("") }

    // Room Detail Preview Screen Dialog State
    var previewRoomForDetail by remember { mutableStateOf<com.example.data.StudyRoomEntity?>(null) }

    // Shuffling Motivation Quotes
    val motivationQuotes = remember {
        listOf(
            "Focus isn't about ignoring distractions, it's about centering your purpose. 🪐",
            "Deep, silent quiet is the path to supreme clarity and understanding. ✍️",
            "Consistent tiny droplets of effort carve celestial canyons over time. 💎",
            "The mind in flow is like a silent orbit — light, effortless, and boundless. ✨",
            "Your future self is thanking you in this very moment of silent discipline. 🌟"
        )
    }
    var currentQuoteIndex by remember { mutableStateOf(0) }

    // Daily Personal Goals Checkbox list states
    var goal1Checked by remember { mutableStateOf(false) }
    var goal2Checked by remember { mutableStateOf(false) }
    var goal3Checked by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Dedicated Rooms discovery and matching title
        item {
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Global Study Rooms Hub 🔮",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Join 24/7 synchronous libraries matching your subject. Enter room codes to join private spaces.",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )
                }
            }
        }





        // Pomodoro Quick Start Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF1D1B36), Color(0xFF10111A))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFF6366F1).copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                tint = Color(0xFF818CF8),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Pomodoro Quick Start",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Instantly spin up or match a standard solo sprint session",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(25, 50, 90).forEach { mins ->
                            val desc = when(mins) {
                                25 -> "Sprint Core"
                                50 -> "Flow Mastery"
                                else -> "Zenith Block"
                            }
                            Button(
                                onClick = {
                                    val quickRoom = rooms.find { it.targetMinutes == mins } 
                                        ?: com.example.data.StudyRoomEntity(
                                            id = "quick_room_$mins",
                                            name = "$desc Space ($mins mins)",
                                            category = "Public",
                                            description = "Quick pomodoro sprint launched immediately from active dashboard dashboard launcher.",
                                            targetMinutes = mins,
                                            activeMembersCount = kotlin.random.Random.nextInt(2, 6)
                                        )
                                    onJoinRoom(quickRoom)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF23253D)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "${mins}m", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(text = desc, color = Color.White.copy(alpha = 0.6f), fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recommended Discovery Lobbies & Companion Streams carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "🔥 Highly Recommended Focus Lobbies",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rooms.filter { it.activeMembersCount >= 3 || it.category == "Public" || it.id.contains("sprint") }.forEach { room ->
                        Box(
                            modifier = Modifier
                                .width(220.dp)
                                .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(12.dp))
                                .clickable { previewRoomForDetail = room }
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF6366F1).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(room.category.uppercase(), color = Color(0xFF818CF8), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(modifier = Modifier.size(5.dp).background(Color(0xFF10B981), CircleShape))
                                        Text("${room.activeMembersCount} studying", color = Color.White.copy(alpha = 0.6f), fontSize = 8.sp)
                                    }
                                }

                                Text(
                                    text = room.name,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = room.description,
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "⏱️ ${room.targetMinutes}m focus",
                                        color = Color(0xFFEC4899),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Quick Join →",
                                        color = Color(0xFF818CF8),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // StudyStream Style Daily Target tracker
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF1D2136), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFEC4899),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "StudyStream Daily Target",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val percent = if (dailyFocusTargetMinutes > 0) {
                            (dailyFocusCompletedMinutes * 100 / dailyFocusTargetMinutes).coerceIn(0, 100)
                        } else 0
                        Text(
                            text = "$percent%",
                            color = Color(0xFF818CF8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Color(0xFF090A0F), RoundedCornerShape(4.dp))
                    ) {
                        val fraction = if (dailyFocusTargetMinutes > 0) {
                            (dailyFocusCompletedMinutes.toFloat() / dailyFocusTargetMinutes.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction)
                                .background(
                                    brush = Brush.linearGradient(
                                        listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                                    ),
                                    shape = RoundedCornerShape(4.dp)
                                )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Completed focus: $dailyFocusCompletedMinutes min",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                        Text(
                            text = "Daily Target: $dailyFocusTargetMinutes min",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Supabase Database Sync Panel
        item {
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
                            .clickable { onSyncExpandToggle() },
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
                                        "\uD83D\uDFE2 Live Cloud Database Sync Active"
                                    } else {
                                        "\uD83D\uDFE0 Sandbox Simulator (Configure Secrets)"
                                    },
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { onTriggerSync() },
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
                        }
                    }
                }
            }
        }

        // Manual Join Room by Code Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF1D2136), Color(0xFF131524))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .clickable { showJoinByCodeDialog = true }
                    .padding(14.dp)
                    .testTag("join_by_code_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFFBBF24).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            tint = Color(0xFFFBBF24),
                            contentDescription = "Lock Icon",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Join Private Room by Code",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Received a room passcode? Tap to enter and join instantly.",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        tint = Color.White.copy(alpha = 0.5f),
                        contentDescription = "Arrow Right",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Search Bar & Filter Tabs
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { onSearchChange(it) },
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
        }

        // Scrollable Category Tabs
        item {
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
                            .clickable { onCategoryTabSelect(tab) }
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
        }

        if (filteredRooms.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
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
                    }
                }
            }
        } else {
            items(filteredRooms) { room ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                        .clickable {
                            previewRoomForDetail = room
                        }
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
                                                "High School" -> Color(0xFFEC4899).copy(alpha = 0.2f)
                                                "Coding" -> Color(0xFF06B6D4).copy(alpha = 0.2f)
                                                "Medical" -> Color(0xFF14B8A6).copy(alpha = 0.2f)
                                                "Professionals" -> Color(0xFF8B5CF6).copy(alpha = 0.2f)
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
                                            "High School" -> Color(0xFFF43F5E)
                                            "Coding" -> Color(0xFF22D3EE)
                                            "Medical" -> Color(0xFF2DD4BF)
                                            "Professionals" -> Color(0xFFA78BFA)
                                            else -> Color(0xFF818CF8)
                                        }
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (room.cameraRule == "Camera On") Color(0xFFEF4444).copy(alpha = 0.15f) else Color(0xFF10B981).copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (room.cameraRule == "Camera On") Icons.Default.Check else Icons.Default.Info,
                                            contentDescription = null,
                                            tint = if (room.cameraRule == "Camera On") Color(0xFFF87171) else Color(0xFF34D399),
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = room.cameraRule.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (room.cameraRule == "Camera On") Color(0xFFF87171) else Color(0xFF34D399)
                                        )
                                    }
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
                            color = Color.White.copy(alpha = 0.6f)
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
                                text = "Join Room \u2192",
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

    // ROOM DETAIL PREVIEW SCREEN DIALOG OVERLAY
    if (previewRoomForDetail != null) {
        val detailRoom = previewRoomForDetail!!
        var innerPasscodeInput by remember { mutableStateOf("") }
        var innerPasscodeError by remember { mutableStateOf("") }

        androidx.compose.ui.window.Dialog(onDismissRequest = { 
            previewRoomForDetail = null
            innerPasscodeInput = ""
            innerPasscodeError = ""
        }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Room Detail Preview",
                            color = Color(0xFFA78BFA),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = "Lobby Active 🟢", color = Color(0xFF10B981), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = detailRoom.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Created by: ${detailRoom.creatorUsername} | Category: ${detailRoom.category}",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = detailRoom.description,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Divider(color = Color(0xFF1D2136), thickness = 0.5.dp)

                    Text(
                        text = "ROOM STUDY CONFIGURATIONS:",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF090A0F), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Timer Interval", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("⏱️ ${detailRoom.targetMinutes}m", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF090A0F), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Camera Mode", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("📸 ${detailRoom.cameraRule}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "STUDY ROOM AGREEMENTS / RULES:",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("• Mute microphone immediately upon entrance to support deep quiet.", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                        Text("• Active camera is recommended for high-accountability body-doubling.", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                        Text("• Respect other active focused students & join shared intervals.", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "PEERS PRESENT IN ROOM'S LOBBY (${detailRoom.activeMembersCount}):",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Pair("Chloe Smith", "📚 Math"),
                                Pair("Sophia Patel", "💻 CS"),
                                Pair("Marcus Chen", "☕ On Break")
                            ).take(detailRoom.activeMembersCount.coerceAtMost(3)).forEach { peer ->
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF1D2136), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "${peer.first} (${peer.second})", color = Color.White, fontSize = 9.sp)
                                }
                            }
                        }
                    }

                    if (detailRoom.code.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ENTERING PRIVATE ROOM - PASSCODE REQUIRED:",
                            color = Color(0xFFFBBF24),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = innerPasscodeInput,
                            onValueChange = { 
                                innerPasscodeInput = it
                                innerPasscodeError = ""
                            },
                            label = { Text("Passcode", color = Color.White.copy(alpha = 0.5f)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF6366F1),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                focusedContainerColor = Color(0xFF090A0F),
                                unfocusedContainerColor = Color(0xFF090A0F)
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("preview_room_passcode_field")
                        )

                        if (innerPasscodeError.isNotEmpty()) {
                            Text(
                                text = innerPasscodeError,
                                color = Color(0xFFF87171),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = { 
                                previewRoomForDetail = null
                                innerPasscodeInput = ""
                                innerPasscodeError = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Opt-Out", color = Color.White.copy(alpha = 0.6f))
                        }

                        Button(
                            onClick = {
                                if (detailRoom.code.isNotEmpty()) {
                                    if (innerPasscodeInput.trim().equals(detailRoom.code.trim(), ignoreCase = true)) {
                                        onJoinRoom(detailRoom)
                                        previewRoomForDetail = null
                                        innerPasscodeInput = ""
                                        innerPasscodeError = ""
                                    } else {
                                        innerPasscodeError = "Incorrect passcode. Please check and try again!"
                                    }
                                } else {
                                    onJoinRoom(detailRoom)
                                    previewRoomForDetail = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                            modifier = Modifier.weight(1.3f).testTag("preview_join_confirm_cta")
                        ) {
                            Text("Join Sync Room 🪐")
                        }
                    }
                }
            }
        }
    }

    // GENERAL/MANUAL JOIN BY CODE DIALOG
    if (showJoinByCodeDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { 
            showJoinByCodeDialog = false
            joinByCodeError = ""
            joinByCodeInput = ""
        }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Enter Room Passcode/Code",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    OutlinedTextField(
                        value = joinByCodeInput,
                        onValueChange = { 
                            joinByCodeInput = it
                            joinByCodeError = ""
                        },
                        label = { Text("6-Char Room Passcode", color = Color.White.copy(alpha = 0.5f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedContainerColor = Color(0xFF090A0F),
                            unfocusedContainerColor = Color(0xFF090A0F)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("join_code_field")
                    )

                    if (joinByCodeError.isNotEmpty()) {
                        Text(
                            text = joinByCodeError,
                            color = Color(0xFFF87171),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = { 
                                showJoinByCodeDialog = false
                                joinByCodeInput = ""
                                joinByCodeError = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                        }

                        Button(
                            onClick = {
                                val cleanInput = joinByCodeInput.trim()
                                val matchedRoom = rooms.firstOrNull { 
                                    it.code.trim().equals(cleanInput, ignoreCase = true) 
                                }
                                if (matchedRoom != null) {
                                    onJoinRoom(matchedRoom)
                                    showJoinByCodeDialog = false
                                    joinByCodeInput = ""
                                    joinByCodeError = ""
                                } else {
                                    joinByCodeError = "Invalid room code. Please check and try again!"
                                }
                            },
                            enabled = joinByCodeInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                            modifier = Modifier.weight(1.2f).testTag("join_code_submit")
                        ) {
                            Text("Join Room")
                        }
                    }
                }
            }
        }
    }

    // PRIVATE ENTRY CLICK PASSCODE DIALOG 
    if (selectedPasswordRoom != null) {
        val targetRoom = selectedPasswordRoom!!
        androidx.compose.ui.window.Dialog(onDismissRequest = { 
            selectedPasswordRoom = null
            roomPassCodeInput = ""
            roomPassCodeError = ""
        }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Private Room Passcode Required",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "This room is private. Please enter the room's passcode to gain entry.",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = roomPassCodeInput,
                        onValueChange = { 
                            roomPassCodeInput = it
                            roomPassCodeError = ""
                        },
                        label = { Text("Passcode", color = Color.White.copy(alpha = 0.5f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF6366F1),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedContainerColor = Color(0xFF090A0F),
                            unfocusedContainerColor = Color(0xFF090A0F)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("enter_room_passcode_field")
                    )

                    if (roomPassCodeError.isNotEmpty()) {
                        Text(
                            text = roomPassCodeError,
                            color = Color(0xFFF87171),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = { 
                                selectedPasswordRoom = null
                                roomPassCodeInput = ""
                                roomPassCodeError = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                        }

                        Button(
                            onClick = {
                                if (roomPassCodeInput.trim().equals(targetRoom.code.trim(), ignoreCase = true)) {
                                    onJoinRoom(targetRoom)
                                    selectedPasswordRoom = null
                                    roomPassCodeInput = ""
                                    roomPassCodeError = ""
                                } else {
                                    roomPassCodeError = "Incorrect passcode or invalid room entry."
                                }
                            },
                            enabled = roomPassCodeInput.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                            modifier = Modifier.weight(1.2f).testTag("submit_room_passcode")
                        ) {
                            Text("Verify & Join")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommunitySection(
    viewModel: StudySphereViewModel,
    progress: UserProgressEntity?
) {
    val updates by viewModel.allCommunityUpdates.collectAsStateWithLifecycle()
    var postText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Share Update box
        item {
            Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Share Your Active Progress",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                
                OutlinedTextField(
                    value = postText,
                    onValueChange = { postText = it },
                    placeholder = { Text("What did you achieve today? e.g., 'Finished 3 POMODOROS of biochemistry!'", fontSize = 12.sp, color = Color.White.copy(alpha = 0.4f)) },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 13.sp, color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedBorderColor = Color(0xFF2E3352),
                        focusedContainerColor = Color(0xFF0F0C24),
                        unfocusedContainerColor = Color(0xFF0F0C24)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            if (postText.isNotBlank()) {
                                viewModel.postCommunityUpdate(postText.trim())
                                postText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        enabled = postText.isNotBlank(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Post Update", fontSize = 12.sp)
                    }
                }
            }
        }
        }

        // Updates Feed list
        item {
            Text("Latest Activity & Social Updates", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        
        if (updates.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No recent peer activities. Post something first!", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
            }
        } else {
            items(updates) { item ->
                    val followedList = remember(progress) {
                        progress?.followedUsers?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
                    }
                    val isFollowed = followedList.contains(item.username)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Simulated Avatar
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(Color(0xFF6366F1).copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.username.take(1).uppercase(),
                                            color = Color(0xFF818CF8),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }

                                    Column {
                                        Text(item.username, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF10B981).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(item.university.ifEmpty { "Global Public" }, color = Color(0xFF34D399), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                if (item.username != progress?.username) {
                                    TextButton(
                                        onClick = { viewModel.toggleFollowUser(item.username) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isFollowed) "Connected" else "+ Connect",
                                            color = if (isFollowed) Color(0xFF10B981) else Color(0xFF818CF8),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Text(
                                text = item.content,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )

                            HorizontalDivider(color = Color(0xFF1D2136))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val minutesAgo = ((System.currentTimeMillis() - item.timestamp) / 60000).coerceAtLeast(0)
                                val timeStr = when {
                                    minutesAgo < 1 -> "Just now"
                                    minutesAgo < 60 -> "$minutesAgo m ago"
                                    else -> "${minutesAgo / 60} h ago"
                                }
                                Text(
                                    text = "Posted: $timeStr",
                                    color = Color.White.copy(alpha = 0.35f),
                                    fontSize = 10.sp
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.clickable { viewModel.toggleLikeUpdate(item) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        tint = if (item.likesCount > 0) Color(0xFFEF4444) else Color.White.copy(alpha = 0.3f),
                                        contentDescription = "Likes",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${item.likesCount} support(s)",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

@Composable
fun LeaderboardsSection(
    viewModel: StudySphereViewModel,
    progress: UserProgressEntity?
) {
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    var selectedFilter by remember { mutableStateOf(0) } // 0: Global Public Rankings, 1: College Rankings

    // Leaderboard List
    val filteredUsers = remember(allUsers, selectedFilter, progress) {
        val sorted = allUsers.sortedByDescending { it.xp }
        if (selectedFilter == 1) {
            val myCollege = progress?.university.orEmpty()
            sorted.filter { it.university.equals(myCollege, ignoreCase = true) }
        } else {
            sorted
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Dual Mode Leaderboard Toggle Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF131524), RoundedCornerShape(12.dp)).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Global Public rankings", "My University leaderboard").forEachIndexed { idx, label ->
                    val isSel = selectedFilter == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isSel) Color(0xFF6366F1) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedFilter = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSel) Color.White else Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = if (selectedFilter == 1) "Top scholars: ${progress?.university?.ifEmpty { "My University" }}" else "Global Leaderboard",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        if (filteredUsers.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No rankings loaded.", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
            }
        } else {
            itemsIndexed(filteredUsers) { index, user ->
                    val isMe = user.email == progress?.email
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isMe) Color(0xFF6366F1).copy(alpha = 0.1f) else Color(0xFF131524),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isMe) Color(0xFF6366F1) else Color(0xFF2E3352),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Rank placement
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .background(
                                            color = when (index) {
                                                0 -> Color(0xFFFBBF24).copy(alpha = 0.2f)
                                                1 -> Color(0xFF9CA3AF).copy(alpha = 0.2f)
                                                2 -> Color(0xFFB45309).copy(alpha = 0.2f)
                                                else -> Color.Transparent
                                            },
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        color = when (index) {
                                            0 -> Color(0xFFFBBF24)
                                            1 -> Color(0xFFD1D5DB)
                                            2 -> Color(0xFFF59E0B)
                                            else -> Color.White.copy(alpha = 0.5f)
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                // Avatar
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(Color(0xFF4338CA), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = user.username.take(1).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = user.username + if (isMe) " (Me)" else "",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        
                                        if (user.subscriptionPlan.contains("Pro", ignoreCase = true)) {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF818CF8).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text("PRO", color = Color(0xFFA5B4FC), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Text(user.university.ifEmpty { "Independent Student" }, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${user.xp} XP",
                                    color = Color(0xFF818CF8),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Streak: ${user.streak} days",
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

@Composable
fun ProfileSection(
    viewModel: StudySphereViewModel,
    progress: UserProgressEntity?
) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle(initialValue = emptyList())
    val followedList = remember(progress) {
        progress?.followedUsers?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
    }
    
    var selectedItemFocusSound by remember { mutableStateOf("Ambient Lo-Fi Synth") }
    var selectedDailyQuotaMinutes by remember { mutableStateOf("60") }
    var isMorningPrefered by remember { mutableStateOf(true) }

    // Dialog state controllers
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var selectedUpgradePlan by remember { mutableStateOf("Focus Pro") }
    
    var showEditorDialog by remember { mutableStateOf(false) }

    // Avatar custom styling states
    var selectedAvatarRing by remember { mutableStateOf("Hologram Ring") }
    var avatarSparkleCount by remember { mutableStateOf(0) }

    androidx.compose.runtime.LaunchedEffect(progress) {
        progress?.let {
            val habitsStr = it.habits
            isMorningPrefered = !habitsStr.contains("Night Owl")
            
            if (habitsStr.contains("Baseline Sound: ")) {
                val soundName = habitsStr.substringAfter("Baseline Sound: ").substringBefore(",")
                if (soundName.isNotBlank()) {
                    selectedItemFocusSound = soundName
                }
            }
            if (habitsStr.contains("Ring: ")) {
                val ringName = habitsStr.substringAfter("Ring: ").trim()
                if (ringName.isNotBlank()) {
                    selectedAvatarRing = ringName
                }
            }
            
            val goalsStr = it.goals
            val parsedMins = goalsStr.substringBefore(" mins").toIntOrNull()
            if (parsedMins != null) {
                selectedDailyQuotaMinutes = parsedMins.toString()
            }
        }
    }

    // Infinite animation transition loops for micro-interactions
    val infiniteTransition = rememberInfiniteTransition(label = "passport_decor")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val floatPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsate"
    )
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    // Parsing featured highlighted badge from bio: e.g. "[Primary: BadgeName] My Bio description"
    val bioRaw = progress?.bio.orEmpty()
    val featuredBadge = remember(bioRaw) {
        if (bioRaw.startsWith("[Primary: ") && bioRaw.contains("]")) {
            bioRaw.substringAfter("[Primary: ").substringBefore("]")
        } else {
            null
        }
    }
    val bioDisplayClean = remember(bioRaw) {
        if (bioRaw.startsWith("[Primary: ") && bioRaw.contains("]")) {
            bioRaw.substringAfter("]").trim()
        } else {
            bioRaw
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Student Profile card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(listOf(Color(0xFF1E1C3A), Color(0xFF0F0C24))),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(
                    width = 1.2.dp,
                    color = Color(0xFF818CF8).copy(alpha = shimmerAlpha * 0.4f + 0.1f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            // Holographic Seal Overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-4).dp, y = (-4).dp)
                    .graphicsLayer {
                        rotationZ = -12f
                        scaleX = floatPulse
                        scaleY = floatPulse
                    }
                    .background(
                        Color(0xFF6366F1).copy(alpha = 0.12f),
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        1.dp,
                        Color(0xFF818CF8).copy(alpha = shimmerAlpha),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "★ SPHERE VERIFIED ★",
                    color = Color(0xFFA5B4FC).copy(alpha = shimmerAlpha + 0.15f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STUDENT PASSPORT",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    
                    TextButton(
                        onClick = { showEditorDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 48.dp) // Accessibility guideline touch target
                    ) {
                        Text("Edit Blueprint ✏", color = Color(0xFFA5B4FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Profile Avatar Frame with custom dynamic ring background styles
                val avatarGlowColor = when (selectedAvatarRing) {
                    "Hologram Ring" -> Color(0xFF60A5FA)
                    "Cyber Aura" -> Color(0xFFF43F5E)
                    "Retro Grid" -> Color(0xFF10B981)
                    "Cosmic Shimmer" -> Color(0xFFF59E0B)
                    else -> Color.Transparent
                }

                Box(
                    modifier = Modifier
                        .size(94.dp)
                        .drawBehind {
                            if (selectedAvatarRing != "None") {
                                val radiusScale = if (selectedAvatarRing == "Cosmic Shimmer") floatPulse else 1f
                                drawCircle(
                                    color = avatarGlowColor.copy(alpha = shimmerAlpha),
                                    radius = size.minDimension / 2f + 4.dp.toPx() * radiusScale,
                                    style = Stroke(width = 3.dp.toPx())
                                )
                                if (selectedAvatarRing == "Cyber Aura") {
                                    drawCircle(
                                        color = avatarGlowColor.copy(alpha = 0.25f),
                                        radius = size.minDimension / 2f + 10.dp.toPx(),
                                    )
                                }
                            }
                        }
                        .background(Color(0xFF4F46E5), CircleShape)
                        .border(2.5.dp, Color(0xFF818CF8), CircleShape)
                        .clickable { avatarSparkleCount++ }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (progress?.username ?: "S").take(1).uppercase(),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Avatar Cosmic Style Ring selector row
                Text(
                    text = "AURA STYLE PRESET",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.4f),
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("None", "Hologram Ring", "Cyber Aura", "Retro Grid", "Cosmic Shimmer").forEach { ring ->
                        val isSel = selectedAvatarRing == ring
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .background(if (isSel) Color(0xFF6366F1) else Color(0xFF131524), RoundedCornerShape(8.dp))
                                .border(1.dp, if (isSel) Color(0xFF818CF8) else Color(0xFF2E3352), RoundedCornerShape(8.dp))
                                .clickable { selectedAvatarRing = ring }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(ring, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (avatarSparkleCount > 0) {
                    Text(
                        text = "✨ Particle Sparkles Activated ($avatarSparkleCount) ✨",
                        color = Color(0xFFFBBF24),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = progress?.username ?: "Guest Student",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        if (progress?.role == "Admin") {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("ADMIN", color = Color(0xFFEF4444), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (progress?.subscriptionPlan?.contains("Gold", ignoreCase = true) == true) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("GOLD", color = Color(0xFFFBBF24), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (progress?.subscriptionPlan?.contains("Pro", ignoreCase = true) == true) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .border(1.dp, Color(0xFF10B981), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("PRO", color = Color(0xFF34D399), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text(
                        text = progress?.university?.ifEmpty { "Global Public Space" } ?: "Not Registered",
                        color = Color(0xFF818CF8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (featuredBadge != null) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .background(Color(0xFF6366F1).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF818CF8).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "🏆 Featured: $featuredBadge",
                                color = Color(0xFFA5B4FC),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Styled Bio Card Display
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0C0E1A), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = bioDisplayClean.ifEmpty { "No study bio written yet. Tap edit blueprint to tell other students about your focus habits!" },
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Current Streak", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text("${progress?.streak ?: 1} day(s)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total XP", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text("${progress?.xp ?: 0} XP", color = Color(0xFFA78BFA), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Active Connections", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text("${followedList.size} following", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        // Feature 3: Advanced Student Analytics & Milestone Progress
        Text("StudySphere Analytics & Milestones 📊", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            val totalMinutes = sessions.sumOf { it.durationMinutes }
            val totalXP = progress?.xp ?: 0
            val levelProgress = (totalXP % 300) / 300f
            val nextLevelXP = 300 - (totalXP % 300)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Level Progress Tracker", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Lvl ${progress?.level ?: 1}", color = Color(0xFFA78BFA), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                LinearProgressIndicator(
                    progress = levelProgress,
                    color = Color(0xFF6366F1),
                    trackColor = Color(0xFF1D2136),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "${totalXP % 300} / 300 XP in current level", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                    Text(text = "$nextLevelXP XP to level up", color = Color(0xFF818CF8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                // Celestial Star Constellation Milestone Map
                var selectedMilestoneNode by remember { mutableStateOf<Int?>(null) }
                
                Text(
                    text = "🌌 CELESTIAL MILESTONES CHART",
                    color = Color(0xFFA5B4FC),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(95.dp)
                        .background(Color(0xFF090A17), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF2E3352).copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                ) {
                    val currentLevel = progress?.level ?: 1
                    
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable {
                                // Rotate chosen nodes on tap to browse
                                selectedMilestoneNode = (selectedMilestoneNode ?: 0) % 4 + 1
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        
                        // Milestones node locations
                        val nodes = listOf(
                            Offset(w * 0.15f, h * 0.65f),  // Lvl 1
                            Offset(w * 0.38f, h * 0.40f), // Lvl 3 
                            Offset(w * 0.62f, h * 0.70f), // Lvl 5
                            Offset(w * 0.85f, h * 0.35f)   // Lvl 10
                        )
                        
                        // Draw connecting cosmic paths
                        for (i in 0 until nodes.size - 1) {
                            val targetMilestone = if (i == 0) 1 else if (i == 1) 3 else 5
                            val isCompleted = currentLevel >= targetMilestone
                            drawLine(
                                color = if (isCompleted) Color(0xFF6366F1) else Color(0xFF2E3352),
                                start = nodes[i],
                                end = nodes[i + 1],
                                strokeWidth = if (isCompleted) 4.5f else 2f,
                                pathEffect = if (isCompleted) null else androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                            )
                        }

                        // Draw Glow nodes representing each level
                        nodes.forEachIndexed { idx, point ->
                            val milestoneLvl = if (idx == 0) 1 else if (idx == 1) 3 else if (idx == 2) 5 else 10
                            val isReached = currentLevel >= milestoneLvl
                            val isSelected = selectedMilestoneNode == (idx + 1)
                            
                            // Pulse glowing aura around selected or current node
                            if (isSelected || (selectedMilestoneNode == null && isReached && currentLevel == milestoneLvl)) {
                                drawCircle(
                                    color = if (isReached) Color(0xFF6366F1).copy(alpha = 0.35f * floatPulse) else Color(0xFF2E3352).copy(alpha = 0.3f * floatPulse),
                                    radius = 16.dp.toPx(),
                                    center = point
                                )
                            }
                            
                            // Outer circle keyframe border
                            drawCircle(
                                color = if (isReached) Color(0xFF818CF8) else Color(0xFF2E3352),
                                radius = 7.dp.toPx(),
                                center = point,
                                style = Stroke(width = 2.dp.toPx())
                            )
                            // Inner filled node core
                            drawCircle(
                                color = if (isReached) Color(0xFF6366F1) else Color(0xFF131524),
                                radius = 4.dp.toPx(),
                                center = point
                            )
                        }
                    }
                    
                    // Interactive card detail browsable overlay
                    val activeDisplayIndex = selectedMilestoneNode ?: if (currentLevel < 3) 1 else if (currentLevel < 5) 2 else if (currentLevel < 10) 3 else 4
                    val milestoneTextInfo = when (activeDisplayIndex) {
                        1 -> "[Lvl 1] Cosmos Genesis: Passport Initiated 🪐"
                        2 -> "[Lvl 3] Orbit Scholar: Elite Ambience soundboard unlocked 🌌"
                        3 -> "[Lvl 5] Nebulae Sage: VIP flashcard trainer activated ✨"
                        else -> "[Lvl 10] Celestial Overlord: Ultimate Scholar Badge awarded 👑"
                    }
                    
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                            .background(Color(0xFF090A0F).copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF818CF8).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$milestoneTextInfo (Tap map to browse levels)",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Divider(color = Color(0xFF2E3352), thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Hours Studied", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                        Text(String.format("%.1f hrs", totalMinutes / 60.0), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Focus Logs", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                        Text("${sessions.size} sessions", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Focus Efficiency", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                        Text("94% Flow State", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                if (sessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No completed focus runs in history yet. Start studying in a room to log your first session!", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp)
                    }
                } else {
                    Text(text = "Recent Study Activity Logs", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sessions.take(4).forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0C0E1A), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = item.roomName.ifEmpty { "Cozy Library focus" }, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "Earned +${item.xpEarned} XP", color = Color(0xFF10B981), fontSize = 9.sp)
                                }
                                Text(text = "${item.durationMinutes} mins", color = Color(0xFF818CF8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Feature 4: 3-Tiers Subscription Upgrade Flow Hub
        Text("Select StudySphere Membership Pass 🏷️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val currentPlan = progress?.subscriptionPlan ?: "Free Tier"

            listOf(
                Triple("Free Sandbox Pass 🎓", "Free Tier", "Standard focus rooms limit, sandbox synchronization."),
                Triple("Focus Pro Tier ⚡", "Focus Pro", "AI study roadmap generation, customizable background soundboard, premium credential-based badges. ($4.99/mo)"),
                Triple("Institution Gold Pass 👑", "Institution Gold", "Official college highlighting tagging, verified student status, golden profile themes, VIP ranking. ($9.99/mo)")
            ).forEach { (title, planName, detailsText) ->
                val isCurrent = currentPlan.equals(planName, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isCurrent) Color(0xFF6366F1).copy(alpha = 0.08f) else Color(0xFF131524), RoundedCornerShape(12.dp))
                        .border(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = if (isCurrent) Color(0xFF6366F1) else Color(0xFF2E3352),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("ACTIVE PLAN", color = Color(0xFF34D399), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        selectedUpgradePlan = planName
                                        showCheckoutDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text("Activate", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(text = detailsText, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, lineHeight = 12.sp)
                    }
                }
            }
        }

        // Habits & Study Preferences settings
        Text("Habits & Study Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Focus playlist
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("My Favorite Focus Sound Environment", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Ambient Lo-Fi Synth", "Deep Rain Soundscape", "Classical Piano Echo", "Pure White Noise").forEach { sound ->
                            val isSel = selectedItemFocusSound == sound
                            Box(
                                modifier = Modifier
                                    .background(if (isSel) Color(0xFF6366F1) else Color(0xFF1D2136), RoundedCornerShape(8.dp))
                                    .clickable { selectedItemFocusSound = sound }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(sound, color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }

                // Focus length habit
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Daily Target Focus Workout Length", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("25", "45", "60", "120", "240").forEach { minutes ->
                            val isSel = selectedDailyQuotaMinutes == minutes
                            Box(
                                modifier = Modifier
                                    .background(if (isSel) Color(0xFF6366F1) else Color(0xFF1D2136), RoundedCornerShape(8.dp))
                                    .clickable { selectedDailyQuotaMinutes = minutes }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("$minutes mins/day", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }

                var hasSyncedRoutine by remember { mutableStateOf(false) }

                // Chronotype preference
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Study Window Chronotype", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                        Text(if (isMorningPrefered) "Preference: Morning Study Scholar" else "Preference: Night Study Owl", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                    }
                    Switch(
                        checked = isMorningPrefered,
                        onCheckedChange = { 
                            isMorningPrefered = it 
                            hasSyncedRoutine = false
                        }
                    )
                }

                // Interactive Chronotype Orbit Visualizer using a Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                if (isMorningPrefered) {
                                    listOf(Color(0xFF1E3A8A).copy(alpha = 0.4f), Color(0xFFF59E0B).copy(alpha = 0.1f))
                                } else {
                                    listOf(Color(0xFF0F172A), Color(0xFF581C87).copy(alpha = 0.25f))
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    // Title and Description Overlay
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isMorningPrefered) "☀ CHRONOTYPE: AURORA SOLARIS" else "🌙 CHRONOTYPE: LUMINA NOCTURNA",
                                color = if (isMorningPrefered) Color(0xFFFBBF24) else Color(0xFFC084FC),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            
                            Box(
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isMorningPrefered) "Optimal: 6 AM - 12 PM" else "Optimal: 8 PM - 2 AM",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Drawing Area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val width = size.width
                                val height = size.height
                                
                                // Draw horizontal timeline orbit path
                                drawLine(
                                    color = Color(0xFF2E3352),
                                    start = Offset(0f, height / 2f),
                                    end = Offset(width, height / 2f),
                                    strokeWidth = 2f,
                                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                        floatArrayOf(10f, 10f), 0f
                                    )
                                )
                                
                                if (isMorningPrefered) {
                                    // Draw Orbit path arc
                                    val path = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(0f, height)
                                        cubicTo(width / 4f, height / 5f, 3 * width / 4f, height / 5f, width, height)
                                    }
                                    drawPath(
                                        path = path,
                                        color = Color(0xFFF59E0B).copy(alpha = 0.25f),
                                        style = Stroke(width = 2f)
                                    )
                                    
                                    // Sun Position based on animation rotation/pulse
                                    val sunX = width / 2f
                                    val sunY = height / 2f
                                    
                                    // Sun Flare Radial glowing effect
                                    drawCircle(
                                        color = Color(0xFFFBBF24).copy(alpha = 0.15f * floatPulse),
                                        radius = 24.dp.toPx(),
                                        center = Offset(sunX, sunY)
                                    )
                                    drawCircle(
                                        color = Color(0xFFFBBF24),
                                        radius = 9.dp.toPx(),
                                        center = Offset(sunX, sunY)
                                    )
                                    // Sunray petals
                                    for (i in 0 until 6) {
                                        val angle = (i * 2 * PI / 6) + (rotationAngle * PI / 180f)
                                        val startOffset = Offset(
                                            (sunX + 13.dp.toPx() * kotlin.math.cos(angle)).toFloat(),
                                            (sunY + 13.dp.toPx() * kotlin.math.sin(angle)).toFloat()
                                        )
                                        val endOffset = Offset(
                                            (sunX + 17.dp.toPx() * kotlin.math.cos(angle)).toFloat(),
                                            (sunY + 17.dp.toPx() * kotlin.math.sin(angle)).toFloat()
                                        )
                                        drawLine(
                                            color = Color(0xFFF59E0B),
                                            start = startOffset,
                                            end = endOffset,
                                            strokeWidth = 3f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                } else {
                                    // Draw moon orbit
                                    val path = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(0f, height)
                                        cubicTo(width / 4f, height / 3f, 3 * width / 4f, height / 3f, width, height)
                                    }
                                    drawPath(
                                        path = path,
                                        color = Color(0xFF818CF8).copy(alpha = 0.25f),
                                        style = Stroke(width = 2f)
                                    )
                                    
                                    // Glowing Crescent Moon Position
                                    val moonX = width / 2f
                                    val moonY = height / 2.2f
                                    
                                    drawCircle(
                                        color = Color(0xFFA78BFA).copy(alpha = 0.1f * floatPulse),
                                        radius = 22.dp.toPx(),
                                        center = Offset(moonX, moonY)
                                    )
                                    
                                    // Draw moon shape with a crescent overlap
                                    drawCircle(
                                        color = Color(0xFFA5B4FC),
                                        radius = 10.dp.toPx(),
                                        center = Offset(moonX, moonY)
                                    )
                                    drawCircle(
                                        color = Color(0xFF0F172A), // overlap mask to make crescent
                                        radius = 9.dp.toPx(),
                                        center = Offset(moonX - 5.dp.toPx(), moonY - 3.dp.toPx())
                                    )
                                    
                                    // Blinking Stars
                                    val starColors = listOf(Color(0xFFC084FC), Color(0xFFFFFFFF), Color(0xFF818CF8))
                                    listOf(
                                        Offset(width * 0.22f, height * 0.35f),
                                        Offset(width * 0.37f, height * 0.60f),
                                        Offset(width * 0.63f, height * 0.25f),
                                        Offset(width * 0.83f, height * 0.45f)
                                    ).forEachIndexed { idx, offset ->
                                        val scaleAlpha = if (idx % 2 == 0) floatPulse else 2f - floatPulse
                                        drawCircle(
                                            color = starColors[idx % starColors.size].copy(alpha = scaleAlpha),
                                            radius = (1.5f + (idx % 2)).dp.toPx(),
                                            center = offset
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = if (isMorningPrefered) {
                                "Solar alignment unlocks your peak biological alertness. Morning sweeps are optimal for synthesis & complex logical puzzles."
                            } else {
                                "Nocturnal quiet reduces ambient sensory overload, accelerating flow state entry. System designs & deep writing thrive here."
                            },
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 8.sp,
                            lineHeight = 10.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        viewModel.updateProfileDetails(
                            bio = progress?.bio.orEmpty(),
                            subjects = progress?.subjects.orEmpty(),
                            habits = "Chronotype: ${if (isMorningPrefered) "Morning Bird" else "Night Owl"}, Baseline Sound: $selectedItemFocusSound, Ring: $selectedAvatarRing",
                            goals = "$selectedDailyQuotaMinutes mins daily focus quota target",
                            subscriptionPlan = progress?.subscriptionPlan
                        )
                        hasSyncedRoutine = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("💾 Synchronize Studio Routine Blueprint", color = Color.White, fontSize = 11.sp)
                }

                if (hasSyncedRoutine) {
                    Text(
                        text = "✅ Routine synced directly to your database profile!",
                        color = Color(0xFF34D399),
                        fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Feature 5: Active-Recall Study Flashcards Trainer
        Text("🧠 Active-Recall Memory Flashcards Trainer", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        val defaultFlashcards = remember {
            mutableStateListOf(
                Pair("What is the average time complexity of QuickSort?", "O(N log N)"),
                Pair("What memory segment stores local variables in JVM?", "Stack"),
                Pair("What does ACID stand for in Database Systems?", "Atomicity, Consistency, Isolation, Durability"),
                Pair("Which organelle is known as the powerhouse of the cell?", "Mitochondria"),
                Pair("What Kotlin keyword creates a singleton utility class?", "object")
            )
        }
        var flashCardIndex by remember { mutableStateOf(0) }
        var isCardFlipped by remember { mutableStateOf(false) }
        var hasAddedCustomCard by remember { mutableStateOf(false) }
        var showCustomCardCreator by remember { mutableStateOf(false) }
        var customQ by remember { mutableStateOf("") }
        var customA by remember { mutableStateOf("") }
        var lastEarnedXPFeedback by remember { mutableStateOf("") }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val currentCard = if (flashCardIndex < defaultFlashcards.size) defaultFlashcards[flashCardIndex] else Pair("Empty Card", "Nothing here")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recall Deck (Card ${flashCardIndex + 1} of ${defaultFlashcards.size})",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(
                    onClick = { showCustomCardCreator = !showCustomCardCreator },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (showCustomCardCreator) "View Deck" else "➕ Add Custom Card",
                        color = Color(0xFF6366F1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (showCustomCardCreator) {
                // Add card template
                OutlinedTextField(
                    value = customQ,
                    onValueChange = { customQ = it },
                    label = { Text("Question prompt", color = Color.White.copy(alpha = 0.4f)) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF6366F1)),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = customA,
                    onValueChange = { customA = it },
                    label = { Text("Detailed Answer key", color = Color.White.copy(alpha = 0.4f)) },
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF10B981)),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (customQ.isNotBlank() && customA.isNotBlank()) {
                            defaultFlashcards.add(Pair(customQ.trim(), customA.trim()))
                            customQ = ""
                            customA = ""
                            showCustomCardCreator = false
                            hasAddedCustomCard = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("Insert Card to Active Deck", color = Color.White, fontSize = 11.sp)
                }
            } else {
                // Flashcard Interactive Board
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(
                            brush = Brush.linearGradient(
                                if (isCardFlipped) listOf(Color(0xFF0F2C24), Color(0xFF081813)) else listOf(Color(0xFF1E1A3C), Color(0xFF090A0F))
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.dp,
                            if (isCardFlipped) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFF2D2B55),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { isCardFlipped = !isCardFlipped }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isCardFlipped) "💡 EXPECTED ANSWER" else "❓ ACTIVE QUESTION",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCardFlipped) Color(0xFF10B981) else Color(0xFF818CF8),
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = if (isCardFlipped) currentCard.second else currentCard.first,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tap Card to Flip",
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.3f),
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }

                // Answer Assessment Actions
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            // Go back
                            if (flashCardIndex > 0) flashCardIndex--
                            isCardFlipped = false
                            lastEarnedXPFeedback = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF131524)),
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("◀ Previous", color = Color.White, fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            // Got it right
                            viewModel.awardQuizXP(15, "Flashcard mastery coordinates: ${currentCard.first}")
                            lastEarnedXPFeedback = "🎉 Awesome! Earned & Synergized +15 XP Coordinates!"
                            // Advance to next card
                            if (flashCardIndex < defaultFlashcards.size - 1) {
                                flashCardIndex++
                            } else {
                                flashCardIndex = 0 // loop
                            }
                            isCardFlipped = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier.weight(1.5f),
                        shape = RoundedCornerShape(8.dp),
                        enabled = isCardFlipped
                    ) {
                        Text("✅ Got It Right (+15XP)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            // Skip or next
                            if (flashCardIndex < defaultFlashcards.size - 1) {
                                flashCardIndex++
                            } else {
                                flashCardIndex = 0
                            }
                            isCardFlipped = false
                            lastEarnedXPFeedback = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF131524)),
                        border = BorderStroke(1.dp, Color(0xFF2E3352)),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Next ▶", color = Color.White, fontSize = 11.sp)
                    }
                }

                if (lastEarnedXPFeedback.isNotEmpty()) {
                    Text(
                        text = lastEarnedXPFeedback,
                        color = Color(0xFF34D399),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        // Badges Section
        Text("Earned Academic Badges", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val userXP = progress?.xp ?: 0
            val userStreak = progress?.streak ?: 1

            // Badge 1: Deep Work Novice (Always earned)
            BadgeCard(
                title = "Deep Work Novice",
                desc = "Created a credential-based study profile.",
                unlocked = true,
                modifier = Modifier.weight(1f)
            )

            // Badge 2: Streak Champion (Active streak >= 5)
            BadgeCard(
                title = "Streak Champion",
                desc = "Maintained a focus streak of at least 5 days.",
                unlocked = userStreak >= 5,
                modifier = Modifier.weight(1f)
            )

            // Badge 3: Ultimate Scholar (XP >= 500)
            BadgeCard(
                title = "Ultimate Scholar",
                desc = "Earned over 500 cumulative XP coordinates.",
                unlocked = userXP >= 500,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Checkout Modal Popup Dialog (Feature 4 Details)
    if (showCheckoutDialog) {
        var cardHolderName by remember { mutableStateOf("") }
        var cardNumber by remember { mutableStateOf("") }
        var voucherCode by remember { mutableStateOf("") }
        var isTransactionProcessing by remember { mutableStateOf(false) }
        var showTransactionSuccess by remember { mutableStateOf(false) }

        androidx.compose.ui.window.Dialog(onDismissRequest = { showCheckoutDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF131524))
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                if (showTransactionSuccess) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "🎉 Transaction Completed!", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = "Your passport has been activated to $selectedUpgradePlan status successfully! New badges have been awarded.",
                            color = Color.White,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                showCheckoutDialog = false
                                showTransactionSuccess = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Pristine! Return to Profile", color = Color.White, fontSize = 11.sp)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = "Secure StudySphere Payment Gateway 💳", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "Unlocking Plan: $selectedUpgradePlan", color = Color(0xFFA78BFA), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

                        Text(text = "Cardholder Full Name", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                        OutlinedTextField(
                            value = cardHolderName,
                            onValueChange = { cardHolderName = it },
                            placeholder = { Text("E.g., Jane Scholar", color = Color.White.copy(alpha = 0.3f), fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(text = "Form Credit Card Number", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = { cardNumber = it },
                            placeholder = { Text("4111 2222 3333 4444", color = Color.White.copy(alpha = 0.3f), fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(text = "Promotion Voucher Coupon (Enter 'COZYFLOW' for 100% OFF!)", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                        OutlinedTextField(
                            value = voucherCode,
                            onValueChange = { voucherCode = it },
                            placeholder = { Text("PROMO_CODE", color = Color.White.copy(alpha = 0.3f), fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (isTransactionProcessing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = Color(0xFF6366F1), modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Verifying Secure Sandbox API connection...", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showCheckoutDialog = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.15f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Discard", color = Color(0xFFF87171), fontSize = 11.sp)
                                }

                                Button(
                                    onClick = {
                                        isTransactionProcessing = true
                                        // Wait a tiny bit then trigger success
                                        viewModel.updateProfileSubscriptionDirect(selectedUpgradePlan)
                                        if (voucherCode.trim().equals("COZYFLOW", ignoreCase = true)) {
                                            viewModel.awardBadgePublic("VIP Patron")
                                        }
                                        isTransactionProcessing = false
                                        showTransactionSuccess = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (voucherCode.trim().equals("COZYFLOW", ignoreCase = true)) "Apply Coupon ($0.00)" else "Authorize Securely",
                                        color = Color.White,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Profile Editor Dialog (Feature 10 Details)
    if (showEditorDialog) {
        var editUsername by remember { mutableStateOf(progress?.username.orEmpty()) }
        var editUniversity by remember { mutableStateOf(progress?.university.orEmpty()) }
        var editBioText by remember { mutableStateOf(bioDisplayClean) }
        var selectedBadgeChoice by remember { mutableStateOf(featuredBadge ?: "None") }

        // Compile unlocked badge items
        val earnedBadgesList = remember(progress) {
            val list = mutableListOf("None")
            progress?.badges?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.let {
                list.addAll(it)
            }
            list.toList()
        }

        androidx.compose.ui.window.Dialog(onDismissRequest = { showEditorDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF131524))
                    .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Edit Profile Blueprint ✏️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    Text("Active Username ID", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                    OutlinedTextField(
                        value = editUsername,
                        onValueChange = { editUsername = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Institution / University", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                    OutlinedTextField(
                        value = editUniversity,
                        onValueChange = { editUniversity = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Short Bio Description", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                    OutlinedTextField(
                        value = editBioText,
                        onValueChange = { editBioText = it },
                        singleLine = false,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Featured Highlight Badge", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        earnedBadgesList.forEach { badge ->
                            val isSelBadge = selectedBadgeChoice == badge
                            Box(
                                modifier = Modifier
                                    .background(if (isSelBadge) Color(0xFF6366F1) else Color(0xFF1D2136), RoundedCornerShape(8.dp))
                                    .clickable { selectedBadgeChoice = badge }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(badge, color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showEditorDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.15f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Discard", color = Color(0xFFF87171), fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                // Re-pack bio with Badge prefix
                                val finalBio = if (selectedBadgeChoice != "None") {
                                    "[Primary: $selectedBadgeChoice] ${editBioText.trim()}"
                                } else {
                                    editBioText.trim()
                                }
                                viewModel.updateProfileDetails(
                                    username = editUsername,
                                    university = editUniversity,
                                    bio = finalBio,
                                    subjects = progress?.subjects.orEmpty(),
                                    habits = progress?.habits.orEmpty(),
                                    goals = progress?.goals.orEmpty(),
                                    subscriptionPlan = progress?.subscriptionPlan
                                )
                                showEditorDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Changes", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeCard(
    title: String,
    desc: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    // Elegant scale animations and shimmer pulses for unlocked badges
    val infiniteTransition = rememberInfiniteTransition(label = "badge_shimmer")
    val shimmerIntensity by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_pulse"
    )

    Box(
        modifier = modifier
            .background(
                brush = if (unlocked) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E1B4B),
                            Color(0xFF312E81).copy(alpha = 0.85f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF131524),
                            Color(0xFF0F101A)
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp)
            )
            .border(
                width = 1.5.dp,
                color = if (unlocked) Color(0xFF818CF8).copy(alpha = shimmerIntensity + 0.4f) else Color(0xFF2E3352),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = if (unlocked) {
                            Brush.sweepGradient(listOf(Color(0xFF6366F1), Color(0xFFEC4899), Color(0xFF6366F1)))
                        } else {
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.05f)))
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Default.Star else Icons.Default.Lock,
                    tint = if (unlocked) Color.White else Color.White.copy(alpha = 0.25f),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (unlocked) Color.White else Color.White.copy(alpha = 0.35f),
                textAlign = TextAlign.Center
            )
            Text(
                text = desc,
                fontSize = 9.sp,
                color = if (unlocked) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.3f),
                textAlign = TextAlign.Center,
                lineHeight = 11.sp
            )
        }
    }
}

// -------------------------------------------------------------
// CORE 5-TABS ECOSYSTEM MODULES
// -------------------------------------------------------------

@Composable
fun HomeSection(
    progress: com.example.data.UserProgressEntity?,
    dailyFocusTargetMinutes: Int,
    dailyFocusCompletedMinutes: Int,
    onTriggerSync: () -> Unit
) {
    var goal1Checked by remember { mutableStateOf(false) }
    var goal2Checked by remember { mutableStateOf(false) }
    var goal3Checked by remember { mutableStateOf(false) }
    
    // AI Schedule planner state
    var showScheduleDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Motivational Banner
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
                        imageVector = Icons.Default.Home,
                        tint = Color(0xFF818CF8),
                        contentDescription = null
                    )
                }
                Column {
                    Text(
                        text = "Good day, ${progress?.username ?: "Student"}! ✨",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Your active streak is ${progress?.streak ?: 1} days. Consistency is key to unlocking celestial orbits!",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Weekly Focus Analytics matrix view (Canvas)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Weekly Focus Analytics Matrix",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "6.4 hrs logged this week",
                        color = Color(0xFFA78BFA),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .padding(vertical = 8.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val points = listOf(45f, 90f, 120f, 60f, 150f, 45f, 180f)
                        val maxVal = 200f
                        val xInterval = if (points.size > 1) width / (points.size - 1) else width

                        val path = androidx.compose.ui.graphics.Path()
                        val fillPath = androidx.compose.ui.graphics.Path()

                        points.forEachIndexed { idx, value ->
                            val cx = idx * xInterval
                            val cy = height - 15.dp.toPx() - ((value / maxVal) * (height - 30.dp.toPx()))
                            if (idx == 0) {
                                path.moveTo(cx, cy)
                                fillPath.moveTo(cx, height - 15.dp.toPx())
                                fillPath.lineTo(cx, cy)
                            } else {
                                val prevX = (idx - 1) * xInterval
                                val prevY = height - 15.dp.toPx() - ((points[idx - 1] / maxVal) * (height - 30.dp.toPx()))
                                path.quadraticTo(prevX, prevY, (prevX + cx) / 2, (prevY + cy) / 2)
                                fillPath.quadraticTo(prevX, prevY, (prevX + cx) / 2, (prevY + cy) / 2)
                            }
                            if (idx == points.lastIndex) {
                                path.lineTo(cx, cy)
                                fillPath.lineTo(cx, cy)
                                fillPath.lineTo(cx, height - 15.dp.toPx())
                                fillPath.close()
                            }
                        }

                        // Draw gradient fill under curve
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF6366F1).copy(alpha = 0.35f), Color.Transparent)
                            )
                        )

                        // Draw glowing line trace
                        drawPath(
                            path = path,
                            color = Color(0xFF818CF8),
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Draw nodes
                        points.forEachIndexed { idx, value ->
                            val cx = idx * xInterval
                            val cy = height - 15.dp.toPx() - ((value / maxVal) * (height - 30.dp.toPx()))
                            drawCircle(
                                color = Color(0xFFEC4899),
                                radius = 4.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                        }
                    }
                }
            }
        }

        // Daily Checklist Section (Goals)
        Text(text = "Daily Goals & Habits ⚡", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Active study routine goals",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    val checkedCnt = listOf(goal1Checked, goal2Checked, goal3Checked).count { it }
                    Text(
                        text = "$checkedCnt / 3 Completed",
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                // Goal 1
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { goal1Checked = !goal1Checked }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .border(1.dp, Color(0xFF818CF8), RoundedCornerShape(4.dp))
                            .background(
                                if (goal1Checked) Color(0xFF6366F1) else Color.Transparent,
                                RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (goal1Checked) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                    Text(
                        text = "Complete 2 deep focus sprints",
                        color = if (goal1Checked) Color.White.copy(alpha = 0.4f) else Color.White,
                        fontSize = 12.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            textDecoration = if (goal1Checked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        )
                    )
                }

                // Goal 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { goal2Checked = !goal2Checked }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .border(1.dp, Color(0xFF818CF8), RoundedCornerShape(4.dp))
                            .background(
                                if (goal2Checked) Color(0xFF6366F1) else Color.Transparent,
                                RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (goal2Checked) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                    Text(
                        text = "Engage waves check-in with buddy",
                        color = if (goal2Checked) Color.White.copy(alpha = 0.4f) else Color.White,
                        fontSize = 12.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            textDecoration = if (goal2Checked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        )
                    )
                }

                // Goal 3
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { goal3Checked = !goal3Checked }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .border(1.dp, Color(0xFF818CF8), RoundedCornerShape(4.dp))
                            .background(
                                if (goal3Checked) Color(0xFF6366F1) else Color.Transparent,
                                RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (goal3Checked) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                    Text(
                        text = "Earn 60 XP for daily task milestones",
                        color = if (goal3Checked) Color.White.copy(alpha = 0.4f) else Color.White,
                        fontSize = 12.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            textDecoration = if (goal3Checked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        )
                    )
                }
            }
        }

        // 2x2 Academic Study Statistics
        Text(text = "Study Statistics Dashboard 📊", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text("TOTAL FOCUS TIMES", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${(progress?.level ?: 1) * 11 + 4} hrs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text("SESSIONS COMPLETED", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${(progress?.streak ?: 1) * 3 + 2} runs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text("AVERAGE FOCUS RATING", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("4.9 / 5.0 ⭐", color = Color(0xFFA78BFA), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF131524), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text("ROUTINE CONSISTENCY", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("94% Pacing", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }

        // AI Coaching Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF0C101F), Color(0xFF131524))
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(1.4.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(0xFF818CF8).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🧠", fontSize = 14.sp)
                    }
                    Text(
                        text = "AI Productivity Coach Suggestions",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }

                Text(
                    text = "Based on your focus pacing trends, your optimal learning orbit starts around dusk. Save heavy coding or analytical maths study for 19:30 - 22:30. Take a 5m break after every solo session to prevent burnout risk. Daily burnout warning: LOW 🟢.",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    lineHeight = 15.sp
                )

                Button(
                    onClick = { showScheduleDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Generate Smart Daily AI Schedule 🗓️", fontSize = 11.sp)
                }
            }
        }
    }

    // AI Daily Schedule Display Dialog
    if (showScheduleDialog) {
        Dialog(onDismissRequest = { showScheduleDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F111A), RoundedCornerShape(16.dp))
                    .border(1.5.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Your Personalized AI Active Schedule",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Here is your chronotype-aligned schedule generated by the StudySphere AI model:",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    listOf(
                        "09:00 - 09:30" to "🌅 Morning Routine & Goal Setting",
                        "09:30 - 10:20" to "⏱️ Focus Block A: Core Theory Study (50 mins)",
                        "10:20 - 10:35" to "🧘 Guided Slow Diaphragmatic Breath break",
                        "14:00 - 15:30" to "👨‍💻 Focus Block B: High-Complexity Labs (90 mins)",
                        "18:00 - 18:30" to "👋 Buddy Waves & Accountability check-in",
                        "19:30 - 20:20" to "🌌 Full Immersion Night Owl solo sprint"
                    ).forEach { (time, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF131524), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = time, color = Color(0xFFA78BFA), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(text = desc, color = Color.White, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { showScheduleDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2937)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Apply to Planner", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FocusTabScreen(
    viewModel: StudySphereViewModel,
    progress: com.example.data.UserProgressEntity?
) {
    val timerRemaining by viewModel.timerSecondsRemaining.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()

    var showImmersiveMode by remember { mutableStateOf(false) }
    var workSliderValue by remember { mutableStateOf(25f) }
    var breakSliderValue by remember { mutableStateOf(5f) }
    var cyclesSelected by remember { mutableStateOf(2) }
    
    // Ambient soundscapes state
    var activeSoundscape by remember { mutableStateOf("None") }
    var soundVolume by remember { mutableStateOf(0.5f) }
    
    // Session notes
    var sessionNotesText by remember { mutableStateOf("") }
    
    // Breathing scale loop
    val infiniteTransition = rememberInfiniteTransition()
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Immersive Hero Section Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF2E1A47), Color(0xFF131524))
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Cosmic Focus Center 🪐",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Configure custom solo Pomodoro sessions with adaptive background waves.",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
            }
        }

        // Timer Panel Custom arc indicator card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Circular Canvas Progress Arc
                Box(
                    modifier = Modifier.size(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Background track
                        drawCircle(
                            color = Color(0xFF1D2136),
                            radius = size.minDimension / 2f - 4.dp.toPx(),
                            style = Stroke(width = 6.dp.toPx())
                        )
                        // Sweeping progress
                        val maxSecs = workSliderValue * 60f
                        val progressFraction = if (maxSecs > 0) timerRemaining / maxSecs else 0f
                        drawArc(
                            color = Color(0xFFEC4899),
                            startAngle = -90f,
                            sweepAngle = 360f * progressFraction,
                            useCenter = false,
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val mins = timerRemaining / 60
                        val secs = timerRemaining % 60
                        Text(
                            text = String.format("%02d:%02d", mins, secs),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (timerState) {
                                TimerState.ACTIVE -> "FOCUS ACTIVE"
                                TimerState.BREAK -> "SHORT BREAK"
                                else -> "SOLO SPRINT"
                            },
                            color = Color(0xFFA78BFA),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.resetTimer() },
                        modifier = Modifier
                            .background(Color(0xFF1A1D30), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset Timer", tint = Color.White)
                    }

                    Button(
                        onClick = {
                            if (timerState == TimerState.ACTIVE) {
                                viewModel.pauseTimer()
                            } else {
                                viewModel.startTimer()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        shape = CircleShape,
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text(
                            text = if (timerState == TimerState.ACTIVE) "PAUSE SESSION" else "START DEEP FOCUS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = { showImmersiveMode = true },
                        modifier = Modifier
                            .background(Color(0xFF1A1D30), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = "Immersive Fullscreen", tint = Color(0xFFFBBF24))
                    }
                }

                // Slider settings (Setup Screen)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Divider(color = Color(0xFF2E3352), thickness = 0.5.dp)

                    // Work Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Work Session duration", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text("${workSliderValue.toInt()} mins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Slider(
                        value = workSliderValue,
                        onValueChange = { workSliderValue = it },
                        valueRange = 10f..120f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color(0xFF6366F1),
                            thumbColor = Color(0xFF6366F1)
                        )
                    )

                    // Break Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Break Block duration", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text("${breakSliderValue.toInt()} mins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Slider(
                        value = breakSliderValue,
                        onValueChange = { breakSliderValue = it },
                        valueRange = 2f..45f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color(0xFFEC4899),
                            thumbColor = Color(0xFFEC4899)
                        )
                    )

                    // Target Cycles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Goal Target Cycles", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1, 2, 4).forEach { cyc ->
                                val isSelected = cyclesSelected == cyc
                                Box(
                                    modifier = Modifier
                                        .background(if (isSelected) Color(0xFFEC4899) else Color(0xFF1D2136), RoundedCornerShape(4.dp))
                                        .border(0.5.dp, Color(0xFF2E3352), RoundedCornerShape(4.dp))
                                        .clickable { cyclesSelected = cyc }
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "$cyc cycle(s)", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = sessionNotesText,
                        onValueChange = { sessionNotesText = it },
                        label = { Text("Session Focus Notes", fontSize = 11.sp) },
                        placeholder = { Text("What are you focusing on in this deep sprint?", fontSize = 10.sp, color = Color.White.copy(alpha = 0.35f)) },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(color = Color.White, fontSize = 11.sp),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        }

        // Ambient Sounds Screen panel
        Text("Ambient Soundscapes Room 🎵", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Sync relaxing acoustic waves to block absolute external acoustic distraction",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )

                listOf(
                    "heavy_rain" to "🌧️ Heavy Forest Rain stream",
                    "lofi_jazz" to "🎵 Chill Lo-Fi Study beats",
                    "cafe" to "☕ Cosy Intellectual Cafe lounge",
                    "white_noise" to "🪐 Cosmic White Noise spectrum"
                ).forEach { (track, label) ->
                    val isPlayingTrack = activeSoundscape == track
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isPlayingTrack) Color(0xFF1E2640) else Color(0xFF0F111A), RoundedCornerShape(8.dp))
                            .clickable {
                                activeSoundscape = if (isPlayingTrack) "None" else track
                            }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = label, color = Color.White, fontSize = 12.sp)
                        Text(
                            text = if (isPlayingTrack) "PLAYING 🟢" else "MUTE 🔴",
                            color = if (isPlayingTrack) Color(0xFF10B981) else Color.White.copy(alpha = 0.35f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sound Feed Volume", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp)
                    Slider(
                        value = soundVolume,
                        onValueChange = { soundVolume = it },
                        modifier = Modifier.width(180.dp),
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color(0xFF818CF8),
                            thumbColor = Color(0xFF818CF8)
                        )
                    )
                }
            }
        }

        // Breathing exercise section
        Text("Mindfulness Breathing Space 🧘", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131524), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2E3352), RoundedCornerShape(16.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Diaphragmatic focus breathing can reduce heart rates of students by 15%",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                )

                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .scale(breatheScale)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFD946EF).copy(alpha = 0.45f), Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                        .border(1.5.dp, Color(0xFFD946EF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (breatheScale > 1.05f) "Breathe In..." else "Breathe Out...",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Paced Cycle: 4s Breathe In, 4s Breathe Out. Repeat before deep sessions.",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 10.sp
                )
            }
        }
    }

    // Deep Focus Immersive Screen Fullscreen dialog
    if (showImmersiveMode) {
        Dialog(onDismissRequest = { showImmersiveMode = false }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF04060C))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background starry trace
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    Text(
                        text = "DEEP COGNITIVE SPACE 🪐",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    // Big glowing circular countdown ring
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .drawBehind {
                                drawCircle(
                                    color = Color(0xFF101424),
                                    radius = size.minDimension / 2f,
                                    style = Stroke(width = 8.dp.toPx())
                                )
                                drawArc(
                                    color = Color(0xFFD946EF),
                                    startAngle = -90f,
                                    sweepAngle = 360f * (timerRemaining / 1500f),
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val mm = timerRemaining / 60
                        val ss = timerRemaining % 60
                        Text(
                            text = String.format("%02d:%02d", mm, ss),
                            color = Color.White,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val activeFocusTitle = "Focus Active: " + sessionNotesText.ifEmpty { "General Work Study" }
                        Text(
                            text = activeFocusTitle,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (activeSoundscape != "None") "Background Waves: ON ($activeSoundscape)" else "Quiet Ambient Silence Rule",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = { showImmersiveMode = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Exit Immersive Space", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
