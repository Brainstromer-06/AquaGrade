@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.fish_edible_test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.* // Keep Material 3 imports
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.BorderStroke
import androidx.navigation.NavHostController // Import NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fish_edible_test.ui.SplashScreen
import com.example.fish_edible_test.ui.StudentProfileScreen
import kotlinx.coroutines.launch

// Removed Activity definition from this file. See MainActivity.kt for the Activity entry point.

// --- Navigation Screens ---
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Assessment : Screen("assessment")
    object PrawnAssessment : Screen("prawn_assessment")
    object Dashboard : Screen("dashboard")
    object Guidelines : Screen("guidelines")
    object History : Screen("history")
    object Profile : Screen("profile")
    object FishDetail : Screen("fish_detail/{fishId}") {
        const val FISH_ID_ARG = "fishId"
        fun createRoute(fishId: Int) = "fish_detail/$fishId"
    }
}

// ===== Ocean themed helpers =====
@Composable

private fun HeaderSection(
    firstName: String,
    tagline: String,
    onLanguageClick: () -> Unit = {}
) {
    val language = LocalAppLanguage.current

    val greeting = if (firstName.isNotBlank()) {
        when (language) {
            AppLanguage.ENGLISH -> "Welcome back, $firstName"
            AppLanguage.HINDI -> "वापसी स्वागत है, $firstName"
            AppLanguage.MARATHI -> "पुन्हा स्वागत आहे, $firstName"
        }
    } else {
        when (language) {
            AppLanguage.ENGLISH -> "Welcome"
            AppLanguage.HINDI -> "स्वागत है"
            AppLanguage.MARATHI -> "स्वागत"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        // LEFT — TEXT
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = greeting,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = tagline,
                color = Color(0xFFE0F7FA),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // RIGHT — BIGGER, CLEAN ICON WITHOUT BACKGROUND
        IconButton(
            onClick = onLanguageClick,
            modifier = Modifier
                .size(45.dp)     // 🔥 bigger icon button
        ) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = "Change Language",
                tint = Color.White,
                modifier = Modifier.size(30.dp) // 🔥 bigger icon itself
            )
        }
    }
}



@Composable
fun InitialBadge(initial: String) {
    if (initial.isBlank()) return
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = initial, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AnimatedActionCard(
    title: String,
    subtitle: String,
    gradient: Brush,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 1.02f else 1f)
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .scale(scale),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = null,
        elevation = CardDefaults.cardElevation(8.dp),
        interactionSource = interaction
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(gradient)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) { icon() }

            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color(0xFF111827), fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFF6B7280), fontSize = 12.sp)
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF9CA3AF))
        }
    }
}

@Composable
private fun BubbleLayer() {
    val infinite = rememberInfiniteTransition()
    val bubbles = remember {
        List(15) {
            val start = (it * 300L) % 3000L
            BubbleSpec(
                x = (10 + it * 20).toFloat(),
                size = (8 + (it % 5) * 3).dp,
                duration = 6000L + start,
                delay = start
            )
        }
    }
    // Create animated progress values in composable scope
    val progresses = bubbles.map { b ->
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(b.duration.toInt(), delayMillis = b.delay.toInt(), easing = LinearEasing))
        ).value
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val h = size.height
        val w = size.width
        bubbles.forEachIndexed { index, b ->
            val prog = progresses[index]
            val y = h - prog * (h + 100f)
            drawCircle(Color.White.copy(alpha = 0.15f), radius = b.size.toPx()/2, center = androidx.compose.ui.geometry.Offset(b.x/100f * w, y))
        }
    }
}

private data class BubbleSpec(val x: Float, val size: Dp, val duration: Long, val delay: Long)

@Composable
private fun WaveLayer() {
    val infinite = rememberInfiniteTransition()
    val offset1 by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(5000, easing = LinearEasing)))
    val offset2 by infinite.animateFloat(1f, 0f, infiniteRepeatable(tween(7000, easing = LinearEasing)))
    Canvas(modifier = Modifier.fillMaxSize()) {
        val h = size.height
        val w = size.width
        fun path(offset: Float, amp: Float): Path {
            return Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.8f)
                for (i in 0..10) {
                    val x = i / 10f * w
                    val y = h * 0.8f + kotlin.math.sin((i / 10f + offset) * 6.28318f) * amp
                    lineTo(x, y.toFloat())
                }
                lineTo(w, h)
                close()
            }
        }
        drawPath(path(offset1, 16f), Brush.verticalGradient(listOf(Color(0x3300FFFF), Color.Transparent)), style = Fill)
        drawPath(path(offset2, 24f), Brush.verticalGradient(listOf(Color(0x2200FFFF), Color.Transparent)), style = Fill)
    }
}

