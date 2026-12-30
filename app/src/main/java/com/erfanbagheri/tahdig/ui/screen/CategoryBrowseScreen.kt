package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.theme.tapScale

import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.erfanbagheri.tahdig.ui.components.TahdigCard
import com.erfanbagheri.tahdig.ui.components.oneA11yStop
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erfanbagheri.tahdig.data.local.entity.CategoryEntity
import com.erfanbagheri.tahdig.data.local.entity.FoodEntity
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.PersianText
import com.erfanbagheri.tahdig.util.SelectionSet
import com.erfanbagheri.tahdig.ui.viewmodel.CategoryViewModel
import com.erfanbagheri.tahdig.ui.theme.Radius
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Map
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import com.erfanbagheri.tahdig.ui.components.*
@Composable
fun CategoryBrowseScreen(
    viewModel: CategoryViewModel,
    onCategoryClick: (Long) -> Unit,
    onBack: () -> Unit,
    /** Standalone «تکنیک‌ها» browse entry (#101). */
    onTechniques: () -> Unit = {},
    /** Standalone «مناسبت‌ها» browse entry (#88). */
    onOccasions: () -> Unit = {},
    /** Standalone «کاوش آشپزی» browse entry (#90). */
    onCuisineMap: () -> Unit = {},
) {
    val categories by viewModel.categories.collectAsState()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            BrowseTopBar(onBack = onBack, count = categories.size)
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(categories, key = { it.id }) { cat ->
                    CategoryRow(viewModel, cat, onClick = { onCategoryClick(cat.id) })
                }
                item(key = "more") {
                    Text(
                        text = "بیشتر",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = YekanBakh,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 20.dp, bottom = 2.dp),
                    )
                }
                item(key = "techniques") {
                    EntryRow("تکنیک‌ها", Icons.Filled.MenuBook, onTechniques)
                }
                item(key = "occasions") {
                    EntryRow("مناسبت‌ها", Icons.Filled.Celebration, onOccasions)
                }
                item(key = "cuisine") {
                    EntryRow("کاوش آشپزی", Icons.Filled.Map, onCuisineMap)
                }
            }
        }
    }
}

