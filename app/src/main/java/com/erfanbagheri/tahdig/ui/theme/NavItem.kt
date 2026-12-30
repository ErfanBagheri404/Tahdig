package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * One tab in the floating nav bar.
 *
 * Material's [androidx.compose.material3.NavigationBarItem] animates a
 * pill behind the icon and hides the label of unselected tabs, which is
 * the opposite of what a six-tab Farsi bar needs: the labels are short
 * and the icon alone is ambiguous («برنامه» vs «لیست خرید»).
 *
 * So: every label is always visible, and selection is carried by two
 * things at once — the icon/label colour and a pill behind the whole
 * tab. Two signals instead of one, because a colour-only selected state
 * is the classic unreadable-tab bug. Geometry follows kit.tabbar: a 48dp
 * capsule per tab inside the 64dp bar, 22dp icon over a 10sp label.
 */
@Composable
fun TahdigNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    /** False when the bar draws one sliding pill behind all tabs. */
    pill: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val iconTint by animateColorAsState(
        targetValue = if (selected) scheme.primary else scheme.onSurfaceVariant,
        animationSpec = Motion.snappy(),
        label = "navTint",
    )
    val pillColor by animateColorAsState(
        targetValue = if (selected && pill) scheme.primaryContainer else Color.Transparent,
        animationSpec = Motion.snappy(),
        label = "navPill",
    )
    val interaction = remember { MutableInteractionSource() }
    // Persian labels vary 4–12 chars; at large font scale the longest
    // («علاقه‌مندی‌ها») would ellipsize. Shrink-to-fit instead of clip.
    var fits by remember { mutableStateOf(true) }
    val labelStyle = MaterialTheme.typography.labelSmall.let {
        val sized = if (fits) it else it.copy(fontSize = it.fontSize * 0.85f)
        sized.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }

    Column(
        modifier = modifier
            .widthIn(min = 52.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(Radius.pill))
            .background(pillColor)
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .pressScale(interaction)
            .padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides iconTint) { icon() }
        Text(
            text = label,
            style = labelStyle,
            color = iconTint,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { fits = !it.hasVisualOverflow },
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
