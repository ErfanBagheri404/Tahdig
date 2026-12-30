package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.YekanBakh

/**
 * The house top bar — a drop-in for [androidx.compose.material3.TopAppBar].
 *
 * Material's bar tints itself surfaceTint and carries a 64dp
 * height that collides with the Farsi display font's taller
 * ascenders. This is a plain paper surface: a full-weight
 * headline at the leading edge, actions at the trailing edge.
 *
 * Same slot names (title/navigationIcon/actions), so call sites
 * rename and nothing else moves.
 */
@Composable
fun TahdigTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.background)
            .heightIn(min = 40.dp)
            .padding(horizontal = 20.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigationIcon != null) {
            navigationIcon()
        } else {
            Spacer(Modifier)
        }
        Box(
            Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
        ) {
            ProvideTextStyle(
                MaterialTheme.typography.titleLarge.copy(
                    fontFamily = YekanBakh,
                    fontWeight = FontWeight.Bold,
                ),
            ) { title() }
        }
        actions()
    }
}
