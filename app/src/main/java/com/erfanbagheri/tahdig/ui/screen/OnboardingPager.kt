package com.erfanbagheri.tahdig.ui.screen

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.data.local.entity.FoodEntity
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.FirstRun
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.erfanbagheri.tahdig.ui.theme.ShimmerBox
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import com.erfanbagheri.tahdig.ui.components.DishPhoto
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.components.*

private data class Page(val title: String, val body: String)

private val pages = listOf(
    Page("به طاق دیگ خوش آمدید!", "غذای امروزت رو با یک کلیک پیدا کن"),
    Page("امتیاز بده", "غذاها رو امتیازدهی کن تا هر بار بهترین انتخاب رو ببینی"),
    Page("لیست خرید", "مواد لازم هر غذا رو مستقیم به لیست خریدت اضافه کن"),
)

/**
 * Page count. Kept separate from [pages] because the final page is not a
 * brochure page any more (#126): it hands off into a real action.
 */
private const val BROCHURE_PAGES = 3

/**
 * Total onboarding stops: brochure pages, then the #92 taste picker, then the
 * #126 first-dish handoff. The picker sits last-but-one because it is the
 * first input the app asks for — asking before explaining the app would be a
 * wall of chips with no context.
 */
private const val TASTE_PICKER_PAGE = BROCHURE_PAGES
private const val TOTAL_PAGES = BROCHURE_PAGES + 2

/**
 * Last stop of onboarding (#126) — «اولین غذات رو انتخاب کن».
 *
 * The old last page was a dead end: «شروع!» dismissed into an empty app and
 * the user had to find the first dish themselves. This one loads a seeded
 * sample dish straight from Room and opens it, so onboarding ends in a real
 * dish on screen. [FirstRun.samplePick] is deterministic, so the row does not
 * flicker and «یه نمونه دیگه» is a stable rotation instead of a lottery.
 */
@Composable
private fun FirstDishHandoff(
    onPick: (Long) -> Unit,
    onSkip: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var dish by remember { mutableStateOf<FoodEntity?>(null) }
    var variation by remember { mutableIntStateOf(0) }
    LaunchedEffect(variation) {
        val dao = TahdigDatabase.getInstance(context).foodDao()
        dish = withContext(Dispatchers.IO) { dao.getById(FirstRun.samplePick(variation)) }
            // A sample id that no longer exists must not break onboarding —
            // fall through to the plain pick and let the app pick for itself.
            ?: withContext(Dispatchers.IO) { dao.byIndex(variation) }
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "اولین غذات رو انتخاب کن",
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = YekanBakh,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "یه نمونه — هر وقت خواستی می‌تونی عوضش کنی",
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = YekanBakh,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        val current = dish
        if (current != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.md))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(Radius.md),
            ) {
                Column {
                    DishPhoto(
                        imageUrl = current.imageUrl,
                        categoryId = current.categoryId,
                        modifier = Modifier.fillMaxWidth(),
                        height = 160.dp,
                        cornerRadius = Radius.sm,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "نمونه",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = YekanBakh,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = current.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = YekanBakh,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            TahdigPrimaryAction(onClick = { onPick(current.id) }, modifier = Modifier.fillMaxWidth()) {
                Text("همین رو باز کن", style = MaterialTheme.typography.titleMedium, fontFamily = YekanBakh)
            }
            TahdigTextAction(onClick = { variation++ }) {
                Text("یه نمونه دیگه", fontFamily = YekanBakh)
            }
        } else {
            // Seed still loading (first launch is exactly when this happens).
            ShimmerBox(Modifier.size(48.dp))
        }
        Spacer(Modifier.height(8.dp))
        TahdigTextAction(onClick = onSkip) {
            Text("خودم انتخاب می‌کنم", fontFamily = YekanBakh)
        }
    }
}

@Composable
fun OnboardingPager(
    onDone: () -> Unit,
    // #126: the last stop opens a real dish instead of dismissing into an empty app.
    onOpenDish: (Long) -> Unit = {},
) {
    // One extra stop after the brochure pages: the seeded first-dish handoff.
    val pagerState = rememberPagerState(pageCount = { TOTAL_PAGES })
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = remember { TahdigDatabase.getInstance(context) }
    var heroes by remember { mutableStateOf(emptyList<FoodEntity>()) }

    LaunchedEffect(Unit) {
        heroes = withContext(Dispatchers.IO) {
            db.foodDao().byIds((0 until BROCHURE_PAGES).map { FirstRun.samplePick(it) })
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
        ) { page ->
            if (page == TOTAL_PAGES - 1) {
                FirstDishHandoff(
                    onPick = { id -> onOpenDish(id) },
                    onSkip = onDone,
                )
                return@HorizontalPager
            }
            if (page == TASTE_PICKER_PAGE) {
                TastePickerPage(onDone = { scope.launch { pagerState.animateScrollToPage(TOTAL_PAGES - 1) } })
                return@HorizontalPager
            }
            val p = pages[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = p.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = YekanBakh,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = p.body,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = YekanBakh,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(Radius.lg)),
                ) {
                    val hero = heroes.getOrNull(page)
                    if (hero != null) {
                        DishPhoto(
                            imageUrl = hero.imageUrl,
                            categoryId = hero.categoryId,
                            modifier = Modifier.fillMaxSize(),
                            height = 220.dp,
                            cornerRadius = 0.dp,
                        )
                    } else {
                        ShimmerBox(Modifier.fillMaxSize())
                    }
                }
            }
        }

        // Dot indicators — pills, active one stretches (design ref).
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 16.dp),
        ) {
            repeat(TOTAL_PAGES) { i ->
                val active = i == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 24.dp else 6.dp)
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
            }
        }

        // Next / Done button — hidden on the picker stop (#92): that page ships
        // its own primary button, and showing both would put two stacked
        // "advance" buttons under the same chips.
        if (pagerState.currentPage != TASTE_PICKER_PAGE) TahdigPrimaryAction(
            onClick = {
                if (pagerState.currentPage < TOTAL_PAGES - 1)
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                else onDone()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        ) {
            Text(
                text = if (pagerState.currentPage < TOTAL_PAGES - 1) "بعدی" else "شروع!",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = YekanBakh,
            )
        }
    }
}
