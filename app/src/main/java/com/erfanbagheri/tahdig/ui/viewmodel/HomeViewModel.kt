package com.erfanbagheri.tahdig.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.data.local.entity.FavoriteEntity
import com.erfanbagheri.tahdig.data.local.entity.FoodEntity
import com.erfanbagheri.tahdig.data.local.entity.HistoryEntity
import com.erfanbagheri.tahdig.data.prefs.SettingsStore
import com.erfanbagheri.tahdig.util.DailyBudget
import com.erfanbagheri.tahdig.util.NutritionDay
import com.erfanbagheri.tahdig.util.NutritionLog
import com.erfanbagheri.tahdig.util.AllergenDetector
import com.erfanbagheri.tahdig.util.LeftoverMatcher
import com.erfanbagheri.tahdig.util.TasteProfile
import com.erfanbagheri.tahdig.util.TasteScorer
import com.erfanbagheri.tahdig.data.local.entity.JournalEntity
import com.erfanbagheri.tahdig.util.DietFilter
import com.erfanbagheri.tahdig.util.MicroNutrients
import com.erfanbagheri.tahdig.util.NutrientCaps
import com.erfanbagheri.tahdig.ui.screen.NutritionLabelData
import com.erfanbagheri.tahdig.ui.components.DishPhotos
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import com.erfanbagheri.tahdig.util.JournalPhoto
import com.erfanbagheri.tahdig.util.MealTimeHelper
import com.erfanbagheri.tahdig.util.RouletteMath
import com.erfanbagheri.tahdig.util.OccasionRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.erfanbagheri.tahdig.util.ExpiryMath
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val db = TahdigDatabase.getInstance(app)
    private val foodDao = db.foodDao()
    private val historyDao = db.historyDao()
    private val favoriteDao = db.favoriteDao()
    private val categoryDao = db.categoryDao()

    /**
     * Category rail on Home.
     *
     * Same flow the browse screen uses, so the two can never disagree about
     * order. Collected only while Home is visible — a cold start never pays
     * for a list it is not drawing.
     */
    val categories: StateFlow<List<com.erfanbagheri.tahdig.data.local.entity.CategoryEntity>> =
        categoryDao.observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * How many same-bucket dishes the taste scorer chooses between (#92).
     *
     * 24: enough spread that a well-rated dish is usually in the sample, small
     * enough that the query stays a single fast index scan on a 1331-row
     * catalog. The whole catalog scored per roll would also work and would make
     * every button press noticeably slower.
     */
    private val tastePoolSize = 24

    // ── current suggestion ──────────────────────────────────────────
    private val _suggestion = MutableStateFlow<FoodEntity?>(null)
    val suggestion: StateFlow<FoodEntity?> = _suggestion.asStateFlow()

    // ── leftover prompt ────────────────────────────────────────────
    /** Dishes suggested from leftovers. Empty = no card shown. */
    private val _leftoverSuggestions = MutableStateFlow<List<FoodEntity>>(emptyList())
    val leftoverSuggestions: StateFlow<List<FoodEntity>> = _leftoverSuggestions.asStateFlow()

    // ── UI state ────────────────────────────────────────────────────
    private val _mealLabel = MutableStateFlow(MealTimeHelper.currentLabel())
    val mealLabel: StateFlow<String> = _mealLabel.asStateFlow()

    private val _historyIds = MutableStateFlow<List<Long>>(emptyList())
    val historyIds: StateFlow<List<Long>> = _historyIds.asStateFlow()

    /** Recently cooked dishes in recency order — the «دوباره بپز» rail. */
    val recentDishes: StateFlow<List<FoodEntity>> = _historyIds
        .flatMapLatest { ids -> kotlinx.coroutines.flow.flow { emit(foodDao.byIds(ids)) } }
        .map { list -> list.sortedBy { it.id } }
        .map { list ->
            val order = _historyIds.value
            list.sortedBy { order.indexOf(it.id).let { i -> if (i < 0) Int.MAX_VALUE else i } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** One in-flight cook session, if any — powers Home's continue-cooking bar. */
    val activeCook: StateFlow<ActiveCook?> = db.cookSessionDao().observeActive()
        .map { s ->
            s?.let { ss ->
                foodDao.getById(ss.foodId)?.let { ActiveCook(it, ss.stepIndex, ss.paused) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** true when the current suggestion is favorited (is_blocked = false row exists). */
    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    /** Deterministic dish of the day — same dish all day, stable across restarts. */
    private val _dishOfDay = MutableStateFlow<FoodEntity?>(null)
    val dishOfDay: StateFlow<FoodEntity?> = _dishOfDay.asStateFlow()

    // ── occasion shelf (#88) ────────────────────────────────────────
    /** Active occasion today, or null — null hides the shelf entirely (AC). */
    private val _occasion = MutableStateFlow(
        OccasionRegistry.activeOn(LocalDate.now())
    )
    val occasion: StateFlow<com.erfanbagheri.tahdig.util.Occasion?> = _occasion.asStateFlow()

    private val _occasionDishes = MutableStateFlow<List<FoodEntity>>(emptyList())
    val occasionDishes: StateFlow<List<FoodEntity>> = _occasionDishes.asStateFlow()

    // ── Morning expiry summary (#106) ───────────────────────────────
    /** «۳ قلم تا ۲ روز آینده: …» from Room alone; "" hides the card entirely. */
    val expirySummary: StateFlow<String> = db.pantryDao().observeAll()
        .map { list ->
            val now = System.currentTimeMillis()
            ExpiryMath.summary(
                list.filter { ExpiryMath.isUrgent(ExpiryMath.daysTo(it.expiresAt, now)) }
                    .sortedBy { it.expiresAt }
                    .map { it.item },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    init {
        refreshMealLabel()
        loadHistory()
        roll()
        loadDishOfDay()
        loadOccasion()
    }

    /**
     * Pick today's dish from the day-of-year index — no DB change, no extra screen.
     * Skin: the hero is photo-led, so the rotation runs over dishes that carry a
     * real licensed photo; the full catalogue stays the fallback.
     */
    fun loadDishOfDay() {
        viewModelScope.launch {
            val all = foodDao.observeAll().first()
            if (all.isNotEmpty()) {
                val withPhoto = all.filter { DishPhotos.hasPhoto(it.id) }
                val pool = if (withPhoto.isNotEmpty()) withPhoto else all
                _dishOfDay.value = pool[LocalDate.now().dayOfYear % pool.size]
            }
        }
    }

    /** Refresh day-dependent state (call on foreground/resume) — midnight-safe. */
    fun refreshDay() {
        refreshMealLabel()
        loadDishOfDay()
        loadOccasion()
        loadNutritionDay()
    }

    /**
     * The day key the totals flow is bound to (#110). Re-assigned on resume so
     * crossing midnight rebuilds the query instead of reporting yesterday.
     */
    private val _dayTick = MutableStateFlow(NutritionLog.dayKey())

    /**
     * Today's eaten-vs-target state for the «امروز» card (#110). Day-keyed so
     * midnight rolls the card over on its own; the budget recomputes live from
     * the stored profile, so a Settings edit updates the ring without a reload.
     */
    val nutritionDay: StateFlow<NutritionDay> = combine(
        _dayTick.flatMapLatest { day -> db.nutritionLogDao().observeTotals(day) },
        SettingsStore.profile,
    ) { totals, profile ->
        val budget = DailyBudget.budget(profile)
        NutritionDay(
            consumedCal = totals.cal,
            consumedProtein = totals.pro,
            consumedFat = totals.fat,
            consumedCarbs = totals.carb,
            targetCal = if (profile.hasGoal) budget else 0,
            macroTarget = if (profile.hasGoal) DailyBudget.macroSplit(budget) else null,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NutritionDay())

    fun loadNutritionDay() { _dayTick.value = NutritionLog.dayKey() }

    /**
     * Today's sodium against the cap (#117). Derived from the day's logged
     * food IDs rather than a new column: the log already records which dish
     * was eaten, and re-resolving the label gives the sodium for free with no
     * DB migration. -1.0 means "nothing measurable" — the card says so rather
     * than showing a healthy-looking zero.
     */
    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val dailySodium: StateFlow<Double> = _dayTick.flatMapLatest { day ->
        db.nutritionLogDao().observeDay(day).map { logs ->
            if (logs.isEmpty()) return@map -1.0
            val byId = foodDao.byIds(logs.map { it.foodId }).associateBy { it.id }
            val meals = logs.mapNotNull { log ->
                val food = byId[log.foodId] ?: return@mapNotNull null
                val label = NutritionLabelData.of(food.name, food.tags, food.ingredients)
                if (label.estimated) null
                else NutritionLabelData.amounts(label)[NutrientCaps.Nutrient.SODIUM]
            }
            MicroNutrients.dailyTotal(meals.map { mapOf(NutrientCaps.Nutrient.SODIUM to it) },
                NutrientCaps.Nutrient.SODIUM)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), -1.0)

    /**
     * The user's current sodium cap (#113 merged caps), or null when unset.
     * The today card (#117) reads this so a sodium line appears only when the
     * cap exists — an accumulator without a ceiling is clutter.
     */
    val sodiumCap: StateFlow<Double?> = combine(
        SettingsStore.capPreset,
        SettingsStore.capCustom,
    ) { presetName, custom ->
        NutrientCaps.merge(
            NutrientCaps.Preset.entries.firstOrNull { it.name == presetName },
            custom.mapNotNull { (k, v) ->
                NutrientCaps.Nutrient.entries.firstOrNull { it.name == k }?.let { it to v }
            }.toMap(),
        )[NutrientCaps.Nutrient.SODIUM]
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** UI bundle for #120: streak state plus whether the freeze prompt shows. */
    data class StreakUi(
        val state: com.erfanbagheri.tahdig.util.StreakMath.State,
        val promptVisible: Boolean,
    )

    /**
     * Cook streak (#120). History stamps → local days → [StreakMath.compute].
     * The prompt only appears when a decline hasn't been recorded today AND a
     * freeze is the difference between holding and resetting — a met weekly
     * floor never nags.
     */
    val streakUi: StateFlow<StreakUi> = combine(
        historyDao.observeRecent(1000),
        SettingsStore.weeklyFloor,
        SettingsStore.freezes,
        SettingsStore.freezeDeclinedDay,
        _dayTick,
    ) { rows, floor, freezes, declined, _ ->
        val today = LocalDate.now()
        val cookedDays = rows.mapTo(mutableSetOf()) {
            java.time.Instant.ofEpochMilli(it.timestamp)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
        }
        val declinedToday = declined == today.toString()
        val state = com.erfanbagheri.tahdig.util.StreakMath.compute(
            cookedDays, today, if (declinedToday) 0 else freezes, floor,
        )
        val prompt = if (declinedToday || freezes <= 0) {
            false
        } else {
            val withoutFreeze =
                com.erfanbagheri.tahdig.util.StreakMath.compute(cookedDays, today, 0, floor)
            state.current > 0 && withoutFreeze.current == 0
        }
        StreakUi(state, prompt)
    }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000),
        StreakUi(com.erfanbagheri.tahdig.util.StreakMath.State(0, 0, 1, 0, 3), false),
    )

    /** Spend a freeze on the prompt's «بله» — recompute runs via the same flow. */
    fun acceptFreeze() = SettingsStore.spendFreeze()

    /** «نه» — don't ask again today (AC: decide again tomorrow). */
    fun declineFreeze() = SettingsStore.declineFreeze(LocalDate.now().toString())

    /**
     * True once the user has ever COOKED (#122). Keyed on the journal, which
     * both cook paths stamp, and NOT on history: roll() writes a history row
     * on every app open, so history would flip this true on the very first
     * screen — exactly what the AC forbids.
     */
    val everCooked: StateFlow<Boolean> = db.journalDao().observeCount()
        .map { it > 0 }
        .stateIn(
            viewModelScope, SharingStarted.Eagerly, false,
        )

    /** Re-evaluate today's occasion and load its curated dish strip (#88). */
    fun loadOccasion() {
        _occasion.value = OccasionRegistry.activeOn(LocalDate.now())
        val occ = _occasion.value ?: run { _occasionDishes.value = emptyList(); return }
        viewModelScope.launch {
            _occasionDishes.value = foodDao.byIds(occ.dishes)
        }
    }

    /** Re-read meal bucket (call from a timer or recomposition). */
    fun refreshMealLabel() {
        _mealLabel.value = MealTimeHelper.currentLabel()
    }

    /** Pick a random food, weighted to avoid recent history. */
    fun roll() {
        viewModelScope.launch {
            val bucket = MealTimeHelper.currentBucket()
            val recent = historyDao.recentFoodIds(15)

            var pick = foodDao.randomByMealTime(bucket, null)

            if (pick != null && pick.id in recent) {
                repeat(4) {
                    val candidate = foodDao.randomByMealTime(bucket, null)
                    if (candidate != null && candidate.id !in recent) {
                        pick = candidate
                        return@repeat
                    }
                }
            }

            // Fallback: random from ANY bucket if current bucket is empty
            if (pick == null) {
                pick = foodDao.randomAny(1).firstOrNull()
            }

            // #92: weighted-by-taste instead of a flat 30% favorited coin flip.
            // Drawn from a widened pool of the same meal-time bucket so the
            // score has something to choose between, and hidden dishes are
            // dropped from the pool outright rather than down-weighted.
            val pool = foodDao.randomByMealTimeMany(bucket, tastePoolSize)
            if (pool.size > 1) {
                val now = System.currentTimeMillis()
                val snapshot = TasteProfile.snapshot(
                    db,
                    SettingsStore.tasteResetAt.value,
                    SettingsStore.preferredCategories.value,
                )
                val eligible = pool.filter { candidate ->
                    // Hidden dishes leave the pool: the rule is absolute, so it
                    // is applied here rather than left to the score multiplier.
                    // The snapshot already carries every blocked id — asking the
                    // DAO per candidate would be 24 queries on every roll.
                    TasteScorer.pool(disliked = snapshot.isDisliked(candidate.id))
                }
                val weighted = TasteScorer.weightedPick(eligible) { snapshot.scoreOf(it, now) }
                if (weighted != null) pick = weighted
            }

            // Skin: Home is photo-led — a pick without a licensed photo is swapped
            // for one that has it (same meal-time bucket first; breakfast/snack
            // buckets may have no photo-backed dish of their own yet).
            if (pick != null && !DishPhotos.hasPhoto(pick.id)) {
                val photoPick = pool.firstOrNull { DishPhotos.hasPhoto(it.id) }
                    ?: foodDao.observeAll().first()
                        .filter { DishPhotos.hasPhoto(it.id) && it.id !in recent }
                        .let { all -> all.filter { f -> f.mealTime.split(',').any { it.trim() == bucket } }.ifEmpty { all } }
                        .randomOrNull()
                if (photoPick != null) pick = photoPick
            }

            _suggestion.value = pick
            _isFavorite.value = pick?.let { isFavorited(it.id) } ?: false

            pick?.let { food ->
                historyDao.insert(
                    HistoryEntity(
                        foodId = food.id,
                        timestamp = System.currentTimeMillis(),
                        mealTime = bucket,
                    )
                )
                loadHistory()
            }
        }
    }

    /** Shake-to-spin state (#123) — read by the Home watcher. */
    val shakeSpin = SettingsStore.shakeSpin
    val shakeSensitivity = SettingsStore.shakeSensitivity

    // ── Dinner roulette (#123) ──────────────────────────────────────
    val spinOpen = MutableStateFlow(false)
    val spinBucket = MutableStateFlow(MealTimeHelper.currentBucket())
    val spinDiet = MutableStateFlow<DietFilter?>(null)
    /** Wheel pool in slice order — index alignment with the winner is the
     *  whole game: the UI reads winnerIndex off this list. */
    private val _spinPool = MutableStateFlow<List<FoodEntity>>(emptyList())
    val spinPool: StateFlow<List<FoodEntity>> = _spinPool
    private val _spinPick = MutableStateFlow<FoodEntity?>(null)
    val spinPick: StateFlow<FoodEntity?> = _spinPick
    /** Bumps on every spin so the wheel animates exactly once per pick. */
    private val _spinToken = MutableStateFlow(0L)
    val spinToken: StateFlow<Long> = _spinToken
    /** Session-scoped veto set — «نه» dishes never come back this session. */
    private val spinVetoed = mutableSetOf<Long>()

    fun openSpin() {
        spinOpen.value = true
        rerollSpin()
    }

    fun closeSpin() {
        spinOpen.value = false
    }

    /** Sheet chips changed the pool (زمان/رژیمی) — rebuild and spin. */
    fun spinWith(bucket: String, diet: DietFilter?) {
        spinBucket.value = bucket
        spinDiet.value = diet
        rerollSpin()
    }

    /** Veto the landed dish for this session, then spin again. */
    fun vetoSpin() {
        _spinPick.value?.let { spinVetoed.add(it.id) }
        rerollSpin()
    }

    private fun rerollSpin() {
        viewModelScope.launch {
            val bucket = spinBucket.value
            val diet = spinDiet.value
            val candidates = foodDao.observeByMealTime(bucket).first()
                .filter { diet == null || diet.matches(it.tags) }
            val poolIds = RouletteMath.buildPool(
                candidates = candidates.map { it.id },
                vetoed = spinVetoed,
                recent = historyDao.recentFoodIds(15),
            )
            if (poolIds.isEmpty()) {
                _spinPool.value = emptyList()
                _spinPick.value = null
                return@launch
            }
            val winnerId = RouletteMath.pick(poolIds, seed = System.nanoTime())
            _spinPool.value = poolIds.map { id -> candidates.first { it.id == id } }
            _spinPick.value = _spinPool.value.first { it.id == winnerId }
            _spinToken.value = _spinToken.value + 1
        }
    }

    /** Toggle favorite status on current suggestion. */
    fun toggleFavorite() {
        viewModelScope.launch {
            val food = _suggestion.value ?: return@launch
            // #126: first save — the start of the first-success story.
            markWhenFirst(food.id, favorited = true)
            if (isFavorited(food.id)) {
                favoriteDao.deleteByFoodId(food.id)
                _isFavorite.value = false
            } else {
                favoriteDao.upsert(FavoriteEntity(foodId = food.id, isBlocked = false))
                _isFavorite.value = true
            }
        }
    }

    /** Toggle blocked status on current suggestion. */
    fun toggleBlocked() {
        viewModelScope.launch {
            _suggestion.value?.let { food ->
                foodDao.setBlocked(food.id, !food.isBlocked)
                roll()
            }
        }
    }

    /**
     * Leftovers for an ARBITRARY dish (#98: cooked via cook-mode's done state —
     * the home suggestion may be a different dish entirely). Surfaces the same
     * prompt card as [markCooked].
     */
    fun showLeftoversFor(food: FoodEntity) {
        viewModelScope.launch {
            val all = foodDao.observeAll().first()
            val profile = SettingsStore.allergens.value
            val hide = SettingsStore.allergenHide.value
            // Allergen exclusion (#112): when the toggle is on the matcher must
            // not RANK a conflicting dish — filtering after ranking would let one
            // slip through when the list is shorter than its top-N.
            _leftoverSuggestions.value = LeftoverMatcher.findLeftovers(food, all)
                .filterNot {
                    AllergenDetector.shouldHide(
                        hide, profile, AllergenDetector.detect(it.ingredients),
                    )
                }
        }
    }

    /**
     * User says they cooked the current dish. Shows leftover suggestions:
     * dishes sharing ≥2 ingredients with the cooked dish.
     */
    fun markCooked() {
        _suggestion.value?.let { food ->
            showLeftoversFor(food)
            NutritionLog.logCooked(db, food, viewModelScope)
            stampCook(food.id)
        }
        roll()
    }

    // ── Cooking journal (#124) ──────────────────────────────────────
    /** Cook awaiting a photo/note; null hides the capture prompt. */
    private val _journalPending = MutableStateFlow<FoodEntity?>(null)
    val journalPending: StateFlow<FoodEntity?> = _journalPending
    /** The journal row the prompt writes into — never "the newest row". */
    private var pendingJournalId = 0L

    /**
     * Stamp a cook into the journal and arm the capture prompt.
     *
     * Called by BOTH cook paths (step-mode «پختم» and Home's markCooked) so a
     * dish logged from either place shows up in خاطرات پخت. The row is written
     * immediately with no photo/note: skipping the prompt must still leave the
     * memory behind.
     */
    fun stampCook(foodId: Long) {
        viewModelScope.launch {
            // #126: first cook looks like a favorite to a first-run user; it is.
            markWhenFirst(foodId, favorited = false)
            val id = db.journalDao().insert(
                JournalEntity(foodId = foodId, timestamp = System.currentTimeMillis()),
            )
            pendingJournalId = id
            _journalPending.value = foodDao.getById(foodId)
            // A cook breaks the idle spell: re-arm both idle tiers (#122) so
            // the NEXT idle period can nudge again.
            SettingsStore.setIdleTierHours(0.0)
        }
    }

    /** Attach the (already downscaled) photo to the pending cook. */
    fun attachJournalPhoto(uri: android.net.Uri) {
        val id = pendingJournalId
        if (id == 0L) return
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                JournalPhoto.read(getApplication(), uri)
            }
            if (bytes != null) db.journalDao().updatePhoto(id, bytes)
        }
    }

    /** Attach the one-line memory to the pending cook. */
    fun attachJournalNote(note: String) {
        val id = pendingJournalId
        if (id == 0L || note.isBlank()) return
        viewModelScope.launch { db.journalDao().updateNote(id, note.trim()) }
    }

    /** Prompt dismissed — the stamped row stays, photo/note stay empty. */
    fun dismissJournalPrompt() {
        _journalPending.value = null
        pendingJournalId = 0L
    }

    /** Dismiss the leftover suggestion card. */
    fun dismissLeftover() {
        _leftoverSuggestions.value = emptyList()
    }

    /**
     * Fire the first-success clock (#126) exactly once. Favoriting and cooking
     * both count — a fresh install does one or the other first, never both, so
     * waiting for the second would leave the celebration behind for half the
     * users. The guard lives in the store: the first writer wins.
     */
    private suspend fun markWhenFirst(foodId: Long, favorited: Boolean) {
        val celebrated = SettingsStore.firstSuccessAt.value > 0L
            || SettingsStore.sampleDone.value
        if (!celebrated) SettingsStore.markFirstSuccess()
        if (favorited) SettingsStore.setSamplePick(foodId)
    }

    private suspend fun isFavorited(foodId: Long): Boolean =
        favoriteDao.getByFoodId(foodId)?.isBlocked == false

    private fun loadHistory() {
        viewModelScope.launch {
            _historyIds.value = historyDao.recentFoodIds(15)
        }
    }
}

/** Home's continue-cooking model: the dish + where the cook left off. */
data class ActiveCook(
    val food: FoodEntity,
    val stepIndex: Int,
    val paused: Boolean,
)
