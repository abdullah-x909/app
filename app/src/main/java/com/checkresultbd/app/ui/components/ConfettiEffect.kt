package com.checkresultbd.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

data class ConfettiParticle(
    var x: Float,
    var y: Float,
    val size: Float,
    val color: Color,
    var vx: Float,
    var vy: Float,
    var rotation: Float,
    val rotationSpeed: Float
)

@Composable
fun ConfettiEffect(
    modifier: Modifier = Modifier,
    durationMs: Long = 3000,
    onFinished: () -> Unit = {}
) {
    val particles = remember {
        val colors = listOf(Color(0xFF00A36C), Color(0xFFFFFFFF), Color(0xFFFFD700), Color(0xFF3B82F6), Color(0xFFEF4444))
        List(120) {
            ConfettiParticle(
                x = 0f, // initialized on first draw
                y = 0f,
                size = Random.nextInt(12, 28).toFloat(),
                color = colors.random(),
                vx = Random.nextFloat() * 16f - 8f,
                vy = Random.nextFloat() * -20f - 10f, // fire upwards
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = Random.nextFloat() * 10f - 5f
            )
        }
    }

    var elapsedTime by remember { mutableLongStateOf(0L) }
    val transition = rememberInfiniteTransition(label = "ConfettiLoop")
    val frameTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "FrameTime"
    )

    LaunchedEffect(key1 = true) {
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < durationMs) {
            elapsedTime = System.currentTimeMillis() - startTime
            withFrameMillis { }
        }
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Update and draw particles
        particles.forEach { p ->
            if (p.x == 0f && p.y == 0f) {
                // Spawn in center bottom
                p.x = width / 2f
                p.y = height * 0.7f
            }

            // Apply gravity
            p.vy += 0.5f
            p.x += p.vx
            p.y += p.vy
            p.rotation += p.rotationSpeed

            rotate(p.rotation, pivot = Offset(p.x, p.y)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(p.x - p.size / 2, p.y - p.size / 2),
                    size = androidx.compose.ui.geometry.Size(p.size, p.size * 0.6f)
                )
            }
        }
    }
}
