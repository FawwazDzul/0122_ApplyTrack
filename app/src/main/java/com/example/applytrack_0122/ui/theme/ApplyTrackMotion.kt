package com.example.applytrack_0122.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Global Reduced Motion accessibility toggle (Reel #3: Reduced Motion + ui-ux-pro-max checklist).
 */
val LocalReducedMotion = compositionLocalOf { false }

/**
 * Shared Motion Tokens derived from Senior Mobile UX craft:
 * - Deceleration easing (EaseOut) on enter, faster Exit (150ms vs 260ms enter)
 * - Tactile 0.96f press-scale with natural Spring bounce
 * - 45ms Staggered item entrance
 * - Rolling tabular numbers for live dashboard metrics
 */
object ApplyTrackMotion {
    const val ENTER_MS = 260
    const val EXIT_MS = 150
    const val STAGGER_STEP_MS = 45
    const val PRESS_SCALE = 0.96f

    val EaseOutDecel = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val EaseInAccel = CubicBezierEasing(0.4f, 0f, 1f, 1f)

    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.76f,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun isSystemReducedMotion(context: Context): Boolean {
        return runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Tactile 0.96f scale-down press feedback with spring rebound (Reel #2: Rule 03 Press).
 */
fun Modifier.applyTrackPressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    scaleDown: Float = ApplyTrackMotion.PRESS_SCALE
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed && !reducedMotion) scaleDown else 1f,
        animationSpec = ApplyTrackMotion.snappySpring(),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Smooth staggered entrance (45ms per item, EaseOut deceleration — Reel #2 & #3).
 * Collapses cleanly to subtle fade when Reduced Motion is enabled.
 */
fun Modifier.staggeredEntrance(
    index: Int,
    key: Any = Unit
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val alpha = remember(key) { Animatable(if (reducedMotion) 1f else 0f) }
    val offsetY = remember(key) { Animatable(if (reducedMotion) 0f else 18f) }

    LaunchedEffect(key, reducedMotion) {
        if (reducedMotion) {
            alpha.snapTo(1f)
            offsetY.snapTo(0f)
        } else {
            val staggerDelay = (index.coerceAtMost(6) * ApplyTrackMotion.STAGGER_STEP_MS).toLong()
            if (staggerDelay > 0) delay(staggerDelay)
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = ApplyTrackMotion.ENTER_MS,
                        easing = ApplyTrackMotion.EaseOutDecel
                    )
                )
            }
            launch {
                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = ApplyTrackMotion.ENTER_MS,
                        easing = ApplyTrackMotion.EaseOutDecel
                    )
                )
            }
        }
    }

    this.graphicsLayer {
        this.alpha = alpha.value
        this.translationY = offsetY.value.dp.toPx()
    }
}

/**
 * Rolling tabular numbers animation for Bento dashboard metrics (Reel #3: Rule 06 Rolling Numbers).
 */
@Composable
fun RollingCounterText(
    count: Int,
    style: TextStyle,
    color: Color,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) {
        Text(
            text = count.toString(),
            style = style.copy(fontFeatureSettings = "tnum"),
            fontWeight = fontWeight,
            color = color,
            modifier = modifier
        )
        return
    }

    AnimatedContent(
        targetState = count,
        transitionSpec = {
            if (targetState >= initialState) {
                ContentTransform(
                    targetContentEnter = slideInVertically(
                        animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)
                    ) { height -> height / 2 } + fadeIn(tween(ApplyTrackMotion.ENTER_MS)),
                    initialContentExit = slideOutVertically(
                        animationSpec = tween(ApplyTrackMotion.EXIT_MS, easing = ApplyTrackMotion.EaseInAccel)
                    ) { height -> -height / 2 } + fadeOut(tween(ApplyTrackMotion.EXIT_MS))
                )
            } else {
                ContentTransform(
                    targetContentEnter = slideInVertically(
                        animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)
                    ) { height -> -height / 2 } + fadeIn(tween(ApplyTrackMotion.ENTER_MS)),
                    initialContentExit = slideOutVertically(
                        animationSpec = tween(ApplyTrackMotion.EXIT_MS, easing = ApplyTrackMotion.EaseInAccel)
                    ) { height -> height / 2 } + fadeOut(tween(ApplyTrackMotion.EXIT_MS))
                )
            }
        },
        label = "rolling_counter",
        modifier = modifier
    ) { value ->
        Text(
            text = value.toString(),
            style = style.copy(fontFeatureSettings = "tnum"),
            fontWeight = fontWeight,
            color = color
        )
    }
}
