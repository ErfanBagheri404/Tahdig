package com.erfanbagheri.tahdig.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LooksOne
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Vector icons for the badge collection, keyed by `BadgeEngine.Def.id`.
 *
 * Same reasoning as [CategoryIcons]: badge medallions are UI affordances, so
 * they must be tintable vectors that follow the theme instead of system-font
 * emoji whose shape and colour change between devices. Locked badges show the
 * same glyph dimmed, so progress reads without a colour-only signal.
 */
object BadgeIcons {

    private val byId: Map<String, ImageVector> = mapOf(
        // cook counts
        "first_cook" to Icons.Filled.Restaurant,
        "cook_10" to Icons.Filled.Restaurant,
        "cook_50" to Icons.Filled.Restaurant,
        "cook_100" to Icons.Filled.Person,
        "cook_250" to Icons.Filled.EmojiEvents,
        "cook_500" to Icons.Filled.EmojiEvents,
        // distinct dishes
        "distinct_10" to Icons.Filled.Search,
        "distinct_25" to Icons.Filled.Visibility,
        "distinct_50" to Icons.Filled.AutoAwesome,
        "distinct_100" to Icons.Filled.Explore,
        "distinct_250" to Icons.Filled.Public,
        // category spread
        "cat_3" to Icons.Filled.Category,
        "cat_5" to Icons.Filled.Category,
        "cat_10" to Icons.Filled.MenuBook,
        "cat_all" to Icons.Filled.MenuBook,
        // streaks
        "streak_3" to Icons.Filled.LocalFireDepartment,
        "streak_7" to Icons.Filled.CalendarMonth,
        "streak_14" to Icons.Filled.CalendarMonth,
        "streak_30" to Icons.Filled.Nightlight,
        "streak_100" to Icons.Filled.Numbers,
        // speed
        "speed_15" to Icons.Filled.Whatshot,
        "speed_10" to Icons.Filled.Bolt,
        "speed_5" to Icons.Filled.RocketLaunch,
        // night shift
        "night_20" to Icons.Filled.KingBed,
        "night_50" to Icons.Filled.Nightlight,
        "no_freeze_month" to Icons.Filled.Percent,
        // cuisine coverage
        "all_cuisine_1" to Icons.Filled.Public,
        "all_cuisine_2" to Icons.Filled.Public,
        "yalda" to Icons.Filled.WbTwilight,
        // journal + photos
        "journal_10" to Icons.Filled.EditNote,
        "photo_1" to Icons.Filled.CameraAlt,
        "photo_10" to Icons.Filled.Brush,
        "photo_50" to Icons.Filled.Palette,
        "water_7" to Icons.Filled.WaterDrop,
    )

    private val fallback = Icons.Filled.Lock

    fun of(badgeId: String): ImageVector = byId[badgeId] ?: fallback
}