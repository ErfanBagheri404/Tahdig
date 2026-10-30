package com.erfanbagheri.tahdig.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.LocalReduceMotion
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh

/**
 * The house segmented tabs — a drop-in for
 * [androidx.compose.material3.TabRow] + [androidx.compose.material3.Tab].
 *
 * Material's TabRow draws an underline indicator that teleports between
 * tabs and grey text that merely changes weight. This is the iOS
 * segmented control on the palette: a pill container, and ONE sliding
 * indicator whose position and width animate to the selected segment.
 *
 * [tabs] are labels; [selected]; [onSelect] gets the index.
 */
@Composable
fun TahdigSegmentedTabs(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduce = LocalReduceMotion.current
    val scheme = MaterialTheme.colorScheme

    // One indicator sized by weight fraction — position AND width animate,
    // so a two-char tab and an eleven-char one both land exactly.
    val frac by animateFloatAsState(
        targetValue = (selected + 1f) / tabs.size,
        animationSpec = Motion.gentle(),
        label = "segmentIndicator",
    )

    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.md))
            .background(scheme.surfaceVariant),
    ) {
        if (!reduce) {
            Box(
                Modifier
                    .fillMaxWidth(fraction = frac)
                    .height(40.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(scheme.surface),
            )
        } else {
            Box(
                Modifier
                    .fillMaxWidth(fraction = (selected + 1f) / tabs.size)
                    .height(40.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(scheme.surface),
            )
        }
        Row(Modifier.height(40.dp)) {
            tabs.forEachIndexed { i, t ->
                val sel = i == selected
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    if (pressed && !reduce) 0.96f else 1f,
                    Motion.snappy(),
                    label = "segPress",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                        ) { onSelect(i) },
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    Text(
                        text = t,
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = YekanBakh,
                        color = if (sel) scheme.primary else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
