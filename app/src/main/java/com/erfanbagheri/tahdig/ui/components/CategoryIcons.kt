package com.erfanbagheri.tahdig.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.BrunchDining
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.OutdoorGrill
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Vector icons for the seeded food categories, keyed by the SAME ids the
 * database already carries (`CategoryEntity.id`, seeded from
 * `assets/seed/categories.json`).
 *
 * WHY: the app drew category and action tiles with emoji (`🍲`, `📖`, `🧺`).
 * Emoji render through the system font, so they (a) change shape between
 * Android versions and devices, (b) cannot be tinted to the palette, and
 * (c) sit outside any design token — the single biggest reason a Compose app
 * reads as a hobby project rather than a designed product. These are
 * [ImageVector]s: crisp at any density, tintable, and part of the same icon
 * family the rest of the app already uses (Material extended).
 *
 * The food *photo* placeholders in [com.erfanbagheri.tahdig.ui.components.DishPhoto]
 * intentionally keep emoji — a stand-in for a photograph is an image, not an
 * icon, and a vector glyph there would look like a bug.
 */
object CategoryIcons {

    private val byId: Map<Int, ImageVector> = mapOf(
        1 to Icons.Filled.SoupKitchen,       // خورش
        2 to Icons.Filled.RiceBowl,          // پلو و چلو
        3 to Icons.Filled.OutdoorGrill,      // کباب
        4 to Icons.Filled.SetMeal,           // آش
        5 to Icons.Filled.DinnerDining,      // سوپ
        6 to Icons.Filled.Egg,               // کوکو و کتلت
        7 to Icons.Filled.FreeBreakfast,     // املت و تخم‌مرغ
        8 to Icons.Filled.RestaurantMenu,    // دلمه
        9 to Icons.Filled.LunchDining,       // آبگوشت و دیزی
        10 to Icons.Filled.SetMeal,             // ماهی و دریایی
        11 to Icons.Filled.Restaurant,       // ماکارونی و پاستا
        12 to Icons.Filled.LocalPizza,       // پیتزا
        13 to Icons.Filled.Fastfood,         // ساندویچ و برگر
        14 to Icons.Filled.Eco,            // سالاد
        15 to Icons.Filled.LocalDining,      // پیش‌غذا و مزه
        16 to Icons.Filled.BakeryDining,     // نان
        17 to Icons.Filled.BrunchDining,     // پنیر و لبنیات
        18 to Icons.Filled.AcUnit,           // صبحانه (honey/cold chain)
        19 to Icons.Filled.Cake,             // حلوا و دسر
        20 to Icons.Filled.Cookie,           // شیرینی
        21 to Icons.Filled.Icecream,         // بستنی و فالوده
        22 to Icons.Filled.Cookie,           // خشکبار و آجیل
        23 to Icons.Filled.LocalCafe,        // نوشیدنی
        24 to Icons.Filled.Eco,              // میوه
        25 to Icons.Filled.LocalDining,      // خوراک
        26 to Icons.Filled.Public,           // غذای بین‌المللی
        27 to Icons.Filled.ChildCare,        // غذای کودک
    )

    private val fallback = Icons.Filled.Restaurant

    fun of(categoryId: Long): ImageVector = byId[categoryId.toInt()] ?: fallback
}
