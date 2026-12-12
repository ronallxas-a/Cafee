package com.kopiaiyee.app

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun CoffeeSplashOverlay(
    visible: Boolean,
    readyToDismiss: Boolean = true,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isDark = isSystemInDarkTheme()
    val palette = if (isDark) DarkEspressoPalette else WarmCreamPalette
    val latestReady by rememberUpdatedState(readyToDismiss)

    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }

    val cupScale = remember { Animatable(if (reduceMotion) 1f else 0.78f) }
    val cupAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val cupOffsetY = remember { Animatable(if (reduceMotion) 0f else with(density) { 18.dp.toPx() }) }

    val steamAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val steamRevealOffsetY = remember { Animatable(if (reduceMotion) 0f else with(density) { 12.dp.toPx() }) }

    val textAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val textOffsetY = remember { Animatable(if (reduceMotion) 0f else with(density) { 18.dp.toPx() }) }

    val footerAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val progressFraction = remember { Animatable(if (reduceMotion) 1f else 0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "coffee_steam_wave")
    val steamFloatPx by infiniteTransition.animateFloat(
        initialValue = if (reduceMotion) 0f else with(density) { 3.dp.toPx() },
        targetValue = if (reduceMotion) 0f else with(density) { -8.dp.toPx() },
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "steam_float_y"
    )
    val steamSwayScaleX by infiniteTransition.animateFloat(
        initialValue = if (reduceMotion) 1f else 0.96f,
        targetValue = if (reduceMotion) 1f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "steam_sway_x"
    )
    val steamPulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (reduceMotion) 1f else 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "steam_pulse_alpha"
    )

    LaunchedEffect(Unit) {
        if (reduceMotion) {
            delay(250)
            onFinished()
            return@LaunchedEffect
        }

        launch { cupAlpha.animateTo(1f, tween(300, easing = FastOutSlowInEasing)) }
        launch {
            cupScale.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch { cupOffsetY.animateTo(0f, tween(340, easing = FastOutSlowInEasing)) }
        launch { progressFraction.animateTo(0.85f, tween(850, easing = LinearEasing)) }

        delay(160)
        launch { steamAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing)) }
        launch { steamRevealOffsetY.animateTo(0f, tween(400, easing = FastOutSlowInEasing)) }

        delay(160)
        launch { textAlpha.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
        launch { textOffsetY.animateTo(0f, tween(400, easing = FastOutSlowInEasing)) }

        delay(180)
        launch { footerAlpha.animateTo(1f, tween(300, easing = FastOutSlowInEasing)) }

        // Selesai segera setelah animasi inti rampung dan data awal siap (maksimal tunggu 1 detik)
        delay(350)
        var waitedMs = 0
        while (!latestReady && waitedMs < 1000) {
            delay(50)
            waitedMs += 50
        }
        progressFraction.animateTo(1f, tween(160, easing = FastOutSlowInEasing))
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = if (reduceMotion) 100 else 320, easing = FastOutSlowInEasing))
    ) {
        val logoTint = if (isDark) ColorFilter.tint(palette.ink) else null
        val glowColor = if (isDark) RoastGold.copy(alpha = 0.22f) else CoffeePeach.copy(alpha = 0.34f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvas)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.45f),
                        radius = size.minDimension * 0.58f
                    ),
                    radius = size.minDimension * 0.58f,
                    center = Offset(size.width * 0.5f, size.height * 0.45f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .width(256.dp)
                        .aspectRatio(760f / 646f),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_coffee_ai_steam),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = logoTint,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = steamAlpha.value * steamPulseAlpha
                                translationY = steamRevealOffsetY.value + steamFloatPx
                                scaleX = steamSwayScaleX
                            }
                    )

                    Image(
                        painter = painterResource(id = R.drawable.logo_coffee_ai_cup),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = logoTint,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = cupAlpha.value
                                scaleX = cupScale.value
                                scaleY = cupScale.value
                                translationY = cupOffsetY.value
                            }
                    )

                    Image(
                        painter = painterResource(id = R.drawable.logo_coffee_ai_text),
                        contentDescription = "Coffee A/I Coffee Shop",
                        contentScale = ContentScale.Fit,
                        colorFilter = logoTint,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = textAlpha.value
                                translationY = textOffsetY.value
                            }
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.graphicsLayer { alpha = footerAlpha.value }
                ) {
                    Text(
                        text = "Racik momen hangatmu, satu cangkir setiap kali",
                        color = palette.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.2.sp
                    )
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.cardBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction.value.coerceIn(0f, 1f))
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.ctaBg, palette.accent)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}
