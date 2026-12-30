package com.erfanbagheri.tahdig.ui.screen

import androidx.compose.foundation.background
import androidx.compose.ui.semantics.contentDescription
import com.erfanbagheri.tahdig.ui.components.minTouchTarget
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.ExperimentalMaterial3Api as ExpM3
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.entity.PantryItemEntity
import com.erfanbagheri.tahdig.util.ExpiryMath
import com.erfanbagheri.tahdig.util.PersianText
import com.erfanbagheri.tahdig.ui.components.DishThumb
import com.erfanbagheri.tahdig.ui.components.EmptyState
import com.erfanbagheri.tahdig.ui.components.TahdigCard
import com.erfanbagheri.tahdig.ui.components.TahdigSectionHeader
import com.erfanbagheri.tahdig.ui.components.TahdigTopBar
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.ui.viewmodel.PantryViewModel
import com.erfanbagheri.tahdig.ui.components.oneA11yStop
import com.erfanbagheri.tahdig.ui.theme.Radius

/**
 * «چی دارم؟» — pantry staples and what they can cook right now.
 */
@Composable
fun PantryScreen(
    viewModel: PantryViewModel,
    onFoodClick: (Long) -> Unit = {},
    onBack: () -> Unit = {},
    onOpenLeftover: () -> Unit = {},
    /** Swipe on an expiring row replaces the item with a shopping row (#106). */
    onAddToShopping: (PantryItemEntity) -> Unit = {},
) {
    val draft by viewModel.draft.collectAsState()
    val items by viewModel.items.collectAsState()
    val ranked by viewModel.ranked.collectAsState()
    val expiring by viewModel.expiring.collectAsState()
    // AC: the TOP result alone gets the «قبل از خراب شدن» badge, and only when
    // an expiring staple actually lifted it.
    val topDish = ranked.firstOrNull()
    var editingExpiry by remember { mutableStateOf<PantryItemEntity?>(null) }

    val fullMatches = ranked.filter { it.coverage >= 1f }
    val partialMatches = ranked.filter { it.coverage < 1f }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TahdigTopBar(
                title = {
                    Column {
                        Text("چی دارم؟")
                        Text(
                            text = "موادی که خونه داری رو بنویس، ببینم چی می‌تونی بپزی",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = YekanBakh,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconAction(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                actions = {
                    if (items.isNotEmpty()) {
                        IconAction(onClick = { viewModel.clearAll() }) {
                            Icon(
                                Icons.Default.DeleteSweep,
                                contentDescription = "پاک کردن همه",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    TextAction(onClick = onOpenLeftover) {
                        Text("غذای مونده دارم", fontFamily = YekanBakh)
                    }
                },
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(Radius.md),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.weight(1f),
                ) {
                    BasicTextField(
                        value = draft,
                        onValueChange = viewModel::onDraftChange,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radius.md))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { viewModel.addDraft() }),
                        decorationBox = { inner ->
                            if (draft.isEmpty()) {
                                Text(
                                    text = "مثلاً: پیاز، برنج، لوبیا",
                                    fontFamily = YekanBakh,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            inner()
                        },
                    )
                }
                Spacer(Modifier.width(8.dp))
                // Pill, not a bare glyph: the one primary action on screen.
                Surface(
                    onClick = { viewModel.addDraft() },
                    enabled = draft.isNotBlank(),
                    shape = RoundedCornerShape(Radius.pill),
                    color = if (draft.isNotBlank()) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (draft.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.height(44.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("افزودن", fontFamily = YekanBakh, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Pantry chips
            if (items.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(items, key = { it.id }) { it2 ->
                        PantryChip(label = it2.item, onRemove = { viewModel.remove(it2.id) })
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            if (items.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.Kitchen,
                    title = "هنوز چیزی اضافه نکردی",
                    subtitle = "پیاز، برنج، لوبیا… هرچی تو آشپزخونه داری بنویس تا بگم چی می‌تونی بپزی.",
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 20.dp, end = 20.dp, bottom = 24.dp,
                    ),
                ) {
                    // One lamp per screen, and its sentence is the data itself.
                    item {
                        SuggestionLamp(
                            topDish = topDish,
                            expiringName = expiring.firstOrNull()?.item,
                        )
                    }
                    // «رو به اتمام» (#106): soonest first, red band under 3 days.
                    if (expiring.isNotEmpty()) {
                        item {
                            TahdigSectionHeader(
                                title = "رو به اتمام (${PersianText.toPersianDigits(expiring.size.toString())})",
                            )
                        }
                        items(expiring, key = { "exp_${it.id}" }) { pantryItem ->
                            ExpiringRow(
                                item = pantryItem,
                                onTap = { editingExpiry = pantryItem },
                                onShop = {
                                    // Conceptual replace: buy a new one, drop the old row.
                                    onAddToShopping(pantryItem)
                                    viewModel.remove(pantryItem.id)
                                },
                            )
                        }
                    }
                    if (fullMatches.isNotEmpty()) {
                        item {
                            TahdigSectionHeader(
                                title = "می‌تونی همین حالا بپزی (${PersianText.toPersianDigits(fullMatches.size.toString())})",
                                eyebrow = "موادت کافیه",
                            )
                        }
                        items(fullMatches, key = { it.food.id }) { dish ->
                            PantryDishRow(
                                dish = dish,
                                fullyCovered = true,
                                badge = dish === topDish && dish.expiryBoost > 1.0,
                                onClick = { onFoodClick(dish.food.id) },
                            )
                        }
                    }
                    if (partialMatches.isNotEmpty()) {
                        item {
                            TahdigSectionHeader(
                                title = "با کمی خرید (${PersianText.toPersianDigits(partialMatches.size.toString())})",
                            )
                        }
                        items(partialMatches, key = { it.food.id }) { dish ->
                            PantryDishRow(
                                dish = dish,
                                fullyCovered = false,
                                badge = dish === topDish && dish.expiryBoost > 1.0,
                                onClick = { onFoodClick(dish.food.id) },
                            )
                        }
                    }
                }
            }

            // «tap -> edit date» (#106); «بدون تاریخ» clears back to undated.
            editingExpiry?.let { editing ->
                ExpiryDatePicker(
                    item = editing,
                    onDismiss = { editingExpiry = null },
                    onConfirm = { millis ->
                        viewModel.setExpiry(editing.id, millis)
                        editingExpiry = null
                    },
                )
            }
        }
    }
}

/**
 * The screen's single lamp card: the reason these rows exist, in one sentence.
 * Data-driven on purpose — no fixed pitch, no invented progress.
 */
@Composable
private fun SuggestionLamp(
    topDish: com.erfanbagheri.tahdig.ui.viewmodel.CookableDish?,
    expiringName: String?,
) {
    val scheme = MaterialTheme.colorScheme
    TahdigCard(lamp = true, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "پیشنهاد امروز",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = YekanBakh,
                fontWeight = FontWeight.SemiBold,
                color = scheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = topDish?.let { "با همین مواد، «${it.food.name}» نزدیک‌ترین گزینه‌ست" }
                    ?: "چند قلم اضافه کن تا بگم چی می‌تونی بپزی",
                style = MaterialTheme.typography.titleSmall,
                fontFamily = YekanBakh,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
            )
            if (expiringName != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "«$expiringName» رو زودتر مصرف کن.",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = YekanBakh,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PantryChip(label: String, onRemove: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(Radius.pill),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = YekanBakh,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IconAction(onClick = onRemove, modifier = Modifier.size(28.dp).minTouchTarget()) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "حذف $label",
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PantryDishRow(
    dish: com.erfanbagheri.tahdig.ui.viewmodel.CookableDish,
    fullyCovered: Boolean,
    badge: Boolean = false,
    onClick: () -> Unit,
) {
    val food = dish.food
    val pct = (dish.coverage * 100).toInt()
    TahdigCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // #129: dish + coverage in one stop. Coverage is the reason the
                // row is on screen, so it is spoken rather than left to the badge.
                .oneA11yStop(food.name + if (fullyCovered) "، همهٔ مواد را داری" else "")
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DishThumb(
                imageUrl = food.imageUrl,
                categoryId = food.categoryId,
                size = 56.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = YekanBakh,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (fullyCovered) "همه مواد موجوده" else "$pct٪ مواد موجوده",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (food.prepTimeMin > 0) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${PersianText.toPersianDigits(food.prepTimeMin)} دقیقه",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                // AC: the top-ranked dish alone wears this (#106).
                if (badge) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(Radius.xs),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = "قبل از خراب شدن",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

/**
 * One «رو به اتمام» row (#106): days-to-expiry label, red hairline band under
 * 3 days, swipe either way = add to shopping (conceptual replace) and the row
 * leaves the pantry. Tap edits the date.
 */
@OptIn(ExpM3::class)
@Composable
private fun ExpiringRow(
    item: PantryItemEntity,
    onTap: () -> Unit,
    onShop: () -> Unit,
) {
    val now = System.currentTimeMillis()
    val days = ExpiryMath.daysTo(item.expiresAt, now)
    val urgent = ExpiryMath.isUrgent(days)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            val swiped = value == SwipeToDismissBoxValue.EndToStart ||
                value == SwipeToDismissBoxValue.StartToEnd
            if (swiped) onShop()
            swiped
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Surface(color = MaterialTheme.colorScheme.primaryContainer) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "برو توی لیست خرید",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        },
    ) {
        TahdigCard(onClick = onTap) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    // #129: item name + expiry were two stops, and the expiry
                    // is the whole reason the row is in the expiry list.
                    .oneA11yStop(
                        item.item + "، " + when {
                            days == null -> "بدون تاریخ"
                            days < 0 -> "گذشته"
                            days == 0 -> "امروز"
                            else -> "${PersianText.toPersianDigits(days.toString())} روز مانده"
                        }
                    )
                    .padding(vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.item,
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = when {
                            days == null -> "بدون تاریخ"
                            days < 0 -> "گذشته"
                            days == 0 -> "امروز"
                            else -> "${PersianText.toPersianDigits(days.toString())} روز مانده"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = YekanBakh,
                        fontWeight = FontWeight.Bold,
                        color = if (urgent) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(6.dp))
                // The urgency band: red under 3 days, hairline otherwise (#106 AC).
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (urgent) 3.dp else 1.dp)
                        .background(
                            if (urgent) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.outlineVariant,
                        ),
                )
            }
        }
    }
}

/** Date editor for one pantry row (#106); «بدون تاریخ» clears back to undated. */
@OptIn(ExpM3::class)
@Composable
private fun ExpiryDatePicker(
    item: PantryItemEntity,
    onDismiss: () -> Unit,
    onConfirm: (Long?) -> Unit,
) {
    val initial = item.expiresAt ?: (item.addedAt + 7L * 86_400_000L)
    val state = rememberDatePickerState(initialSelectedDateMillis = initial)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextAction(onClick = {
                val picked = state.selectedDateMillis ?: return@TextAction
                // End-of-day local: the chosen date stays "that day" the whole 24h.
                val endOfDay = java.util.Calendar.getInstance().apply {
                    timeInMillis = picked
                    set(java.util.Calendar.HOUR_OF_DAY, 23)
                    set(java.util.Calendar.MINUTE, 59)
                    set(java.util.Calendar.SECOND, 59)
                }.timeInMillis
                onConfirm(endOfDay)
            }) { Text("ثبت", fontFamily = YekanBakh) }
        },
        dismissButton = {
            TextAction(onClick = { onConfirm(null) }) { Text("بدون تاریخ", fontFamily = YekanBakh) }
        },
    ) {
        Column {
            Text(
                text = "تاریخ انقضای ${item.item}",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = YekanBakh,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            )
            DatePicker(state = state)
        }
    }
}

/*
 * File-local primitives for the M3 controls with no Tahdig* twin: an icon tap
 * target and a text action. Same call shape as the widgets they replace so the
 * swap stays a rename. Token radius, palette colors, no stock M3 widgets.
 */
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