@Composable
private fun CoralLayer() {
    val infinite = rememberInfiniteTransition()
    val rot by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Reverse)
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val h = size.height
        val w = size.width
        val baseY = h * 0.9f
        // Left coral (soft pink)
        val left = Path().apply {
            moveTo(w * 0.1f, baseY)
            cubicTo(w * 0.12f, baseY - 80f, w * 0.15f, baseY - 120f, w * 0.18f, baseY - 60f)
            cubicTo(w * 0.2f, baseY - 40f, w * 0.22f, baseY - 10f, w * 0.24f, baseY)
            close()
        }
        rotate(degrees = rot, pivot = androidx.compose.ui.geometry.Offset(w * 0.18f, baseY - 60f)) {
            drawPath(left, color = Color(0x55FF6B9D), style = Fill)
        }
        // Right coral (soft orange)
        val right = Path().apply {
            moveTo(w * 0.9f, baseY)
            cubicTo(w * 0.88f, baseY - 90f, w * 0.85f, baseY - 140f, w * 0.82f, baseY - 70f)
            cubicTo(w * 0.8f, baseY - 50f, w * 0.78f, baseY - 20f, w * 0.76f, baseY)
            close()
        }
        rotate(degrees = -rot, pivot = androidx.compose.ui.geometry.Offset(w * 0.82f, baseY - 70f)) {
            drawPath(right, color = Color(0x55FFA500), style = Fill)
        }
    }
}

@Composable
private fun FooterSection() {
    val language = LocalAppLanguage.current
    val message = localizedText(
        language,
        "Ensuring seafood quality & safety",
        "समुद्री भोजन की गुणवत्ता और सुरक्षा सुनिश्चित करना",
        "समुद्री अन्नाची गुणवत्ता आणि सुरक्षितता सुनिश्चित करणे"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(8.dp))
        Text("✓", fontSize = 18.sp, color = Color.White)
        Text(message, color = Color(0xFFE0F7FA))
        Spacer(Modifier.width(8.dp))
    }
}

@Composable
private fun OnlineChip() {
    val language = LocalAppLanguage.current
    val label = localizedText(language, "Online", "ऑनलाइन", "ऑनलाइन")
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FishEdibleApp() {
    FishEdibleTheme {
        val navController = rememberNavController()
        val context = LocalContext.current
        var currentLanguage by rememberSaveable { mutableStateOf(AppLanguage.ENGLISH) }

        CompositionLocalProvider(
            LocalAppLanguage provides currentLanguage,
            LocalLanguageUpdater provides { newLang -> currentLanguage = newLang }
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Splash.route
            ) {
                // Splash Screen
                composable(Screen.Splash.route) {
                    SplashScreen(
                        onNavigateToMain = {
                            // Navigate to Dashboard on Get Started
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Splash.route) { inclusive = false }
                            }
                        }
                    )
                }

                // Welcome Screen removed per request

                // Dashboard Screen
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        onNewAssessment = { navController.navigate(Screen.Assessment.route) },
                        onPrawnAssessment = { navController.navigate(Screen.PrawnAssessment.route) },
                        onHistory = { navController.navigate(Screen.History.route) },
                        onGuidelines = { navController.navigate(Screen.Guidelines.route) },
                        onProfile = { navController.navigate(Screen.Profile.route) },
                        onSplash = { navController.navigate(Screen.Splash.route) },
                        onLogout = {
                            navController.navigate(Screen.Splash.route) {
                                popUpTo(Screen.Splash.route) { inclusive = false }

                            }
                        }

                    )
                }

                // Assessment Screen
                composable(Screen.Assessment.route) {
                    FishAssessmentScreen(
                        onBack = { navController.popBackStack() },
                        onFishSelected = { fishId ->
                            navController.navigate(Screen.FishDetail.createRoute(fishId))

                        },
                        onSaved = {
                            // After save, return to Dashboard
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Dashboard.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.PrawnAssessment.route) {
                    PrawnAssessmentScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Dashboard.route) { inclusive = true }
                            }
                        }
                    )
                }

                // Fish Detail Screen Destination
                composable(
                    route = Screen.FishDetail.route, // Use the route pattern
                    // Define the integer argument
                    arguments = listOf(navArgument(Screen.FishDetail.FISH_ID_ARG) {
                        type = NavType.IntType
                    })
                ) { backStackEntry ->
                    // Extract the fishId argument (provide default 0 if null)
                    val fishId =
                        backStackEntry.arguments?.getInt(Screen.FishDetail.FISH_ID_ARG) ?: 0
                    // Call the FishDetailScreen Composable
                    FishDetailScreen(
                        fishId = fishId,
                        onBack = { navController.popBackStack() } // Handle back navigation
                    )
                }

                // Guidelines Screen
                composable(Screen.Guidelines.route) {
                    GuidelinesScreen(
                        onBack = { navController.popBackStack() },
                        onStartNewAssessment = { navController.navigate(Screen.Assessment.route) },
                        onStartPrawnAssessment = { navController.navigate(Screen.PrawnAssessment.route) }
                    )
                }

                // Assessment History Screen
                composable(Screen.History.route) {
                    AssessmentHistoryScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                // Student Profile Screen
                composable(Screen.Profile.route) {
                    StudentProfileScreen(
                        onBack = { navController.popBackStack() },
                        context = context,
                        onCompleted = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Splash.route) { inclusive = false }
                            }
                        }
                    )
                }
            } // End of CompositionLocalProvider
        } // End of FishEdibleTheme
    }
}

