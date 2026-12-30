package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.theme.tapScale

import androidx.compose.ui.semantics.clearAndSetSemantics
import com.erfanbagheri.tahdig.ui.components.oneA11yStop
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.ui.components.TahdigProgressBar
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.Coverage
import com.erfanbagheri.tahdig.util.CuisineRegions
import com.erfanbagheri.tahdig.util.PersianText
import com.erfanbagheri.tahdig.util.Region
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import com.erfanbagheri.tahdig.ui.components.TahdigCard
import androidx.compose.ui.text.font.FontWeight

/**
 * Cuisine exploration map (#90): region rows with a cooked/total coverage meter.
 * Rows render only for regions that have dishes — empty regions never appear,
 * so a zero-dish region can't draw an empty row.
 */
@Composable
fun CuisineMapScreen(
    onBack: () -> Unit,
    onRegionClick: (String) -> Unit,
) {
    val context = LocalContext.current
    val db = TahdigDatabase.getInstance(context)
    val foods by db.foodDao().observeAll().collectAsState(initial = emptyList())
    val cooked by db.historyDao().observeCookedIds().collectAsState(initial = emptyList())

    val cookedSet = cooked.toSet()
    val byCuisine = foods.groupBy { it.cuisine }
    val rows = CuisineRegions.all.mapNotNull { region ->
        val ids = byCuisine[region.key].orEmpty().map { it.id }.toSet()
        if (ids.isEmpty()) null
        else region to CuisineRegions.coverage(ids, cookedSet)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            Header("کاوش آشپزی", onBack)
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
                listOf(CuisineRegions.SECTION_IRAN, CuisineRegions.SECTION_WORLD).forEach { section ->
                    val sectionRows = rows.filter { it.first.section == section }
                    if (sectionRows.isNotEmpty()) {
                        item(key = "hdr-$section") { SectionHeader(section) }
                        item(key = "card-$section") {
                            TahdigCard(modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    sectionRows.forEachIndexed { i, (region, cov) ->
                                        RegionRow(region, cov) { onRegionClick(region.key) }
                                        if (i < sectionRows.lastIndex) {
                                            Box(Modifier.padding(horizontal = 16.dp)) { Hairline() }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontFamily = YekanBakh,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun RegionRow(region: Region, cov: Coverage, onClick: () -> Unit) {
    // #129: emoji + name + coverage were three focus stops; one now, in
    // reading order. The emoji is decorative so it is not spoken twice.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .tapScale(onClick = onClick)
            .oneA11yStop(
                region.label + "، " +
                    PersianText.toPersianDigits(cov.cooked) + " از " +
                    PersianText.toPersianDigits(cov.total) + " غذا را امتحان کردی"
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Icon(
            imageVector = com.erfanbagheri.tahdig.ui.components.RegionIcons.of(region.key),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            // Decorative: the row already speaks the region name.
            modifier = Modifier
                .size(24.dp)
                .clearAndSetSemantics { },
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = region.label,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = YekanBakh,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(4.dp))
            // «۷ از ۴۲ غذا را امتحان کردی» — Persian digits, AC wording.
            Text(
                text = PersianText.toPersianDigits(cov.cooked) + " از " +
                    PersianText.toPersianDigits(cov.total) + " غذا را امتحان کردی",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = YekanBakh,
                color = if (cov.isComplete) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            // House meter (#90) — animated, reduced-motion aware.
            TahdigProgressBar(
                progress = { cov.fraction },
                color = if (cov.isComplete) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            )
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp),
        )
    }
}
