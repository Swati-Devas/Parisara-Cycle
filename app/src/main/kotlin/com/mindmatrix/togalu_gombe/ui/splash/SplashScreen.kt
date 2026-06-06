package com.mindmatrix.togalu_gombe.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Splash screen with a pulsing lantern animation (drawn in Canvas) and fade-in title.
 * Automatically advances after 2.5 seconds.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {

    // Fade-in animation for the title text
    val alpha by animateFloatAsState(
        targetValue    = 1f,
        animationSpec  = tween(durationMillis = 1200, easing = EaseInOut),
        label          = "splash_alpha"
    )

    // Infinite pulse for the lantern glyph
    val infiniteTransition = rememberInfiniteTransition(label = "lamp_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue   = 0.92f,
        targetValue    = 1.08f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(900, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lamp_scale"
    )

    // Navigate after delay
    LaunchedEffect(Unit) {
        delay(2600)
        onFinished()
    }

    Box(
        modifier           = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment   = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Lantern emoji as proxy for the animation (replace with Canvas puppet in production)
            Text(
                text     = "\uD83E\uDE94",      // 🪔 diya lamp emoji
                style    = MaterialTheme.typography.displayLarge.copy(fontSize = MaterialTheme.typography.displayLarge.fontSize * 3),
                modifier = Modifier.scale(scale)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text      = "ತೊಗಲು-ಗೊಂಬೆ",
                style     = MaterialTheme.typography.displayLarge,
                color     = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier  = Modifier.alpha(alpha)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text      = "Togalu Gombeyaata",
                style     = MaterialTheme.typography.headlineMedium,
                color     = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier  = Modifier.alpha(alpha)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text      = "Karnataka's Ancient Shadow Puppetry",
                style     = MaterialTheme.typography.bodyMedium,
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier  = Modifier.alpha(alpha)
            )
        }
    }
}
