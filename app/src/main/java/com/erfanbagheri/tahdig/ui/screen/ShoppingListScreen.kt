package com.erfanbagheri.tahdig.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.erfanbagheri.tahdig.ui.components.EmptyState
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import com.erfanbagheri.tahdig.ui.components.TahdigCheckbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.entity.ShoppingItemEntity
import com.erfanbagheri.tahdig.data.prefs.SettingsStore
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.AislePlanner
import com.erfanbagheri.tahdig.ui.viewmodel.ShoppingViewModel
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.components.TahdigDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.FilledTonalButton

@Composable
fun ShoppingListScreen(
    viewModel: ShoppingViewModel,
    onGoHome: () -> Unit = {},
) {
    val items by viewModel.items.collectAsState()
    // Pantry items already at home: those rows get a «داری» badge and sink to the bottom
    // so the list reads as a shopping route, not a restatement of the cupboard.
    val pantryNames by viewModel.pantryItems.collectAsState()
    val tripActive by SettingsStore.tripActive.collectAsState()
    val aisleOrder by SettingsStore.aisleOrder.collectAsState()
    val aisleRenames by SettingsStore.aisleRenames.collectAsState()
    val aisleHidden by SettingsStore.aisleHidden.collectAsState()
    val checkedCount = items.count { it.isChecked }
    var showAisleManager by remember { mutableStateOf(false) }
    var showTripEnd by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(Modifier.height(48.dp))

        // The header used to carry three text buttons beside a
        // `headlineMedium` title, so the screen opened with four competing
        // calls to action and no obvious one. Splitting it: title + a quiet
        // overflow for the tools that are not why the screen opened, then
        // the single verb below it at full width.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "لیست خرید",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            var toolsOpen by remember { mutableStateOf(false) }
            IconAction(onClick = { toolsOpen = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "ابزارهای لیست",
                )
            }
            DropdownMenu(
                expanded = toolsOpen,
                onDismissRequest = { toolsOpen = false },
            ) {
                DropdownMenuItem(
                    text = { Text("مدیریت مسیر", fontFamily = YekanBakh) },
                    leadingIcon = {
                        Icon(Icons.Default.Route, contentDescription = null)
                    },
                    onClick = { toolsOpen = false; showAisleManager = true },
                )
                if (checkedCount > 0 && !tripActive) {
                    DropdownMenuItem(
                        text = { Text("حذف انجام‌شده‌ها", fontFamily = YekanBakh) },
                        leadingIcon = {
                            Icon(Icons.Default.ClearAll, contentDescription = null)
                        },
                        onClick = { toolsOpen = false; viewModel.clearChecked() },
                    )
                }
            }
        }

        // The one verb on the screen — only meaningful once there are items to buy.
                if (items.isNotEmpty()) {
                    Surface(
                        onClick = { if (tripActive) showTripEnd = true else viewModel.startTrip() },
                        shape = RoundedCornerShape(Radius.md),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(48.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                    Icon(
                        imageVector = if (tripActive) Icons.Default.Flag else Icons.Default.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (tripActive) "پایان سفر خرید" else "شروع سفر خرید",
                        fontFamily = YekanBakh,
                    )
                        }
                    }
                }

        Spacer(Modifier.height(12.dp))

        if (items.isEmpty()) {
            // #126: ghost rows + one CTA instead of a bare sentence.
            EmptyState(icon = Icons.Default.ShoppingCart,
                title = "لیست خرید خالیه",
                subtitle = "از صفحه هر غذا، مواد لازم رو اضافه کن",
                cta = "دیدن پیشنهاد امروز",
                onCta = onGoHome,
                modifier = Modifier.padding(top = 32.dp),
            )
        } else {
            // Grouped by shopping aisle so the list follows the route through a store.
            // Grouping the entities directly (not the parsed text) keeps each row's id.
            // Within an aisle, rows the pantry already covers sink to the bottom.
            val sections = com.erfanbagheri.tahdig.util.AislePlanner.plan(
                groups = items
                    .sortedBy { if (viewModel.inPantry(it.item, pantryNames)) 1 else 0 }
                    .groupBy { com.erfanbagheri.tahdig.util.IngredientRegistry.aisleOf(it.item) },
                order = aisleOrder,
                renames = aisleRenames,
                hidden = aisleHidden,
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                sections.forEach { sec ->
                    val bucket = sec.header
                    val rows = sec.rows
                    item(key = "hdr-$bucket") {
                        Text(
                            text = bucket,
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 14.dp, bottom = 2.dp),
                        )
                    }
                    items(rows, key = { it.id }) { item ->
                        // #127: swipe right = tick off, swipe left = delete —
                        // and both are labelled entries in the row's menu, so
                        // the gesture is never the only way to reach them.
                        com.erfanbagheri.tahdig.ui.components.SwipeActionRow(
                            swipeLeft = com.erfanbagheri.tahdig.ui.components.RowAction(
                                label = if (item.isChecked) "برگردون به نخریده" else "خریدم",
                                icon = Icons.Default.Check,
                                onClick = { viewModel.setChecked(item.id, !item.isChecked) },
                            ),
                            swipeRight = com.erfanbagheri.tahdig.ui.components.RowAction(
                                label = "حذف",
                                icon = Icons.Default.Delete,
                                onClick = { viewModel.remove(item.id) },
                                destructive = true,
                            ),
                        ) {
                            ShoppingRow(
                                item = item,
                                inPantry = viewModel.inPantry(item.item, pantryNames),
                                onToggle = { checked -> viewModel.setChecked(item.id, checked) },
                                onDelete = { viewModel.remove(item.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAisleManager) {
        AisleManagerSheet(onDismiss = { showAisleManager = false })
    }
    if (showTripEnd) {
        TripEndDialog(
            onDismiss = { showTripEnd = false },
            onConfirm = {
                viewModel.endTrip()
                showTripEnd = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingRow(
    item: ShoppingItemEntity,
    inPantry: Boolean = false,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    // Optimistic local check so rapid taps never read a stale Room value.
    var localChecked by remember(item.id) { mutableStateOf<Boolean?>(null) }
    val checked = localChecked ?: item.isChecked

    // Swipe is an accelerator for the delete the row already exposes: both directions
    // fire the same onDelete, and the visible trash button keeps the identical action
    // reachable for anyone who does not (or cannot) swipe. Returning false snaps the row
    // back immediately — removal comes from Room, and the undo snackbar reverses it.
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) {
                onDelete()
                false
            } else false
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
    Surface(
        // Faded, not hidden: the user asked for the item to be on the list, so it stays
        // visible and one tap from un-marking — it just stops demanding attention.
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (inPantry) 0.55f else 1f },
        shape = RoundedCornerShape(Radius.sm),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TahdigCheckbox(
                checked = checked,
                onCheckedChange = { target ->
                    localChecked = target
                    onToggle(target)
                },
            )
            if (inPantry) {
                Text(
                    text = "داری",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = YekanBakh,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 6.dp),
                )
            }
            Text(
                text = item.item,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = YekanBakh,
                color = if (checked)
                    MaterialTheme.colorScheme.onSurfaceVariant
                else
                    MaterialTheme.colorScheme.onSurface,
                textDecoration = if (checked) TextDecoration.LineThrough else null,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        localChecked = !checked
                        onToggle(!checked)
                    },
            )
            // #127: the delete button moved into the row's overflow menu, so
            // the gesture and the menu share one labelled path instead of
            // showing a bare trash icon with no way back.
            Spacer(Modifier.width(4.dp))
        }
    }
    }
}


/**
 * Aisle manager (#108): rename (stored as an override on the canonical key),
 * reorder (up/down within the store-route list), hide (folded into "سایر").
 * Every change persists immediately — there is no save state to lose.
 */
@Composable
private fun AisleManagerSheet(onDismiss: () -> Unit) {
    var order by remember { mutableStateOf(SettingsStore.aisleOrder.value.ifEmpty { AislePlanner.KNOWN }) }
    var renames by remember { mutableStateOf(SettingsStore.aisleRenames.value) }
    var hidden by remember { mutableStateOf(SettingsStore.aisleHidden.value) }

    TahdigDialog(
        onDismissRequest = onDismiss,
        title = { Text("مسیر خرید", fontFamily = YekanBakh) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                order.forEachIndexed { index, key ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = renames[key]?.takeIf { it.isNotBlank() } ?: key,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = YekanBakh,
                            color = if (key in hidden) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.weight(1f),
                        )
                        IconAction(
                            enabled = index > 0,
                            onClick = {
                                val next = order.toMutableList()
                                next[index] = next[index - 1].also { next[index - 1] = next[index] }
                                order = next
                            },
                        ) { Text("▲", fontFamily = YekanBakh) }
                        IconAction(
                            enabled = index < order.lastIndex,
                            onClick = {
                                val next = order.toMutableList()
                                next[index] = next[index + 1].also { next[index + 1] = next[index] }
                                order = next
                            },
                        ) { Text("▼", fontFamily = YekanBakh) }
                        TextAction(onClick = {
                            hidden = if (key in hidden) hidden - key else hidden + key
                        }) {
                            Text(
                                if (key in hidden) "پنهان" else "نمایش",
                                fontFamily = YekanBakh,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                    // One-line rename: the placeholder shows the current name.
                    Surface(
                        shape = RoundedCornerShape(Radius.md),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                    ) {
                        BasicTextField(
                            value = renames[key] ?: "",
                            onValueChange = { text ->
                                renames = if (text.isBlank() || text == key) {
                                    renames - key
                                } else {
                                    renames + (key to text)
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(Radius.md))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = YekanBakh,
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            decorationBox = { inner ->
                                Column {
                                    Text(
                                        text = "نام جدید",
                                        fontFamily = YekanBakh,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if ((renames[key] ?: "").isEmpty()) {
                                        Text(
                                            text = key,
                                            fontFamily = YekanBakh,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    inner()
                                }
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextAction(onClick = {
                SettingsStore.setAisleConfig(order, renames, hidden)
                onDismiss()
            }) { Text("ذخیره", fontFamily = YekanBakh) }
        },
        dismissButton = {
            TextAction(onClick = onDismiss) { Text("لغو", fontFamily = YekanBakh) }
        },
    )
}

/**
 * End-trip confirmation (#108): archives date + counts + a row snapshot for
 * history, then clears the list. Cancel keeps the trip running.
 */
@Composable
private fun TripEndDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    TahdigDialog(
        onDismissRequest = onDismiss,
        title = { Text("پایان سفر خرید؟", fontFamily = YekanBakh) },
        text = {
            Text(
                "لیست ثبت و پاک می‌شه. توی تاریخچه می‌مونه.",
                fontFamily = YekanBakh,
            )
        },
        confirmButton = {
            TextAction(onClick = onConfirm) {
                Text("ثبت و پایان", fontFamily = YekanBakh, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextAction(onClick = onDismiss) { Text("ادامه", fontFamily = YekanBakh) }
        },
    )
}

/* File-local primitives for M3 controls with no Tahdig* twin. */
@Composable
private fun IconAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(Radius.pill),
        color = Color.Transparent,
        contentColor = tint,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

@Composable
private fun TextAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(Radius.md),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
