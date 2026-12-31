package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.theme.tapScale

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.data.local.entity.FoodEntity
import com.erfanbagheri.tahdig.ui.components.DishPhoto
import com.erfanbagheri.tahdig.ui.components.TahdigCard
import com.erfanbagheri.tahdig.ui.components.TahdigIconAction
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.CuisineRegions
import com.erfanbagheri.tahdig.util.OccasionRegistry
import com.erfanbagheri.tahdig.util.PersianText
import com.erfanbagheri.tahdig.util.TechniqueRegistry
import com.erfanbagheri.tahdig.ui.components.*

/**
 * Discover tab (#3 rework): search, collections, categories, thematic rows, tools.
 * All counts and thumbnails come from real Room data / registries — no placeholders.
 */
@Composable
fun ExploreScreen(
    onSearch: () -> Unit,
    onCategories: () -> Unit,
    onCuisines: () -> Unit,
    onTechniques: () -> Unit,
    onOccasions: () -> Unit,
    onPantry: () -> Unit,
    onLeftover: () -> Unit,
    onBadges: () -> Unit,
    onCollections: () -> Unit,
    onHeatmap: () -> Unit,
    onDiary: () -> Unit,
    onTags: () -> Unit,
    onImportHub: () -> Unit,
    onScanner: () -> Unit,
    onMealPlan: () -> Unit,
    onShopping: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val db = remember { TahdigDatabase.getInstance(context) }

    val foods by db.foodDao().observeAll().collectAsState(initial = emptyList())
    val categories by db.categoryDao().observeAll().collectAsState(initial = emptyList())
    val tags by db.tagDao().observeAll().collectAsState(initial = emptyList())
    val collections by db.collectionDao().observeCounts().collectAsState(initial = emptyList())

    // Representative dish per category: first dish by name (stable, no random).
    val categoryPhotos = remember(foods) {
        foods.sortedBy { it.name }.groupBy { it.categoryId }.mapValues { (_, l) -> l.first() }
    }
    val categoryCounts = remember(foods) { foods.groupingBy { it.categoryId }.eachCount() }
    val topCategories = remember(categories, categoryPhotos) {
        categories.sortedBy { it.sortOrder }
            .filter { categoryPhotos.containsKey(it.id) }
            .take(6)
    }

    // Real count: distinct Iranian cuisines that actually have dishes.
    val regionCount = remember(foods) {
        val iranKeys = CuisineRegions.all
            .filter { it.section == CuisineRegions.SECTION_IRAN }
            .map { it.key }.toSet()
        foods.map { it.cuisine }.filter { it in iranKeys }.distinct().size
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item("header") {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "کشف",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = YekanBakh),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )
                        TahdigIconAction(onClick = onSearch) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "جستجو",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        TahdigIconAction(onClick = onScanner) {
                            Icon(
                                imageVector = Icons.Filled.ViewModule,
                                contentDescription = "بارکد",
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }

                    // Search pill is a real route to the search tab.
                    TahdigCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .tapScale(onClick = onSearch),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "چی بپزم؟",
                                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = YekanBakh),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            run {
                item("collections") {
                    SectionHeader("مجموعه‌ها", "همه", onCollections)
                    if (collections.isEmpty()) {
                        Text(
                            text = "هنوز مجموعه‌ای نساختی — اولین دفترچه‌ات را بساز",
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                                .clickable(onClick = onCollections),
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(collections, key = { it.id }) { c ->
                                CollectionCard(
                                    db = db,
                                    collectionId = c.id,
                                    title = c.name,
                                    count = c.count,
                                    onClick = onCollections,
                                )
                            }
                        }
                    }
                }
            }

            if (topCategories.isNotEmpty()) {
                item("categories") {
                    SectionHeader(
                        "دسته‌ها",
                        "${PersianText.toPersianDigits(categories.size)} دسته",
                        onCategories,
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        topCategories.chunked(2).forEach { rowCats ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowCats.forEach { cat ->
                                    CategoryTile(
                                        name = cat.name,
                                        count = categoryCounts[cat.id] ?: 0,
                                        photo = categoryPhotos[cat.id],
                                        onClick = onCategories,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowCats.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item("topics") {
                SectionHeader("کاوش موضوعی", null, null)
                val rows = listOf(
                    Triple("غذاهای منطقه‌ای", "${PersianText.toPersianDigits(regionCount)} منطقه", onCuisines),
                    Triple("تکنیک‌ها", "${PersianText.toPersianDigits(TechniqueRegistry.all().size)} تکنیک", onTechniques),
                    Triple("مناسبت‌ها", "${PersianText.toPersianDigits(OccasionRegistry.all.size)} مناسبت", onOccasions),
                    Triple("برچسب‌ها", "${PersianText.toPersianDigits(tags.size)} برچسب", onTags),
                    Triple("نقشهٔ آشپزی", "غذاها روی نقشهٔ ایران", onCuisines),
                )
                rows.forEach { (title, sub, onClick) -> TopicRow(title, sub, onClick) }
            }

            item("tools") {
                SectionHeader("ابزارها", null, null)
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ToolCard("از لینک", Icons.Filled.Add, onImportHub, Modifier.weight(1f))
                    ToolCard("عکس از کتاب", Icons.Filled.CameraAlt, onImportHub, Modifier.weight(1f))
                    ToolCard("بارکد", Icons.Filled.Tag, onScanner, Modifier.weight(1f))
                }
            }

            item("cta") {
                TahdigCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .tapScale(onClick = onMealPlan),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "امشب چی بپزیم؟",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = YekanBakh,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "بگو چه داری، سه پیشنهاد با زمان و مواد می‌دهم.",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = YekanBakh),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "پیشنهاد بگیر",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = YekanBakh,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String?, onAction: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = YekanBakh,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = YekanBakh),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier
                    .tapScale(onClick = onAction)
                    .padding(start = 8.dp, end = 0.dp, top = 4.dp, bottom = 4.dp),
            )
        }
    }
}

@Composable
private fun CollectionCard(
    db: TahdigDatabase,
    collectionId: Long,
    title: String,
    count: Int,
    onClick: () -> Unit,
) {
    val dishes by db.collectionDao().observeFoods(collectionId)
        .collectAsState(initial = emptyList())
    val photo = dishes.minByOrNull { it.name }

    Box(
        modifier = Modifier
            .width(110.dp)
            .height(140.dp)
            .clip(RoundedCornerShape(18.dp))
            .tapScale(onClick = onClick),
    ) {
        if (photo != null) {
            DishPhoto(
                imageUrl = photo.imageUrl,
                categoryId = photo.categoryId,
                modifier = Modifier.fillMaxSize(),
                height = 140.dp,
                cornerRadius = 18.dp,
            )
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface))
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                        startY = 60f,
                    ),
                ),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = YekanBakh,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${PersianText.toPersianDigits(count)} غذا",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = YekanBakh),
                color = Color.White.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun CategoryTile(
    name: String,
    count: Int,
    photo: FoodEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TahdigCard(modifier = modifier.tapScale(onClick = onClick)) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = YekanBakh,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${PersianText.toPersianDigits(count)} غذا",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = YekanBakh),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                )
            }
            Spacer(Modifier.width(8.dp))
            if (photo != null) {
                DishPhoto(
                    imageUrl = photo.imageUrl,
                    categoryId = photo.categoryId,
                    modifier = Modifier.size(56.dp),
                    height = 56.dp,
                    cornerRadius = Radius.sm,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(Radius.sm))
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Restaurant,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TopicRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tapScale(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = YekanBakh,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = YekanBakh),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            )
        }
        Icon(
            imageVector = Icons.Filled.Map,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ToolCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TahdigCard(modifier = modifier.tapScale(onClick = onClick)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = YekanBakh),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

