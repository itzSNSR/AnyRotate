package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AnyRotateThemeExtras
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-bleed, logo-based cold-launch intro animation for AnyRotate.
 * Enacts the signature 180° flip inside a circular compass dial echoing the brand mark's
 * dual curved rotation arrows, then smoothly fades into the live dashboard.
 * Tapping anywhere skips immediately.
 */
@Composable
fun IntroSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = AnyRotateThemeExtras.colors
    val backgroundColor = MaterialTheme.colorScheme.background
    val onBackground = MaterialTheme.colorScheme.onBackground
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant
    val activeGreen = semantic.activeGreen
    val dividerColor = semantic.divider

    val scope = rememberCoroutineScope()
    var isExiting by remember { mutableStateOf(false) }

    val logoScale = remember { Animatable(0.68f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoRotation = remember { Animatable(-180f) }

    val dialAlpha = remember { Animatable(0f) }
    val arcSweep = remember { Animatable(0f) }
    val lockPulse = remember { Animatable(0f) }
    val borderGlow = remember { Animatable(0f) }

    val textProgress = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    fun triggerExit() {
        if (isExiting) return
        isExiting = true
        scope.launch {
            launch {
                exitAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                )
            }
            launch {
                exitScale.animateTo(
                    targetValue = 1.045f,
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                )
            }
            delay(280L)
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        // Stage 1: Dial guide ring fades in while logo pops softly onto stage.
        launch {
            dialAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            )
        }
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }

        // Stage 2: Signature 180° rotation + opposing curved arc sweep.
        launch {
            delay(60L)
            logoRotation.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 760,
                    easing = CubicBezierEasing(0.18f, 0.92f, 0.24f, 1.04f),
                ),
            )
        }
        launch {
            delay(60L)
            arcSweep.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 720,
                    easing = FastOutSlowInEasing,
                ),
            )
        }

        // Stage 3: Lock-in accent pulse & brand text reveal.
        launch {
            delay(500L)
            textProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
            )
        }
        launch {
            delay(700L)
            borderGlow.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            )
            delay(180L)
            borderGlow.animateTo(
                targetValue = 0.35f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            )
        }
        launch {
            delay(700L)
            lockPulse.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            )
        }

        // Stage 4: Hold briefly so the crisp mark registers, then dissolve into dashboard.
        delay(1240L)
        triggerExit()
    }

    val skipCd = stringResource(R.string.cd_intro_skip)
    val logoCd = stringResource(R.string.cd_app_icon)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = ::triggerExit,
            )
            .semantics { contentDescription = skipCd },
    ) {
        // Subtle ambient radial halo behind the emblem during lock-in
        Canvas(modifier = Modifier.fillMaxSize()) {
            val haloAlpha = (0.06f + 0.10f * borderGlow.value) * dialAlpha.value
            val maxRadius = size.minDimension * 0.44f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeGreen.copy(alpha = haloAlpha),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = maxRadius,
                ),
                radius = maxRadius,
                center = center,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(212.dp),
            ) {
                // Compass dial ticks, dual curved sweep arcs, and lock-in ripple
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerOffset = Offset(size.width / 2f, size.height / 2f)
                    val baseRingRadius = size.minDimension * 0.395f
                    val sweepRadius = size.minDimension * 0.435f
                    val tickInnerRadius = size.minDimension * 0.458f
                    val tickOuterRadius = size.minDimension * 0.492f

                    // Subtle base circular guide track
                    drawCircle(
                        color = dividerColor.copy(alpha = 0.72f * dialAlpha.value),
                        radius = baseRingRadius,
                        center = centerOffset,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )

                    // Expanding single ripple ring on 180° lock-in
                    if (lockPulse.value > 0f && lockPulse.value < 1f) {
                        val rippleRadius = baseRingRadius + (size.minDimension * 0.13f) * lockPulse.value
                        val rippleAlpha = (1f - lockPulse.value) * 0.48f
                        drawCircle(
                            color = activeGreen.copy(alpha = rippleAlpha),
                            radius = rippleRadius,
                            center = centerOffset,
                            style = Stroke(width = (2.5f - 1.5f * lockPulse.value).dp.toPx()),
                        )
                    }

                    // Hairline ring glow right around the black logo medallion
                    val medallionRadius = 68.dp.toPx()
                    drawCircle(
                        color = activeGreen.copy(alpha = 0.85f * borderGlow.value),
                        radius = medallionRadius + 1.dp.toPx(),
                        center = centerOffset,
                        style = Stroke(width = 1.75.dp.toPx()),
                    )

                    // Dual opposing emerald rotation arcs (echoing the two arrows in the logo)
                    val sweepDeg = 104f * arcSweep.value
                    val arcRotationOffset = -110f + (110f * arcSweep.value)
                    val arcTopLeft = Offset(
                        centerOffset.x - sweepRadius,
                        centerOffset.y - sweepRadius,
                    )
                    val arcSize = Size(sweepRadius * 2f, sweepRadius * 2f)
                    val arcColor = activeGreen.copy(
                        alpha = (0.95f * arcSweep.value) * (1f - 0.35f * lockPulse.value),
                    )
                    val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)

                    if (sweepDeg > 1f) {
                        drawArc(
                            color = arcColor,
                            startAngle = -52f + arcRotationOffset,
                            sweepAngle = sweepDeg,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = stroke,
                        )
                        drawArc(
                            color = arcColor,
                            startAngle = 128f + arcRotationOffset,
                            sweepAngle = sweepDeg,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = stroke,
                        )
                    }

                    // Four cardinal degree ticks (0°, 90°, 180°, 270°) lighting up in sequence
                    val angles = listOf(-90.0, 0.0, 90.0, 180.0)
                    angles.forEachIndexed { index, deg ->
                        val rad = deg * (PI / 180.0)
                        val threshold = (index + 1) * 0.22f
                        val isLit = arcSweep.value >= threshold
                        val tickColor = if (isLit) {
                            activeGreen.copy(alpha = (0.9f * dialAlpha.value))
                        } else {
                            dividerColor.copy(alpha = 0.85f * dialAlpha.value)
                        }
                        val start = Offset(
                            centerOffset.x + (tickInnerRadius * cos(rad)).toFloat(),
                            centerOffset.y + (tickInnerRadius * sin(rad)).toFloat(),
                        )
                        val end = Offset(
                            centerOffset.x + (tickOuterRadius * cos(rad)).toFloat(),
                            centerOffset.y + (tickOuterRadius * sin(rad)).toFloat(),
                        )
                        drawLine(
                            color = tickColor,
                            start = start,
                            end = end,
                            strokeWidth = if (isLit) 2.5.dp.toPx() else 1.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }

                // Pure-black circular medallion containing the exact AnyRotate logo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            alpha = logoAlpha.value
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                        }
                        .clip(CircleShape)
                        .background(Color.Black),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.anyrotate_logo_clean),
                        contentDescription = logoCd,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .graphicsLayer {
                                rotationZ = logoRotation.value
                            },
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Brand wordmark sliding gently upward after logo rotation begins locking in
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textProgress.value
                    translationY = (14.dp.toPx()) * (1f - textProgress.value)
                },
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                    ),
                    color = onBackground,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DegreeLabel(text = "0°", color = secondaryText)
                    StatusDot(color = activeGreen.copy(alpha = 0.85f), size = 4.dp)
                    DegreeLabel(text = "90°", color = secondaryText)
                    StatusDot(color = activeGreen.copy(alpha = 0.85f), size = 4.dp)
                    DegreeLabel(text = "180°", color = activeGreen)
                    StatusDot(color = activeGreen.copy(alpha = 0.85f), size = 4.dp)
                    DegreeLabel(text = "270°", color = secondaryText)
                }
            }
        }
    }
}

@Composable
private fun DegreeLabel(
    text: String,
    color: Color,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
        ),
        color = color,
    )
}
