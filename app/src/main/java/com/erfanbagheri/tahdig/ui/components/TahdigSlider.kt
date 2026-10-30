package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * The house slider — a drop-in for [androidx.compose.material3.Slider].
 *
 * Only the paint changes: the palette's saffron for the active track and
 * thumb, the divider tone for the inactive half, and a 4dp rail. The
 * drag math stays with M3 because re-implementing drag is how a slider
 * ends up with a dead zone at the edges — this file exists so the
 * settings page stops showing Material's default purple-tinted thumb.
 */
@Composable
fun TahdigSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
) {
    val scheme = MaterialTheme.colorScheme
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        interactionSource = remember { MutableInteractionSource() },
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp),
        colors = SliderDefaults.colors(
            thumbColor = scheme.primary,
            activeTrackColor = scheme.primary,
            inactiveTrackColor = scheme.outlineVariant,
            activeTickColor = scheme.onPrimary,
            inactiveTickColor = scheme.onSurfaceVariant,
        ),
    )
}
