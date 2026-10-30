package com.erfanbagheri.tahdig.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * The motion language: springs, not durations.
 *
 * iOS animation feels the way it does because a gesture hands its
 * velocity to a spring and the spring decides when to stop. A tween
 * restarts from zero every time, so a fast drag-then-release reads as
 * a stutter. Every spec below is therefore a spring, tuned by
 * damping ratio alone — the one number that maps to a felt quality:
 *
 *  · 1.0  critically damped — arrives, never overshoots. The default
 *         for anything the user did not physically throw.
 *  · 0.8  a small, deliberate overshoot. For a card that appears or
 *         a value that changes, where a nudge of life is wanted.
 *  · 0.6  visible bounce. Only for things the user flicked, where
 *         the bounce is the acknowledgement.
 *
 * Nothing here runs longer than 400ms and nothing is linear: linear
 * motion is the single clearest tell of a system that is not paying
 * attention.
 *
 * Return type is [FiniteAnimationSpec], not the base `AnimationSpec`:
 * the transition builders (fadeIn, slideInVertically, …) only accept
 * a finite spec, and the wider type would push that error onto every
 * call site.
 */
object Motion {

    /** Presses, icon swaps, chip selection. No overshoot: input is discrete. */
    fun <T> snappy(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = Spring.StiffnessHigh)

    /** The house default. Sheets, expansion, layout shifts. */
    fun <T> gentle(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow)

    /** Something appearing where a beat of life helps. ~4% overshoot. */
    fun <T> appear(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)

    /** Thrown / flicked content settling. Bounce is the acknowledgement. */
    fun <T> fling(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)

    /**
     * Light enough to travel a long distance (a screen sliding in)
     * without the tail becoming a wait.
     */
    fun <T> travel(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)

    /**
     * Colour, alpha and elevation. Springs on these are not felt as
     * physics, and an overshooting alpha is a visible flicker — so
     * these are the one place a tween is correct.
     */
    fun <T> fade(): FiniteAnimationSpec<T> = tween(durationMillis = 200)

    /** Crossfades under a spring: the outgoing half must not linger. */
    fun <T> fadeFast(): FiniteAnimationSpec<T> = tween(durationMillis = 120)

    /** Staggered list entrances: index * this, capped by the caller. */
    const val STAGGER_MS = 40

    /** Longest a stagger may delay the last item, however long the list. */
    const val STAGGER_CAP_MS = 240
}

/**
 * True when the platform asks for reduced motion.
 *
 * Compose does not read the system animator scale itself, so without
 * this a user who set "Remove animations" (or an OS-level reduce
 * motion) still gets every spring — the one accessibility setting
 * whose whole purpose is to stop exactly this. Read once per
 * composition: it is a global setting, not a per-frame value.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Collapse any spec to instant when reduced motion is on.
 *
 * Call sites keep one spec and one call — the alternative (branching
 * at each of the ~80 animation sites) is how a reduce-motion bug gets
 * introduced later by whoever adds the 81st.
 */
fun <T> FiniteAnimationSpec<T>.reduced(reduce: Boolean): FiniteAnimationSpec<T> =
    if (reduce) snap() else this
