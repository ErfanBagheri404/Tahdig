package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.Radius
import androidx.compose.ui.unit.sp

/**
 * One tab in the floating nav bar.
 *
 * Material's [androidx.compose.material3.NavigationBarItem] animates a
 * pill behind the icon and hides the label of unselected tabs, which is
 * the opposite of what a six-tab Farsi bar needs: the labels are short
 * and the icon alone is ambiguous («برنامه» vs «لیست خرید»).
 *
 * So: every label is always visible, and selection is carried by three
 * things at once — the icon/label colour, a filled pill behind the icon,
 * and a small lift. Three signals instead of one, because a colour-only
 * selected state is the classic unreadable-tab bug.
 */
@Composable
fun TahdigNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val reduce = LocalReduceMotion.current
    val scheme = MaterialTheme.colorScheme

    // The pill scales in rather than fading, so the selected tab reads as
    // "pressed in" — the same gesture vocabulary as [pressScale].
    val pillScale by animateFloatAsState(
        targetValue = if (selected && !reduce) 1f else 0.72f,
        animationSpec = Motion.snappy(),
        label = "navPillScale",
    )
    val iconTint = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
    val labelTint = if (selected) scheme.primary else scheme.onSurfaceVariant

    Column(
        modifier = modifier
            .widthIn(min = 52.dp)
            .clip(RoundedCornerShape(Radius.md))
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 26.dp)
                .graphicsLayer { scaleX = pillScale; scaleY = pillScale }
                .clip(RoundedCornerShape(Radius.pill))
                .background(
                    if (selected) scheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                ),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides iconTint,
            ) { icon() }
        }
        // Persian labels vary 4–12 chars; at large font scale the longest
        // («علاقه‌مندی‌ها») would ellipsize. Shrink-to-fit instead of clip.
        var fits by remember { mutableStateOf(true) }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (fits) 11.sp else 9.sp,
            ),
            color = labelTint,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { fits = !it.hasVisualOverflow },
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
