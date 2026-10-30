package com.erfanbagheri.tahdig.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius

/**
 * The house checkbox — a drop-in for [androidx.compose.material3.Checkbox].
 *
 * M3's box is 2dp-stroked, 18dp, with a squarish 2dp radius and a
 * ripple that fires on touch-down. This one is the iOS shape: 22dp
 * rounded square, fill-only (no stroke), and the tick springs in with
 * a slight overshoot so the state change reads as a physical click.
 *
 * [checked] and [onCheckedChange] are the M3 contract verbatim.
 */
@Composable
fun TahdigCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pop by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = Motion.snappy(),
        label = "checkPop",
    )

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(Radius.sm))
            .background(if (checked) scheme.primary else scheme.surface)
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        if (pop > 0.01f) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = scheme.onPrimary,
                modifier = Modifier
                    .size(15.dp)
                    .graphicsLayer {
                        scaleX = pop
                        scaleY = pop
                    },
            )
        }
        if (!checked) {
            Box(
                Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(Radius.sm))
                    .background(scheme.surfaceVariant),
            )
            Box(
                Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(Radius.xs))
                    .background(scheme.surface),
            )
        }
    }
}
