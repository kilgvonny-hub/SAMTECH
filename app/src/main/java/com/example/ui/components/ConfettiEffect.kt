package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

data class Particle(
    val startX: Float,
    val startY: Float,
    val velocityX: Float,
    val velocityY: Float,
    val color: Color,
    val size: Float,
    val rotationSpeed: Float
)

@Composable
fun ConfettiEffect(
    trigger: Int,
    modifier: Modifier = Modifier
) {
    if (trigger <= 0) return

    val progress = remember(trigger) { Animatable(0f) }
    val particles = remember(trigger) {
        val colors = listOf(
            Color(0xFFFFB300), Color(0xFFFF5252), Color(0xFF40C4FF),
            Color(0xFF69F0AE), Color(0xFFFF4081), Color(0xFFE040FB),
            Color(0xFFFFD740)
        )
        List(40) {
            Particle(
                startX = Random.nextFloat(),
                startY = Random.nextFloat() * 0.4f,
                velocityX = (Random.nextFloat() - 0.5f) * 600f,
                velocityY = Random.nextFloat() * 900f + 400f,
                color = colors.random(),
                size = Random.nextFloat() * 14f + 8f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 720f
            )
        }
    }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1400, easing = LinearEasing)
        )
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = (1f - t).coerceIn(0f, 1f)
            val w = size.width
            val h = size.height

            for (p in particles) {
                val currentX = (p.startX * w) + p.velocityX * t
                val currentY = (p.startY * h) + p.velocityY * t
                val rot = p.rotationSpeed * t

                rotate(degrees = rot, pivot = Offset(currentX, currentY)) {
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.size,
                        center = Offset(currentX, currentY)
                    )
                }
            }
        }
    }
}
