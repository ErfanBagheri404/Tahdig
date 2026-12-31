package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.components.*
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.statusBarsPadding
import com.erfanbagheri.tahdig.ui.components.DishPhotos
import com.erfanbagheri.tahdig.ui.components.TahdigDishPhoto
import com.erfanbagheri.tahdig.ui.components.TahdigOverlayButton
import com.erfanbagheri.tahdig.ui.theme.LocalSkin
import com.erfanbagheri.tahdig.ui.theme.SkinType

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.erfanbagheri.tahdig.notify.TimerScheduler
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erfanbagheri.tahdig.data.local.entity.CookSessionEntity
import com.erfanbagheri.tahdig.data.local.entity.HistoryEntity
import com.erfanbagheri.tahdig.data.prefs.SettingsStore
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.CookSessionMath
import com.erfanbagheri.tahdig.util.CookVoiceCommands
import com.erfanbagheri.tahdig.util.CookVoiceSession
import com.erfanbagheri.tahdig.util.DurationParser
import com.erfanbagheri.tahdig.util.Haptics
import com.erfanbagheri.tahdig.util.KeepAwake
import com.erfanbagheri.tahdig.util.MealTimeHelper
import com.erfanbagheri.tahdig.util.PersianText
import com.erfanbagheri.tahdig.util.ShakeDetector
import com.erfanbagheri.tahdig.util.ShakeWatcher
import com.erfanbagheri.tahdig.util.ShareCard
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.components.TahdigDialog
import com.erfanbagheri.tahdig.ui.components.TahdigSwitch
import com.erfanbagheri.tahdig.ui.components.TahdigProgressBar
import com.erfanbagheri.tahdig.ui.components.TahdigTopBar

/** Sentence-split shared by composition and the session loader — one definition, no drift. */
internal fun splitSteps(description: String): List<String> =
    description.split(Regex("[.!؟\\n]+")).map { it.trim() }.filter { it.isNotBlank() }
        .ifEmpty { listOf(description) }

/**
 * Guided cooking: one step at a time, with an inline timer when the step states a
 * duration, and the screen held awake so it does not sleep mid-recipe.
 */
