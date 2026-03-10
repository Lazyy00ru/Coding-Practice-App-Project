package com.example.codequest.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun CelebrationDialog(
    show: Boolean,
    score: Int,
    xpGained: Int,
    coinsGained: Int,
    onDismiss: () -> Unit
) {
    if (show) {
        var showConfetti by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            delay(3000)
            showConfetti = false
            onDismiss()
        }

        Dialog(onDismissRequest = onDismiss) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (showConfetti) {
                    ConfettiEffect()
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .wrapContentHeight(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedTrophy()

                        Text(
                            "🎉 Amazing! 🎉",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Score: $score/100",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    "+$xpGained XP",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD700)
                                )
                            }

                            Text(
                                "💰 +$coinsGained",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (score >= 90) {
                            Text(
                                "Perfect! 💯",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedTrophy() {
    val infiniteTransition = rememberInfiniteTransition(label = "trophy")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Icon(
        Icons.Default.EmojiEvents,
        contentDescription = null,
        modifier = Modifier
            .size(80.dp)
            .scale(scale),
        tint = Color(0xFFFFD700)
    )
}

@Composable
fun ConfettiEffect() {
    val confettiPieces = remember {
        List(50) {
            ConfettiPiece(
                x = Random.nextFloat(),
                delay = Random.nextInt(0, 1000),
                color = listOf(
                    Color(0xFFFF6B6B),
                    Color(0xFF4ECDC4),
                    Color(0xFFFFE66D),
                    Color(0xFF95E1D3),
                    Color(0xFFF38181)
                ).random()
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        confettiPieces.forEach { piece ->
            AnimatedConfettiPiece(piece)
        }
    }
}

data class ConfettiPiece(
    val x: Float,
    val delay: Int,
    val color: Color
)

@Composable
fun AnimatedConfettiPiece(piece: ConfettiPiece) {
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")

    val y by infiniteTransition.animateFloat(
        initialValue = -0.1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 3000 + Random.nextInt(1000),
                easing = LinearEasing,
                delayMillis = piece.delay
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(Alignment.TopStart)
            .offset(
                x = (piece.x * 400).dp,
                y = (y * 800).dp
            )
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(piece.color, CircleShape)
        )
    }
}