package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.theme.tapScale

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.data.prefs.SettingsStore
import com.erfanbagheri.tahdig.ui.components.DishPhoto
import com.erfanbagheri.tahdig.ui.theme.LocalReduceMotion
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.ShimmerBox
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.ui.theme.reduced
import kotlinx.coroutines.launch
import com.erfanbagheri.tahdig.ui.components.*

private data class TasteGroupSpec(
    val sampleFoodId: Long,
    val categoryIds: Set<Long>,
    val label: String,
)

private data class TasteGroup(
    val categoryIds: Set<Long>,
    val label: String,
    val imageUrl: String?,
    val categoryId: Long,
)

/** Six curated roads into a 27-category catalog. Ids are the seeded ones. */
private val GROUP_SPECS = listOf(
    TasteGroupSpec(1L, setOf(1L, 2L), "خورش و برنج"),
    TasteGroupSpec(89L, setOf(3L), "کباب"),
    TasteGroupSpec(109L, setOf(4L), "آش"),
    TasteGroupSpec(314L, setOf(19L, 20L, 21L), "دسر و شیرینی"),
    TasteGroupSpec(270L, setOf(16L, 17L, 18L), "نان و صبحانه"),
    TasteGroupSpec(393L, setOf(23L, 24L), "نوشیدنی"),
)

/**
 * First-run taste picker (#92) — «سلیقت چیه؟».
 *
 * Six photo cards stand in for the 27 raw categories: pressing one stores the
 * real seeded category ids, so the taste profile keeps working unchanged.
 * Group captions and the difficulty row are display-only until a preference
 * backend exists — see the ponytail note at [DisplayChip].
 */
@Composable
fun TastePickerPage(onDone: () -> Unit) {
    val context = LocalContext.current
    val db = remember { TahdigDatabase.getInstance(context) }
    val reduce = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    var groups by remember { mutableStateOf(emptyList<TasteGroup>()) }
    var picked by remember { mutableStateOf(SettingsStore.preferredCategories.value) }

    LaunchedEffect(Unit) {
        val cats = db.categoryDao().getAll()
        val foods = db.foodDao().byIds(GROUP_SPECS.map { it.sampleFoodId })
        val catIds = cats.map { it.id }.toSet()
        val foodById = foods.associateBy { it.id }
        groups = GROUP_SPECS.mapNotNull { spec ->
            val food = foodById[spec.sampleFoodId] ?: return@mapNotNull null
            val ids = spec.categoryIds.filter { it in catIds }.toSet()
            if (ids.isEmpty()) return@mapNotNull null
            TasteGroup(ids, spec.label, food.imageUrl, food.categoryId)
        }
    }

    fun commit(next: Set<Long>) {
        picked = next
        scope.launch { SettingsStore.setPreferredCategories(next) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))
        Text(
            text = "سلیقت چیه؟",
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = YekanBakh,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "حداقل ۶ تا انتخاب کن تا بچارت بهتر بشه",
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = YekanBakh,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))

        Text(
            text = "انتخاب کن",
            style = MaterialTheme.typography.titleSmall,
            fontFamily = YekanBakh,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        if (groups.isEmpty()) {
            repeat(3) { ShimmerBox(Modifier.fillMaxWidth().height(124.dp)) }
        } else {
            groups.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { group ->
                        TasteCard(
                            group = group,
                            selected = group.categoryIds.any { it in picked },
                            reduce = reduce,
                            onClick = {
                                val allOn = group.categoryIds.all { it in picked }
                                commit(
                                    if (allOn) picked - group.categoryIds
                                    else picked + group.categoryIds
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "سختی و زمان",
            style = MaterialTheme.typography.titleSmall,
            fontFamily = YekanBakh,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DisplayChip("همه", selected = true)
            DisplayChip("سریع (زیر ۲۰ دقیقه)")
            DisplayChip("زمانی ندارم")
        }

        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.md))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(Radius.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "رژیم غذایی",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = YekanBakh,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "تنظیم کنید تا غذاهای مطابق بچارتون رو ببینید",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        TahdigPrimaryAction(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("ذخیره و ادامه", fontFamily = YekanBakh)
        }
        TahdigTextAction(onClick = onDone) {
            Text("بگذر، بعداً انتخاب می\u200cکنم", fontFamily = YekanBakh)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TasteCard(
    group: TasteGroup,
    selected: Boolean,
    reduce: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val check by animateFloatAsState(
        targetValue = if (selected) 1f else 0.82f,
        animationSpec = Motion.snappy<Float>().reduced(reduce),
        label = "tasteCheck",
    )
    val scrim = remember {
        Brush.verticalGradient(
            listOf(scheme.scrim.copy(alpha = 0f), scheme.scrim.copy(alpha = 0.78f)),
        )
    }
    Box(
        modifier = modifier
            .height(124.dp)
            .clip(RoundedCornerShape(Radius.md))
            .tapScale(onClick = onClick),
    ) {
        DishPhoto(
            imageUrl = group.imageUrl,
            categoryId = group.categoryId,
            modifier = Modifier.fillMaxSize(),
            height = 124.dp,
            cornerRadius = 0.dp,
        )
        Box(Modifier.fillMaxSize().background(scrim))
        Text(
            text = group.label,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = YekanBakh,
            fontWeight = FontWeight.Bold,
            color = scheme.inverseOnSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .size(22.dp)
                .graphicsLayer { scaleX = check; scaleY = check }
                .clip(CircleShape)
                .background(if (selected) scheme.primary else scheme.surface.copy(alpha = 0.55f))
                .border(
                    width = 1.dp,
                    color = if (selected) scheme.primary else scheme.onSurface.copy(alpha = 0.5f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun DisplayChip(label: String, selected: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    // ponytail: display-only — no time-preference pref exists. Add a real
    // toggle + SettingsStore key when the recommendation engine reads it.
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(if (selected) scheme.primary else scheme.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = YekanBakh,
            color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
        )
    }
}