@Composable
fun StepModeScreen(
    foodId: Long,
    onBack: () -> Unit,
    /** Restore an interrupted session instead of starting fresh (#93). */
    resume: Boolean = false,
    /** False while a technique overlay owns the system back button (#101). */
    backEnabled: Boolean = true,
    /** Opens a linked technique page (#101); back returns to this step. */
    onTechnique: (String) -> Unit = {},
    /** Done-state «امتیاز بده» (#98): routes to the detail screen's rating row. */
    onRate: () -> Unit = {},
    /** Done-state «پختم» (#98): feeds heatmap via history + leftover prompt. */
    onCooked: (com.erfanbagheri.tahdig.data.local.entity.FoodEntity) -> Unit = {},
) {
    val appContext = LocalContext.current.applicationContext
    val uiContext = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    // ── Hands-free voice control (#94) ─────────────────────────────
    // State + helpers declared BEFORE `food`/`steps`/navigation so the session
    // callback can reference them; the effect that starts/stops listening sits
    // AFTER `goTo` exists (forward reference is illegal in Compose).
    if (!SettingsStore.isInitialized()) SettingsStore.init(appContext)
    val voiceMasterOn by SettingsStore.voiceControl.collectAsState(initial = false)
    val voiceReadAloud by SettingsStore.voiceReadAloud.collectAsState(initial = false)
    // Shake-to-advance (#96): opt-in, gated by the sub-60s guard + re-arm.
    val shakeOn by SettingsStore.shakeAdvance.collectAsState(initial = false)
    val shakeSensitivity by SettingsStore.shakeSensitivity.collectAsState(initial = 0.5f)
    // Visual ack flash (#96): shown when a shake (or a11y action) advances.
    var shakeFlashTick by remember { mutableIntStateOf(0) }
    var shakeFlashVisible by remember { mutableStateOf(false) }
    LaunchedEffect(shakeFlashTick) {
        if (shakeFlashTick == 0) return@LaunchedEffect
        shakeFlashVisible = true
        delay(1200)
        shakeFlashVisible = false
    }

    var micGranted by remember { mutableStateOf(false) }
    var voiceEcho by remember { mutableStateOf<String?>(null) }
    // Re-trigger for the REPEAT command (same text, needs its own launch).
    var repeatTick by remember { mutableIntStateOf(0) }

    // ── Session polish (#98) ───────────────────────────────────────
    // Undo: which step to restore (-1 = nothing pending) + a nonce that
    // (re)starts the 5s snackbar — forward moves only.
    var undoStep by remember { mutableIntStateOf(-1) }
    var undoNonce by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    // Manual keep-awake override, per cook session (default off = battery rule).
    var manualKeepAwake by remember { mutableStateOf(false) }
    // Done state (#98): celebration covers the mode until a route is chosen.
    var showDone by rememberSaveable { mutableStateOf(false) }
    // Timer center overlay (#95) — sits with the other ownership flags so the
    // BackHandler and the voice session below can consult it (locals are
    // order-sensitive in a composable body).
    var showTimers by remember { mutableStateOf(false) }

    // ── Cook session state (#93) ───────────────────────────────────
    // Declared above the loader that writes them. Written on state changes only
    // (step move, pause, resume) — never per timer tick; restore math is
    // CookSessionMath's job.
    var current by remember { mutableIntStateOf(0) }
    var remaining by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    var fired by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    val sessionDao = remember(appContext) {
        com.erfanbagheri.tahdig.data.local.TahdigDatabase
            .getInstance(appContext).cookSessionDao()
    }
    // Done-state «پختم» (#98) logs a history row here — heatmap + coverage read it.
    val historyDao = remember(appContext) {
        com.erfanbagheri.tahdig.data.local.TahdigDatabase
            .getInstance(appContext).historyDao()
    }
    val scope = rememberCoroutineScope()

    var food by remember {
        mutableStateOf<com.erfanbagheri.tahdig.data.local.entity.FoodEntity?>(null)
    }
    LaunchedEffect(foodId) {
        val db = com.erfanbagheri.tahdig.data.local.TahdigDatabase.getInstance(appContext)
        val f = db.foodDao().getById(foodId)
        // Read the session BEFORE exposing `food` — once food lands, the UI may
        // persist a fresh row, and a late read would restore that instead (#93).
        val sess = if (resume) db.cookSessionDao().get(foodId) else null
        food = f
        val list = splitSteps(f?.description ?: "")
        val target = sess?.let { CookSessionMath.restoreStep(it.stepIndex, list.size) } ?: 0
        val dur = list.getOrNull(target)?.let { DurationParser.first(it) }
        if (sess != null) {
            remaining = if (dur == null) 0L else CookSessionMath.restoreRemaining(
                sess.remainingMs, sess.updatedAt, System.currentTimeMillis(), sess.paused,
            )
            running = dur != null && !sess.paused && remaining > 0
        } else {
            remaining = dur?.seconds ?: 0L
            running = false
        }
        fired = false
        current = target
        // Normalize updatedAt so the next restore measures from now, not history.
        sessionDao.save(
            CookSessionEntity(
                foodId = foodId, stepIndex = target, remainingMs = remaining,
                paused = !running, updatedAt = System.currentTimeMillis(),
            )
        )
    }

    val description = food?.description ?: ""
    val foodName = food?.name ?: ""

    // ── Read-only mise-en-place overview (#99) ─────────────────────
    // Cook mode shows prep state but can't toggle it — a mid-cook tap must never
    // uncheck something the user already verified.
    var showMise by remember { mutableStateOf(false) }
    val miseCheckedList by remember(foodId) {
        com.erfanbagheri.tahdig.data.local.TahdigDatabase
            .getInstance(appContext).milestoneCheckDao().observeHashes(foodId)
    }.collectAsState(initial = emptyList())
    val miseChecked = miseCheckedList.toSet()
    val miseRows = remember(food) {
        com.erfanbagheri.tahdig.util.MisePlace.rowsOf(food?.ingredients ?: "")
            .map { com.erfanbagheri.tahdig.util.MisePlace.rowsFor(listOf(it), 1.0).first() }
    }

    // ── Equipment (#100): count in the top bar, full list in an overlay ──
    var showTools by remember { mutableStateOf(false) }
    val tools = remember(food) {
        com.erfanbagheri.tahdig.util.EquipmentInferrer.forDish(
            food?.equipment ?: "", food?.description ?: "", food?.ingredients ?: "",
        )
    }
    // Session-scoped readiness, cleared when the cook session ends (screen leaves).
    var readyTools by remember(foodId) { mutableStateOf(emptySet<String>()) }

    val steps = remember(description) { splitSteps(description) }

    // ── Session navigation (#93) ───────────────────────────────────
    // durationOf/goTo own every step move (buttons, swipe, system-back) so the
    // timer reset and the persist happen in exactly one place.

    fun durationOf(index: Int) = steps.getOrNull(index)?.let { DurationParser.first(it) }

    fun persistSession() {
        scope.launch {
            sessionDao.save(
                CookSessionEntity(
                    foodId = foodId,
                    stepIndex = current,
                    remainingMs = remaining,
                    paused = !running,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    /** One navigation path for buttons, swipe and system-back: timer resets per step. */
    fun goTo(target: Int) {
        if (target == current || target !in steps.indices) return
        Haptics.tap(view)
        // Undo window (#98): every forward move arms a 5s restore of the step
        // we just left — goTo gives that step a full timer again (AC).
        if (target > current) {
            undoStep = current
            undoNonce++
        }
        current = target
        remaining = durationOf(target)?.seconds ?: 0L
        running = false
        fired = false
        persistSession()
    }

    val goBackInMode = {
        if (current > 0) goTo(current - 1) else showExitConfirm = true
    }

    /** Done state (#98): celebration overlay, session cleared so no resume offer. */
    fun enterDone() {
        if (showDone) return
        // Same haptic pair as the timer firing — this IS a "time's up" moment.
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        Haptics.confirm(view)
        showDone = true
        scope.launch { sessionDao.clear(foodId) }
    }

    /** Done-state «پختم» (#98): history row → heatmap/coverage, leftovers on Home. */
    fun cookIt() {
        val f = food ?: return
        Haptics.confirm(view)
        scope.launch {
            historyDao.insert(
                HistoryEntity(
                    foodId = f.id,
                    timestamp = System.currentTimeMillis(),
                    mealTime = MealTimeHelper.currentBucket(),
                )
            )
        }
        // Second stamp of the same event (#110): the nutrition log. Same food,
        // same moment, different consumer — never a separate user action.
        com.erfanbagheri.tahdig.util.NutritionLog.logCooked(
            db = com.erfanbagheri.tahdig.data.local.TahdigDatabase.getInstance(appContext),
            food = f,
            scope = scope,
        )
        onCooked(f)
    }

    // ── Shake-to-advance (#96) ──────────────────────────────────────
    // `shakeOn`/`shakeSensitivity`/`shakeFlashTick` are declared up top (they
    // have no forward refs); this block sits after goTo/enterDone so it may
    // call them. The sensor gate + sub-60s guard live in the watcher callback.
    fun advanceFromHandsFree() {
        if (showDone) return
        Haptics.tap(view)
        shakeFlashTick++
        // Same path as the nav button — persist + undo arm come along (#96).
        if (current >= steps.lastIndex) enterDone() else goTo(current + 1)
    }

    val shakeWatcher = remember(appContext) {
        ShakeWatcher(appContext) {
            if (ShakeDetector.canAdvance(remaining, running)) {
                advanceFromHandsFree()
            }
        }
    }
    DisposableEffect(shakeWatcher, shakeOn, shakeSensitivity) {
        shakeWatcher.enabled = shakeOn && !showDone
        shakeWatcher.threshold = ShakeDetector.thresholdFor(shakeSensitivity)
        if (shakeOn && shakeWatcher.available) shakeWatcher.start()
        onDispose { shakeWatcher.stop() }
    }

    // ── Per-step timer ──────────────────────────────────────────────
    // A timer belongs to the step it was found in, so everything resets on step change.
    val stepDuration = remember(current, steps) {
        steps.getOrNull(current)?.let { DurationParser.first(it) }
    }
    // Per-step cues (#97): read from this step's own text every step change.
    val stepText = remember(current, steps) { steps.getOrElse(current) { "" } }
    val stepHeat = remember(stepText) { com.erfanbagheri.tahdig.util.HeatTagger.levelOf(stepText) }
    val stepCues = remember(stepText) { com.erfanbagheri.tahdig.util.DonenessCues.of(stepText) }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    // ── Keep-screen-on (#98) ────────────────────────────────────────
    // Replaces the old hold-the-screen-awake-for-the-whole-mode flag: awake only
    // while a LONG step's timer actually runs, or while the session override is on.
    val keepAwake = KeepAwake.shouldKeepAwake(stepDuration?.seconds, running, manualKeepAwake)
    DisposableEffect(view, keepAwake) {
        val window = view.context.findActivity()?.window
        if (keepAwake) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    // System/back-button inside the mode: previous step, exit confirm on step 1,
    // plain exit once the done overlay owns the screen (#98).
    // Gated so a technique overlay sitting on top owns back while it is open.
    BackHandler(enabled = backEnabled) {
        // Overlay ownership order: timer center, then done, then the step.
        when {
            showTimers -> showTimers = false
            showDone -> onBack()
            else -> goBackInMode()
        }
    }

    // ── Undo window (#98) ───────────────────────────────────────────
    // 5s Farsi snackbar after a forward move; the action restores the step we
    // left. Auto-dismiss is manual — Compose's duration enum has no 5s member.
    LaunchedEffect(undoNonce) {
        val restore = undoStep
        if (restore < 0) return@LaunchedEffect
        launch {
            val res = snackbarHostState.showSnackbar(
                message = "رفتی مرحلهٔ بعد",
                actionLabel = "بازگردانی مرحله",
                withDismissAction = false,
                duration = SnackbarDuration.Indefinite,
            )
            if (res == SnackbarResult.ActionPerformed) {
                undoStep = -1
                goTo(restore)
            }
        }
        delay(5000)
        snackbarHostState.currentSnackbarData?.dismiss()
    }

    // ── Voice control wiring (#94) ──────────────────────────────────
    // Streaming recognition needs the runtime mic grant (unlike the one-shot
    // VoiceInput dictation). Asked on toggle-on; a refusal leaves the toggle off.
    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        micGranted = granted
        // Grant lands → turn the master on; a refusal leaves it off.
        if (granted) SettingsStore.setVoiceControl(true)
    }
    LaunchedEffect(Unit) {
        micGranted = androidx.core.content.ContextCompat.checkSelfPermission(
            appContext, android.Manifest.permission.RECORD_AUDIO,
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    // One session for the screen's lifetime; released whenever the toggle is off
    // or the mode leaves, so no mic is held (AC).
    val voiceSession = remember(appContext) {
        CookVoiceSession(appContext) { transcript ->
            // Done (#98) and timer (#95) overlays own the screen: no commands
            // behind them — «بعدی» must not move a step the user cannot see.
            if (showDone || showTimers) return@CookVoiceSession
            val cmd = CookVoiceCommands.match(transcript)
            voiceEcho = cmd?.let { CookVoiceCommands.echoOf(it) } ?: CookVoiceCommands.UNKNOWN_ECHO
            Haptics.tap(view)
            when (cmd) {
                CookVoiceCommands.Command.NEXT -> goTo(current + 1)
                // At step 1 «قبلی» only echoes — a hands-free confirm dialog
                // would need the wet hands we are trying to spare.
                CookVoiceCommands.Command.PREVIOUS -> if (current > 0) goTo(current - 1)
                CookVoiceCommands.Command.REPEAT -> repeatTick++
                CookVoiceCommands.Command.TIMER -> {
                    if (stepDuration != null) { running = !running; persistSession() }
                }
                CookVoiceCommands.Command.STOP -> { running = false; persistSession() }
                // Finished cooking → celebration (#98), which clears the session.
                CookVoiceCommands.Command.DONE -> enterDone()
                null -> Unit
            }
        }
    }

    DisposableEffect(voiceSession) {
        onDispose { voiceSession.release() }
    }

    LaunchedEffect(voiceMasterOn, micGranted) {
        if (voiceMasterOn && micGranted) voiceSession.start()
        else voiceSession.release()
    }

    // Read-aloud (#94): fa-IR TTS, gated on its own switch. Null-safe init — a
    // `remember` initializer cannot reference the variable it assigns.
    var tts by remember { mutableStateOf<android.speech.tts.TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    DisposableEffect(appContext) {
        val engine = android.speech.tts.TextToSpeech(appContext) { status ->
            ttsReady = status == android.speech.tts.TextToSpeech.SUCCESS
        }
        engine.language = Locale("fa", "IR")
        tts = engine
        onDispose { engine.stop(); engine.shutdown() }
    }
    // Speak each new step once (and «تکرار» re-fires it), only while the switch is on.
    LaunchedEffect(stepText, voiceReadAloud, ttsReady, repeatTick) {
        if (!voiceReadAloud || !ttsReady || stepText.isBlank()) return@LaunchedEffect
        tts?.speak(stepText, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "tahdig-step")
    }

    // Transient echo of the last recognized command — big, fades on its own.
    LaunchedEffect(voiceEcho) {
        if (voiceEcho != null) { delay(1400); voiceEcho = null }
    }

    LaunchedEffect(running, current) {
        if (!running) {
            // Pause / step-move disarms the mirror alarm (#95).
            TimerScheduler.cancel(appContext, TimerScheduler.STEP_ID)
            return@LaunchedEffect
        }
        // Arm the step mirror so the notification still fires if the process
        // dies mid-step (#95 — this issue owns the mechanism for step timers too).
        TimerScheduler.scheduleStep(appContext, System.currentTimeMillis() + remaining * 1000L)
        while (isActive && running) {
            delay(1000)
            if (remaining <= 1L) {
                remaining = 0L
                running = false
                fired = true
                // Completed in-app — cancel so the receiver cannot double-fire.
                TimerScheduler.cancel(appContext, TimerScheduler.STEP_ID)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                Haptics.confirm(view)
            } else {
                remaining -= 1L
            }
        }
    }

    val skin = LocalSkin.current
    // Cook mode is always a dimmed, lamp-lit room: deep espresso ground, cream
    // type, one saffron highlight. In night mode the ground goes a shade darker.
    val cookBg = if (skin.night) Color(0xFF0A0805) else Color(0xFF1A140C)
    val cookInk = Color(0xFFF8F0DF)
    val cookInk2 = Color(0xFFBFB098)
    val cookCard = if (skin.night) Color(0xFF1B1610) else Color(0xFF2A2117)
    val cookHair = Color(0x24FFFFFF)
    val cookAccent = Color(0xFFF3B54A)
    val onCookAccent = Color(0xFF221803)

    Box(Modifier.fillMaxSize().background(cookBg)) {
        Column(Modifier.fillMaxSize()) {
            // ── Dimmed photo header with floating controls ────────────
            Box(Modifier.fillMaxWidth().height(196.dp)) {
                food?.let { f ->
                    // Only a real photo earns the dimmed header; without one the
                    // fallback plate just muddies the lamp-lit ground.
                    if (DishPhotos.hasPhoto(f.id) || !f.imageUrl.isNullOrBlank()) {
                    TahdigDishPhoto(
                        foodId = f.id,
                        imageUrl = f.imageUrl,
                        categoryId = f.categoryId,
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 0.dp,
                        contentDescription = null,
                    )
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to cookBg.copy(alpha = 0.66f),
                                0.45f to cookBg.copy(alpha = 0.58f),
                                1f to cookBg,
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TahdigOverlayButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        onClick = { goBackInMode() },
                        tint = cookInk,
                        background = Color(0x33000000),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = foodName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = SkinType.subhead,
                            color = cookInk,
                        )
                        Text(text = "حالت پخت", style = SkinType.kicker, color = cookAccent)
                    }
                    if (tools.isNotEmpty()) {
                        Text(
                            text = com.erfanbagheri.tahdig.ui.components.equipmentCountLabel(
                                readyTools.size, tools.size,
                            ),
                            style = SkinType.kicker,
                            color = cookInk,
                            modifier = Modifier
                                .clip(RoundedCornerShape(Radius.pill))
                                .background(Color(0x33FFFFFF))
                                .clickable { showTools = !showTools }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    // Timer center entry (#95): named countdowns for the other pots.
                    TahdigOverlayButton(
                        icon = Icons.Default.Timer,
                        contentDescription = "تایمرها",
                        onClick = { showTimers = true },
                        tint = cookAccent,
                        background = Color(0x33000000),
                    )
                    Spacer(Modifier.width(8.dp))
                    // Keep-awake override (#98): session-scoped toggle, icon-only in the
                    // header so the recipe title keeps its room; glows when armed.
                    TahdigOverlayButton(
                        icon = Icons.Default.WbSunny,
                        contentDescription = if (manualKeepAwake) "صفحه روشن بماند — روشن" else "صفحه روشن بماند",
                        onClick = {
                            Haptics.tap(view)
                            manualKeepAwake = !manualKeepAwake
                        },
                        tint = if (manualKeepAwake) onCookAccent else cookInk,
                        background = if (manualKeepAwake) cookAccent else Color(0x33000000),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 22.dp, end = 22.dp, bottom = 18.dp),
            ) {
                // Persistent hairline strip (#95): every running timer stays visible.
                TimerStrip(onOpen = { showTimers = true })

                // Tools overlay: same chips as the detail screen, session-scoped toggles.
                if (showTools && tools.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    com.erfanbagheri.tahdig.ui.components.EquipmentRow(
                        labels = tools,
                        readyLabels = readyTools,
                        onToggle = { label ->
                            readyTools = if (label in readyTools) readyTools - label
                            else readyTools + label
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Read-only mise-en-place overview (#99): shows prep state, never toggles it.
                if (miseRows.isNotEmpty()) {
                    TahdigTextAction(onClick = { showMise = !showMise }) {
                        Text(
                            text = if (showMise) "بستن مواد لازم"
                            else "مواد لازم · " + com.erfanbagheri.tahdig.ui.components.miseCounter(
                                miseRows.count { it.hash in miseChecked }, miseRows.size,
                            ),
                            fontFamily = YekanBakh,
                        )
                    }
                    if (showMise) {
                        com.erfanbagheri.tahdig.ui.components.MiseChecklist(
                            rows = miseRows,
                            checkedHashes = miseChecked,
                            onToggle = null,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Slim saffron progress rail.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(cookHair),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(if (steps.isEmpty()) 0f else (current + 1f) / steps.size)
                            .height(4.dp)
                            .clip(RoundedCornerShape(Radius.pill))
                            .background(cookAccent),
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "مرحله ${PersianText.toPersianDigits(current + 1)} از " +
                        PersianText.toPersianDigits(steps.size),
                    style = SkinType.kicker,
                    color = cookAccent,
                )
                Spacer(Modifier.height(8.dp))

                // The step itself — the one bright thing on the page.
                Text(
                    text = steps.getOrElse(current) { "" },
                    style = SkinType.headline.copy(fontSize = 25.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold),
                    fontFamily = YekanBakh,
                    textAlign = TextAlign.Start,
                    color = cookInk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        // A11y (#96): TalkBack «مرحله بعد/قبلی» reach the exact same
                        // path as the nav buttons; the step counter is a live region
                        // so advances are announced.
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                            customActions = listOf(
                                CustomAccessibilityAction("مرحله بعد") {
                                    advanceFromHandsFree(); true
                                },
                                CustomAccessibilityAction("مرحله قبلی") {
                                    goBackInMode(); true
                                },
                            )
                        }
                        // Horizontal swipe turns pages (#93). Direction comes from
                        // CookSessionMath.stepForSwipe, so RTL advances on dx > 0.
                        .pointerInput(steps) {
                            var total = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { total = 0f },
                                onHorizontalDrag = { _, dx -> total += dx },
                                onDragEnd = {
                                    goTo(CookSessionMath.stepForSwipe(total, isRtl, current, steps.lastIndex))
                                    total = 0f
                                },
                                onDragCancel = { total = 0f },
                            )
                        },
                )

                // Technique deep-links (#101): linked terms of THIS step as tappable chips.
                // Back from the technique returns to this exact step because `current`
                // lives in this screen's state, which stays on the back stack.
                val stepTechIds = remember(current, steps) {
                    com.erfanbagheri.tahdig.util.TechniqueLinker
                        .linkify(steps.getOrElse(current) { "" }, com.erfanbagheri.tahdig.util.TechniqueRegistry.all())
                        .mapNotNull { it.techniqueId }
                        .distinct()
                }
                if (stepTechIds.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        stepTechIds.forEach { id ->
                            val tech = com.erfanbagheri.tahdig.util.TechniqueRegistry.byId(id)
                            if (tech != null) {
                                Text(
                                    text = tech.name,
                                    style = SkinType.kicker,
                                    color = cookAccent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(Radius.pill))
                                        .background(Color(0x1FF3B54A))
                                        .clickable { onTechnique(tech.id) }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }

                // Inline timer — only when this step actually states a duration
                if (stepDuration != null) {
                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radius.lg))
                            .background(cookCard)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = cookAccent,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (fired) "زمان تمام شد!" else "زمان این مرحله: ${stepDuration.raw}",
                                style = SkinType.meta,
                                color = cookInk2,
                            )
                            // Heat glyph beside the timer (#97).
                            if (stepHeat != null) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = com.erfanbagheri.tahdig.util.HeatTagger
                                        .glyph(stepHeat) + " " + stepHeat.label,
                                    style = SkinType.meta,
                                    color = cookInk2,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = DurationParser.mmss(remaining),
                                style = SkinType.headline.copy(fontSize = 34.sp, lineHeight = 40.sp),
                                fontFamily = YekanBakh,
                                fontWeight = FontWeight.Bold,
                                color = if (fired) cookAccent else cookInk,
                            )
                            Spacer(Modifier.weight(1f))
                            CookButton(
                                label = if (running) "توقف" else "شروع",
                                onClick = {
                                    Haptics.tap(view)
                                    running = !running
                                    // Pause/resume is a state change → persist (#93).
                                    persistSession()
                                },
                                enabled = remaining > 0L,
                                filled = true,
                                modifier = Modifier.height(46.dp),
                            )
                            CookButton(
                                label = "از نو",
                                onClick = {
                                    remaining = stepDuration.seconds
                                    running = false
                                    fired = false
                                    persistSession()
                                },
                                filled = false,
                                modifier = Modifier.height(46.dp),
                            )
                        }
                    }
                }

                // ── Doneness cues (#97) ────────────────────────────────────────
                // Persistently in step view AND under the countdown: same slot, so the
                // final-minute appearance can never cause a layout jump — only the
                // color changes when ≤60s remain.
                if (stepCues.isNotEmpty()) {
                    val cuesHot = stepDuration != null && (running || fired) && remaining <= 60L
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        stepCues.forEach { cue ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            ) {
                                Text(
                                    text = "□",
                                    style = SkinType.meta,
                                    color = if (cuesHot) cookAccent else cookHair,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = cue,
                                    style = SkinType.meta,
                                    color = if (cuesHot) cookAccent else cookInk2,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CookButton(
                        label = if (current >= steps.lastIndex) "پایان پخت" else "مرحله بعد",
                        icon = if (current >= steps.lastIndex) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = {
                            // Last step finishes (#98) instead of a dead disabled button.
                            if (current >= steps.lastIndex) enterDone() else goTo(current + 1)
                        },
                        filled = true,
                        modifier = Modifier.weight(1f).height(54.dp),
                    )
                    CookButton(
                        label = "مرحله قبل",
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = { goTo(current - 1) },
                        enabled = current > 0,
                        filled = false,
                        modifier = Modifier.height(54.dp),
                    )
                }

                // Exit confirm (#93): only reachable on step 1 — mid-recipe back is
                // just "previous step", so no confirm there.
                if (showExitConfirm) {
                    TahdigDialog(
                        onDismissRequest = { showExitConfirm = false },
                        title = { Text("خروج از حالت پخت؟", fontFamily = YekanBakh) },
                        confirmButton = {
                            TahdigTextAction(onClick = {
                                showExitConfirm = false
                                // Normal exit clears the session; force-stop can't
                                // run this, so «ادامه بده» survives exactly the
                                // interrupted case (#93).
                                scope.launch { sessionDao.clear(foodId) }
                                onBack()
                            }) {
                                Text("خروج", fontFamily = YekanBakh)
                            }
                        },
                        dismissButton = {
                            TahdigTextAction(onClick = { showExitConfirm = false }) {
                                Text("ادامه", fontFamily = YekanBakh)
                            }
                        },
                    )
                }

                // Voice control row + command echo (#94).
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = "کنترل صوتی",
                        style = SkinType.kicker,
                        color = cookInk2,
                    )
                    Spacer(Modifier.width(6.dp))
                    TahdigSwitch(
                        checked = voiceMasterOn,
                        onCheckedChange = { on ->
                            if (on && !micGranted) {
                                micLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                            } else {
                                SettingsStore.setVoiceControl(on)
                            }
                        },
                    )
                }

                voiceEcho?.let { echo ->
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(Radius.md))
                            .background(cookCard)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = echo,
                            style = SkinType.subhead,
                            color = cookInk,
                        )
                    }
                }
            }
        }

        // Timer center (#95): covers the mode while open, back to the step after.
        if (showTimers) {
            TimerCenterOverlay(
                onClose = { showTimers = false },
                // AC default: the current step's own duration text (editable).
                defaultName = steps.getOrNull(current) ?: "",
            )
        }

        // Done state (#98): covers the whole mode until a route is chosen.
        if (showDone) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(cookBg),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "نوش جان!",
                        style = SkinType.display,
                        color = cookAccent,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = foodName,
                        style = SkinType.subhead,
                        color = cookInk2,
                    )
                    Spacer(Modifier.height(36.dp))
                    // «پختم» closes the screen — it is the completion verb and
                    // takes the single filled slot; «امتیاز بده» steps down one
                    // emphasis level instead of fighting for the same one.
                    CookButton(
                        label = "پختم",
                        onClick = { cookIt() },
                        filled = true,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    CookButton(
                        label = "امتیاز بده",
                        onClick = { Haptics.tap(view); onRate() },
                        filled = false,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "اشتراک‌گذاری",
                        style = SkinType.kicker,
                        color = cookInk2,
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.pill))
                            .clickable {
                                Haptics.tap(view)
                                food?.let { ShareCard.share(uiContext, it) }
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }

        // Shake ack flash (#96): centered chip, no layout shift, brief.
        if (shakeFlashVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(cookAccent)
                    .padding(horizontal = 26.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "مرحله بعد",
                    style = SkinType.subhead,
                    color = onCookAccent,
                )
            }
        }

        // Undo snackbar (#98): bottom of the Box, overlays whatever is behind.
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
        )
    }
}

/** Cook-mode pill button: saffron fill for the one forward action, ghost for the rest. */
@Composable
private fun CookButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = true,
    enabled: Boolean = true,
) {
    val bg = when {
        !enabled -> Color(0x1FFFFFFF)
        filled -> Color(0xFFF3B54A)
        else -> Color(0x1FFFFFFF)
    }
    val fg = when {
        !enabled -> Color(0x66FFFFFF)
        filled -> Color(0xFF221803)
        else -> Color(0xFFF8F0DF)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(bg)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = label, style = SkinType.button, color = fg)
    }
}


/** Unwrap a ContextWrapper chain to reach the hosting Activity (null in previews). */
private fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