@Composable
private fun BrowseTopBar(onBack: () -> Unit, count: Int) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TahdigIconAction(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            Column(modifier = Modifier.padding(start = 4.dp)) {
                Text(
                    text = "دسته‌بندی‌ها",
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = YekanBakh,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (count > 0) {
                    Text(
                        text = PersianText.toPersianDigits(count) + " دسته",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun CategoryRow(viewModel: CategoryViewModel, cat: CategoryEntity, onClick: () -> Unit) {
    val dishes by remember(cat.id) { viewModel.dishesByCategory(cat.id) }.collectAsState(initial = emptyList())
    val count = dishes.size
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .oneA11yStop(cat.name + if (count > 0) "، " + PersianText.toPersianDigits(count) + " دستور" else "")
            .tapScale(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(Radius.md))
                .background(com.erfanbagheri.tahdig.util.FoodVisuals.accent(cat.id).copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = com.erfanbagheri.tahdig.ui.components.CategoryIcons.of(cat.id),
                contentDescription = null,
                tint = com.erfanbagheri.tahdig.util.FoodVisuals.accent(cat.id),
                modifier = Modifier
                    .size(26.dp)
                    .clearAndSetSemantics { },
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = cat.name,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = YekanBakh,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (count > 0) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = PersianText.toPersianDigits(count) + " دستور",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = YekanBakh,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp),
        )
    }
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun EntryRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .oneA11yStop(label)
            .tapScale(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(Radius.md))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(24.dp)
                    .clearAndSetSemantics { },
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = YekanBakh,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp),
        )
    }
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

// combinedClickable is still experimental (same as the other entry rows).
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategoryDishesScreen(
    viewModel: CategoryViewModel,
    categoryId: Long,
    categoryName: String,
    onFoodClick: (Long) -> Unit,
    onBack: () -> Unit,
    favoritesViewModel: com.erfanbagheri.tahdig.ui.viewmodel.FavoritesViewModel? = null,
    shoppingViewModel: com.erfanbagheri.tahdig.ui.viewmodel.ShoppingViewModel? = null,
    // #81: hoisted so the host owns back-exit + bottom-nav hiding.
    selection: SelectionSet = SelectionSet(),
    onSelectionChange: (SelectionSet) -> Unit = {},
) {
    val dishes by viewModel.dishesByCategory(categoryId).collectAsState(initial = emptyList())
    // #81: batch selection. Long-press enters, tap toggles, back/cancel exits.

    // The home category rail routes by id only, and the browse screen used to
    // pass "" — an empty header. Resolving here keeps both callers correct
    // without a second argument that can disagree with the database.
    val resolvedName = if (categoryName.isNotBlank()) categoryName else {
        viewModel.categories.collectAsState().value
            .firstOrNull { it.id == categoryId }?.name.orEmpty()
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (selection.isActive) {
                SelectionTopBar(
                    count = selection.count,
                    onCancel = { onSelectionChange(selection.clear()) },
                    onAddToShopping = {
                        val ids = selection.ids.toList()
                        onSelectionChange(selection.clear())
                        shoppingViewModel?.addDishes(ids)
                    },
                    onAddToFavorites = {
                        val ids = selection.ids.toList()
                        onSelectionChange(selection.clear())
                        ids.forEach { favoritesViewModel?.addFavorite(it) }
                    },
                    onDelete = {
                        val ids = selection.ids.toList()
                        onSelectionChange(selection.clear())
                        viewModel.deleteDishes(ids)
                    },
                )
            } else {
                Header(resolvedName, onBack)
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(dishes, key = { it.id }) { dish ->
                    TahdigCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    if (selection.isActive) onSelectionChange(selection.toggle(dish.id))
                                    else onFoodClick(dish.id)
                                },
                                onLongClick = { onSelectionChange(selection.add(dish.id)) },
                                onLongClickLabel = "انتخاب غذا",
                            )
                            // #129: name + the 60-char description line are two stops
                            // otherwise; the description is what decides "this is the one".
                            .oneA11yStop(
                                dish.name +
                                    if (dish.description.isNotBlank())
                                        "، ${dish.description.take(60)}" +
                                        if (dish.description.length > 60) "..." else ""
                                    else ""
                            ),
                        radius = Radius.md,
                        selected = dish.id in selection.ids,
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = dish.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = YekanBakh,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (dish.description.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = dish.description.take(60) + (if (dish.description.length > 60) "..." else ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = YekanBakh,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** #81 — contextual bar: count in Persian digits + the four batch actions. */
@Composable
private fun SelectionTopBar(
    count: Int,
    onCancel: () -> Unit,
    onAddToShopping: () -> Unit,
    onAddToFavorites: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TahdigIconAction(onClick = onCancel) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "لغو")
        }
        Text(
            text = "${PersianText.toPersianDigits(count)} مورد",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = YekanBakh,
            modifier = Modifier.weight(1f),
        )
        TahdigIconAction(onClick = onAddToShopping) {
            Icon(Icons.Default.ShoppingCart, contentDescription = "افزودن به لیست خرید")
        }
        TahdigIconAction(onClick = onAddToFavorites) {
            Icon(Icons.Default.Favorite, contentDescription = "افزودن به علاقهمندیها")
        }
        TahdigIconAction(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "حذف")
        }
    }
}

@Composable
internal fun Header(title: String, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        TahdigIconAction(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = YekanBakh,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun DishCard(dish: FoodEntity, onClick: () -> Unit) {
    TahdigCard(
        modifier = Modifier
            .fillMaxWidth()
            // #129: name + the 60-char description line are two stops
            // otherwise; the description is what decides "this is the one".
            .oneA11yStop(
                dish.name +
                    if (dish.description.isNotBlank())
                        "، ${dish.description.take(60)}" +
                        if (dish.description.length > 60) "…" else ""
                    else ""
            ),
        radius = Radius.md,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = dish.name,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = YekanBakh,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (dish.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = dish.description.take(60) + (if (dish.description.length > 60) "…" else ""),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = YekanBakh,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
