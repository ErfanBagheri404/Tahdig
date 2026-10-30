package com.erfanbagheri.tahdig.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.OutdoorGrill
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Waves
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Vector icons for the cuisine map, keyed by `CuisineRegions.Region.key`.
 *
 * Iran gets a per-region glyph (the map is the one place where a distinct
 * marker per row is the whole point); the world section shares a single
 * globe so 19 rows of different emoji stop looking like a sticker sheet.
 */
object RegionIcons {

    private val byKey: Map<String, ImageVector> = mapOf(
        // ── ایران ────────────────────────────────────────────────────────
        "IRANI" to Icons.Filled.SoupKitchen,
        "GILAKI" to Icons.Filled.Waves,
        "AZERBAIJANI" to Icons.Filled.OutdoorGrill,
        "ISFAHANI" to Icons.Filled.AccountBalance,
        "SHIRAZI" to Icons.Filled.Park,
        "YAZDI" to Icons.Filled.Terrain,
        "KURDISH" to Icons.Filled.Terrain,
        "KHUZESTANI" to Icons.Filled.BeachAccess,
        "KHORASANI" to Icons.Filled.Mosque,
        "MAZANDRANI" to Icons.Filled.Forest,
        "LURISTAN" to Icons.Filled.Terrain,
        "BALUCHI" to Icons.Filled.Storefront,
        // ── جهان ────────────────────────────────────────────────────────
        "INTERNATIONAL" to Icons.Filled.Public,
        "ITALIAN" to Icons.Filled.LocalFireDepartment,
        "FRENCH" to Icons.Filled.Storefront,
        "TURKISH" to Icons.Filled.LocalFireDepartment,
        "ARABIC" to Icons.Filled.Mosque,
        "GREEK" to Icons.Filled.AccountBalance,
        "INDIAN" to Icons.Filled.LocalFireDepartment,
        "CHINESE" to Icons.Filled.RiceBowl,
        "JAPANESE" to Icons.Filled.SetMeal,
        "KOREAN" to Icons.Filled.LocalFireDepartment,
        "THAI" to Icons.Filled.SoupKitchen,
        "MEXICAN" to Icons.Filled.Bolt,
        "VIETNAMESE" to Icons.Filled.SoupKitchen,
        "AMERICAN" to Icons.Filled.Storefront,
        "BRITISH" to Icons.Filled.Cloud,
        "SPANISH" to Icons.Filled.BeachAccess,
        "POLISH" to Icons.Filled.Storefront,
        "HUNGARIAN" to Icons.Filled.SoupKitchen,
        "RUSSIAN" to Icons.Filled.Cloud,
    )

    private val fallback = Icons.Filled.Public

    fun of(key: String): ImageVector = byKey[key] ?: fallback
}