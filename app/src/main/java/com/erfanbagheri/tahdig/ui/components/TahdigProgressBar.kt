package com.erfanbagheri.tahdig.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.LocalReduceMotion
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius

/**
 * The house progress bar — a drop-in for
 * [androidx.compose.material3.LinearProgressIndicator].
 *
 * Material's bar snaps to each new progress value; a cook timers and a
 * diary fill in steps, so every step reads as a jerk. Here the fill is
 * an animated fraction on a gentle spring, and the track is the paper's
 * divider tone instead of a grey slab.
 *
 * Keeps the M3 lambda signature (progress = { ratio }) for a pure rename.
 */
@Composable
fun TahdigProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
) {
    val target = progress().coerceIn(0f, 1f)
    val reduce = LocalReduceMotion.current
    var shown by remember { mutableFloatStateOf(target) }
    LaunchedEffect(target) {
        if (reduce) shown = target
    }
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = Motion.gentle(),
        label = "progressFill",
    )
    if (!reduce) shown = animated

    Box(
        modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(Radius.xs))
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction = if (reduce) target else animated.coerceIn(0f, 1f))
                .height(6.dp)
                .clip(RoundedCornerShape(Radius.xs))
                .background(color),
        )
    }
}
