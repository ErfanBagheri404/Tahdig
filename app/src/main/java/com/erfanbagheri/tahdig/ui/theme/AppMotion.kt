package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.erfanbagheri.tahdig.ui.theme.Radius

/**
 * The reusable half of the motion language.
 *
 * Screen code chooses an *intent* ("this appeared", "this was
 * pressed", "this is loading"), never a spring — that is what keeps
 * 57 screens feeling like one app. Every helper reads
 * [LocalReduceMotion] itself, so a call site physically cannot
 * forget to honour it.
 *
 * The explicit type arguments on [AnimatedEnter] are not ceremony:
 * `spring()` is generic and cannot infer IntSize/IntOffset from an
 * expand/shrink call, so they are spelled out to keep the compile
 * honest.
 */

/**
 * iOS press feedback: the surface dips toward the finger.
 *
 * 0.97 with a stiff, critically-damped spring is the whole trick —
 * short enough that the eye reads contact rather than movement, and
 * without overshoot so a double-tap never wobbles. Apply to a card
 * or a row, NOT to a Material button: those already ripple, and both
 * together reads as a bug.
 */
/**
 * A tap surface with the house feel: no ripple, a spring press scale.
 *
 * The raw `.clickable()` is the one thing that makes a polished screen
 * feel stock — Material's ripple is a circle that fades out on a timer,
 * while a scale follows the finger and gives it back. Use this on rows,
 * tiles and whole-card targets; buttons already get it via Tahdig*.
 */
@Composable
fun Modifier.tapScale(
    onClick: () -> Unit,
    enabled: Boolean = true,
    role: Role? = Role.Button,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return this.clickable(
        interactionSource = interaction,
        indication = null,
        enabled = enabled,
        role = role,
        onClick = onClick,
    ).pressScale(interaction)
}

@Composable
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressed: Float = 0.97f,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduce) pressed else 1f,
        animationSpec = Motion.snappy(),
        label = "pressScale",
    )
    return this.graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * A destination entering the stack - the navigation-level counterpart of
 * [AnimatedEnter]. The hand-rolled nav composes one screen at a time, so
 * there is no outgoing screen to slide away: the new one travels in from
 * the leading edge (where a back gesture comes from, so it reads as a push
 * in both directions) and lands over the base colour. Clipped, because the
 * slide starts outside the screen's bounds. Under reduced motion the swap
 * is instant, like [ContentSwap].
 */
@Composable
fun ScreenEnter(
    key: Any,
    modifier: Modifier = Modifier,
    /** Tab switches crossfade in place; pushes still travel in from the edge. */
    swap: Boolean = false,
    content: @Composable () -> Unit,
) {
    if (LocalReduceMotion.current) {
        content()
        return
    }
    val from = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1f else -1f
    key(key) {
        var visible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { visible = true }
        AnimatedVisibility(
            visible = visible,
            modifier = modifier.clipToBounds(),
            enter = if (swap) {
                fadeIn(Motion.fade()) + scaleIn(Motion.snappy(), initialScale = 0.985f)
            } else {
                fadeIn(Motion.fade()) +
                    slideInHorizontally(Motion.travel()) { width -> (width * 0.18f * from).toInt() }
            },
        ) {
            content()
        }
    }
}

/**
 * Enters with a short rise and a fade, staggered by [index].
 *
 * The stagger is capped by [Motion.STAGGER_CAP_MS], so a 200-row list
 * does not make its last row a three-second wait — the cap is the
 * difference between "alive" and "slow".
 *
 * The flag flips once on first composition, so this is an entrance
 * and not a loop: scroll a row back into view and it is already
 * there, which is what a user expects from a list they have seen.
 */
@Composable
fun AnimatedEnter(
    index: Int = 0,
    modifier: Modifier = Modifier,
    rise: Int = 16,
    content: @Composable () -> Unit,
) {
    if (LocalReduceMotion.current) {
        content()
        return
    }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val delay = (index * Motion.STAGGER_MS).coerceAtMost(Motion.STAGGER_CAP_MS)

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(durationMillis = 180, delayMillis = delay)) +
            expandVertically(
                animationSpec = spring<IntSize>(
                    dampingRatio = 0.8f,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow,
                ),
                expandFrom = Alignment.Top,
            ) +
            slideInVertically(
                animationSpec = spring<IntOffset>(
                    dampingRatio = 0.8f,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow,
                ),
            ) { rise },
        exit = fadeOut(Motion.fadeFast()) + shrinkVertically(),
        content = { content() },
    )
}

/**
 * A number that rolls to its new value instead of jumping.
 *
 * Returns a plain Float so the caller formats it (Persian digits,
 * units) however it needs. Kept short on purpose: a counter that
 * takes a second is a counter you watch instead of the food.
 */
@Composable
fun rememberRollingValue(target: Float, durationMillis: Int = 450): Float {
    val reduce = LocalReduceMotion.current
    val anim = remember { Animatable(target) }
    LaunchedEffect(target) {
        if (reduce) anim.snapTo(target) else anim.animateTo(target, tween(durationMillis))
    }
    return anim.value
}

/**
 * Crossfade between two states of one screen (tab content, empty ->
 * loaded). A fade rather than a spring: the two states share a
 * position, so any travel would read as the layout jumping.
 */
@Composable
fun ContentSwap(key: Any?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (LocalReduceMotion.current) {
        content()
        return
    }
    Crossfade(targetState = key, animationSpec = Motion.fade(), modifier = modifier) { content() }
}

/**
 * A container colour that animates between states (a card turning
 * selected, a chip filling). A tween, deliberately: an overshooting
 * colour is a flicker, not a bounce.
 */
@Composable
fun animatedContainerColor(target: Color): Color {
    val color by animateColorAsState(
        targetValue = target,
        animationSpec = if (LocalReduceMotion.current) snap() else Motion.fade(),
        label = "containerColor",
    )
    return color
}

/**
 * A soft breathing placeholder for loading states — the app's
 * alternative to a centred spinner, which is the single most
 * "stock Android" thing a screen can show.
 */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(Radius.sm)) {
    val reduce = LocalReduceMotion.current
    val a = if (reduce) {
        0.8f
    } else {
        val t = rememberInfiniteTransition(label = "shimmer")
        val v by t.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "shimmerAlpha",
        )
        v
    }
    androidx.compose.foundation.layout.Box(
        modifier
            .clip(shape)
            .alpha(a)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}
