package com.erfanbagheri.tahdig.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.components.DishThumb
import com.erfanbagheri.tahdig.ui.components.EmptyState
import com.erfanbagheri.tahdig.ui.components.TahdigTopBar
import com.erfanbagheri.tahdig.ui.components.oneA11yStop
import com.erfanbagheri.tahdig.ui.theme.LocalHairline
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.ui.viewmodel.CollectionViewModel
import com.erfanbagheri.tahdig.ui.components.*

/** «جزئیات مجموعه» (#79): dishes in one collection; tap opens detail, X removes. */
@Composable
fun CollectionDetailScreen(
    viewModel: CollectionViewModel,
    collectionId: Long,
    onBack: () -> Unit,
    onFoodClick: (Long) -> Unit = {},
) {
    val counts by viewModel.counts.collectAsState()
    val name = counts.firstOrNull { it.id == collectionId }?.name ?: "مجموعه"
    val foods by viewModel.foodsIn(collectionId).collectAsState(initial = emptyList())

    Surface(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TahdigTopBar(
                title = {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = YekanBakh,
                    )
                },
                navigationIcon = {
                    TahdigIconAction(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                        )
                    }
                },
            )
            HorizontalDivider(thickness = LocalHairline.current)

            if (foods.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Restaurant,
                    title = "هیچ غذایی در این مجموعه نیست",
                    subtitle = "غذاها را از صفحهٔ علاقه‌مندی‌ها به مجموعه اضافه کنید",
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(foods, key = { it.id }) { food ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onFoodClick(food.id) }
                                .oneA11yStop(food.name)
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DishThumb(imageUrl = food.imageUrl, categoryId = food.categoryId)
                            Spacer(Modifier.size(12.dp))
                            Text(
                                text = food.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = YekanBakh,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            TahdigIconAction(onClick = { viewModel.toggle(collectionId, food.id) }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "حذف از مجموعه",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
