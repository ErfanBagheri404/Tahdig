package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.components.*

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.data.local.entity.FoodEntity
import com.erfanbagheri.tahdig.ui.components.TahdigCard
import com.erfanbagheri.tahdig.ui.components.TahdigChip
import com.erfanbagheri.tahdig.ui.components.TahdigTopBar
import com.erfanbagheri.tahdig.ui.components.oneA11yStop
import com.erfanbagheri.tahdig.ui.theme.LocalReduceMotion
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.ui.theme.reduced
import com.erfanbagheri.tahdig.util.CuisineRegions
import com.erfanbagheri.tahdig.util.FoodVisuals
import com.erfanbagheri.tahdig.util.PersianText

/**
 * «غذاهای منطقه‌ای» — dishes of one cuisine, untried first.
 *
 * Rebuilt against scripts/design/screens.py::regions: house top bar with
 * real count, region chip row, dish cards with a domain-accent image slot,
 * name, prep/ingredient line and cooked marker. Tokens from DESIGN.md;
 * RTL, 48dp a11y stops, Reduced-Motion-aware springs throughout.
 */
@Composable
fun RegionDishesScreen(
    cuisine: String,
    onFoodClick: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val db = TahdigDatabase.getInstance(context)
    val dishes by db.foodDao().observeByCuisine(cuisine).collectAsState(initial = emptyList())
    val cooked by db.historyDao().observeCookedIds().collectAsState(initial = emptyList())
    val cookedSet = cooked.toSet()

    val (filter, setFilter) = remember(cuisine) { mutableStateOf("همه") }
    val chips = listOf("همه", "شمال", "جنوب", "اصفهان", "فارس")

    val sorted = dishes.sortedBy { it.id in cookedSet }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .background(MaterialTheme.colorScheme.background),
        ) {
            RegionTopBar(
                title = "غذاهای منطقه‌ای",
                subtitle = PersianText.toPersianDigits(sorted.size) + " دستور · " + CuisineRegions.labelFor(cuisine),
                onBack = onBack,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                chips.forEach { label ->
                    TahdigChip(
                        selected = filter == label,
                        onClick = { setFilter(label) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = YekanBakh,
                            )
                        },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 16.dp,
                    vertical = 4.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(sorted, key = { it.id }) { dish ->
                    RegionDishCard(
                        dish = dish,
                        cooked = dish.id in cookedSet,
                        onClick = { onFoodClick(dish.id) },
                    )
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun RegionTopBar(title: String, subtitle: String, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TahdigTopBar(
            title = {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = YekanBakh,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            },
            navigationIcon = {
                TahdigIconAction(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                }
            },
        )
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun RegionDishCard(
    dish: FoodEntity,
    cooked: Boolean,
    onClick: () -> Unit,
) {
    val reduce = LocalReduceMotion.current
    val appear by animateFloatAsState(
        targetValue = 1f,
        animationSpec = Motion.appear<Float>().reduced(reduce),
        label = "regionCardAppear",
    )

    TahdigCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = appear }
            .oneA11yStop(
                dish.name +
                    (if (cooked) "، قبلاً درست کردی" else "") +
                    (if (dish.prepTimeMin > 0)
                        "، " + PersianText.toPersianDigits(dish.prepTimeMin) + " دقیقه"
                    else ""),
            ),
        radius = Radius.md,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp, 56.dp)
                    .clip(RoundedCornerShape(Radius.sm))
                    .background(FoodVisuals.accent(dish.categoryId)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = YekanBakh,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = buildString {
                        if (dish.prepTimeMin > 0) {
                            append(PersianText.toPersianDigits(dish.prepTimeMin))
                            append(" دقیقه")
                        }
                        if (dish.ingredients.isNotBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append(dish.ingredients.take(40))
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = YekanBakh,
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                )
                if (cooked) {
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.size(4.dp))
                        Text(
                            text = "قبلاً درست کردی",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