// Removed older DashboardScreen variant to avoid overload conflicts.

// Removed older ActionCard variant to avoid overload conflicts.

@Composable
fun DashboardScreen(
    // ✅ Added navigation callbacks
    onNewAssessment: () -> Unit = {},
    onPrawnAssessment: () -> Unit = {},
    onHistory: () -> Unit = {},
    onGuidelines: () -> Unit = {},
    onProfile: () -> Unit = {},
    onSplash: () -> Unit = {}, // New callback for splash screen navigation
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("UserProfile", android.content.Context.MODE_PRIVATE) }
    val name = prefs.getString("name", "") ?: ""
    val firstName = name.trim().split(" ").firstOrNull().orEmpty()
    var showProfileDialog by remember { mutableStateOf(false) }
    val repo = remember { com.example.fish_edible_test.data.AssessmentRepository(context) }
    val scope = rememberCoroutineScope()
    var showLanguageMenu by remember { mutableStateOf(false) }
    val language = LocalAppLanguage.current
    val setLanguage = LocalLanguageUpdater.current
    val tr = rememberTranslator()
    val tagline = tr(
        "Ready to assess seafood quality?",
        "क्या आप समुद्री भोजन की गुणवत्ता जांचने के लिए तैयार हैं?",
        "समुद्री अन्नाची गुणवत्ता तपासायला तयार आहात?"
    )
    val profileTitle = tr("Profile", "प्रोफ़ाइल", "प्रोफाइल")
    val profileSubtitle = tr("Manage your account", "अपना खाता प्रबंधित करें", "आपले खाते व्यवस्थापित करा")
    val fishTitle = tr("Fish Assessment", "मछली आकलन", "माशांचे मूल्यमापन")
    val fishSubtitle = tr("Assess fish freshness", "मछली की ताजगी जांचें", "माशांचा ताजेपणा तपासा")
    val prawnTitle = tr("Prawn Assessment", "झींगा आकलन", "कोळंबी मूल्यमापन")
    val prawnSubtitle = tr("Evaluate prawn batches", "झींगा खेप का मूल्यांकन करें", "कोळंबी खेप तपासा")
    val historyTitle = tr("Assessment History", "मूल्यांकन इतिहास", "मूल्यमापन इतिहास")
    val historySubtitle = tr("View past assessments", "पिछले आकलन देखें", "मागील मूल्यमापन पहा")
    val guidelineTitle = tr("Guidelines", "दिशानिर्देश", "मार्गदर्शक सूचना")
    val guidelineSubtitle = tr("Learn assessment criteria", "मूल्यांकन मानदंड जानें", "मूल्यमापन निकष जाणून घ्या")
    val logoutLabel = tr("Logout", "लॉगआउट", "लॉगआउट")
    val languageMenuTitle = tr("Language options", "भाषा विकल्प", "भाषा पर्याय")
    val languageNames = when (language) {
        AppLanguage.ENGLISH -> mapOf(
            AppLanguage.ENGLISH to "English",
            AppLanguage.HINDI to "Hindi",
            AppLanguage.MARATHI to "Marathi"
        )
        AppLanguage.HINDI -> mapOf(
            AppLanguage.ENGLISH to "अंग्रेज़ी",
            AppLanguage.HINDI to "हिंदी",
            AppLanguage.MARATHI to "मराठी"
        )
        AppLanguage.MARATHI -> mapOf(
            AppLanguage.ENGLISH to "इंग्रजी",
            AppLanguage.HINDI to "हिंदी",
            AppLanguage.MARATHI to "मराठी"
        )
    }
    val profileDialogTitle = tr("Complete your profile", "अपनी प्रोफ़ाइल पूरी करें", "आपली प्रोफाइल पूर्ण करा")
    val profileDialogMessage = tr(
        "Please complete your profile before starting a new assessment.",
        "कृपया नया आकलन शुरू करने से पहले अपनी प्रोफ़ाइल पूरी करें।",
        "नवे मूल्यमापन सुरू करण्यापूर्वी कृपया आपली प्रोफाइल पूर्ण करा."
    )
    val profileDialogConfirm = tr("Complete Now", "अभी पूरा करें", "आता पूर्ण करा")
    val profileDialogCancel = tr("Cancel", "रद्द करें", "रद्द करा")

    // Background gradient (static)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF1976D2), // lighter top blue
                        Color(0xFF0D47A1)  // deeper bottom blue
                    )
                )
            )
            .padding(16.dp)
    ) {
        // Subtle bubbles background (non-blocking)
        Canvas(modifier = Modifier.matchParentSize()) {
            val bubbleColors = listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.06f))
            val bubbleCount = 18
            val rnd = kotlin.random.Random(42)
            repeat(bubbleCount) {
                val x = rnd.nextFloat() * size.width
                val y = rnd.nextFloat() * size.height
                val r = (6 + rnd.nextInt(12)).toFloat()
                drawCircle(color = bubbleColors[it % bubbleColors.size], radius = r, center = androidx.compose.ui.geometry.Offset(x, y))
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top content area takes available space; footer pinned at bottom without extra gaps
            Column(modifier = Modifier.weight(1f, fill = true)) {
                // Add a little space from the very top
                Spacer(Modifier.height(12.dp))
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderSection(
                        firstName = firstName,
                        tagline = tagline,
                        onLanguageClick = { showLanguageMenu = true }
                    )


                    // Solid, clearly visible language button on the top‑right
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { showLanguageMenu = true },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = languageMenuTitle,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showLanguageMenu,
                            onDismissRequest = { showLanguageMenu = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = languageNames[AppLanguage.ENGLISH] ?: "English",
                                        color = Color.Black
                                    )
                                },
                                onClick = {
                                    setLanguage(AppLanguage.ENGLISH)
                                    showLanguageMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = languageNames[AppLanguage.HINDI] ?: "Hindi",
                                        color = Color.Black
                                    )
                                },
                                onClick = {
                                    setLanguage(AppLanguage.HINDI)
                                    showLanguageMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = languageNames[AppLanguage.MARATHI] ?: "Marathi",
                                        color = Color.Black
                                    )
                                },
                                onClick = {
                                    setLanguage(AppLanguage.MARATHI)
                                    showLanguageMenu = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))

                AnimatedActionCard(
                    title = profileTitle,
                    subtitle = profileSubtitle,
                    gradient = Brush.horizontalGradient(listOf(Color(0xFF29B6F6), Color(0xFF1E88E5))),
                    icon = {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.White)
                    },
                    onClick = onProfile
                )

                AnimatedActionCard(
                    title = fishTitle,
                    subtitle = fishSubtitle,
                    gradient = Brush.horizontalGradient(listOf(Color(0xFF8EC5FF), Color(0xFF5AA7FF))),
                    icon = {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White, modifier = Modifier.rotate(180f))
                    },
                    onClick = {
                        val hasName = !prefs.getString("name", null).isNullOrBlank()
                        if (hasName) onNewAssessment() else showProfileDialog = true
                    }
                )

                AnimatedActionCard(
                    title = prawnTitle,
                    subtitle = prawnSubtitle,
                    gradient = Brush.horizontalGradient(listOf(Color(0xFF9CFFFA), Color(0xFF4DD0E1))),
                    icon = {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
                    },
                    onClick = {
                        val hasName = !prefs.getString("name", null).isNullOrBlank()
                        if (hasName) onPrawnAssessment() else showProfileDialog = true
                    }
                )

                AnimatedActionCard(
                    title = historyTitle,
                    subtitle = historySubtitle,
                    gradient = Brush.horizontalGradient(listOf(Color(0xFF7DA2FF), Color(0xFF477AFF))),
                    icon = {
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.White)
                    },
                    onClick = onHistory
                )

                AnimatedActionCard(
                    title = guidelineTitle,
                    subtitle = guidelineSubtitle,
                    gradient = Brush.horizontalGradient(listOf(Color(0xFF85E3FF), Color(0xFF4BC1FF))),
                    icon = { Icon(Icons.Default.Info, contentDescription = null, tint = Color.White) },
                    onClick = onGuidelines
                )

                Spacer(Modifier.height(12.dp))
            }

            // Logout button (gradient + press scale)
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(targetValue = if (pressed) 0.98f else 1f, label = "logoutScale")
                Button(
                    onClick = {
                        // Clear profile details on logout
                        prefs.edit().clear().apply()
                        // Also clear the student_profile_prefs store
                        try {
                            val sp = context.getSharedPreferences("student_profile_prefs", android.content.Context.MODE_PRIVATE)
                            sp.edit().clear().apply()
                        } catch (_: Exception) {}
                        scope.launch {
                            try { repo.clearAllAssessments() } catch (_: Exception) {}
                            onLogout()
                        }
                    },
                    interactionSource = interaction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .scale(scale),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFef4444), Color(0xFFec4899)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(logoutLabel, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            Spacer(Modifier.height(8.dp))
            FooterSection()
        }

        // Profile required dialog
        if (showProfileDialog) {
            AlertDialog(
                onDismissRequest = { showProfileDialog = false },
                title = { Text(profileDialogTitle) },
                text = { Text(profileDialogMessage) },
                confirmButton = {
                    TextButton(onClick = { showProfileDialog = false; onProfile() }) { Text(profileDialogConfirm) }
                },
                dismissButton = { TextButton(onClick = { showProfileDialog = false }) { Text(profileDialogCancel) } }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class) // ✅ Added for Card click
@Composable
fun ActionCard(title: String, subtitle: String, onClick: () -> Unit = {}) {
    Card(
        onClick = onClick, // ✅ Make card clickable
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp) // ✅ This is the correct M3 elevation
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically // ✅ Added for better alignment
        ) {
            Column(modifier = Modifier.weight(1f)) { // ✅ Added weight
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.Gray)
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
fun RecentActivityCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp) // ✅ Correct M3 elevation
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.Gray)
        }
    }
}


