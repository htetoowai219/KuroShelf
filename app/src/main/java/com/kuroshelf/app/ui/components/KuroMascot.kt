package com.kuroshelf.app.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kuroshelf.app.domain.model.MascotState
import com.kuroshelf.app.ui.theme.KuroColors
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun KuroMascot(
    state: MascotState,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp
) {
    val description = when (state) {
        MascotState.IDLE_LOUNGE -> "Kuro the black cat lounging calmly"
        MascotState.AM_COMPLETE -> "Kuro the black cat celebrating morning routine completion"
        MascotState.PM_SHEET_MASK -> "Kuro the black cat wearing a sheet mask after evening routine"
        MascotState.EXPIRY_ALERT -> "Kuro the black cat alerting about an expiring product"
        MascotState.EMPTY_CURIOUS -> "Kuro the black cat looking curious"
        MascotState.BOTTLE_FINISHED -> "Kuro the black cat celebrating an empty skincare bottle"
        MascotState.WISHLIST_DREAMING -> "Kuro the black cat daydreaming about wishlist skincare"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "kuroMascotLoop")
    val breathState = infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kuroBreath"
    )
    val cycleState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kuroCycle"
    )

    val targetTilt = when (state) {
        MascotState.EMPTY_CURIOUS -> -8f
        MascotState.WISHLIST_DREAMING -> 6f
        MascotState.BOTTLE_FINISHED -> -3f
        else -> 0f
    }
    val tiltState = animateFloatAsState(
        targetValue = targetTilt,
        animationSpec = tween(durationMillis = 320, easing = EaseInOutSine),
        label = "kuroHeadTilt"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
    ) {
        val breathProgress = breathState.value
        val cycleProgress = cycleState.value
        val animatedTilt = tiltState.value

        val isBlinking = cycleProgress in 0.92f..0.98f
        val accentPulse = 1f + 0.06f * sin(cycleProgress * 2f * PI.toFloat())
        val earTwitch = if (cycleProgress in 0.44f..0.50f) {
            sin(((cycleProgress - 0.44f) / 0.06f) * PI.toFloat()) * 4f
        } else {
            0f
        }

        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val bobY = breathProgress * (h * 0.018f)

        // Soft flat blush circle backdrop
        drawCircle(
            color = KuroColors.BlushContainer,
            radius = minOf(w, h) * 0.46f,
            center = Offset(cx, cy)
        )

        translate(top = bobY) {
            rotate(degrees = animatedTilt, pivot = Offset(cx, cy * 1.06f)) {
                drawCatEarsAndHead(w, h, earTwitch)

                when (state) {
                    MascotState.IDLE_LOUNGE -> drawIdleFace(w, h)
                    MascotState.AM_COMPLETE -> drawAmCompleteFace(w, h)
                    MascotState.PM_SHEET_MASK -> drawPmSheetMaskFace(w, h)
                    MascotState.EXPIRY_ALERT -> drawExpiryAlertFace(w, h, isBlinking)
                    MascotState.EMPTY_CURIOUS -> drawCuriousFace(w, h, isBlinking)
                    MascotState.BOTTLE_FINISHED -> drawBottleFinishedFace(w, h)
                    MascotState.WISHLIST_DREAMING -> drawDreamingFace(w, h, isBlinking)
                }
            }
        }

        // State-specific minimalist companion accent outside the head tilt
        val accentPivot = Offset(w * 0.82f, h * 0.22f)
        when (state) {
            MascotState.IDLE_LOUNGE -> drawLoungingTail(w, h, breathProgress)
            MascotState.AM_COMPLETE -> scale(accentPulse, pivot = accentPivot) {
                drawSunAccent(w, h)
            }
            MascotState.PM_SHEET_MASK -> scale(accentPulse, pivot = accentPivot) {
                drawMoonAccent(w, h)
            }
            MascotState.EXPIRY_ALERT -> scale(accentPulse, pivot = accentPivot) {
                drawAlertBadge(w, h)
            }
            MascotState.EMPTY_CURIOUS -> scale(accentPulse, pivot = accentPivot) {
                drawCuriousAccent(w, h)
            }
            MascotState.BOTTLE_FINISHED -> scale(accentPulse, pivot = accentPivot) {
                drawFinishedSparkleAccent(w, h)
            }
            MascotState.WISHLIST_DREAMING -> scale(accentPulse, pivot = accentPivot) {
                drawDreamingHeartAccent(w, h)
            }
        }
    }
}

