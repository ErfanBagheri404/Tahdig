package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.Elevation
import com.erfanbagheri.tahdig.ui.theme.LocalHairline
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.pressScale

/**
 * The house card. One shape language for every surface that is not
 * a sheet, a dialog, or the nav bar. Radius from [Radius], hairline
 * border from [LocalHairline], optional press feedback via
 * [pressScale]. No stock Material [androidx.compose.material3.Surface].
 *
 * `lamp = true` raises the card to the signature elevation — use it
 * sparingly, at most once per screen (the suggestion lamp).
 */
@Composable
fun TahdigCard(
    modifier: Modifier = Modifier,
    radius: Dp = Radius.lg,
    lamp: Boolean = false,
    onClick: (() -> Unit)? = null,
    /** Selection state: a primary ring replaces the old tint. */
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val shape: Shape = RoundedCornerShape(radius)
    val base = Modifier
        .shadow(
            elevation = if (lamp) Elevation.lamp else 0.dp,
            shape = shape,
            ambientColor = scheme.onBackground,
            spotColor = scheme.onBackground,
        )
        .clip(shape)
        // Cards are the "plate": surfaceContainerLow (= Palette.Card) is the
        // white that lifts a card off the paper ground. scheme.surface is the
        // paper itself, so cards painted with it were invisible.
        .background(scheme.surfaceContainerLow, shape)
        .border(
            width = if (selected) 2.dp else LocalHairline.current,
            color = if (selected) scheme.primary else scheme.outlineVariant,
            shape = shape,
        )
    val interactive = if (onClick != null) {
        base.clickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        ).pressScale(interaction)
    } else base
    Box(modifier = modifier.then(interactive)) { content() }
}

/**
 * Section header with an eyebrow + title + hairline rule. Replaces
 * the scattered "Text + Divider" pattern. Eyebrow is optional and
 * rendered in the muted accent so sections read like a magazine.
 */
@Composable
fun TahdigSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        if (eyebrow != null) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.primary,
            )
            Spacer(Modifier.height(2.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface,
            )
            if (trailing != null) trailing()
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(LocalHairline.current)
                .background(scheme.outlineVariant.copy(alpha = 0.6f)),
        )
    }
}

/**
 * A single row in a list — 56dp min height, content slot. Use inside
 * a [TahdigCard] (or a LazyColumn) for settings rows, ingredient
 * rows, etc. Press feedback via [pressScale] when [onClick] given.
 */
@Composable
fun TahdigListRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val base = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp)
    val interactive = if (onClick != null) {
        base.clickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        ).pressScale(interaction)
    } else base
    Row(
        modifier = modifier.then(interactive),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.padding(end = 12.dp))
        }
        Column(Modifier.weight(1f)) { content() }
        if (trailing != null) {
            Spacer(Modifier.padding(start = 12.dp))
            trailing()
        }
    }
}