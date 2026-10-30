package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.erfanbagheri.tahdig.ui.theme.Elevation
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.ui.theme.animatedContainerColor

/**
 * The house dialog — a drop-in for [androidx.compose.material3.AlertDialog].
 *
 * Material's dialog is a hard-cut grey box: it appears at full size with a
 * flat scrim and its buttons are bare text at the far corners. Two things
 * were changed and nothing else, because those two are the whole reason it
 * reads as "stock Android":
 *
 *  · it arrives on a spring — a 0.92 → 1.0 scale with a fade, so the box
 *    grows out of the tap instead of replacing the screen;
 *  · the buttons sit together on the trailing edge in the app's own order
 *    (confirm right, dismiss left) with the confirm as a filled pill.
 *
 * Signature mirrors AlertDialog exactly so every call site is a rename.
 * [confirmButton]/[dismissButton] keep the caller's own TextButtons: the
 * 24 existing dialogs already got their labels right in Farsi, and
 * rewriting them would be churn for no visual gain.
 */
@Composable
fun TahdigDialog(
    onDismissRequest: () -> Unit,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit = {},
    dismissButton: (@Composable () -> Unit)? = null,
) {
    val reduce = com.erfanbagheri.tahdig.ui.theme.LocalReduceMotion.current
    val enter = androidx.compose.runtime.remember {
        androidx.compose.animation.core.Animatable(if (reduce) 1f else 0f)
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (enter.value < 1f) enter.animateTo(1f, Motion.appear())
    }
    Dialog(
        onDismissRequest = onDismissRequest,
        // usePlatformDefaultWidth=false: the platform width cap is a phone
        // value that ignores the font scale, so at 1.3 the title wrapped.
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .graphicsLayer {
                    if (!reduce) {
                        val s = enter.value
                        scaleX = 0.92f + 0.08f * s
                        scaleY = 0.92f + 0.08f * s
                        alpha = s
                    }
                },
            shape = RoundedCornerShape(Radius.xl),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = Elevation.lamp,
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                if (title != null) {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides
                            MaterialTheme.colorScheme.onSurface,
                    ) {
                        val st = MaterialTheme.typography.titleLarge
                        androidx.compose.material3.ProvideTextStyle(st.copy(fontFamily = YekanBakh)) {
                            title()
                        }
                    }
                }
                if (text != null) {
                    if (title != null) Spacer(Modifier.height(12.dp))
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides
                            MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        androidx.compose.material3.ProvideTextStyle(
                            MaterialTheme.typography.bodyMedium.copy(fontFamily = YekanBakh),
                        ) { text() }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dismissButton?.invoke()
                    if (dismissButton != null) Spacer(Modifier.width(8.dp))
                    confirmButton()
                }
            }
        }
    }
}