// --- Welcome Screen Composable ---
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit = {}, // Callback for button click
    onLogout: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("UserProfile", android.content.Context.MODE_PRIVATE) }
    val name = remember { prefs.getString("name", "") ?: "" }
    val initial = remember(name) {
        val t = name.trim()
        if (t.isEmpty()) "?" else t.substring(0, 1).uppercase()
    }
    // Define background gradient
    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1E8B9C), // Teal
            Color(0xFF0E5F9C)  // Deep Blue
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradient) // Apply gradient background
    ) {
        // Top-right initial and Logout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            // Circular initial badge (uses drawable circle_bg via AndroidView in layout below)
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { ctx ->
                    android.widget.TextView(ctx).apply {
                        text = initial
                        setTextColor(android.graphics.Color.WHITE)
                        textSize = 14f
                        gravity = android.view.Gravity.CENTER
                        setBackgroundResource(R.drawable.circle_bg)
                        setPadding(0, 0, 0, 0)
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            (32 * ctx.resources.displayMetrics.density).toInt(),
                            (32 * ctx.resources.displayMetrics.density).toInt()
                        )
                    }
                },
                modifier = Modifier.size(32.dp)
            )
        }
        val welcomeScroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(welcomeScroll)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally // Center content horizontally
        ) {

            // Top section with Icon and Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center // Center content vertically
            ) {
                // Fish Icon inside a styled Box
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape) // Circular shape
                        .background(Color(0xCC2EBEF8)) // Semi-transparent blue background
                        .padding(24.dp),
                    contentAlignment = Alignment.Center // Center icon inside Box
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img), // Ensure 'img' drawable exists
                        contentDescription = stringResource(id = R.string.fish_icon_content_desc),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // App Title
                Text(
                    text = "AquaGrade",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // App Tagline
                Text(
                    text = stringResource(id = R.string.welcome_tagline),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White.copy(alpha = 0.8f), // Slightly transparent white
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(48.dp)) // Increased spacing

                // Welcome Message Section
                Text(
                    text = stringResource(id = R.string.welcome_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(id = R.string.welcome_description),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 16.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp) // Add horizontal padding
                )

                Spacer(modifier = Modifier.height(48.dp)) // Increased spacing

                // Buttons Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp), // Padding for buttons column
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp) // Space between buttons
                ) {
                    // Get Started Button
                    Button(
                        onClick = onGetStarted, // Trigger navigation callback
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White, // White background
                            contentColor = Color(0xFF007BFF) // Blue text
                        ),
                        shape = RoundedCornerShape(20.dp), // Rounded corners
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp,
                            pressedElevation = 2.dp
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.get_started),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    // Learn More Button (Outlined style)
                    OutlinedButton(
                        onClick = { /* TODO: Implement Learn More action */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White // White text
                        ),
                        // Define the border using BorderStroke directly
                        border = BorderStroke(width = 1.dp, color = Color.White), // ✅ Correct way
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.learn_more),
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }

                    // Logout Button
                    OutlinedButton(
                        onClick = {
                            prefs.edit().clear().apply()
                            onLogout()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(width = 1.dp, color = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(text = "Logout")
                    }
                } // End of Buttons Column

                Spacer(modifier = Modifier.height(32.dp))

                // Feature Icons Row (Using Emojis)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly // Distribute icons evenly
                ) {
                    // Feature 1: Assessment
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(80.dp) // Fixed width for alignment
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)) // Semi-transparent background
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✅", style = MaterialTheme.typography.bodyLarge) // Emoji icon
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(id = R.string.assessment),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            ),
                            fontSize = 12.sp
                        )
                    }

                    // Feature 2: Instant Results
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(80.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📈", style = MaterialTheme.typography.bodyLarge) // Emoji icon
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(id = R.string.instant_results),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            ),
                            fontSize = 12.sp
                        )
                    }

                    // Feature 3: Save History
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(80.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💾", style = MaterialTheme.typography.bodyLarge) // Emoji icon
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(id = R.string.save_history),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            ),
                            fontSize = 12.sp
                        )
                    }
                } // End of Feature Icons Row
            } // End of Top Section Column

            Spacer(modifier = Modifier.height(24.dp)) // Spacing before bottom icons

            // Bottom Feature Icons Row (Using Android Drawables)
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Assessment Icon
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_edit),
                        contentDescription = stringResource(id = R.string.assessment_icon_content_desc),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.assessment),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    )
                }

                // Instant Results Icon
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_compass),
                        contentDescription = stringResource(id = R.string.instant_results_icon_content_desc),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.instant_results),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    )
                }

                // Save History Icon
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_save),
                        contentDescription = stringResource(id = R.string.save_history_icon_content_desc),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.save_history),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    )
                }
            } // End of Bottom Feature Icons Row
        } // End of Main Column
    } // End of Box
}


