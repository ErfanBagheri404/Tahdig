package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.Radius
import androidx.compose.foundation.background

/**
 * The house bottom sheet — a drop-in for
 * [androidx.compose.material3.ModalBottomSheet].
 *
 * Material's default sheet paints itself with surfaceContainerLow and a
 * 28dp top radius, which on this palette is a grey slab on warm paper.
 * Here it is the paper's own surface tone with the house radius, and a
 * drag handle that is a real hairline pill rather than M3's 32dp bar.
 *
 * [onDismissRequest] and [sheetState] pass straight through, so the
 * three existing sheets only change their function name.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TahdigSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState? = null,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val handle: @Composable () -> Unit = {
        Box(
            Modifier
                .padding(top = 10.dp, bottom = 2.dp)
                .size(width = 36.dp, height = 4.dp)
                .clip(RoundedCornerShape(Radius.pill))
                .background(scheme.outlineVariant),
        )
    }

    if (sheetState != null) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = Radius.xl, topEnd = Radius.xl),
            containerColor = scheme.surfaceContainerHigh,
            dragHandle = handle,
            content = { content() },
        )
    } else {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            shape = RoundedCornerShape(topStart = Radius.xl, topEnd = Radius.xl),
            containerColor = scheme.surfaceContainerHigh,
            dragHandle = handle,
            content = { content() },
        )
    }
}
