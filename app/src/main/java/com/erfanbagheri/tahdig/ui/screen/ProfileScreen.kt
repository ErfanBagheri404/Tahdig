package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.theme.tapScale

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.ui.components.TahdigCard
import com.erfanbagheri.tahdig.ui.theme.LocalHairline
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.PersianText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class ProfileRow(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

/**
 * Header figures. Null until the first Me visit has loaded them: the strip
 * is then drawn without numbers rather than with three zeros, which would
 * read as an empty kitchen.
 */
data class ProfileStats(
    val cooks: Int,
    val dishes: Int,
    val favorites: Int,
)

@Composable
fun ProfileScreen(
    onCollections: () -> Unit = {},
    onFavorites: () -> Unit = {},
    onShopping: () -> Unit = {},
    onMealPlan: () -> Unit = {},
    onBadges: () -> Unit = {},
    onHeatmap: () -> Unit = {},
    onDiary: () -> Unit = {},
    onTags: () -> Unit = {},
    onSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // ponytail: one-shot read on first composition, not a ViewModel flow —
    // these figures are launch-sized, not live. Move to a VM if they must
    // update while this tab stays open.
    val context = LocalContext.current
    var stats by remember { mutableStateOf<ProfileStats?>(null) }
    LaunchedEffect(Unit) {
        stats = withContext(Dispatchers.IO) {
            val db = TahdigDatabase.getInstance(context)
            ProfileStats(
                cooks = db.historyDao().allTimestamps().size,
                dishes = db.historyDao().distinctCookedDishes().size,
                favorites = db.favoriteDao().favoritedIds().size,
            )
        }
    }
    val rows = listOf(
        ProfileRow(Icons.Default.Bookmark, "مجموعه‌ها", onCollections),
        ProfileRow(Icons.Default.Favorite, "علاقه‌مندی‌ها", onFavorites),
        ProfileRow(Icons.Default.ShoppingCart, "لیست خرید", onShopping),
        ProfileRow(Icons.Default.LocalFireDepartment, "برنامهٔ هفته", onMealPlan),
        ProfileRow(Icons.Default.MilitaryTech, "نشان‌ها", onBadges),
        ProfileRow(Icons.Default.BarChart, "حرارت آشپزی", onHeatmap),
        ProfileRow(Icons.Default.Note, "دفترچهٔ آشپزی", onDiary),
        ProfileRow(Icons.Default.Tag, "برچسب‌ها", onTags),
    )
    val hairline = LocalHairline.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = "من",
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = YekanBakh),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(16.dp))
        Identity(stats)
        Spacer(Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(Radius.lg),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                rows.forEachIndexed { i, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tapScale(onClick = row.onClick)
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = row.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = YekanBakh),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (i != rows.lastIndex) {
                        HorizontalDivider(
                            thickness = hairline,
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(Radius.lg),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .tapScale(onClick = onSettings)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = "تنظیمات",
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = YekanBakh),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * The tab used to open straight into a list, which reads as a settings page
 * rather than a kitchen. The mark and the three figures give it a top: who
 * this is, then how much has actually been cooked here.
 */
@Composable
private fun Identity(stats: ProfileStats?) {
    TahdigCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "د",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = YekanBakh,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Column {
                    Text(
                        text = "آشپزخانهٔ من",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = YekanBakh),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stats?.let {
                            "${PersianText.toPersianDigits(it.cooks)} بار پخت تا امروز"
                        } ?: "دستکنی",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = YekanBakh),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (stats != null) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Figure("پخت", stats.cooks, Modifier.weight(1f))
                    Figure("غذای متفاوت", stats.dishes, Modifier.weight(1f))
                    Figure("علاقه‌مندی", stats.favorites, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Figure(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = PersianText.toPersianDigits(value),
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = YekanBakh),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = YekanBakh),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