// --- Theme Definition ---

// Dark Color Scheme (Generated by Material Theme Builder or manually defined)
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF1E8B9C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0E5F9C),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF4FB3BF),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF004F59),
    onSecondaryContainer = Color(0xFFA0EFFF),
    tertiary = Color(0xFF4FB3BF),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF004F59),
    onTertiaryContainer = Color(0xFFA0EFFF),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE1E1E1),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE1E1E1),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFB0BEC5),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005), // Corrected alpha prefix if needed
    errorContainer = Color(0xFF93000A), // Corrected alpha prefix if needed
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8E8E8E),
    outlineVariant = Color(0xFF3F3F3F)
)

// Light Color Scheme (Generated by Material Theme Builder or manually defined)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E8B9C),
    onPrimary = Color.White,
    secondary = Color(0xFF0E5F9C),
    onSecondary = Color.White,
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF121212),
    surface = Color.White,
    onSurface = Color(0xFF121212),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002) // Corrected alpha prefix if needed
    // Add other colors if needed
)

// Typography (Define custom text styles if needed, otherwise Material 3 defaults are used)
private val AppTypography = Typography(
    // Example: Override bodyLarge
    // bodyLarge = TextStyle(
    //     fontFamily = FontFamily.Default,
    //     fontWeight = FontWeight.Normal,
    //     fontSize = 16.sp,
    //     lineHeight = 24.sp,
    //     letterSpacing = 0.5.sp
    // )
)

