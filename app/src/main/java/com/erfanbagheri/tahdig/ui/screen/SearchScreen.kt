package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.theme.tapScale

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.erfanbagheri.tahdig.util.DietFilter
import com.erfanbagheri.tahdig.util.MicroNutrients
import com.erfanbagheri.tahdig.util.Flavor
import com.erfanbagheri.tahdig.util.VoiceInput
import com.erfanbagheri.tahdig.util.TimeBucket
import com.erfanbagheri.tahdig.util.DifficultyFilter
import com.erfanbagheri.tahdig.util.SortOrder
import com.erfanbagheri.tahdig.ui.components.FirstRunTip
import com.erfanbagheri.tahdig.ui.components.TagSheet
import com.erfanbagheri.tahdig.ui.components.TahdigChip
import com.erfanbagheri.tahdig.ui.components.TahdigSheet
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.FirstRun
import com.erfanbagheri.tahdig.ui.viewmodel.SearchHistory
import com.erfanbagheri.tahdig.ui.viewmodel.RecentlyViewedViewModel
import com.erfanbagheri.tahdig.ui.viewmodel.SearchViewModel
import androidx.compose.ui.semantics.semantics
import com.erfanbagheri.tahdig.ui.components.oneA11yStop
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.animatedContainerColor
import com.erfanbagheri.tahdig.ui.theme.AnimatedEnter
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.foundation.layout.size
import com.erfanbagheri.tahdig.ui.components.*
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onFoodClick: (Long) -> Unit = {},
    onOpenPantry: () -> Unit = {},
    onOpenScanner: () -> Unit = {},
    // #75: entry to the import hub (paste / source capture / review).
    onOpenImportHub: () -> Unit = {},
    tagViewModel: com.erfanbagheri.tahdig.ui.viewmodel.TagViewModel = viewModel(),
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val query by viewModel.query.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()
    val diet by viewModel.diet.collectAsState()
    val ingredients by viewModel.ingredients.collectAsState()
    val excluded by viewModel.excluded.collectAsState()
    val nutriAb by viewModel.nutriAb.collectAsState()
    val withinCaps by viewModel.withinCaps.collectAsState()
    val badge by viewModel.badge.collectAsState()
    val flavors by viewModel.flavors.collectAsState()
    val flavorCount by viewModel.flavorCount.collectAsState()
    val activeFilterCount by viewModel.activeFilterCount.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val categories by viewModel.categories.collectAsState()
    val results by viewModel.results.collectAsState()
    // #126: dishes a relaxed query reaches when the strict one returns none.
    val relaxedMatches by viewModel.relaxedMatches.collectAsState()
    // #80 — user tags: collapsible chip row under the category chips.
    // The flows live on SearchViewModel (they drive the AND-filter in SQL);
    // TagViewModel owns the tag sheet from other entry points.
    val allTags by viewModel.allTags.collectAsState()
    val selectedTagIds by viewModel.tagIds.collectAsState()
    val tagsExpanded by viewModel.tagsExpanded.collectAsState()
    val sheetFoodId by tagViewModel.sheetFoodId.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(48.dp))

            // Title + scanner entry (#116). The button only exists while the
            // scanner is enabled in Settings, so disabling it removes the
            // camera from the app surface entirely, not just the settings row.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text(
                    text = "جستجو",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                val scannerEnabled by com.erfanbagheri.tahdig.data.prefs.SettingsStore
                    .scannerEnabled.collectAsState()
                if (scannerEnabled) {
                    TahdigIconAction(onClick = onOpenScanner) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = "اسکنر بارکد",
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Search bar
            TahdigField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    imeAction = androidx.compose.ui.text.input.ImeAction.Search,
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onSearch = { viewModel.onSubmit() },
                ),
                placeholder = {
                    Text(
                        "جستجوی غذا…",
                        fontFamily = YekanBakh,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "جستجو",
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        TahdigIconAction(onClick = { viewModel.onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "پاک کردن",
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(Radius.md),
            )

            Spacer(Modifier.height(12.dp))

            // Pantry entry — "what can I cook with what I have?"
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .tapScale(onClick = onOpenPantry)
                    // #129: the 🧺 glyph, the heading and the subcaption were
                    // three stops for one tile; one sentence is enough.
                    .oneA11yStop("چی دارم؟ بگو خونه چی داری، غذا پیشنهاد بده"),
                shape = RoundedCornerShape(Radius.md),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "چی دارم؟",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "بگو خونه چی داری، غذا پیشنهاد بده",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // #75: import-hub entry — one tile next to the pantry one, same flat style.
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .tapScale(onClick = onOpenImportHub)
                    .oneA11yStop("افزودن دستور؛ بچسبان یا از کارت و ویدیو بگیر"),
                shape = RoundedCornerShape(Radius.md),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PostAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "افزودن دستور",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "بچسبان یا از کارت و ویدیو بگیر",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Have-on-hand ingredient search: "what can I cook with X?"
            IngredientField(
                value = ingredients,
                onValueChange = viewModel::onIngredientsChange,
                label = "مواد در دسترس (با کاما جدا کن)",
                onSpoken = { viewModel.onIngredientsChange(VoiceInput.append(ingredients, it)) },
            )
            Spacer(Modifier.height(8.dp))
            IngredientField(
                value = excluded,
                onValueChange = viewModel::onExcludedChange,
                label = "مواد نامطلوب (حذف شود)",
                onSpoken = { viewModel.onExcludedChange(VoiceInput.append(excluded, it)) },
            )

            Spacer(Modifier.height(12.dp))

            // Filters live in a bottom sheet so the search box owns the screen.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TahdigChip(
                    selected = activeFilterCount > 0,
                    onClick = { showFilters = true },
                    label = {
                        Text(
                            text = "فیلترها" + if (activeFilterCount > 0) " (${activeFilterCount})" else "",
                            fontFamily = YekanBakh,
                        )
                    },
                )
                if (activeFilterCount > 0) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "پاک‌کردن",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { viewModel.clearFilters() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            if (showFilters) {
                TahdigSheet(onDismissRequest = { showFilters = false }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        // Category filter chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            item {
                                CategoryChip(
                                    label = "همه",
                                    selected = selectedCategoryId == null,
                                    onClick = { viewModel.onCategorySelect(null) },
                                )
                            }
                            items(categories, key = { it.id }) { cat ->
                                CategoryChip(
                                    label = cat.name,
                                    selected = selectedCategoryId == cat.id,
                                    onClick = { viewModel.onCategorySelect(cat.id) },
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Dietary filter chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            item {
                                CategoryChip(
                                    label = "رژیمی",
                                    selected = diet == null,
                                    onClick = { viewModel.onDietSelect(null) },
                                )
                            }
                            items(DietFilter.values().toList()) { d ->
                                CategoryChip(
                                    label = d.label,
                                    selected = diet == d,
                                    onClick = { viewModel.onDietSelect(d) },
                                )
                            }
                            // Nutri-Score A-B (#111). Kept in the diet row because it is
                            // the same kind of question — and it only ever keeps dishes
                            // whose grade came from real data.
                            item {
                                CategoryChip(
                                    label = "نمره A-B",
                                    selected = nutriAb,
                                    onClick = { viewModel.onNutriAbToggle(!nutriAb) },
                                )
                            }
                            // «در محدوده من» (#113). Only keeps dishes that pass the
                            // user's nutrient caps; estimates drop out because unknown
                            // amounts are not within a limit.
                            item {
                                CategoryChip(
                                    label = "در محدوده من",
                                    selected = withinCaps,
                                    onClick = { viewModel.onWithinCapsToggle(!withinCaps) },
                                )
                            }
                            // Threshold badges (#117). One at a time: the filters compose,
                            // but a single badge row keeps the chips readable and the
                            // empty-result case obvious.
                            items(MicroNutrients.Badge.entries.toList()) { b ->
                                CategoryChip(
                                    label = b.label,
                                    selected = badge == b,
                                    onClick = { viewModel.onBadgeSelect(if (badge == b) null else b) },
                                )
                            }
                        }

                        // Taste/mood chips (#89) — «امروز چه مزه‌ای؟».
                        // Hidden entirely when the library carries zero tags (acceptance),
                        // never rendered as an empty row.
                        if (flavorCount > 0) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "امروز چه مزه‌ای؟",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = YekanBakh,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(Flavor.entries.toList()) { fl ->
                                    CategoryChip(
                                        label = fl.label,
                                        selected = fl in flavors,
                                        onClick = { viewModel.onFlavorToggle(fl) },
                                    )
                                }
                            }
                        }

                        // #80 — user tags: collapsible chip row under the category chips.
                        // Collapsed keeps the selection; the row only hides the chips.
                        if (allTags.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        role = androidx.compose.ui.semantics.Role.Button,
                                        onClickLabel = if (tagsExpanded) "بستن برچسب‌ها" else "نمایش برچسب‌ها",
                                    ) { viewModel.onTagsToggleRow() }
                                    // #129: header + expand arrow were two stops; the open
                                    // state is folded into the label.
                                    .oneA11yStop("برچسب‌های من" + if (tagsExpanded) "، باز" else "، بسته"),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "برچسب‌های من",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = YekanBakh,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = if (tagsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (tagsExpanded) "بستن" else "باز کردن",
                                )
                            }
                            if (tagsExpanded) {
                                Spacer(Modifier.height(8.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    items(allTags, key = { it.id }) { tag ->
                                        CategoryChip(
                                            label = tag.name,
                                            selected = tag.id in selectedTagIds,
                                            onClick = { viewModel.onTagToggle(tag.id) },
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Advanced filters: time / difficulty / sort (collapse to one hairline row)
                        val timeBucket by viewModel.timeBucket.collectAsState()
                        val difficultyFilter by viewModel.difficultyFilter.collectAsState()
                        val sortOrder by viewModel.sortOrder.collectAsState()
                        val activeFilterCount by viewModel.activeFilterCount.collectAsState()
                        val cuisines by viewModel.cuisines.collectAsState()
                        val cuisine by viewModel.cuisine.collectAsState()

                        // Time chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                        ) {
                            items(TimeBucket.values().toList()) { bucket ->
                                CategoryChip(
                                    label = bucket.label,
                                    selected = timeBucket == bucket,
                                    onClick = { viewModel.onTimeSelect(bucket) },
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Difficulty chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                        ) {
                            items(DifficultyFilter.values().toList()) { d ->
                                CategoryChip(
                                    label = d.label,
                                    selected = difficultyFilter == d,
                                    onClick = { viewModel.onDifficultySelect(d) },
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Cuisine chips — «همه» plus one chip per cuisine present in the DB
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                        ) {
                            item {
                                CategoryChip(
                                    label = "همه آشپزی‌ها",
                                    selected = cuisine == null,
                                    onClick = { viewModel.onCuisineSelect(null) },
                                )
                            }
                            items(cuisines, key = { it }) { code ->
                                CategoryChip(
                                    label = cuisineLabel(code),
                                    selected = cuisine == code,
                                    onClick = { viewModel.onCuisineSelect(code) },
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Sort + clear-all row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "ترتیب:",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = YekanBakh,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(8.dp))
                            SortOrder.values().forEach { s ->
                                CategoryChip(
                                    label = s.label,
                                    selected = sortOrder == s,
                                    onClick = { viewModel.onSortSelect(s) },
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            if (activeFilterCount > 0) {
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = "حذف فیلترها",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = YekanBakh,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.tapScale(onClick = viewModel::clearFilters),
                                )
                            }
                        }
                                }
                }
            }

            Spacer(Modifier.height(16.dp))

            // #126: one-line hint on first encounter with the chips row.
            FirstRunTip(
                id = FirstRun.Tip.SEARCH_CHIPS,
                text = "اگه دنبال چیز خاصی هستی، تایپ کن؛ وگرنه از پیشنهادها یکی رو بزن.",
            )

            // Search history (shown when query is empty)
            // Hoisted so the same instance is reused across recompositions.
            val history = remember { SearchHistory(context) }
            val historyQueries by history.queries.collectAsState()
            // #126: shown even with no history — the component falls back to
            // bundled starter chips, so a fresh install has somewhere to start.
            if (query.isBlank()) {
                SearchHistoryChips(
                    history = historyQueries,
                    onSelect = { viewModel.onQueryChange(it) },
                    onClear = { history.clear() },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "مواد اولیه‌ات را بنویس تا پیشنهاد بدهم.",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = YekanBakh,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
            }

            // Recently viewed (shown when query is empty)
            val recentVm: RecentlyViewedViewModel = viewModel()
            val recentFoods by recentVm.recent.collectAsState()
            if (query.isBlank() && recentFoods.isNotEmpty()) {
                Text(
                    text = "اخیراً دیده شده",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(8.dp))
                recentFoods.forEach { food ->
                    SearchResultItem(
                        food = food,
                        onClick = { onFoodClick(food.id) },
                        favorite = food.id in favoriteIds,
                        onFavorite = { viewModel.onFavoriteToggle(food.id) },
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(16.dp))
            }

            // Results
            val filtering = query.isNotBlank() || selectedCategoryId != null || diet != null ||
                ingredients.isNotBlank() || excluded.isNotBlank() || selectedTagIds.isNotEmpty()
            // Non-query filters only: the note must not nag someone whose
            // plain query simply has no match.
            val hasActiveFilters = selectedCategoryId != null || diet != null ||
                ingredients.isNotBlank() || excluded.isNotBlank() || selectedTagIds.isNotEmpty()
            if (results.isEmpty() && filtering) {
                // #126 no-match recovery: a dead sentence is a dead end. Offer
                // the filter reset, plus up to 3 dishes a relaxed query did
                // reach, so the user always has somewhere to go.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "نتیجه‌ای یافت نشد",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (hasActiveFilters) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "فیلترها رو بردار",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        TahdigTextAction(onClick = {
                            viewModel.clearFilters()
                            selectedTagIds.forEach { viewModel.onTagToggle(it) }
                        }) {
                            Text("برداشتن فیلترها", fontFamily = YekanBakh)
                        }
                    }
                    if (relaxedMatches.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "شاید این‌ها:",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = YekanBakh,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(8.dp))
                        relaxedMatches.forEach { food ->
                            SearchResultItem(
                                food = food,
                                onClick = { onFoodClick(food.id) },
                                favorite = food.id in favoriteIds,
                                onFavorite = { viewModel.onFavoriteToggle(food.id) },
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (query.isNotBlank()) {
                        item(key = "count") {
                            Text(
                                text = com.erfanbagheri.tahdig.util.PersianText.toPersianDigits(results.size) +
                                    " نتیجه برای «$query»",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = YekanBakh,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }
                    }
                    itemsIndexed(results, key = { _, it -> it.id }) { index, food ->
                        AnimatedEnter(index = index) {
                            SearchResultItem(
                                food = food,
                                onClick = { onFoodClick(food.id) },
                                // #80: long-press opens the tag sheet for this dish.
                                onLongClick = { tagViewModel.openSheet(food.id) },
                                favorite = food.id in favoriteIds,
                                onFavorite = { viewModel.onFavoriteToggle(food.id) },
                            )
                        }
                    }
                }
            }
        }

        // #80 — tag sheet for the long-pressed dish.
        sheetFoodId?.let { foodId ->
            TagSheet(
                viewModel = tagViewModel,
                foodId = foodId,
                onDismiss = tagViewModel::closeSheet,
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(Radius.lg),
        color = animatedContainerColor(
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = Modifier
            .clickable(
                onClick = onClick,
                role = androidx.compose.ui.semantics.Role.Button,
                onClickLabel = "انتخاب $label",
            )
            // #129: a selected chip was only distinguished by colour.
            .semantics {
                stateDescription = if (selected) "انتخاب‌شده" else "انتخاب‌نشده"
            },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = YekanBakh,
            color = if (selected)
                MaterialTheme.colorScheme.onPrimary
            else
                MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

// combinedClickable is still experimental; both entry rows need it, same as
// the #81 selection card in CategoryBrowseScreen.
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun SearchResultItem(
    food: com.erfanbagheri.tahdig.data.local.entity.FoodEntity,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    favorite: Boolean = false,
    onFavorite: () -> Unit = {},
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                role = androidx.compose.ui.semantics.Role.Button,
                onClickLabel = "نمایش ${food.name}",
                onLongClickLabel = "برچسب‌های ${food.name}",
            )
            // #129: result rows were thumb + name + meta = three stops.
            .oneA11yStop(food.name),
        shape = RoundedCornerShape(Radius.md),
        color = MaterialTheme.colorScheme.surface,
    ) {
        // Row: photo thumb on the left, text column on the right
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            com.erfanbagheri.tahdig.ui.components.DishThumb(
                imageUrl = food.imageUrl,
                categoryId = food.categoryId,
                size = 56.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (food.prepTimeMin > 0) {
                        Text(
                            text = "${com.erfanbagheri.tahdig.util.PersianText.toPersianDigits(food.prepTimeMin)} دقیقه",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (food.description.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = food.description,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                if (food.difficulty.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "سختی: ${difficultyLabel(food.difficulty)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val tags = remember(food.tags) {
                    food.tags.split(',', '،').map { it.trim() }.filter { it.isNotEmpty() }
                }
                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        tags.take(3).forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(Radius.pill),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = YekanBakh,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
            androidx.compose.material3.IconButton(onClick = onFavorite) {
                Icon(
                    imageVector = if (favorite) Icons.Filled.Favorite
                        else Icons.Filled.FavoriteBorder,
                    contentDescription = if (favorite) "حذف از علاقه‌مندی‌ها"
                        else "افزودن ${food.name} به علاقه‌مندی‌ها",
                    tint = if (favorite) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun IngredientField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    onSpoken: (String) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // Recogniser presence is fixed for the process, so this is computed once.
    val micAvailable = remember { !VoiceInput.unavailable(context) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            VoiceInput.parse(VoiceInput.resultsFrom(result.data))?.let(onSpoken)
        }
    }

    TahdigField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(label, fontFamily = YekanBakh)
        },
        singleLine = true,
        shape = RoundedCornerShape(Radius.md),
        // Hidden when the device has no recogniser rather than shown and failing.
        trailingIcon = if (!micAvailable) null else {
            {
                TahdigIconAction(onClick = { VoiceInput.intent(context)?.let(launcher::launch) }) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "ورودی صوتی",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
    )
}

private fun difficultyLabel(d: String): String = when (d.uppercase()) {
    "EASY" -> "آسان"
    "MEDIUM" -> "متوسط"
    "HARD" -> "سخت"
    else -> d
}

/** Farsi label for a [FoodEntity.cuisine] code. */
private fun cuisineLabel(code: String): String = when (code.uppercase()) {
    "IRANI" -> "ایرانی"
    "GILAKI" -> "گیلانی"
    "ISFAHANI" -> "اصفهانی"
    "SHIRAZI" -> "شیرازی"
    "INTERNATIONAL" -> "بین‌المللی"
    "ITALIAN" -> "ایتالیایی"
    "TURKISH" -> "ترکی"
    "ARABIC" -> "عربی"
    "CHINESE" -> "چینی"
    "JAPANESE" -> "ژاپنی"
    "KOREAN" -> "کره‌ای"
    "INDIAN" -> "هندی"
    "THAI" -> "تایلندی"
    "VIETNAMESE" -> "ویتنامی"
    "GREEK" -> "یونانی"
    "FRENCH" -> "فرانسوی"
    "SPANISH" -> "اسپانیایی"
    "MEXICAN" -> "مکزیکی"
    "AMERICAN" -> "آمریکایی"
    "BRITISH" -> "انگلیسی"
    "POLISH" -> "لهستانی"
    "HUNGARIAN" -> "مجاری"
    "RUSSIAN" -> "روسی"
    else -> code.lowercase().replaceFirstChar { it.uppercase() }
}
