package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.StarGold
import kotlin.math.PI
import kotlin.math.sin

private data class SnowParticle(
  val xFraction: Float,
  val yOffset: Float,
  val radiusDp: Float,
  val speedMultiplier: Float,
  val swayAmplitude: Float,
  val alpha: Float,
  val isGoldSparkle: Boolean,
)

@Composable
fun ChristmasSnowfallOverlay(
  isDarkTheme: Boolean,
  modifier: Modifier = Modifier,
) {
  val particles = remember {
    listOf(
      SnowParticle(0.08f, 0.12f, 2.2f, 1.0f, 10f, 0.42f, false),
      SnowParticle(0.18f, 0.45f, 1.6f, 0.8f, 8f, 0.30f, true),
      SnowParticle(0.27f, 0.78f, 2.5f, 1.2f, 12f, 0.38f, false),
      SnowParticle(0.36f, 0.24f, 1.8f, 0.9f, 9f, 0.28f, false),
      SnowParticle(0.45f, 0.62f, 2.0f, 1.1f, 11f, 0.34f, false),
      SnowParticle(0.54f, 0.05f, 1.5f, 0.7f, 7f, 0.40f, true),
      SnowParticle(0.63f, 0.39f, 2.4f, 1.0f, 10f, 0.36f, false),
      SnowParticle(0.72f, 0.85f, 1.7f, 0.85f, 8f, 0.26f, false),
      SnowParticle(0.81f, 0.19f, 2.3f, 1.15f, 12f, 0.42f, false),
      SnowParticle(0.90f, 0.53f, 1.6f, 0.75f, 9f, 0.34f, true),
      SnowParticle(0.14f, 0.68f, 1.5f, 0.9f, 7f, 0.24f, false),
      SnowParticle(0.32f, 0.91f, 2.1f, 1.05f, 10f, 0.32f, false),
      SnowParticle(0.49f, 0.33f, 1.7f, 0.8f, 8f, 0.25f, false),
      SnowParticle(0.68f, 0.64f, 2.0f, 1.1f, 11f, 0.30f, false),
      SnowParticle(0.85f, 0.77f, 1.8f, 0.95f, 9f, 0.28f, false),
      SnowParticle(0.95f, 0.08f, 2.2f, 1.0f, 10f, 0.35f, false),
    )
  }

  val transition = rememberInfiniteTransition(label = "christmas_snowfall")
  val progress by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 16000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "snow_progress",
    )

  Canvas(modifier = modifier.fillMaxSize()) {
    val snowColor = if (isDarkTheme) Color.White else FrostCyan
    val goldColor = StarGold

    particles.forEach { particle ->
      val yFraction = (particle.yOffset + progress * particle.speedMultiplier) % 1f
      val swayPx = sin((yFraction * 2f * PI).toFloat() + particle.xFraction * 10f) * particle.swayAmplitude
      val cx = (particle.xFraction * size.width) + swayPx
      val cy = yFraction * size.height
      val radiusPx = particle.radiusDp.dp.toPx()

      drawCircle(
        color =
          (if (particle.isGoldSparkle) goldColor else snowColor).copy(
            alpha = if (isDarkTheme) particle.alpha else particle.alpha * 0.7f
          ),
        radius = radiusPx,
        center = Offset(cx, cy),
      )
    }
  }
}
