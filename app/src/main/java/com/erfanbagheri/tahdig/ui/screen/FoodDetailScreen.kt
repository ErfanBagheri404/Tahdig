package com.erfanbagheri.tahdig.ui.screen


import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.data.local.entity.FoodEntity
import com.erfanbagheri.tahdig.data.prefs.SettingsStore
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.ui.viewmodel.RatingViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.components.TahdigDialog
import com.erfanbagheri.tahdig.ui.components.TahdigTopBar
import androidx.compose.material.icons.outlined.StarBorder
import com.erfanbagheri.tahdig.ui.components.TahdigSkeleton
import androidx.compose.material3.FilledTonalButton
import com.erfanbagheri.tahdig.ui.components.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.erfanbagheri.tahdig.ui.components.DishPhotos
import com.erfanbagheri.tahdig.ui.components.TahdigDishPhoto
import com.erfanbagheri.tahdig.ui.components.TahdigOverlayButton
import com.erfanbagheri.tahdig.ui.components.cuisineFa
import com.erfanbagheri.tahdig.ui.components.dishFacts
import com.erfanbagheri.tahdig.ui.theme.LocalSkin
import com.erfanbagheri.tahdig.ui.theme.SkinType
import com.erfanbagheri.tahdig.ui.theme.pressScale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FoodDetailScreen(
    foodId: Long,
    onBack: () -> Unit,
    onStartStepMode: (Long) -> Unit = {},
    /** Resume an interrupted session (#93) — restores exact step + countdown. */
    onResumeStepMode: (Long) -> Unit = {},
    ratingViewModel: RatingViewModel? = null,
    onAddToShoppingList: (Long, String) -> Unit = { _, _ -> },
    /** Adds only the pantry gap, so the user isn't told to rebuy what they own. */
    onAddMissing: (String) -> Unit = {},
    onShare: (FoodEntity) -> Unit = {},
    /** #132: write the recipe to a `.tahdig.json` file via SAF. */
    onExportFile: (FoodEntity) -> Unit = {},
    /** Mise-en-place checked-state store (#99); null renders rows without checks. */
    milestoneViewModel: com.erfanbagheri.tahdig.ui.viewmodel.MilestoneViewModel? = null,
    /** #80: opens the tag sheet for this dish from the overflow. */
    tagViewModel: com.erfanbagheri.tahdig.ui.viewmodel.TagViewModel? = null,
    /** #79: opens the «افزودن به مجموعه» sheet for this dish. */
    onAddToCollection: (() -> Unit)? = null,
) {
    val skin = LocalSkin.current
    val context = LocalContext.current.applicationContext
    var food by remember { mutableStateOf<FoodEntity?>(null) }

    // Pantry state for the "what am I missing" line. Loaded once per dish; the pantry
    // only changes while the Pantry screen is open, so a one-shot read is enough.
    var pantry by remember { mutableStateOf<List<String>>(emptyList()) }

    val recentViewDao = TahdigDatabase.getInstance(context).recentViewDao()
    // Cook journal for this dish (#124) — «۳ بار پختی» with the notes stacked.
    // Photos are excluded by the query; the stack only needs count + notes.
    val journalEntries by TahdigDatabase.getInstance(context).journalDao()
        .observeForFood(foodId)
        .collectAsState(initial = emptyList())
    // Interrupted cook session (#93): offer «ادامه بده» only when one exists.
    val cookSession by TahdigDatabase.getInstance(context).cookSessionDao()
        .observe(foodId).collectAsState(initial = null)
    LaunchedEffect(foodId) {
        val db = TahdigDatabase.getInstance(context)
        food = db.foodDao().getById(foodId)
        pantry = db.pantryDao().allItems()
        food?.let { recentViewDao.recordView(it.id) }
    }

    // ── Cooking timer ──────────────────────────────────────────────
    val haptic = LocalHapticFeedback.current
    var remainingSec by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }

    fun onTimerTick() {
        if (remainingSec <= 1) {
            running = false
            showTimerDialog = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else {
            remainingSec -= 1
        }
    }

    TimerDialog(
        show = showTimerDialog,
        onDismiss = { showTimerDialog = false },
    )

    // ── TimerDialog is hoisted; ticks are driven from the UI coroutine ──
    LaunchedEffect(running) {
        if (running) {
            while (isActive) {
                delay(1000)
                onTimerTick()
                if (!running) break
            }
        }
    }

    val appContext = context.applicationContext
    var tts: TextToSpeech? = null
    var ttsReady by remember { mutableStateOf(false) }
    var ttsHasFa by remember { mutableStateOf(true) }
    tts = remember(appContext) {
        TextToSpeech(appContext) { status ->
            val engine = tts ?: return@TextToSpeech
            if (status != TextToSpeech.SUCCESS) {
                ttsHasFa = false
                ttsReady = true
                return@TextToSpeech
            }
            // Language is only set when fa-IR is confirmed available
            val result = engine.setLanguage(Locale("fa", "IR"))
            ttsHasFa = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            if (!ttsHasFa) engine.language = Locale.getDefault()
            ttsReady = true
        }
    }
    DisposableEffect(Unit) {
        onDispose { tts?.stop(); tts?.shutdown() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.paper),
    ) {
        if (food == null) {
            // The detail body is the screen. Without a placeholder the sheet
            // arrives empty and the whole page lands in one jump.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(20.dp),
            ) {
                TahdigSkeleton.Block(height = 300.dp, shape = RoundedCornerShape(Radius.lg))
                Spacer(Modifier.height(20.dp))
                TahdigSkeleton.Bar(width = 200.dp, height = 30.dp)
                Spacer(Modifier.height(12.dp))
                TahdigSkeleton.Bar(width = 130.dp, height = 16.dp)
                Spacer(Modifier.height(28.dp))
                TahdigSkeleton.Rows(count = 6, modifier = Modifier.fillMaxWidth())
            }
        }

        food?.let { f ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                // ── Full-bleed photo with floating actions ────────────────
                // Full-bleed when a licensed photo exists; shorter when the hero
                // would only be the typographic fallback (no bundled photo yet).
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (DishPhotos.hasPhoto(f.id)) 400.dp else 280.dp),
                ) {
                    TahdigDishPhoto(
                        foodId = f.id,
                        imageUrl = f.imageUrl,
                        categoryId = f.categoryId,
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 0.dp,
                        contentDescription = f.name,
                    )
                    // Soft scrims so the controls stay legible on any photo.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to skin.photoScrim.copy(alpha = 0.55f),
                                    0.28f to Color.Transparent,
                                    0.62f to Color.Transparent,
                                    1f to skin.photoScrim.copy(alpha = 0.40f),
                                ),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TahdigOverlayButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            onClick = onBack,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TahdigOverlayButton(
                                icon = Icons.Default.Share,
                                contentDescription = "اشتراک‌گذاری",
                                onClick = { onShare(f) },
                            )
                            TahdigOverlayButton(
                                icon = Icons.Default.Download,
                                contentDescription = "ذخیرهٔ فایل دستور",
                                onClick = { onExportFile(f) },
                            )
                            if (tagViewModel != null) {
                                var menuOpen by remember { mutableStateOf(false) }
                                Box {
                                    TahdigOverlayButton(
                                        icon = Icons.Default.MoreVert,
                                        contentDescription = "گزینه‌های غذا",
                                        onClick = { menuOpen = true },
                                    )
                                    androidx.compose.material3.DropdownMenu(
                                        expanded = menuOpen,
                                        onDismissRequest = { menuOpen = false },
                                    ) {
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = { Text("برچسب‌ها", fontFamily = YekanBakh) },
                                            onClick = {
                                                menuOpen = false
                                                tagViewModel.openSheet(foodId)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Editorial body ────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    Spacer(Modifier.height(18.dp))

                    // Kicker: «دستور پخت · ایرانی»
                    val kickerText = buildString {
                        append("دستور پخت")
                        val cuisine = cuisineFa(f.cuisine)
                        if (cuisine.isNotBlank()) append(" · ").append(cuisine)
                    }
                    Text(text = kickerText, style = SkinType.kicker, color = skin.saffron)

                    Spacer(Modifier.height(6.dp))
                    Text(text = f.name, style = SkinType.display, color = skin.ink)
                    if (f.nameEn.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(text = f.nameEn, style = SkinType.meta, color = skin.ink2)
                    }

                    // The facts under the photo (Airbnb pattern): time · difficulty · servings.
                    val facts = remember(f.id) { dishFacts(f) }
                    if (facts.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            facts.forEachIndexed { index, fact ->
                                if (index > 0) {
                                    Text(text = "·", style = SkinType.meta, color = skin.ink3)
                                }
                                Text(text = fact, style = SkinType.meta, color = skin.ink2)
                            }
                        }
                    }

                    // ── Primary actions: start / resume + save ────────────────
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TahdigPrimaryAction(
                            onClick = {
                                if (cookSession != null) onResumeStepMode(f.id) else onStartStepMode(f.id)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                        ) {
                            Icon(
                                imageVector = if (cookSession != null) Icons.Filled.PlayArrow else Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (cookSession != null) "ادامهٔ پخت" else "شروع پخت",
                                style = SkinType.button,
                                fontFamily = YekanBakh,
                            )
                        }
                        if (onAddToCollection != null) {
                            val interaction = remember { MutableInteractionSource() }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(Radius.md))
                                    .background(skin.paperDeep)
                                    .clickable(
                                        interactionSource = interaction,
                                        indication = null,
                                        role = Role.Button,
                                        onClick = onAddToCollection,
                                    )
                                    .pressScale(interaction)
                                    .semantics { contentDescription = "ذخیره در مجموعه" },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkAdd,
                                    contentDescription = null,
                                    tint = skin.ink,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }

                    // ── Story / description ───────────────────────────────────
                    if (f.description.isNotBlank()) {
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = f.description,
                            style = SkinType.lead,
                            color = skin.ink,
                            textAlign = TextAlign.Start,
                        )
                    }

                    // Taste + spice badges (#89) — quiet pills under the story.
                    val spiceLevel = com.erfanbagheri.tahdig.util.SpiceProfile.level(f.tags, f.ingredients, f.name)
                    val flavorLabels = f.flavors.split(',').mapNotNull { raw ->
                        com.erfanbagheri.tahdig.util.Flavor.entries.firstOrNull { it.name == raw.trim() }?.label
                    }
                    if (spiceLevel > 0 || flavorLabels.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (spiceLevel > 0) DetailChip(com.erfanbagheri.tahdig.util.SpiceProfile.label(spiceLevel))
                            flavorLabels.forEach { DetailChip(it) }
                        }
                    }

                    // ── Utility pills: timer + listen (compact, under the story) ──
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (f.prepTimeMin > 0) {
                            DetailActionPill(
                                icon = Icons.Default.Timer,
                                label = when {
                                    running -> "زمان باقی: ${mmss(remainingSec)}"
                                    remainingSec > 0L -> "ادامه تایمر"
                                    else -> "تایمر آشپزی"
                                },
                                onClick = {
                                    // Toggle: start if idle, else pause/resume — never reset while running.
                                    if (running) {
                                        running = false
                                    } else {
                                        if (remainingSec == 0L) remainingSec = f.prepTimeMin * 60L
                                        running = true
                                    }
                                },
                            )
                        }
                        DetailActionPill(
                            icon = Icons.Filled.VolumeUp,
                            label = "گوش دادن به مواد",
                            enabled = ttsReady,
                            onClick = { tts?.speak(f.ingredients, TextToSpeech.QUEUE_FLUSH, null, "tahdig") },
                        )
                    }

                    // ── Star rating + private note (#134) ─────────────────────
                    if (ratingViewModel != null) {
                        val dbStars by ratingViewModel.stars(f.id).collectAsState()
                        // Optimistic local value so rapid taps don't read a stale DB value
                        var localStars by remember(f.id) { mutableStateOf<Int?>(null) }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(text = "امتیاز تو", style = SkinType.subhead, color = skin.ink)
                            StarRating(
                                stars = localStars ?: dbStars,
                                onRate = {
                                    localStars = it
                                    ratingViewModel.setStars(f.id, it)
                                },
                            )
                        }
                        MyNoteEditor(viewModel = ratingViewModel, foodId = f.id)
                    }

                                // Scale state (#103): declared before nutrition + mise so both
                                // read the same servings × batch factor.
                                var servings by remember { mutableStateOf(1) }
                                var batch by remember { mutableStateOf(1.0) }
                                val scaleFactor = com.erfanbagheri.tahdig.util.ServingScaler
                                    .composed(servings, batch)

                                // Nutrition: real per-100g data when the ingredients are covered,
                                // else the per-category heuristic. Badge says which.
                                val real = com.erfanbagheri.tahdig.util.NutritionEstimate
                                    .estimateFromIngredients(f.ingredients)
                                val nut = real?.info
                                    ?: com.erfanbagheri.tahdig.util.NutritionEstimate.estimate(f.name, f.tags)
                                // Per-serving recalc (#103): chips reflect the amounts shown.
                                fun scaledCalories(): Int = Math.round(nut.calories * scaleFactor).toInt()
                                // Persian copy: grams read «۱۲ گرم», never Latin «12g».
                                fun scaledGrams(s: String): String {
                                    val grams = s.removeSuffix("g").toDoubleOrNull() ?: return s
                                    return com.erfanbagheri.tahdig.util.PersianText.toPersianDigits(
                                        Math.round(grams * scaleFactor).toString(),
                                    ) + " گرم"
                                }
                                Spacer(Modifier.height(16.dp))

                                // Allergen warning band (#112): profile vs this dish's
                                // ingredients. Shows regardless of the hide toggle — seeing
                                // the dish with its warning is the point of the toggle.
                                val allergenProfile by com.erfanbagheri.tahdig.data.prefs.SettingsStore
                                    .allergens.collectAsState()
                                val allergenHits = remember(f.ingredients) {
                                    com.erfanbagheri.tahdig.util.AllergenDetector.detect(f.ingredients)
                                }
                                if (com.erfanbagheri.tahdig.util.AllergenDetector
                                        .conflicts(allergenProfile, allergenHits)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(Radius.sm),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "حاوی " +
                                                allergenHits.filter { it in allergenProfile }
                                                    .joinToString("، "),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = YekanBakh,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                }

                                // Halal-style flag row (#118): conservative — renders only on
                                // a positive word match, and the wording says «check» rather
                                // than claiming any certification.
                                val halalFlags = remember(f.ingredients) {
                                    com.erfanbagheri.tahdig.util.HalalFlags.flags(f.ingredients)
                                }
                                com.erfanbagheri.tahdig.util.HalalFlags.warningText(halalFlags)?.let { text ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        shape = RoundedCornerShape(Radius.sm),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = text,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = YekanBakh,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                }

                                // Pregnancy-mode food-safety row (#119): same conservative
                                // shape as the halal row above — a positive keyword match
                                // only, and the wording names the risk instead of claiming
                                // the dish is safe. Hidden entirely when the mode is off.
                                val pregnancyMode by com.erfanbagheri.tahdig.data.prefs.SettingsStore
                                    .pregnancyMode.collectAsState()
                                if (pregnancyMode) {
                                    val safety = remember(f.ingredients) {
                                        com.erfanbagheri.tahdig.util.Caffeine.safetyFlags(f.ingredients)
                                    }
                                    com.erfanbagheri.tahdig.util.Caffeine.warningText(safety)?.let { text ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(Radius.sm),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                            ) {
                                                Text(
                                                    text = text,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontFamily = YekanBakh,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    textAlign = TextAlign.Center,
                                                )
                                                // The «why» for each flag, so the user can
                                                // judge rather than just obey.
                                                safety.forEach { flag ->
                                                    Text(
                                                        text = "• " + flag.category + ": " + flag.why,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontFamily = YekanBakh,
                                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                    }
                                }

                                // Cook history for this dish (#124): turns the journal into
                                // learning data — «۳ بار پختی» plus each note, newest first.
                                if (journalEntries.isNotEmpty()) {
                                    Text(
                                        text = "«" + f.name + "» را " +
                                            com.erfanbagheri.tahdig.util.PersianText
                                                .toPersianDigits(journalEntries.size.toString()) +
                                            " بار پختی",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontFamily = YekanBakh,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    journalEntries.filter { it.note.isNotBlank() }.forEach { entry ->
                                        Text(
                                            text = "• " + entry.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = YekanBakh,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.height(16.dp))
                                }

                                // ── Mise-en-place (#99) ───────────────────────────────────────
                                // Parsed once per dish; display scales with servings × batch, hashes never do.
                                val checkedHashes = if (milestoneViewModel != null)
                                    milestoneViewModel.checkedHashes.collectAsState().value
                                else emptySet<String>()
                                LaunchedEffect(f.id) { milestoneViewModel?.forFood(f.id) }
                                val miseParsed = remember(f.ingredients) {
                                    com.erfanbagheri.tahdig.util.MisePlace.rowsOf(f.ingredients)
                                }
                                val miseRows = remember(miseParsed, scaleFactor) {
                                    com.erfanbagheri.tahdig.util.MisePlace.rowsFor(miseParsed, scaleFactor)
                                }
                                val miseChecked = miseRows.map { it.hash }.toSet() intersect checkedHashes
                                val miseReady = miseRows.isNotEmpty() && miseChecked.size == miseRows.size

                                if (f.ingredients.isNotBlank()) {
                                    Spacer(Modifier.height(28.dp))
                                    Text(
                                        text = "مواد لازم",
                                        style = SkinType.headline,
                                        fontFamily = YekanBakh,
                                        color = skin.ink,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Spacer(Modifier.height(8.dp))

                                    // Serving scale stepper
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        TahdigIconAction(onClick = { if (servings > 1) servings-- }) {
                                            Icon(Icons.Default.Remove, contentDescription = "کم کردن")
                                        }
                                        Text(
                                            text = com.erfanbagheri.tahdig.util.PersianText.toPersianDigits(servings.toString()) + " نفر",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontFamily = YekanBakh,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        TahdigIconAction(onClick = { if (servings < 20) servings++ }) {
                                            Icon(Icons.Default.Add, contentDescription = "زیاد کردن")
                                        }
                                    }

                                    // Batch multiplier (#103): composes with servings above.
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        com.erfanbagheri.tahdig.util.ServingScaler.BATCHES.forEach { mult ->
                                            val selected = batch == mult
                                            Text(
                                                text = com.erfanbagheri.tahdig.util.PersianText
                                                    .toPersianDigits("${mult}x"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontFamily = YekanBakh,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .background(
                                                        color = if (selected) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.surfaceVariant,
                                                        shape = RoundedCornerShape(Radius.sm),
                                                    )
                                                    .clickable { batch = mult }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))

                                    // ── Checklist: counter + reset, then tappable rows (#99) ──
                                    if (miseRows.isNotEmpty()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = com.erfanbagheri.tahdig.ui.components.miseCounter(
                                                    miseChecked.size, miseRows.size,
                                                ),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontFamily = YekanBakh,
                                                fontWeight = FontWeight.Bold,
                                                color = if (miseReady)
                                                    MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f),
                                            )
                                            // Reset is per dish and only offered once something is checked.
                                            if (miseChecked.isNotEmpty()) {
                                                TahdigTextAction(onClick = { milestoneViewModel?.clear(f.id) }) {
                                                    Text("پاک کردن", fontFamily = YekanBakh)
                                                }
                                            }
                                        }
                                        com.erfanbagheri.tahdig.ui.components.MiseChecklist(
                                            rows = miseRows,
                                            checkedHashes = miseChecked,
                                            // No VM (call-site omitted it) => rows render but don't toggle.
                                            onToggle = if (milestoneViewModel != null)
                                                { hash -> milestoneViewModel.toggle(f.id, hash) }
                                            else null,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }

                                    // ── What's missing vs the pantry ──────────────────────────
                                    // Only meaningful once the user has a pantry; with none, every
                                    // ingredient would read as missing, which is noise not insight.
                                    if (pantry.isNotEmpty()) {
                                        val diff = com.erfanbagheri.tahdig.util.MissingDiff
                                            .diff(f.ingredients, pantry)
                                        Spacer(Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = diff.summary(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontFamily = YekanBakh,
                                                color = if (diff.allCovered)
                                                    MaterialTheme.colorScheme.primary
                                                else
                                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f),
                                            )
                                            // Adds just the gap, not the whole ingredient list —
                                            // buying what you already have is the thing to avoid.
                                            if (diff.missing.isNotEmpty()) {
                                                TahdigTextAction(onClick = {
                                                    onAddMissing(diff.missing.joinToString("، ") { it.display })
                                                }) {
                                                    Text("افزودن کم‌داشته‌ها", fontFamily = YekanBakh)
                                                }
                                            }
                                        }
                                    }

                                    // ── Substitutes ───────────────────────────────────────────
                                    // Per-ingredient swaps, so a missing saffron is a suggestion
                                    // rather than a dead end.
                                    val swaps = remember(f.ingredients) {
                                        com.erfanbagheri.tahdig.util.MissingDiff.itemsOf(f.ingredients)
                                            .mapNotNull { name ->
                                                val list = com.erfanbagheri.tahdig.util.SubstitutionRegistry
                                                    .swapsForName(name)
                                                if (list.isEmpty()) null else name to list
                                            }
                                    }
                                    if (swaps.isNotEmpty()) {
                                        Spacer(Modifier.height(16.dp))
                                        var showSubs by remember { mutableStateOf(false) }
                                        TahdigTextAction(onClick = { showSubs = !showSubs }) {
                                            Text(
                                                text = if (showSubs) "بستن جایگزین‌ها" else "جایگزین‌ها را ببین",
                                                fontFamily = YekanBakh,
                                            )
                                        }
                                        if (showSubs) {
                                            swaps.forEach { (from, list) ->
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    Text(
                                                        text = from,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontFamily = YekanBakh,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                                                    )
                                                    list.forEach { swap ->
                                                        Text(
                                                            text = "${swap.toName} — ${ratioLabel(swap.ratio)}${if (swap.caveat.isBlank()) "" else " · ${swap.caveat}"}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontFamily = YekanBakh,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.padding(start = 12.dp, bottom = 2.dp),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    // Unit converter (cups/grams/tbsp quick reference)
                                    Spacer(Modifier.height(16.dp))
                                    var showConverter by remember { mutableStateOf(false) }
                                    TahdigTextAction(onClick = { showConverter = !showConverter }) {
                                        Text(
                                            text = if (showConverter) "بستن تبدیل واحد" else "تبدیل واحد",
                                            fontFamily = YekanBakh,
                                        )
                                    }
                                    if (showConverter) {
                                        val uc = com.erfanbagheri.tahdig.util.UnitConverter
                                        // Metric ⇄ ایرانی display (#103); the toggle only flips
                                        // the same rows' direction, so numbers always agree.
                                        var persianUnits by remember { mutableStateOf(false) }
                                        val favKey by SettingsStore.convertFavorite
                                            .collectAsState(initial = null)
                                        val rows = if (persianUnits) uc.iranianRows() else uc.metricRows()
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            listOf("متریک" to false, "ایرانی" to true).forEach { (label, iranian) ->
                                                val selected = persianUnits == iranian
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontFamily = YekanBakh,
                                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier
                                                        .background(
                                                            color = if (selected) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.surfaceVariant,
                                                            shape = RoundedCornerShape(Radius.sm),
                                                        )
                                                        .clickable { persianUnits = iranian }
                                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        rows.forEach { row ->
                                            val value = uc.valueOf(row) ?: return@forEach
                                            val label = "${com.erfanbagheri.tahdig.util.PersianText.toPersianDigits(row.amount)} " +
                                                "${row.from} = ${com.erfanbagheri.tahdig.util.PersianText.toPersianDigits(value)} ${row.to}"
                                            val isFav = row.key == favKey
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontFamily = YekanBakh,
                                                    color = if (isFav) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                // One-tap favorite (#103): remembered across restart.
                                                // Vector star, not ★/☆ glyphs: the glyph pair renders at
                                                // different weights across fonts and reads as text, not a control.
                                                Icon(
                                                    imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                    contentDescription = if (isFav) "برداشتن از علاقه‌مندی‌ها" else "افزودن به علاقه‌مندی‌ها",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier
                                                        .clickable { SettingsStore.setConvertFavorite(row.key) }
                                                        .padding(6.dp)
                                                        .size(20.dp),
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                    }
                                    TahdigSecondaryAction(
                                        // Same mergeInto path as before (#103): the whole blob is
                                        // pre-scaled once, so dedupe sees the scaled quantities.
                                        onClick = {
                                            onAddToShoppingList(
                                                f.id,
                                                if (scaleFactor == 1.0) f.ingredients
                                                else com.erfanbagheri.tahdig.util.ServingScaler
                                                    .scaleAll(f.ingredients, scaleFactor),
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("افزودن به لیست خرید", fontFamily = YekanBakh)
                                    }
                                }

                                if (f.tags.isNotBlank()) {
                                    Spacer(Modifier.height(24.dp))
                                    Text(
                                        text = "برچسب‌ها",
                                        style = SkinType.headline,
                                        fontFamily = YekanBakh,
                                        color = skin.ink,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = f.tags,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = YekanBakh,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }

                                Spacer(Modifier.height(16.dp))

                                // ── Nutrition (#111): one plate, not five loose chips ─────────
                                // Header matches «مواد لازم»; the card holds the calorie hero,
                                // the macro chips and the full label, so the section reads as
                                // one block on a 390dp phone instead of chip soup.
                                Spacer(Modifier.height(28.dp))
                                Text(
                                    text = "ارزش غذایی",
                                    style = SkinType.headline,
                                    fontFamily = YekanBakh,
                                    color = skin.ink,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Spacer(Modifier.height(8.dp))

                                val labelData = remember(f.id) {
                                    NutritionLabelData.of(f.name, f.tags, f.ingredients)
                                }
                                com.erfanbagheri.tahdig.ui.components.TahdigCard(
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column {
                                                Text(
                                                    text = "کالری در هر پرس",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontFamily = YekanBakh,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Row(verticalAlignment = Alignment.Bottom) {
                                                    Text(
                                                        text = com.erfanbagheri.tahdig.util.PersianText
                                                            .toPersianDigits(scaledCalories().toString()),
                                                        style = MaterialTheme.typography.headlineMedium,
                                                        fontFamily = YekanBakh,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                    )
                                                    Text(
                                                        text = " کیلوکالری",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontFamily = YekanBakh,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(bottom = 4.dp),
                                                    )
                                                }
                                            }
                                            // Honesty badge: one place only — the panel header
                                            // repeats the tier, so this is the scannable copy.
                                            DetailChip(if (real != null) "داده واقعی" else "تخمینی")
                                        }

                                        Spacer(Modifier.height(12.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            DetailChip("پروتئین ${scaledGrams(nut.protein)}")
                                            DetailChip("چربی ${scaledGrams(nut.fat)}")
                                            DetailChip("کربوهیدرات ${scaledGrams(nut.carb)}")
                                        }

                                        Spacer(Modifier.height(16.dp))
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                        )
                                        Spacer(Modifier.height(16.dp))

                                        // Full label (#111): macro table with %DV bars plus
                                        // Nutri-Score / NOVA. The badges only appear when the
                                        // data behind them is real — an estimate renders dimmed
                                        // with no grade, never a fabricated letter.
                                        NutritionLabelPanel(label = labelData)
                                    }
                                }

                                // Personal nutrient caps (#113): pass/warn/fail per active
                                // cap against this dish, only when the user has limits set.
                                val capPreset by com.erfanbagheri.tahdig.data.prefs.SettingsStore.capPreset
                                    .collectAsState()
                                val capCustom by com.erfanbagheri.tahdig.data.prefs.SettingsStore.capCustom
                                    .collectAsState()
                                val caps = remember(capPreset, capCustom) {
                                    com.erfanbagheri.tahdig.util.NutrientCaps.merge(
                                        com.erfanbagheri.tahdig.util.NutrientCaps.Preset.entries
                                            .firstOrNull { it.name == capPreset },
                                        capCustom.mapNotNull { (k, v) ->
                                            com.erfanbagheri.tahdig.util.NutrientCaps.Nutrient.entries
                                                .firstOrNull { it.name == k }?.let { it to v }
                                        }.toMap(),
                                    )
                                }
                                if (caps.isNotEmpty()) {
                                    NutrientCapReport(
                                        caps = caps,
                                        amounts = NutritionLabelData.amounts(labelData),
                                    )
                                }

                                // ── Equipment (#100) ──────────────────────────────────────────
                                // Baked seed list first, keyword inference as fallback; «آماده»
                                // toggles are session-scoped (remember), deliberately not persisted.
                                val tools = remember(f.equipment, f.ingredients, f.description) {
                                    com.erfanbagheri.tahdig.util.EquipmentInferrer.forDish(
                                        f.equipment, f.description, f.ingredients,
                                    )
                                }
                                var readyTools by remember(f.id) { mutableStateOf(emptySet<String>()) }
                                if (tools.isNotEmpty()) {
                                    com.erfanbagheri.tahdig.ui.components.EquipmentRow(
                                        labels = tools,
                                        readyLabels = readyTools,
                                        onToggle = { label ->
                                            readyTools = if (label in readyTools) readyTools - label
                                            else readyTools + label
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Spacer(Modifier.height(12.dp))
                                }

                    Spacer(Modifier.height(40.dp))
                }
            }
        }

        // #80 tag sheet: renders at screen level so the overflow menu can open it without touching the scrolling column.
        tagViewModel?.let { tvm ->
            val sheetFoodId by tvm.sheetFoodId.collectAsState(initial = null)
            sheetFoodId?.let { id ->
                com.erfanbagheri.tahdig.ui.components.TagSheet(
                    viewModel = tvm,
                    foodId = id,
                    onDismiss = tvm::closeSheet,
                )
            }
        }
    }
}

@Composable
private fun DetailActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val skin = LocalSkin.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(skin.paperDeep)
            .then(
                if (enabled) {
                    Modifier
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Button,
                            onClick = onClick,
                        )
                        .pressScale(interaction)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) skin.turquoise else skin.ink3,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            style = SkinType.kicker,
            color = if (enabled) skin.ink else skin.ink3,
        )
    }
}

@Composable
private fun StarRating(stars: Int, onRate: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        (1..5).forEach { i ->
            TahdigIconAction(onClick = { onRate(if (stars == i) 0 else i) }) {
                Icon(
                    imageVector = if (i <= stars) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = "$i ستاره",
                    tint = if (i <= stars) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TimerDialog(show: Boolean, onDismiss: () -> Unit) {
    if (!show) return
    TahdigDialog(
        onDismissRequest = onDismiss,
        title = { Text("تایمر تمام شد", fontFamily = YekanBakh) },
        text = { Text("زمان آماده‌سازی به پایان رسید!", fontFamily = YekanBakh) },
        confirmButton = {
            TahdigPrimaryAction(onClick = onDismiss) { Text("باشه", fontFamily = YekanBakh) }
        },
    )
}

private fun mmss(sec: Long): String {
    val m = sec / 60
    val s = sec % 60
    val mm = if (m < 10) "0$m" else "$m"
    val ss = if (s < 10) "0$s" else "$s"
    return "$mm:$ss"
}

@Composable
private fun DetailChip(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontFamily = YekanBakh,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                // Chips are the one place the shape scale reaches a pill.
                shape = RoundedCornerShape(Radius.pill),
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

private fun difficultyLabel(d: String): String = when (d.uppercase()) {
    "EASY" -> "آسان"
    "MEDIUM" -> "متوسط"
    "HARD" -> "سخت"
    else -> d
}

/**
 * Human phrasing for a swap's ratio. A ratio of 1.0 is not a "×1.0" to the reader —
 * "همان مقدار" says what it means; 0.0 marks a swap the table flags as incomplete.
 */
private fun ratioLabel(ratio: Double): String = when {
    ratio <= 0.0 -> "جایگزین کامل نیست"
    kotlin.math.abs(ratio - 1.0) < 0.001 -> "همان مقدار"
    else -> "با نسبت ${com.erfanbagheri.tahdig.util.PersianText.toPersianDigits(trimNum(ratio))}"
}

private fun trimNum(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