// Theme Composable - applies colors, typography based on system theme
@Composable
fun FishEdibleTheme(
    darkTheme: Boolean = false, // Force light mode - always false
    content: @Composable () -> Unit // Content lambda
) {
    // Always use light color scheme - ignore system dark mode
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography, // Use custom or default typography
        content = content // Render the content within the theme
    )
}


// --- Data Models ---

// Data class for Fish details
data class Fish(
    val id: Int,
    val name: String,
    val scientificName: String,
    val description: String,
    val imageRes: Int, // Drawable resource ID for the image
    val isEdible: Boolean,
    val habitat: String,
    val nutritionInfo: String
)

// Data class for Assessment Parameters
data class AssessmentParameter(
    val id: Int,
    val title: String,
    val maxScore: Int, // Max score for this parameter (used for calculation/display)
    val options: List<String>, // Text for each option button
    var selectedOption: Int = -1 // Index of the selected option (-1 if none)
)


// --- Assessment Screen Composable ---
// Removed in favor of ui/fishassessment.kt implementation.

// --- Fish Detail Screen Composable ---
@OptIn(ExperimentalMaterial3Api::class) // Needed for Scaffold, TopAppBar
@Composable
fun FishDetailScreen(
    fishId: Int, // The ID of the fish to display
    onBack: () -> Unit // Callback for back navigation
) {
    // !! IMPORTANT !!
    // In a real app, you would use the 'fishId' to fetch the actual fish data
    // from a ViewModel, Repository, or database.
    // This is just SAMPLE data for demonstration. Replace with your actual data fetching logic.
    val fish = remember(fishId) { // Use remember to avoid recreating data on recomposition
        // Find the fish data based on fishId - Replace this logic
        getSampleFishData().find { it.id == fishId } ?: getSampleFishData().first() // Fallback to first fish if not found
    }

    val tr = rememberTranslator()

    Scaffold(
        topBar = {
            // Simple TopAppBar with back button and title
            TopAppBar(
                title = { Text(fish.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) { // Trigger onBack callback
                        Icon(
                            imageVector = Icons.Default.ArrowBack, // Standard back arrow icon
                            contentDescription = tr("Back", "वापस", "मागे")
                        )
                    }
                }
                // Optional: Add actions if needed
                // actions = { ... }
            )
        }
    ) { paddingValues -> // Content lambda receives paddingValues from Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Apply padding from Scaffold
                .verticalScroll(rememberScrollState()) // Allow vertical scrolling
                .padding(16.dp) // Add padding around the content
        ) {
            // Fish Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp) // Fixed height for the image area
                    .clip(RoundedCornerShape(12.dp)) // Rounded corners
                    .background(MaterialTheme.colorScheme.surfaceVariant) // Placeholder background
                    .padding(8.dp), // Padding inside the box
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = fish.imageRes), // Load image from drawable resources
                    contentDescription = fish.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop // Crop image to fit bounds
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fish Name (already in TopAppBar, maybe redundant here?)
            // Text(text = fish.name, style = MaterialTheme.typography.headlineMedium)
            // Spacer(modifier = Modifier.height(4.dp))

            // Scientific Name
            Text(
                text = fish.scientificName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary, // Use primary color
                fontStyle = FontStyle.Italic // Italicize scientific name
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Edibility Badge (Surface with colored background)
            Surface(
                color = if (fish.isEdible) Color(0xFF4CAF50) else Color(0xFFF44336), // Green if edible, Red if not
                shape = RoundedCornerShape(16.dp), // Pill shape
                modifier = Modifier.padding(bottom = 8.dp) // Space below badge
            ) {
                Text(
                    text = if (fish.isEdible) tr("Edible", "खाने योग्य", "खाण्यास योग्य") else tr("Not Edible", "खाने योग्य नहीं", "खाण्यास अयोग्य"),
                    color = Color.White, // White text
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), // Padding inside badge
                    style = MaterialTheme.typography.labelMedium, // Smaller text style
                    fontWeight = FontWeight.Bold
                )
            }

            // Description Section
            Text(
                text = tr("Description", "विवरण", "वर्णन"),
                style = MaterialTheme.typography.titleLarge, // Larger title for sections
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
            Text(
                text = fish.description,
                style = MaterialTheme.typography.bodyLarge
            )

            // Habitat Section
            Text(
                text = tr("Habitat", "आवास", "आवास"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
            Text(
                text = fish.habitat,
                style = MaterialTheme.typography.bodyLarge
            )

            // Nutrition Info Section
            Text(
                text = tr("Nutrition Information", "पोषण जानकारी", "पोषण माहिती"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
            Text(
                text = fish.nutritionInfo,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp)) // Add space at the bottom

        } // End of Column
    } // End of Scaffold
}

// --- Sample Data (Replace with your actual data source) ---
fun getSampleFishData(): List<Fish> {
    return listOf(
        Fish(
            id = 1, // Make sure IDs match how you navigate
            name = "Rainbow Trout",
            scientificName = "Oncorhynchus mykiss",
            description = "Rainbow trout are popular game fish known for their beautiful colors. " +
                    "They are native to cold-water tributaries of the Pacific Ocean in Asia and North America.",
            imageRes = R.drawable.img, // Ensure 'img' drawable exists
            isEdible = true,
            habitat = "Cold freshwater streams, rivers, and lakes",
            nutritionInfo = "High in protein, omega-3 fatty acids, and various vitamins and minerals."
        ),
        Fish(
            id = 2,
            name = "Pufferfish",
            scientificName = "Tetraodontidae",
            description = "Pufferfish are known for their ability to inflate into a ball shape to evade predators. " +
                    "Some species contain tetrodotoxin, a potent neurotoxin, making them dangerous if prepared improperly.",
            imageRes = R.drawable.img, // Use a different image if available
            isEdible = false, // Or conditionally edible if prepared by experts (Fugu)
            habitat = "Tropical and subtropical ocean waters",
            nutritionInfo = "Considered a delicacy (Fugu) in Japan when prepared by licensed chefs, but highly toxic otherwise."
        )
        // Add more sample fish data here
    )
}




// --- Previews ---

@Preview(showBackground = true, name = "Assessment Screen")
@Composable
fun FishAssessmentScreenPreview() {
    FishEdibleTheme {
        FishAssessmentScreen(
            onBack = {},
            onFishSelected = {}
        )
    }
}

@Preview(showBackground = true, name = "Welcome Screen")
@Composable
fun WelcomeScreenPreview() {
    FishEdibleTheme {
        // Use Surface for preview background if theme doesn't provide one
        Surface {
            WelcomeScreen()
        }
    }
}

@Preview(showBackground = true, name = "Fish Detail Screen (Edible)")
@Composable
fun FishDetailScreenEdiblePreview() {
    FishEdibleTheme {
        FishDetailScreen(fishId = 1, onBack = {}) // Use an ID for an edible fish
    }
}

@Preview(showBackground = true, name = "Fish Detail Screen (Not Edible)")
@Composable
fun FishDetailScreenNotEdiblePreview() {
    FishEdibleTheme {
        FishDetailScreen(fishId = 2, onBack = {}) // Use an ID for a non-edible fish
    }
}

// ✅ ADDED DASHBOARD PREVIEW
@Preview(showBackground = true, name = "Dashboard Screen")
@Composable
fun DashboardScreenPreview() {
    FishEdibleTheme {
        DashboardScreen()
    }

}


// ❌ ALL THE DUPLICATE AND EMPTY FUNCTIONS FROM THE END OF THE FILE HAVE BEEN DELETED.