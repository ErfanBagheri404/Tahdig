package com.erfanbagheri.tahdig.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.LocalReduceMotion
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius

/**
 * The house chip — a drop-in for [androidx.compose.material3.FilterChip].
 *
 * Material's chip shows a trailing checkmark icon when selected, which
 * doubles the width mid-row and shoves the neighbouring chips — the
 * row jumps exactly when the eye is on the thing you tapped. Selection
 * here is carried by the fill alone, animating on a color tween, with
 * the same press-dip vocabulary as [pressScale] on the row itself.
 *
 * Signature matches the FilterChip call sites in this repo (selected,
 * onClick, label, optional colors) so the swap is a rename.
 */
@Composable
fun TahdigChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current

    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduce) 0.96f else 1f,
        animationSpec = Motion.snappy(),
        label = "chipPress",
    )
    val container by animateColorAsState(
        targetValue = if (selected) scheme.primary else scheme.surfaceVariant,
        animationSpec = Motion.fade(),
        label = "chipContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
        animationSpec = Motion.fade(),
        label = "chipContent",
    )

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(Radius.pill))
            .background(container)
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides content,
            ) { label() }
        }
    }
}
