package com.erfanbagheri.tahdig.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.CalendarExport
import com.erfanbagheri.tahdig.data.local.entity.FoodEntity
import com.erfanbagheri.tahdig.data.local.entity.MealPlanEntity
import com.erfanbagheri.tahdig.ui.components.TahdigCard
import com.erfanbagheri.tahdig.ui.components.TahdigSheet
import com.erfanbagheri.tahdig.ui.components.TahdigSwitch
import com.erfanbagheri.tahdig.ui.components.TahdigTopBar
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.ui.viewmodel.MealPlanViewModel
import com.erfanbagheri.tahdig.util.JalaliDate
import com.erfanbagheri.tahdig.util.NutritionEstimate
import com.erfanbagheri.tahdig.util.PersianText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import com.erfanbagheri.tahdig.ui.components.*

private val DAY_NAMES = listOf(
    "شنبه", "یکشنبه", "دوشنبه", "سه\u200cشنبه", "چهارشنبه", "پنجشنبه", "جمعه",
)
private val JALALI_MONTHS = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
)

/** ponytail: FoodEntity has no kcal column; reuse the dish estimator for the weekly summary. */
private fun FoodEntity.planKcal(): Int = NutritionEstimate.estimate(name, tags).calories

private fun jalaliLabel(day: LocalDate): String {
    val j = JalaliDate.toJalali(day)
    return PersianText.toPersianDigits(j.day.toDouble()) + " " + JALALI_MONTHS[j.month - 1] +
        " " + PersianText.toPersianDigits(j.year.toDouble())
}

private fun exportMessage(message: String, context: android.content.Context) {
    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
}

