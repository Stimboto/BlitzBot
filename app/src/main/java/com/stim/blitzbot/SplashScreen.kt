package com.stim.blitzbot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 2000)) // Fade in duration
        delay(2000) // Duration to show the splash screen
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary) // Use your theme's primary color
    ) {
        Image(
            painter = painterResource(id = R.drawable.gem), // Replace with your background image
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Launcher icon
            Icon(
                modifier = Modifier.size(100.dp),
                painter = painterResource(id = R.drawable.launcher),
                contentDescription = "Icon",
                tint = androidx.compose.ui.graphics.Color.White,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Text
            Text(
                text = "Powered by Gemini",
                fontSize = 24.sp,
                color = Color.White, // Change the color if needed
                modifier = Modifier.graphicsLayer(alpha = alpha.value) // Apply fading effect
            )
        }
    }
}
