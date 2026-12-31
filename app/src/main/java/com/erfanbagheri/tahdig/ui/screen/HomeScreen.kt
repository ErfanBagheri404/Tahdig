package com.erfanbagheri.tahdig.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.erfanbagheri.tahdig.data.local.entity.CategoryEntity
import com.erfanbagheri.tahdig.data.prefs.SettingsStore
import com.erfanbagheri.tahdig.ui.components.CategoryIcons
import com.erfanbagheri.tahdig.ui.components.DishPhotos
import com.erfanbagheri.tahdig.ui.components.LocalPullToRefresh
import com.erfanbagheri.tahdig.ui.components.TahdigContinueBar
import com.erfanbagheri.tahdig.ui.components.TahdigDialog
import com.erfanbagheri.tahdig.ui.components.TahdigKickerPill
import com.erfanbagheri.tahdig.ui.components.TahdigListingCard
import com.erfanbagheri.tahdig.ui.components.TahdigOverlayButton
import com.erfanbagheri.tahdig.ui.components.TahdigQuickTile
import com.erfanbagheri.tahdig.ui.components.TahdigRailCard
import com.erfanbagheri.tahdig.ui.components.TahdigSectionHead
import com.erfanbagheri.tahdig.ui.components.TahdigSkeleton
import com.erfanbagheri.tahdig.ui.components.TahdigStreakBadge
import com.erfanbagheri.tahdig.ui.components.TahdigTextAction
import com.erfanbagheri.tahdig.ui.screen.splitSteps
import com.erfanbagheri.tahdig.ui.theme.LocalSkin
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.SkinType
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.ui.theme.pressScale
import com.erfanbagheri.tahdig.ui.viewmodel.BadgeViewModel
import com.erfanbagheri.tahdig.ui.viewmodel.CaffeineViewModel
import com.erfanbagheri.tahdig.ui.viewmodel.HomeViewModel
import com.erfanbagheri.tahdig.ui.viewmodel.WellnessViewModel
import com.erfanbagheri.tahdig.util.Haptics
import com.erfanbagheri.tahdig.util.PersianText
import com.erfanbagheri.tahdig.util.ShakeDetector
import com.erfanbagheri.tahdig.util.ShakeWatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Home — the redesigned «دفتر آشپزی» skin.
 *
 * Photo-led and editorial: greeting + streak, quick tiles, category rail,
 * the photo hero «غذای امروز», a Spotify-style continue-cooking bar, the
 * «پیشنهاد امشب» listing card, and «دوباره بپز» / leftover rails. Every
 * behaviour the screen had (freeze prompt, journal capture, badge toast,
 * shake-to-spin watcher, pull-to-refresh re-roll, notification priming)
 * stays wired exactly as before.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    wellness: WellnessViewModel? = null,
    caffeine: CaffeineViewModel? = null,
    badges: BadgeViewModel? = null,
    onBrowseCategories: () -> Unit = {},
    onFoodClick: (Long) -> Unit = {},
    onOpenLeftover: () -> Unit = {},
    onOpenPantry: () -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onOpenMealPlan: () -> Unit = {},
    onOpenShopping: () -> Unit = {},
    onOpenCollections: () -> Unit = {},
    onResumeCook: (Long) -> Unit = {},
) {
    val skin = LocalSkin.current
    val suggestion by viewModel.suggestion.collectAsState()
    val mealLabel by viewModel.mealLabel.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val view = LocalView.current
    val dishOfDay by viewModel.dishOfDay.collectAsState()
    val expirySummary by viewModel.expirySummary.collectAsState()
    val streakUi by viewModel.streakUi.collectAsState()
    val leftoverSuggestions by viewModel.leftoverSuggestions.collectAsState()
    val occasion by viewModel.occasion.collectAsState()
    val occasionDishes by viewModel.occasionDishes.collectAsState()
    val journalPending by viewModel.journalPending.collectAsState()
    val shakeSpin by viewModel.shakeSpin.collectAsState()
    val shakeSensitivity by viewModel.shakeSensitivity.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val recentDishes by viewModel.recentDishes.collectAsState()
    val activeCook by viewModel.activeCook.collectAsState()

    // Badge unlocks (#121): a short in-skin toast, never a push notification.
    var badgeToast by remember { mutableStateOf<String?>(null) }
    val newBadges by (badges?.newlyUnlocked ?: remember {
        MutableStateFlow(emptyList())
    }).collectAsState()
    LaunchedEffect(newBadges) {
        val first = newBadges.firstOrNull() ?: return@LaunchedEffect
        Haptics.confirm(view)
        val more = if (newBadges.size > 1) " (+${PersianText.toPersianDigits(newBadges.size - 1)})" else ""
        badgeToast = "نشان جدید: ${first.title}$more"
        badges?.acknowledge()
    }
    // Clear in its own effect: acknowledge() flips newBadges to empty, which
    // cancels the effect above — the delay must not live inside it.
    LaunchedEffect(badgeToast) {
        if (badgeToast != null) {
            delay(3200)
            badgeToast = null
        }
    }

    // Shake-to-spin (#123): the watcher lives only while Home does.
    DisposableEffect(view, shakeSpin, shakeSensitivity) {
        val watcher = ShakeWatcher(view.context) { viewModel.openSpin() }
        watcher.threshold = ShakeDetector.thresholdFor(shakeSensitivity)
        watcher.enabled = shakeSpin
        if (shakeSpin) watcher.start()
        onDispose { watcher.stop() }
    }
    // Day-dependent state refreshes on foreground (midnight-safe).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshDay()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Freeze decision prompt (#120).
    if (streakUi.promptVisible) {
        TahdigDialog(
            onDismissRequest = { viewModel.declineFreeze() },
            title = { Text("امروز نپختی — انجماد مصرف بشه؟", fontFamily = YekanBakh) },
            text = {
                Text(
                    "با این انجماد سری پختت حفظ می‌شه. ماهی یکی داری: " +
                        PersianText.toPersianDigits(streakUi.state.freezesLeft.toString()) + " تا.",
                    fontFamily = YekanBakh,
                )
            },
            confirmButton = {
                TahdigTextAction(onClick = { viewModel.acceptFreeze() }) {
                    Text("بله، انجماد", fontFamily = YekanBakh)
                }
            },
            dismissButton = {
                TahdigTextAction(onClick = { viewModel.declineFreeze() }) {
                    Text("نه", fontFamily = YekanBakh)
                }
            },
        )
    }

    // Journal capture (#124): after «پختم».
    journalPending?.let { cooked ->
        JournalCaptureDialog(
            dishName = cooked.name,
            onPhoto = { uri -> viewModel.attachJournalPhoto(uri) },
            onSave = { note ->
                viewModel.attachJournalNote(note)
                viewModel.dismissJournalPrompt()
            },
            onDismiss = viewModel::dismissJournalPrompt,
        )
    }

    val homeScroll = rememberScrollState()
    Box(Modifier.fillMaxSize().background(skin.paper)) {
        // #127: pull-to-refresh = local re-shuffle, never a fake network fetch.
        LocalPullToRefresh(
            scrollState = homeScroll,
            onRefresh = { viewModel.roll(); viewModel.refreshDay() },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(homeScroll)
                    .padding(bottom = 112.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    Spacer(Modifier.height(14.dp))

                    // ── Greeting + streak ─────────────────────────────────
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(text = "سلام", style = SkinType.title, color = skin.ink)
                            Spacer(Modifier.height(2.dp))
                            Text(text = mealLabel, style = SkinType.meta, color = skin.ink2)
                        }
                        if (streakUi.state.current > 0) {
                            Spacer(Modifier.width(12.dp))
                            TahdigStreakBadge(days = streakUi.state.current)
                        }
                    }

                    // Permission priming (#122) — unchanged placement/logic.
                    val primeDismissed = remember { mutableStateOf(false) }
                    val primed by SettingsStore.notifPrimed.collectAsState()
                    val notifyOn by SettingsStore.dailyNotify.collectAsState()
                    val cookedAny by viewModel.everCooked.collectAsState()
                    if (!primed && !notifyOn && cookedAny && !primeDismissed.value) {
                        Spacer(Modifier.height(14.dp))
                        NotificationPrimingRow(onDismiss = { primeDismissed.value = true })
                    }

                    // ── Quick tiles (Spotify-style shortcuts) ─────────────
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TahdigQuickTile(Icons.Default.Favorite, "علاقه‌مندی‌ها", onOpenFavorites, Modifier.weight(1f))
                        TahdigQuickTile(Icons.Default.CalendarMonth, "برنامهٔ هفته", onOpenMealPlan, Modifier.weight(1f))
                        TahdigQuickTile(Icons.Default.ShoppingCart, "لیست خرید", onOpenShopping, Modifier.weight(1f), tint = skin.turquoise)
                        TahdigQuickTile(Icons.Default.SoupKitchen, "آشپزخانه‌ام", onOpenPantry, Modifier.weight(1f), tint = skin.turquoise)
                    }

                    // Morning expiry summary (#106).
                    if (expirySummary.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        HomeLinkRow(
                            text = expirySummary,
                            action = "قفسهٔ آشپزخانه",
                            tint = skin.turquoise,
                            onClick = onOpenPantry,
                        )
                    }
                }

                // ── Category rail (Airbnb-style icon row) ─────────────────
                if (categories.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(categories.take(12), key = { it.id }) { cat ->
                            CategoryPill(cat = cat, onClick = onBrowseCategories)
                        }
                    }
                }

                // ── Hero: غذای امروز (big photo listing card) ─────────────
                Spacer(Modifier.height(24.dp))
                Column(Modifier.padding(horizontal = 20.dp)) {
                    TahdigSectionHead(title = "غذای امروز", kicker = "از دفتر آشپزی")
                    Spacer(Modifier.height(12.dp))
                    val dod = dishOfDay
                    if (dod != null) {
                        TahdigListingCard(
                            food = dod,
                            onClick = { onFoodClick(dod.id) },
                            modifier = Modifier.fillMaxWidth(),
                            imageHeight = 232.dp,
                            badge = "امروز",
                        )
                    } else {
                        TahdigSkeleton.HeroCard(
                            modifier = Modifier.fillMaxWidth(),
                            titleWidth = 180.dp,
                            bodyHeight = 190.dp,
                        )
                    }
                }

                // ── Continue-cooking bar (Spotify mini-player) ────────────
                activeCook?.let { cook ->
                    val steps = remember(cook.food.description) { splitSteps(cook.food.description) }
                    val total = steps.size.coerceAtLeast(1)
                    val stepIndex = cook.stepIndex.coerceIn(0, total - 1)
                    Spacer(Modifier.height(18.dp))
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        TahdigContinueBar(
                            foodId = cook.food.id,
                            foodName = cook.food.name,
                            imageUrl = cook.food.imageUrl,
                            categoryId = cook.food.categoryId,
                            stepLabel = "مرحلهٔ " + PersianText.toPersianDigits(stepIndex + 1) +
                                " از " + PersianText.toPersianDigits(total) +
                                if (cook.paused) " · متوقف" else "",
                            progress = (stepIndex + 1f) / total,
                            onClick = { onResumeCook(cook.food.id) },
                        )
                    }
                }

                // ── پیشنهاد امشب (the personalized pick) ──────────────────
                Spacer(Modifier.height(28.dp))
                Column(Modifier.padding(horizontal = 20.dp)) {
                    TahdigSectionHead(
                        title = "پیشنهاد امشب",
                        kicker = "برای $mealLabel",
                        trailing = {
                            Text(
                                text = "یکی دیگه",
                                style = SkinType.kicker,
                                color = skin.saffron,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(Radius.pill))
                                    .clickable { viewModel.roll() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                    val pick = suggestion
                    if (pick != null) {
                        TahdigListingCard(
                            food = pick,
                            onClick = { onFoodClick(pick.id) },
                            modifier = Modifier.fillMaxWidth(),
                            imageHeight = 210.dp,
                            overlay = {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    TahdigOverlayButton(
                                        icon = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = if (isFavorite) "برداشتن از علاقه‌مندی‌ها" else "افزودن به علاقه‌مندی‌ها",
                                        onClick = {
                                            Haptics.tap(view)
                                            viewModel.toggleFavorite()
                                        },
                                        tint = if (isFavorite) skin.pomegranate else skin.ink,
                                    )
                                    TahdigOverlayButton(
                                        icon = Icons.Default.Block,
                                        contentDescription = "اینو نده",
                                        onClick = { viewModel.toggleBlocked() },
                                        tint = skin.ink,
                                    )
                                }
                            },
                        )
                        if (pick.description.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = pick.description,
                                style = SkinType.body,
                                color = skin.ink2,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        TahdigSkeleton.HeroCard(
                            modifier = Modifier.fillMaxWidth(),
                            titleWidth = 160.dp,
                            bodyHeight = 170.dp,
                        )
                    }

                    // The two quiet exits that used to be the home footer links.
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HomePill("غذای مونده دارم", onClick = onOpenLeftover, tint = skin.turquoise)
                        HomePill("دسته‌بندی‌ها", onClick = onBrowseCategories)
                        HomePill("مجموعه‌ها", onClick = onOpenCollections, tint = skin.pomegranate)
                    }
                }

                // ── از باقی‌مانده‌ها ────────────────────────────────────────
                val leftoverPhoto = leftoverSuggestions.filter { DishPhotos.hasPhoto(it.id) }
                if (leftoverPhoto.isNotEmpty()) {
                    Spacer(Modifier.height(28.dp))
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        TahdigSectionHead(title = "از باقی‌مانده‌ها", kicker = "هدر نده")
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(leftoverPhoto, key = { it.id }) { food ->
                            TahdigRailCard(food = food, onClick = { onFoodClick(food.id) })
                        }
                    }
                }

                // ── دوباره بپز (cook again — recently cooked) ─────────────
                // Rails are photo-led: only dishes with a licensed photo ship here.
                val recent = recentDishes.filter { DishPhotos.hasPhoto(it.id) }.distinctBy { it.id }.take(10)
                if (recent.isNotEmpty()) {
                    Spacer(Modifier.height(28.dp))
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        TahdigSectionHead(title = "دوباره بپز", kicker = "این‌ها را پختی")
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(recent, key = { it.id }) { food ->
                            TahdigRailCard(food = food, onClick = { onFoodClick(food.id) })
                        }
                    }
                }

                // ── Occasion shelf (#88) ──────────────────────────────────
                val occ = occasion
                val occPhoto = occasionDishes.filter { DishPhotos.hasPhoto(it.id) }
                if (occ != null && occPhoto.isNotEmpty()) {
                    Spacer(Modifier.height(28.dp))
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        TahdigSectionHead(title = occ.title, kicker = occ.shelf)
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(occPhoto, key = { it.id }) { food ->
                            TahdigRailCard(food = food, onClick = { onFoodClick(food.id) })
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
            }
        }

        // Badge unlock toast — non-blocking, floats above the nav bar.
        AnimatedVisibility(
            visible = badgeToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 116.dp, start = 20.dp, end = 20.dp),
        ) {
            badgeToast?.let { text ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(skin.ink)
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = skin.saffron,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(text = text, style = SkinType.meta, color = skin.paper)
                }
            }
        }
    }
}