/**
 * Weekly plan: seven days × three meals in one horizontally scrolling table.
 * Tap a cell to pick a dish, long-press to clear it. The old per-day tab flow
 * lost the week at a glance — all 21 cells now live on one surface.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MealPlanScreen(
    viewModel: MealPlanViewModel,
    onFoodClick: (Long) -> Unit = {},
    onAddPlanToShopping: () -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val weekStartEpoch by viewModel.weekStart.collectAsState()
    val weekStart = LocalDate.ofEpochDay(weekStartEpoch)
    val plan by viewModel.observeWeek(weekStartEpoch).collectAsState()
    val allRows by viewModel.week.collectAsState()
    val foods by viewModel.foods.collectAsState()
    val lastAction by viewModel.lastAction.collectAsState()
    val meals = MealPlanViewModel.MEALS
    var pickerSlot by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var autoFill by remember { mutableStateOf(false) }

    suspend fun runExport(rows: List<MealPlanEntity>) {
        val foodMap = foods.associateBy { it.id }
        val items = rows.mapNotNull { row ->
            foodMap[row.foodId]?.let { CalendarExport.Item(row.dayIndex, row.mealSlot, it.name) }
        }
        if (items.isEmpty()) {
            exportMessage("اول برای چند وعده غذا انتخاب کن.", context)
            return
        }
        val outcome = withContext(Dispatchers.IO) { CalendarExport.exportWeek(context, items) }
        exportMessage(
            when (outcome) {
                is CalendarExport.Outcome.Done ->
                    PersianText.toPersianDigits(outcome.written.toDouble()) + " وعده در تقویم ثبت شد"
                CalendarExport.Outcome.NoPermission ->
                    "اجازهٔ تقویم داده نشد — از تنظیمات گوشی می‌توانی بدهی."
                is CalendarExport.Outcome.Failed -> outcome.reason
            },
            context,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted ->
        if (granted.values.any { it }) scope.launch { runExport(allRows) }
        else exportMessage(
            "برای نوشتن در تقویم باید اجازهٔ دسترسی بدهی — از تنظیمات گوشی می‌شود دوباره پرسید.",
            context,
        )
    }
    fun requestExport() {
        if (CalendarExport.hasPermission(context)) scope.launch { runExport(allRows) }
        else permissionLauncher.launch(
            arrayOf(android.Manifest.permission.READ_CALENDAR, android.Manifest.permission.WRITE_CALENDAR),
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TahdigTopBar(
                title = { Text("برنامهٔ غذایی هفتگی", fontFamily = YekanBakh) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
            )
        },
        floatingActionButton = {
            TahdigTextAction(onClick = onAddPlanToShopping, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("افزودن به لیست خرید", fontFamily = YekanBakh)
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row {
                    IconButton(onClick = { viewModel.stepWeek(-1) }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "هفتهٔ قبل")
                    }
                    IconButton(onClick = { viewModel.stepWeek(1) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "هفتهٔ بعد")
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "هفتهٔ جاری",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = YekanBakh,
                        color = scheme.onSurface,
                    )
                    Text(
                        jalaliLabel(weekStart) + " – " + jalaliLabel(weekStart.plusDays(6)),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = YekanBakh,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            // Auto-fill fills only EMPTY cells, reusing the existing repeat-last-week edit.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceContainerLow, RoundedCornerShape(Radius.md))
                    .border(1.dp, scheme.outlineVariant, RoundedCornerShape(Radius.md))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "تکمیل خودکار",
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = YekanBakh,
                    color = scheme.onSurface,
                )
                TahdigSwitch(
                    checked = autoFill,
                    onCheckedChange = { on ->
                        autoFill = on
                        if (on) viewModel.repeatLastWeek()
                    },
                )
            }
            Spacer(Modifier.height(10.dp))

            // Weekly summary derived from live cells — every swap updates it.
            val foodById = foods.associateBy { it.id }
            val filled = plan.count { foodById.containsKey(it.foodId) }
            val kcal = plan.sumOf { row -> foodById[row.foodId]?.planKcal() ?: 0 }
            val unique = plan.map { it.foodId }.distinct().count { foodById.containsKey(it) }
            val avg = if (filled == 0) 0 else kcal / filled
            TahdigCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        "خلاصهٔ هفته",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = YekanBakh,
                        color = scheme.onSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        SummaryStat("کالری در وعده", PersianText.toPersianDigits(avg.toDouble()))
                        SummaryStat("مجموع کالری", PersianText.toPersianDigits(kcal.toDouble()))
                        SummaryStat("غذاهای مختلف", PersianText.toPersianDigits(unique.toDouble()))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // One horizontal-scroll container keeps the four label/cell rows aligned.
            val cellWidth = 104.dp
            val labelWidth = 72.dp
            Column(Modifier.horizontalScroll(rememberScrollState())) {
                Row {
                    Box(Modifier.width(labelWidth).height(36.dp))
                    DAY_NAMES.forEachIndexed { index, name ->
                        val isToday = weekStart.plusDays(index.toLong()) == LocalDate.now()
                        Box(
                            modifier = Modifier
                                .width(cellWidth)
                                .height(36.dp)
                                .padding(horizontal = 2.dp)
                                .background(
                                    if (isToday) scheme.primaryContainer else Color.Transparent,
                                    RoundedCornerShape(Radius.sm),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                name,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = YekanBakh,
                                color = if (isToday) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                meals.forEach { meal ->
                    Row(Modifier.height(IntrinsicSize.Min)) {
                        Box(
                            modifier = Modifier
                                .width(labelWidth)
                                .heightIn(min = 82.dp)
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                meal,
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = YekanBakh,
                                color = scheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                        DAY_NAMES.forEachIndexed { day, _ ->
                            val row = plan.firstOrNull { it.dayIndex == day && it.mealSlot == meal }
                            val food = row?.let { foodById[it.foodId] }
                            MealCell(
                                food = food,
                                isToday = weekStart.plusDays(day.toLong()) == LocalDate.now(),
                                width = cellWidth,
                                onClick = { pickerSlot = day to meal },
                                onClear = { viewModel.clearFood(day, meal) },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "برای جایگزینی، روی خانه بزنید. برای پاک کردن، انگشتتان را روی خانه نگه دارید.",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = YekanBakh,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TahdigTextAction(onClick = { viewModel.repeatLastWeek() }) {
                    Text("تکرار هفتهٔ قبل", fontFamily = YekanBakh)
                }
                TahdigTextAction(onClick = { requestExport() }) {
                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("افزودن به تقویم", fontFamily = YekanBakh)
                }
            }
            lastAction?.let {
                Spacer(Modifier.height(6.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = YekanBakh,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(80.dp))
        }
    }

    pickerSlot?.let { (day, meal) ->
        TahdigFoodPicker(
            foods = foods,
            title = "انتخاب غذا — " + DAY_NAMES[day] + "، " + meal,
            onDismiss = { pickerSlot = null },
            onPick = { food ->
                viewModel.assignFood(day, meal, food.id)
                pickerSlot = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TahdigFoodPicker(
    foods: List<FoodEntity>,
    title: String,
    onDismiss: () -> Unit,
    onPick: (FoodEntity) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    TahdigSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxSize().padding(bottom = 24.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = YekanBakh,
                color = scheme.onSurface,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                textAlign = TextAlign.Center,
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                foods.forEach { food ->
                    Text(
                        food.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = YekanBakh,
                        color = scheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(food) }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    val scheme = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = YekanBakh,
            color = scheme.primary,
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = YekanBakh,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MealCell(
    food: FoodEntity?,
    isToday: Boolean,
    width: Dp,
    onClick: () -> Unit,
    onClear: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(Radius.sm)
    Box(
        modifier = Modifier
            .width(width)
            .heightIn(min = 82.dp)
            .padding(2.dp)
            .border(
                width = if (isToday) 2.dp else 1.dp,
                color = if (isToday) scheme.primary else scheme.outlineVariant,
                shape = shape,
            )
            .background(scheme.surfaceContainerLow, shape)
            .combinedClickable(onClick = onClick, onLongClick = onClear)
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = food?.name ?: "معده خالی",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = YekanBakh,
                color = if (food == null) scheme.onSurfaceVariant else scheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (food != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    PersianText.toPersianDigits(food.planKcal().toDouble()) + " کالری",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = YekanBakh,
                    color = scheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
