package com.erfanbagheri.tahdig.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.components.TahdigCard
import com.erfanbagheri.tahdig.ui.components.minTouchTarget
import com.erfanbagheri.tahdig.ui.components.oneA11yStop
import com.erfanbagheri.tahdig.ui.theme.LocalReduceMotion
import com.erfanbagheri.tahdig.ui.theme.Motion
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.Technique
import com.erfanbagheri.tahdig.util.TechniqueRegistry
import java.text.Collator
import java.util.Locale

/** «تکنیک‌ها» — the standalone browse entry (#101): one alphabetical hairline list.
 * Knowledge lives in the asset, so this is a pure render of the registry.
 */
@Composable
fun TechniquesScreen(
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val sorted = remember {
        val collator = Collator.getInstance(Locale("fa"))
        TechniqueRegistry.all().sortedWith { a, b -> collator.compare(a.name, b.name) }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            Header("تکنیک‌ها", onBack)
            Spacer(Modifier.height(24.dp))
            // The one lamp card on this screen: the first technique, invited.
            sorted.firstOrNull()?.let { featured ->
                FeaturedTechniqueCard(featured, onClick = { onOpen(featured.id) })
                Spacer(Modifier.height(20.dp))
            }
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(sorted, key = { it.id }) { tech ->
                    TechniqueRow(tech, onClick = { onOpen(tech.id) })
                    Hairline()
                }
            }
        }
    }
}

/** The featured technique: xl radius, the single lamp glow, spring entrance. */
@Composable
private fun FeaturedTechniqueCard(tech: Technique, onClick: () -> Unit) {
    val reduce = LocalReduceMotion.current
    val entrance = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(tech.id) {
        entrance.snapTo(if (reduce) 1f else 0f)
        if (!reduce) entrance.animateTo(1f, Motion.appear())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .semantics { contentDescription = "تکنیک برجسته: ${tech.name}" }
            .graphicsLayer {
                val e = entrance.value
                alpha = e
                translationY = (1f - e) * 14.dp.toPx()
            }
            .clip(RoundedCornerShape(Radius.xl)),
        horizontalAlignment = Alignment.Start,
    ) {
        TahdigCard(radius = Radius.xl, lamp = true, onClick = onClick) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minTouchTarget()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(
                        text = tech.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = YekanBakh,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "تکنیک برجسته",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** One alphabetical row: no stock M3 surface, one 48dp a11y stop. */
@Composable
private fun TechniqueRow(tech: Technique, onClick: () -> Unit) {
    TahdigCard(onClick = onClick) {
        Text(
            text = tech.name,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = YekanBakh,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .minTouchTarget()
                .oneA11yStop(tech.name)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}

/** The house hairline: 1dp, faint, no Material divider styling. */
@Composable
fun Hairline() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
    )
}