/** Compact category chip: tonal glyph disc + 11sp label, 64dp wide. */
@Composable
private fun CategoryPill(cat: CategoryEntity, onClick: () -> Unit) {
    val skin = LocalSkin.current
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(62.dp)
            .clip(RoundedCornerShape(Radius.md))
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .pressScale(interaction)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(skin.paperDeep),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = CategoryIcons.of(cat.id),
                contentDescription = null,
                tint = skin.saffron,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = cat.name,
            style = SkinType.kicker,
            color = skin.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Tonal pill used for the quiet home shortcuts. */
@Composable
private fun HomePill(text: String, onClick: () -> Unit, tint: Color? = null) {
    val skin = LocalSkin.current
    val interaction = remember { MutableInteractionSource() }
    val c = tint ?: skin.saffron
    Text(
        text = text,
        style = SkinType.kicker,
        color = c,
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(c.copy(alpha = 0.10f))
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .pressScale(interaction)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    )
}

/** Soft info strip with a trailing action (expiry summary). */
@Composable
private fun HomeLinkRow(text: String, action: String, tint: Color, onClick: () -> Unit) {
    val skin = LocalSkin.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.md))
            .background(skin.paperDeep)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = SkinType.meta,
            color = skin.ink,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(8.dp))
        Text(text = action, style = SkinType.kicker, color = tint)
    }
}
