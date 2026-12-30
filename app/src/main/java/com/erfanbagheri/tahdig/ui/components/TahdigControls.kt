package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.Radius

/*
 * Screen-local primitives for the M3 controls that have no Tahdig* twin
 * (text action, icon action, filled/outline button, outlined text field).
 * Same call shapes as the material3 widgets they replace, so the swap is
 * a rename: token radii (Radius), token-free but Material3 palette colors,
 * press-dip-free plain clickable (ripple through ripple already clipped).
 *
 * ponytail: single-place ceiling — if the design system ever grows real
 * Button/TextField Tahdig* components in ui/components, these become
 * one-line delegations and the call sites stay as they are.
 */

private const val DisabledAlpha = 0.38f

/** Text button → clipped clickable text row (Radius.md). */
@Composable
fun TahdigTextAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val tint = if (enabled) scheme.primary else scheme.onSurface.copy(alpha = DisabledAlpha)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.md))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = { CompositionLocalProvider(LocalContentColor provides tint) { content() } },
    )
}

/** Icon button → clipped clickable icon box (Radius.pill, M3's 48dp min). */
@Composable
fun TahdigIconAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val tint = if (enabled) scheme.onSurfaceVariant else scheme.onSurface.copy(alpha = DisabledAlpha)
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(Radius.pill))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides tint) { content() }
    }
}

/** Filled button → tinted rounded box (Radius.md). */
@Composable
fun TahdigPrimaryAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fg = if (enabled) scheme.onPrimary else scheme.onSurface.copy(alpha = DisabledAlpha)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.md))
            .background(if (enabled) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.12f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = { CompositionLocalProvider(LocalContentColor provides fg) { content() } },
    )
}

/** Outlined button → hairline-bordered rounded box (Radius.md). */
@Composable
fun TahdigSecondaryAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fg = if (enabled) scheme.primary else scheme.onSurface.copy(alpha = DisabledAlpha)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.md))
            .border(
                width = 1.dp,
                color = if (enabled) scheme.outline else scheme.onSurface.copy(alpha = DisabledAlpha),
                shape = RoundedCornerShape(Radius.md),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = { CompositionLocalProvider(LocalContentColor provides fg) { content() } },
    )
}

/**
 * Outlined text field → BasicTextField with token radius and a hairline
 * border that warms to primary on focus. Label sits above the field
 * (no floating-label theatre), placeholder shows only when empty.
 */
@Composable
fun TahdigField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    shape: Shape = RoundedCornerShape(Radius.md),
) {
    val scheme = MaterialTheme.colorScheme
    var focused by remember { mutableStateOf(false) }
    val borderColor = when {
        focused -> scheme.primary
        isError -> scheme.error
        else -> scheme.outlineVariant
    }
    val textColor = if (enabled) scheme.onSurface else scheme.onSurface.copy(alpha = DisabledAlpha)

    Column(modifier = modifier) {
        if (label != null) {
            Spacer(Modifier.height(2.dp))
            label()
            Spacer(Modifier.height(4.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(scheme.surfaceContainerLow, shape)
                .border(1.dp, borderColor, shape)
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .onFocusChanged { focused = it.isFocused }
                .defaultMinSize(minHeight = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icons live inside the border: a leading icon floating outside
                // the field reads as a label, not as part of the input.
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(8.dp))
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder != null) {
                        placeholder()
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        readOnly = readOnly,
                        textStyle = textStyle.copy(color = textColor),
                        cursorBrush = SolidColor(scheme.primary),
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        singleLine = singleLine,
                        maxLines = maxLines,
                        minLines = minLines,
                        decorationBox = { inner -> inner() },
                    )
                }
                if (trailingIcon != null) {
                    Spacer(Modifier.width(4.dp))
                    trailingIcon()
                }
            }
        }
        if (supportingText != null) {
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth()) { supportingText() }
        }
    }
}