private fun DrawScope.drawCatEarsAndHead(w: Float, h: Float, earTwitchDegrees: Float) {
    val kuro = KuroColors.KuroBlack

    // Left ear
    val leftEar = Path().apply {
        moveTo(w * 0.25f, h * 0.48f)
        lineTo(w * 0.27f, h * 0.21f)
        lineTo(w * 0.44f, h * 0.35f)
        close()
    }
    drawPath(leftEar, color = kuro)

    // Right ear with subtle periodic twitch
    rotate(degrees = earTwitchDegrees, pivot = Offset(w * 0.65f, h * 0.38f)) {
        val rightEar = Path().apply {
            moveTo(w * 0.75f, h * 0.48f)
            lineTo(w * 0.73f, h * 0.21f)
            lineTo(w * 0.56f, h * 0.35f)
            close()
        }
        drawPath(rightEar, color = kuro)

        val rightInnerEar = Path().apply {
            moveTo(w * 0.705f, h * 0.43f)
            lineTo(w * 0.695f, h * 0.28f)
            lineTo(w * 0.60f, h * 0.36f)
            close()
        }
        drawPath(rightInnerEar, color = KuroColors.RoseAccent.copy(alpha = 0.45f))
    }

    // Subtle blush inner left ear
    val leftInnerEar = Path().apply {
        moveTo(w * 0.295f, h * 0.43f)
        lineTo(w * 0.305f, h * 0.28f)
        lineTo(w * 0.40f, h * 0.36f)
        close()
    }
    drawPath(leftInnerEar, color = KuroColors.RoseAccent.copy(alpha = 0.45f))

    // Rounded cat head
    drawOval(
        color = kuro,
        topLeft = Offset(w * 0.22f, h * 0.32f),
        size = Size(w * 0.56f, h * 0.48f)
    )

    // Tiny flat paws resting at the bottom
    drawRoundRect(
        color = kuro,
        topLeft = Offset(w * 0.31f, h * 0.75f),
        size = Size(w * 0.14f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    drawRoundRect(
        color = kuro,
        topLeft = Offset(w * 0.55f, h * 0.75f),
        size = Size(w * 0.14f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
}

private fun DrawScope.drawNoseAndMouth(w: Float, h: Float) {
    val nose = Path().apply {
        moveTo(w * 0.475f, h * 0.60f)
        lineTo(w * 0.525f, h * 0.60f)
        lineTo(w * 0.50f, h * 0.635f)
        close()
    }
    drawPath(nose, color = KuroColors.RoseAccent)
}

private fun DrawScope.drawClosedBlinkEyes(w: Float, h: Float) {
    val strokeWidth = w * 0.03f
    drawLine(
        color = KuroColors.Background,
        start = Offset(w * 0.34f, h * 0.54f),
        end = Offset(w * 0.44f, h * 0.54f),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    drawLine(
        color = KuroColors.Background,
        start = Offset(w * 0.56f, h * 0.54f),
        end = Offset(w * 0.66f, h * 0.54f),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawRosyCheeks(w: Float, h: Float) {
    drawOval(
        color = KuroColors.KuroBlushCheek.copy(alpha = 0.75f),
        topLeft = Offset(w * 0.28f, h * 0.59f),
        size = Size(w * 0.09f, h * 0.055f)
    )
    drawOval(
        color = KuroColors.KuroBlushCheek.copy(alpha = 0.75f),
        topLeft = Offset(w * 0.63f, h * 0.59f),
        size = Size(w * 0.09f, h * 0.055f)
    )
}

private fun DrawScope.drawIdleFace(w: Float, h: Float) {
    val stroke = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
    // Relaxed curved resting eyes
    val leftEye = Path().apply {
        moveTo(w * 0.34f, h * 0.54f)
        quadraticTo(w * 0.39f, h * 0.58f, w * 0.44f, h * 0.54f)
    }
    val rightEye = Path().apply {
        moveTo(w * 0.56f, h * 0.54f)
        quadraticTo(w * 0.61f, h * 0.58f, w * 0.66f, h * 0.54f)
    }
    drawPath(leftEye, color = KuroColors.Background, style = stroke)
    drawPath(rightEye, color = KuroColors.Background, style = stroke)
    drawNoseAndMouth(w, h)
}

private fun DrawScope.drawAmCompleteFace(w: Float, h: Float) {
    val stroke = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
    // Joyful upward arc eyes (^ ^)
    val leftEye = Path().apply {
        moveTo(w * 0.34f, h * 0.55f)
        quadraticTo(w * 0.39f, h * 0.48f, w * 0.44f, h * 0.55f)
    }
    val rightEye = Path().apply {
        moveTo(w * 0.56f, h * 0.55f)
        quadraticTo(w * 0.61f, h * 0.48f, w * 0.66f, h * 0.55f)
    }
    drawPath(leftEye, color = KuroColors.Background, style = stroke)
    drawPath(rightEye, color = KuroColors.Background, style = stroke)

    drawRosyCheeks(w, h)
    drawNoseAndMouth(w, h)
}

private fun DrawScope.drawPmSheetMaskFace(w: Float, h: Float) {
    // Crisp white minimalist sheet mask layered over Kuro's face
    drawOval(
        color = KuroColors.KuroSheetMask,
        topLeft = Offset(w * 0.27f, h * 0.38f),
        size = Size(w * 0.46f, h * 0.38f)
    )
    // Soft blush outline on mask
    drawOval(
        color = KuroColors.Border,
        topLeft = Offset(w * 0.27f, h * 0.38f),
        size = Size(w * 0.46f, h * 0.38f),
        style = Stroke(width = w * 0.018f)
    )
    // Eye cutouts showing Kuro's black fur + calm closed eyes
    drawOval(
        color = KuroColors.KuroBlack,
        topLeft = Offset(w * 0.33f, h * 0.49f),
        size = Size(w * 0.12f, h * 0.085f)
    )
    drawOval(
        color = KuroColors.KuroBlack,
        topLeft = Offset(w * 0.55f, h * 0.49f),
        size = Size(w * 0.12f, h * 0.085f)
    )
    val calmStroke = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
    drawLine(
        color = KuroColors.Background,
        start = Offset(w * 0.355f, h * 0.535f),
        end = Offset(w * 0.425f, h * 0.535f),
        strokeWidth = calmStroke.width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = KuroColors.Background,
        start = Offset(w * 0.575f, h * 0.535f),
        end = Offset(w * 0.645f, h * 0.535f),
        strokeWidth = calmStroke.width,
        cap = StrokeCap.Round
    )
    // Mouth cutout
    drawOval(
        color = KuroColors.KuroBlack,
        topLeft = Offset(w * 0.455f, h * 0.635f),
        size = Size(w * 0.09f, h * 0.055f)
    )
}

private fun DrawScope.drawExpiryAlertFace(w: Float, h: Float, isBlinking: Boolean) {
    if (isBlinking) {
        drawClosedBlinkEyes(w, h)
    } else {
        drawCircle(
            color = KuroColors.Background,
            radius = w * 0.052f,
            center = Offset(w * 0.39f, h * 0.53f)
        )
        drawCircle(
            color = KuroColors.Background,
            radius = w * 0.052f,
            center = Offset(w * 0.61f, h * 0.53f)
        )
        drawCircle(
            color = KuroColors.KuroBlack,
            radius = w * 0.022f,
            center = Offset(w * 0.395f, h * 0.53f)
        )
        drawCircle(
            color = KuroColors.KuroBlack,
            radius = w * 0.022f,
            center = Offset(w * 0.615f, h * 0.53f)
        )
    }
    drawNoseAndMouth(w, h)
}

private fun DrawScope.drawCuriousFace(w: Float, h: Float, isBlinking: Boolean) {
    if (isBlinking) {
        drawClosedBlinkEyes(w, h)
    } else {
        drawCircle(
            color = KuroColors.Background,
            radius = w * 0.048f,
            center = Offset(w * 0.39f, h * 0.54f)
        )
        drawCircle(
            color = KuroColors.Background,
            radius = w * 0.054f,
            center = Offset(w * 0.61f, h * 0.53f)
        )
        drawCircle(
            color = KuroColors.KuroBlack,
            radius = w * 0.022f,
            center = Offset(w * 0.40f, h * 0.535f)
        )
        drawCircle(
            color = KuroColors.KuroBlack,
            radius = w * 0.024f,
            center = Offset(w * 0.62f, h * 0.525f)
        )
    }
    drawNoseAndMouth(w, h)
}

private fun DrawScope.drawBottleFinishedFace(w: Float, h: Float) {
    val stroke = Stroke(width = w * 0.034f, cap = StrokeCap.Round)
    // Proud satisfied arcs
    val leftEye = Path().apply {
        moveTo(w * 0.34f, h * 0.54f)
        quadraticTo(w * 0.39f, h * 0.47f, w * 0.44f, h * 0.54f)
    }
    val rightEye = Path().apply {
        moveTo(w * 0.56f, h * 0.54f)
        quadraticTo(w * 0.61f, h * 0.47f, w * 0.66f, h * 0.54f)
    }
    drawPath(leftEye, color = KuroColors.Background, style = stroke)
    drawPath(rightEye, color = KuroColors.Background, style = stroke)

    drawRosyCheeks(w, h)
    drawNoseAndMouth(w, h)

    // Tiny happy cat 'w' smile below nose
    val smile = Path().apply {
        moveTo(w * 0.445f, h * 0.655f)
        quadraticTo(w * 0.472f, h * 0.682f, w * 0.50f, h * 0.655f)
        quadraticTo(w * 0.528f, h * 0.682f, w * 0.555f, h * 0.655f)
    }
    drawPath(
        path = smile,
        color = KuroColors.Background,
        style = Stroke(width = w * 0.022f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawDreamingFace(w: Float, h: Float, isBlinking: Boolean) {
    if (isBlinking) {
        drawClosedBlinkEyes(w, h)
    } else {
        // Wide starry eyes gazing slightly upward
        drawCircle(
            color = KuroColors.Background,
            radius = w * 0.052f,
            center = Offset(w * 0.39f, h * 0.53f)
        )
        drawCircle(
            color = KuroColors.Background,
            radius = w * 0.052f,
            center = Offset(w * 0.61f, h * 0.53f)
        )
        drawCircle(
            color = KuroColors.KuroBlack,
            radius = w * 0.026f,
            center = Offset(w * 0.40f, h * 0.518f)
        )
        drawCircle(
            color = KuroColors.KuroBlack,
            radius = w * 0.026f,
            center = Offset(w * 0.62f, h * 0.518f)
        )
        // Tiny eye highlight dots
        drawCircle(
            color = KuroColors.Background,
            radius = w * 0.011f,
            center = Offset(w * 0.412f, h * 0.508f)
        )
        drawCircle(
            color = KuroColors.Background,
            radius = w * 0.011f,
            center = Offset(w * 0.632f, h * 0.508f)
        )
    }
    drawRosyCheeks(w, h)
    drawNoseAndMouth(w, h)
}

private fun DrawScope.drawLoungingTail(w: Float, h: Float, sway: Float) {
    val swayOffset = sway * (w * 0.025f)
    val tail = Path().apply {
        moveTo(w * 0.74f, h * 0.72f)
        cubicTo(
            w * 0.90f, h * 0.72f,
            w * 0.90f + swayOffset, h * 0.56f,
            w * 0.82f + swayOffset, h * 0.54f
        )
    }
    drawPath(
        path = tail,
        color = KuroColors.KuroBlack,
        style = Stroke(width = w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawSunAccent(w: Float, h: Float) {
    val center = Offset(w * 0.82f, h * 0.22f)
    val r = w * 0.055f
    drawCircle(color = KuroColors.RoseAccent, radius = r, center = center)
    val rayStroke = w * 0.022f
    val rayOffsets = listOf(
        Offset(0f, -r * 1.8f) to Offset(0f, -r * 2.5f),
        Offset(0f, r * 1.8f) to Offset(0f, r * 2.5f),
        Offset(-r * 1.8f, 0f) to Offset(-r * 2.5f, 0f),
        Offset(r * 1.8f, 0f) to Offset(r * 2.5f, 0f)
    )
    rayOffsets.forEach { (start, end) ->
        drawLine(
            color = KuroColors.RoseAccent,
            start = center + start,
            end = center + end,
            strokeWidth = rayStroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMoonAccent(w: Float, h: Float) {
    val center = Offset(w * 0.82f, h * 0.22f)
    val radius = w * 0.075f
    drawCircle(color = KuroColors.RoseAccent, radius = radius, center = center)
    drawCircle(
        color = KuroColors.BlushContainer,
        radius = radius * 0.82f,
        center = Offset(center.x + radius * 0.42f, center.y - radius * 0.18f)
    )
}

private fun DrawScope.drawAlertBadge(w: Float, h: Float) {
    val badgeCenter = Offset(w * 0.81f, h * 0.22f)
    drawCircle(
        color = KuroColors.StatusExpiringBg,
        radius = w * 0.11f,
        center = badgeCenter
    )
    drawCircle(
        color = KuroColors.StatusExpiringText,
        radius = w * 0.11f,
        center = badgeCenter,
        style = Stroke(width = w * 0.02f)
    )
    drawLine(
        color = KuroColors.StatusExpiringText,
        start = Offset(badgeCenter.x, badgeCenter.y - w * 0.052f),
        end = Offset(badgeCenter.x, badgeCenter.y + w * 0.01f),
        strokeWidth = w * 0.028f,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = KuroColors.StatusExpiringText,
        radius = w * 0.017f,
        center = Offset(badgeCenter.x, badgeCenter.y + w * 0.048f)
    )
}

private fun DrawScope.drawCuriousAccent(w: Float, h: Float) {
    val center = Offset(w * 0.82f, h * 0.23f)
    drawCircle(
        color = KuroColors.RoseAccent.copy(alpha = 0.22f),
        radius = w * 0.095f,
        center = center
    )
    val qArc = Path().apply {
        moveTo(center.x - w * 0.025f, center.y - w * 0.03f)
        cubicTo(
            center.x - w * 0.025f, center.y - w * 0.068f,
            center.x + w * 0.032f, center.y - w * 0.068f,
            center.x + w * 0.032f, center.y - w * 0.025f
        )
        cubicTo(
            center.x + w * 0.032f, center.y + w * 0.005f,
            center.x, center.y + w * 0.002f,
            center.x, center.y + w * 0.022f
        )
    }
    drawPath(
        path = qArc,
        color = KuroColors.RoseAccentDark,
        style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
    )
    drawCircle(
        color = KuroColors.RoseAccentDark,
        radius = w * 0.014f,
        center = Offset(center.x, center.y + w * 0.05f)
    )
}

private fun DrawScope.drawFinishedSparkleAccent(w: Float, h: Float) {
    val center = Offset(w * 0.82f, h * 0.22f)
    val r = w * 0.09f
    // Minimalist 4-point sparkle star in rose accent
    val star = Path().apply {
        moveTo(center.x, center.y - r)
        quadraticTo(center.x, center.y, center.x + r, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + r)
        quadraticTo(center.x, center.y, center.x - r, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - r)
        close()
    }
    drawPath(star, color = KuroColors.RoseAccent)

    // Tiny companion sparkle dot
    drawCircle(
        color = KuroColors.RoseAccentDark,
        radius = w * 0.02f,
        center = Offset(w * 0.72f, h * 0.14f)
    )
}

private fun DrawScope.drawDreamingHeartAccent(w: Float, h: Float) {
    val center = Offset(w * 0.82f, h * 0.22f)
    // Thought bubble dots leading to a soft blush bubble with a minimalist rose heart
    drawCircle(
        color = KuroColors.BlushContainerStrong,
        radius = w * 0.02f,
        center = Offset(w * 0.72f, h * 0.32f)
    )
    drawCircle(
        color = KuroColors.Surface,
        radius = w * 0.105f,
        center = center
    )
    drawCircle(
        color = KuroColors.Border,
        radius = w * 0.105f,
        center = center,
        style = Stroke(width = w * 0.016f)
    )
    val hs = w * 0.045f
    val heart = Path().apply {
        moveTo(center.x, center.y + hs * 0.85f)
        cubicTo(
            center.x - hs * 1.4f, center.y + hs * 0.1f,
            center.x - hs * 1.1f, center.y - hs * 1.05f,
            center.x, center.y - hs * 0.35f
        )
        cubicTo(
            center.x + hs * 1.1f, center.y - hs * 1.05f,
            center.x + hs * 1.4f, center.y + hs * 0.1f,
            center.x, center.y + hs * 0.85f
        )
        close()
    }
    drawPath(heart, color = KuroColors.RoseAccent)
}
