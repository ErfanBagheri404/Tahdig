package com.erfanbagheri.tahdig.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius
import androidx.compose.foundation.layout.padding
import com.erfanbagheri.tahdig.ui.theme.animatedContainerColor

/**
 * The house switch — a drop-in for [androidx.compose.material3.Switch].
 *
 * Material's switch is a grey track with a white thumb and a state icon
 * dropped inside the thumb; it is the single most recognisable "default
 * Android" control on a settings page. This one is the iOS geometry on
 * the palette: a saffron track when on, a paper track when off, and a
 * thumb that TRAVELS on a critically-damped spring (Material's fades
 * between two fixed positions, which reads as a cut).
 *
 * Height/width match Material's (32×52dp) so rows keep their rhythm.
 */
@Composable
fun TahdigSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val travel = 20.dp // 52 - 32

    val x by animateDpAsState(
        targetValue = if (checked) travel else 0.dp,
        animationSpec = Motion.snappy(),
        label = "switchTravel",
    )
    val trackColor = animatedContainerColor(
        when {
            !enabled -> scheme.surfaceVariant
            checked -> scheme.primary
            else -> scheme.surfaceVariant
        },
    )
    val thumbColor = if (enabled && checked) scheme.onPrimary else scheme.surfaceContainerHighest

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(RoundedCornerShape(Radius.pill))
            .background(trackColor)
            .then(
                if (enabled) {
                    Modifier.toggleable(
                        value = checked,
                        role = Role.Switch,
                        onValueChange = { onCheckedChange?.invoke(it) },
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .padding(start = 3.dp)
                .offset(x = x)
                .size(26.dp)
                .clip(RoundedCornerShape(Radius.pill))
                .background(thumbColor),
        )
    }
}
