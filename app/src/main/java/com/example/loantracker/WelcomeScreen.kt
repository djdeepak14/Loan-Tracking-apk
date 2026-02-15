package com.example.loantracker

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(name: String, onAnimationFinished: () -> Unit) {
    var startMountainAnimation by remember { mutableStateOf(false) }
    var startTempleAnimation by remember { mutableStateOf(false) }
    var startFlagAnimation by remember { mutableStateOf(false) }
    var startTextAnimation by remember { mutableStateOf(false) }

    val mountainOffsetY by animateDpAsState(
        targetValue = if (startMountainAnimation) 0.dp else 200.dp,
        animationSpec = tween(durationMillis = 1000),
        label = "mountainOffset"
    )

    val templeOffsetY by animateDpAsState(
        targetValue = if (startTempleAnimation) 0.dp else (-200).dp,
        animationSpec = tween(durationMillis = 1000),
        label = "templeOffset"
    )

    val flagScale by animateFloatAsState(
        targetValue = if (startFlagAnimation) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "flagScale"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (startTextAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "textAlpha"
    )

    LaunchedEffect(Unit) {
        startMountainAnimation = true
        startTempleAnimation = true
        delay(800)
        startFlagAnimation = true
        delay(500)
        startTextAnimation = true
        delay(1500)
        onAnimationFinished()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🏔️",
                fontSize = 120.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = mountainOffsetY)
            )

            Text(
                text = "🛕",
                fontSize = 100.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = templeOffsetY)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🇳🇵",
                    fontSize = 150.sp,
                    modifier = Modifier.scale(flagScale)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Welcome, $name",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.alpha(textAlpha)
                )
            }
        }
    }
}
