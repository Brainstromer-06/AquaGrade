package com.example.fish_edible_test.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.example.fish_edible_test.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

// Data classes for animated elements
data class Bubble(
    var x: Float,
    var y: Float,
    val size: Float,
    val speed: Float,
    val delay: Long,
    val rotation: Float = Random.nextFloat() * 360f
)

data class Fish(
    var x: Float,
    val y: Float,
    val color: Color,
    val size: Float,
    val direction: Float, // 1f for right, -1f for left
    val duration: Long,
    val delay: Long,
    val wobbleAmplitude: Float = 20f
)

data class Particle(
    var x: Float,
    var y: Float,
    val radius: Float,
    val alpha: Float,
    val speedX: Float,
    val speedY: Float,
    val duration: Long,
    val delay: Long
)

data class Coral(
    val x: Float,
    val y: Float,
    val height: Float,
    val color: Color,
    val path: Path,
    var rotation: Float = 0f
)

data class Seaweed(
    val x: Float,
    val baseY: Float,
    val height: Float,
    val color: Color,
    var rotation: Float = 0f
)

data class Rock(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
)

@OptIn(ExperimentalTextApi::class)
@Composable
fun SplashScreen(
    onNavigateToMain: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenWidth = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeight = with(density) { configuration.screenHeightDp.dp.toPx() }

    // Initialize bubbles
    val bubbles = remember {
        mutableStateListOf<Bubble>().apply {
            repeat(35) {
                add(
                    Bubble(
                        x = Random.nextFloat() * screenWidth,
                        y = screenHeight + 50f + Random.nextFloat() * 200f,
                        size = 10f + Random.nextFloat() * 60f,
                        speed = 0.5f + Random.nextFloat() * 1.5f,
                        delay = (Random.nextLong(0, 1000))
                    )
                )
            }
        }
    }

    // Initialize fish
    val fishList = remember {
        mutableStateListOf<Fish>().apply {
            val fishColors = listOf(
                Color(0xFFFFAA44),
                Color(0xFFFFEB3B),
                Color(0xFFFF4081),
                Color(0xFF42A5F5),
                Color(0xFFAB47BC)
            )
            val fishPositions = listOf(0.15f, 0.25f, 0.45f, 0.60f, 0.70f)
            repeat(5) { index ->
                add(
                    Fish(
                        x = if (index % 2 == 0) -100f else screenWidth + 100f,
                        y = screenHeight * fishPositions[index],
                        color = fishColors[index],
                        size = 40f + Random.nextFloat() * 30f,
                        direction = if (index % 2 == 0) 1f else -1f,
                        duration = 12000 + Random.nextLong(0, 8000),
                        delay = Random.nextLong(0, 2000),
                        wobbleAmplitude = 15f + Random.nextFloat() * 10f
                    )
                )
            }
        }
    }

    // Initialize particles
    val particles = remember {
        mutableStateListOf<Particle>().apply {
            repeat(50) {
                add(
                    Particle(
                        x = Random.nextFloat() * screenWidth,
                        y = Random.nextFloat() * screenHeight,
                        radius = 2f + Random.nextFloat() * 4f,
                        alpha = 0.2f + Random.nextFloat() * 0.4f,
                        speedX = -1f + Random.nextFloat() * 2f,
                        speedY = -1f + Random.nextFloat() * 2f,
                        duration = 15000 + Random.nextLong(0, 10000),
                        delay = Random.nextLong(0, 3000)
                    )
                )
            }
        }
    }

    // Initialize corals
    val corals = remember {
        mutableStateListOf<Coral>().apply {
            val coralColors = listOf(
                Color(0xFFFF6B9D),
                Color(0xFFFFA500),
                Color(0xFFA0522D),
                Color(0xFFFF4500)
            )
            val coralPositions = listOf(0.15f, 0.35f, 0.65f, 0.85f)
            repeat(4) { index ->
                val coralHeight = 150f + Random.nextFloat() * 50f
                val path = Path().apply {
                    createCoralPath(this, coralHeight)
                }
                add(
                    Coral(
                        x = screenWidth * coralPositions[index],
                        y = screenHeight * 0.85f,
                        height = coralHeight,
                        color = coralColors[index % coralColors.size],
                        path = path
                    )
                )
            }
        }
    }

    // Initialize seaweed
    val seaweedList = remember {
        mutableStateListOf<Seaweed>().apply {
            val seaweedPositions = listOf(0.10f, 0.40f, 0.55f, 0.70f, 0.85f, 0.95f)
            val seaweedColors = listOf(
                Color(0xFF2D6A4F),
                Color(0xFF40916C)
            )
            repeat(6) { index ->
                add(
                    Seaweed(
                        x = screenWidth * seaweedPositions[index],
                        baseY = screenHeight * 0.80f,
                        height = 100f + Random.nextFloat() * 80f,
                        color = seaweedColors[index % 2],
                        rotation = 0f
                    )
                )
            }
        }
    }

    // Initialize rocks
    val rocks = remember {
        mutableStateListOf<Rock>().apply {
            val rockPositions = listOf(0.15f, 0.35f, 0.50f, 0.65f, 0.80f)
            repeat(5) { index ->
                add(
                    Rock(
                        x = screenWidth * rockPositions[index],
                        y = screenHeight * 0.88f,
                        width = 60f + Random.nextFloat() * 20f,
                        height = 30f + Random.nextFloat() * 10f
                    )
                )
            }
        }
    }

    // Animation for logo pulse
    val infiniteTransition = rememberInfiniteTransition()
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val logoRotation by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Pulsing rings
    val ring1Scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val ring2Scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val ring3Scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Gradient offset for title
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Loading dots animation
    val dot1Scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val dot2Scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val dot3Scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Seaweed swaying animation
    val seaweedRotation by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Coral rotation (for 2 corals)
    val coral1Rotation by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val coral2Rotation by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, delayMillis = 2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )


    // Animation frame counter to trigger recomposition
    var animationFrame by remember { mutableStateOf(0) }

    // Track animation start times for fish
    val fishStartTimes = remember {
        fishList.mapIndexed { _, fish ->
            System.currentTimeMillis() + fish.delay
        }.toMutableList()
    }

    // Animate bubbles, fish, and particles
    LaunchedEffect(Unit) {
        while (true) {
            delay(16) // ~60fps
            val currentTime = System.currentTimeMillis()
            
            // Update bubbles
            bubbles.forEach { bubble ->
                bubble.y -= bubble.speed
                if (bubble.y < -200f) {
                    bubble.y = screenHeight + 50f
                    bubble.x = Random.nextFloat() * screenWidth
                }
            }
            
            // Update fish
            fishList.forEachIndexed { index, fish ->
                val elapsed = (currentTime - fishStartTimes[index]) % fish.duration
                val progress = (elapsed.toFloat() / fish.duration.toFloat()).coerceIn(0f, 1f)
                
                if (fish.direction > 0) {
                    fish.x = -100f + progress * (screenWidth + 200f)
                } else {
                    fish.x = screenWidth + 100f - progress * (screenWidth + 200f)
                }
            }
            
            // Update particles
            particles.forEach { particle ->
                particle.x += particle.speedX * 0.1f
                particle.y += particle.speedY * 0.1f
                
                // Wrap around screen
                if (particle.x < 0) particle.x = screenWidth
                if (particle.x > screenWidth) particle.x = 0f
                if (particle.y < 0) particle.y = screenHeight
                if (particle.y > screenHeight) particle.y = 0f
            }
            
            // Increment frame counter to trigger recomposition
            animationFrame++
        }
    }

    // Update seaweed rotation
    LaunchedEffect(seaweedRotation) {
        seaweedList.forEachIndexed { index, seaweed ->
            seaweed.rotation = seaweedRotation + (if (index % 2 == 0) 1f else -1f) * (index * 0.5f)
        }
    }

    // Update coral rotation
    LaunchedEffect(coral1Rotation, coral2Rotation) {
        if (corals.size >= 1) corals[0].rotation = coral1Rotation
        if (corals.size >= 2) corals[1].rotation = coral2Rotation
    }
    
    // Use animationFrame to trigger recomposition
    val currentFrame = animationFrame

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A237E), // Deep indigo top
                        Color(0xFF1565C0), // Strong blue
                        Color(0xFF26C6DA)  // Cyan bottom
                    )
                )
            )
    ) {
        // Background Canvas for all drawings
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Use currentFrame to trigger recomposition
            // The value is used implicitly to trigger recomposition when it changes
            @Suppress("UNUSED_VARIABLE")
            val frameValue = currentFrame

            // Draw light rays from top
            drawLightRays(size.width, size.height)

            // Draw particles
            particles.forEach { particle ->
                drawCircle(
                    color = Color.White.copy(alpha = particle.alpha),
                    radius = particle.radius,
                    center = Offset(particle.x, particle.y),
                    blendMode = BlendMode.Plus
                )
            }

            // Draw rocks at bottom
            rocks.forEach { rock ->
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF4B5563).copy(alpha = 0.25f),
                            Color(0xFF374151).copy(alpha = 0.25f)
                        ),
                        start = Offset(rock.x, rock.y),
                        end = Offset(rock.x + rock.width, rock.y + rock.height)
                    ),
                    topLeft = Offset(rock.x - rock.width / 2, rock.y - rock.height),
                    size = Size(rock.width, rock.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(rock.height / 2, rock.height / 2)
                )
            }

            // Draw corals
            corals.forEachIndexed { index, coral ->
                translate(coral.x, coral.y - coral.height) {
                    if (index < 2) {
                        rotate(coral.rotation, pivot = Offset(0f, coral.height)) {
                            drawPath(
                                path = coral.path,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        coral.color.copy(alpha = 0.35f),
                                        coral.color.copy(alpha = 0.3f)
                                    ),
                                    startY = 0f,
                                    endY = coral.height
                                ),
                                style = Fill
                            )
                            // Draw polyps (circles)
                            for (i in 0..5) {
                                val polyX = (i * coral.height / 6) + 10f
                                val polyY = if (i % 2 == 0) 20f else -20f
                                drawCircle(
                                    color = coral.color.copy(alpha = 0.4f),
                                    radius = 8f,
                                    center = Offset(polyX, polyY)
                                )
                            }
                        }
                    } else {
                        drawPath(
                            path = coral.path,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    coral.color.copy(alpha = 0.35f),
                                    coral.color.copy(alpha = 0.3f)
                                ),
                                startY = 0f,
                                endY = coral.height
                            ),
                            style = Fill
                        )
                        // Draw polyps (circles)
                        for (i in 0..5) {
                            val polyX = (i * coral.height / 6) + 10f
                            val polyY = if (i % 2 == 0) 20f else -20f
                            drawCircle(
                                color = coral.color.copy(alpha = 0.4f),
                                radius = 8f,
                                center = Offset(polyX, polyY)
                            )
                        }
                    }
                }
            }

            // Draw seaweed
            seaweedList.forEach { seaweed ->
                translate(seaweed.x, seaweed.baseY) {
                    rotate(seaweed.rotation, pivot = Offset(0f, 0f)) {
                        drawSeaweed(seaweed.height, seaweed.color.copy(alpha = 0.2f))
                    }
                }
            }

            // Draw bubbles
            bubbles.forEach { bubble ->
                translate(bubble.x, bubble.y) {
                    rotate(bubble.rotation, pivot = Offset(0f, 0f)) {
                        // Draw bubble with highlight
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.3f),
                                    Color.White.copy(alpha = 0.1f)
                                ),
                                center = Offset(-bubble.size * 0.3f, -bubble.size * 0.3f)
                            ),
                            radius = bubble.size,
                            center = Offset(0f, 0f),
                            style = Stroke(width = 2f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.4f),
                            radius = bubble.size * 0.3f,
                            center = Offset(-bubble.size * 0.3f, -bubble.size * 0.3f)
                        )
                    }
                }
            }

            // Draw fish
            fishList.forEach { fish ->
                // Calculate wobble based on x position
                val progress = if (fish.direction > 0) {
                    (fish.x + 100f) / (screenWidth + 200f)
                } else {
                    (screenWidth + 100f - fish.x) / (screenWidth + 200f)
                }
                val wobble = sin(progress * (PI * 4).toFloat()) * fish.wobbleAmplitude
                translate(fish.x, fish.y + wobble) {
                    if (fish.direction < 0) {
                        scale(scaleX = -1f, scaleY = 1f, pivot = Offset(0f, 0f)) {
                            drawFish(fish.size, fish.color)
                        }
                    } else {
                        drawFish(fish.size, fish.color)
                    }
                }
            }
        }

        // Logo and Text Overlay
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo with pulsing rings
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                // Pulsing rings
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val baseRadius = size.width / 2

                    // Ring 1
                    drawCircle(
                        color = Color.White.copy(alpha = 0.2f),
                        radius = baseRadius * ring1Scale,
                        center = center,
                        style = Stroke(width = 2f)
                    )

                    // Ring 2
                    drawCircle(
                        color = Color.White.copy(alpha = 0.15f),
                        radius = baseRadius * ring2Scale,
                        center = center,
                        style = Stroke(width = 2f)
                    )

                    // Ring 3
                    drawCircle(
                        color = Color.White.copy(alpha = 0.1f),
                        radius = baseRadius * ring3Scale,
                        center = center,
                        style = Stroke(width = 2f)
                    )
                }

                // Circular app logo from drawable (fallback to R.drawable.img if splash_logo not found)
                run {
                    val ctx = androidx.compose.ui.platform.LocalContext.current
                    val resId = remember {
                        val id = ctx.resources.getIdentifier("splash_logo", "drawable", ctx.packageName)
                        if (id != 0) id else R.drawable.img
                    }
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "App Logo",
                        modifier = Modifier
                            .size(85.dp)
                            .scale(logoScale)
                            .clip(CircleShape)
                            .border(width = 3.dp, color = Color.White.copy(alpha = 0.5f), shape = CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title in bold white using cursive/script font
            run {
                val ctx = androidx.compose.ui.platform.LocalContext.current
                val fontFamily = remember {
                    val fontId = ctx.resources.getIdentifier("fresh_fish", "font", ctx.packageName)
                    if (fontId != 0) FontFamily(Font(fontId)) else FontFamily.Cursive
                }
                Text(
                    text = "Fresh Fish",
                    style = TextStyle(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle 1
            Text(
                text = "Ensuring Quality & Freshness",
                fontSize = 18.sp,
                color = Color(0xFFE0F2FE), // Very light blue
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Subtitle 2
            // Note: "Organoleptic" is a valid term meaning relating to sensory perception
            Text(
                text = "Professional Organoleptic Assessment", // noinspection SpellCheckingInspection
                fontSize = 14.sp,
                color = Color(0xFF93C5FD), // Muted light blue
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Get Started Button
            Button(
                onClick = onNavigateToMain,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7DD3FC), // Sky blue
                    contentColor = Color(0xFF0C4A6E)   // Dark teal text
                ),
                shape = RoundedCornerShape(28.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 4.dp
                )
            ) {
                Text(
                    text = "Get Started",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Loading dots (optional - can be removed if not needed)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .scale(dot1Scale)
                        .background(
                            color = Color(0xFF67E8F9),
                            shape = CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .scale(dot2Scale)
                        .background(
                            color = Color(0xFF67E8F9),
                            shape = CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .scale(dot3Scale)
                        .background(
                            color = Color(0xFF67E8F9),
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

// Helper function to draw light rays
private fun DrawScope.drawLightRays(screenWidth: Float, screenHeight: Float) {
    val rayPositions = listOf(0.15f, 0.35f, 0.45f, 0.55f, 0.75f)
    
    rayPositions.forEach { position ->
        val startX = screenWidth * position
        val path = Path().apply {
            moveTo(startX, 0f)
            quadraticBezierTo(
                x1 = startX + 30f,
                y1 = screenHeight * 0.3f,
                x2 = startX - 20f,
                y2 = screenHeight * 0.6f
            )
            lineTo(startX - 40f, screenHeight)
            lineTo(startX + 40f, screenHeight)
            close()
        }
        
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.4f),
                    Color.White.copy(alpha = 0.2f),
                    Color.White.copy(alpha = 0f)
                ),
                startY = 0f,
                endY = screenHeight
            ),
            blendMode = BlendMode.Plus
        )
    }
}

// Helper function to draw fish
private fun DrawScope.drawFish(size: Float, color: Color) {
    // Draw fish body (oval)
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(
                color,
                color.copy(alpha = 0.8f)
            ),
            start = Offset(-size * 0.4f, 0f),
            end = Offset(size * 0.4f, 0f)
        ),
        topLeft = Offset(-size * 0.4f, -size * 0.2f),
        size = Size(size * 0.8f, size * 0.4f)
    )
    
    // Draw tail
    val tailPath = Path().apply {
        moveTo(-size * 0.4f, 0f)
        lineTo(-size * 0.6f, -size * 0.3f)
        lineTo(-size * 0.5f, 0f)
        lineTo(-size * 0.6f, size * 0.3f)
        close()
    }
    drawPath(path = tailPath, color = color, style = Fill)
    
    // Draw dorsal fin
    val dorsalFinPath = Path().apply {
        moveTo(0f, -size * 0.2f)
        lineTo(size * 0.1f, -size * 0.4f)
        lineTo(size * 0.2f, -size * 0.25f)
        close()
    }
    drawPath(path = dorsalFinPath, color = color.copy(alpha = 0.8f), style = Fill)
    
    // Draw pectoral fin
    val pectoralFinPath = Path().apply {
        moveTo(size * 0.1f, 0f)
        lineTo(size * 0.3f, -size * 0.1f)
        lineTo(size * 0.25f, size * 0.05f)
        close()
    }
    drawPath(path = pectoralFinPath, color = color.copy(alpha = 0.8f), style = Fill)
    
    // Eye
    drawCircle(
        color = Color.White,
        radius = size * 0.08f,
        center = Offset(size * 0.15f, -size * 0.05f)
    )
    drawCircle(
        color = Color.Black,
        radius = size * 0.04f,
        center = Offset(size * 0.15f, -size * 0.05f)
    )
}

// Helper function to draw fish icon (simpler version for logo)
private fun DrawScope.drawFishIcon(size: Float, color: Color) {
    // Draw fish body (oval)
    drawOval(
        color = color,
        topLeft = Offset(-size * 0.3f, -size * 0.15f),
        size = Size(size * 0.6f, size * 0.3f)
    )
    
    // Draw tail
    val tailPath = Path().apply {
        moveTo(-size * 0.3f, 0f)
        lineTo(-size * 0.5f, -size * 0.2f)
        lineTo(-size * 0.4f, 0f)
        lineTo(-size * 0.5f, size * 0.2f)
        close()
    }
    drawPath(path = tailPath, color = color, style = Fill)
    
    // Eye
    drawCircle(
        color = Color.Black,
        radius = size * 0.06f,
        center = Offset(size * 0.1f, -size * 0.03f)
    )
}

// Helper function to create coral path
private fun createCoralPath(path: Path, height: Float) {
    path.moveTo(0f, height)
    path.lineTo(10f, height * 0.8f)
    path.cubicTo(15f, height * 0.6f, 20f, height * 0.4f, 15f, height * 0.2f)
    path.quadraticBezierTo(10f, height * 0.1f, 5f, height * 0.3f)
    path.lineTo(0f, 0f)
    path.lineTo(-5f, height * 0.3f)
    path.quadraticBezierTo(-10f, height * 0.1f, -15f, height * 0.2f)
    path.cubicTo(-20f, height * 0.4f, -15f, height * 0.6f, -10f, height * 0.8f)
    path.close()
}

// Helper function to draw seaweed
private fun DrawScope.drawSeaweed(height: Float, color: Color) {
    val path = Path().apply {
        moveTo(0f, height)
        // Wavy stem
        for (i in 0..3) {
            val y = height * (1f - i * 0.25f)
            val x = if (i % 2 == 0) 10f else -10f
            quadraticBezierTo(x, y - height * 0.1f, 0f, y - height * 0.2f)
        }
        lineTo(0f, 0f)
    }
    
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 4f)
    )
    
    // Leaves (ovals)
    for (i in 0..2) {
        val y = height * (0.7f - i * 0.2f)
        drawOval(
            color = color,
            topLeft = Offset(-15f, y - 8f),
            size = Size(30f, 16f)
        )
    }
}

