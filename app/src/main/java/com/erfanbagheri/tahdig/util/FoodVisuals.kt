package com.erfanbagheri.tahdig.util

import androidx.compose.ui.graphics.Color

/**
 * Maps category_id → accent color, used for hero cards and
 * category tiles.
 *
 * Every hue comes from the سفره palette families (pomegranate,
 * sabzi, turmeric, clay, ember) — a Persian kitchen, not the
 * Material-500 sample jar. Blue and purple sat in the old
 * table for بین‌المللی and کودک; the plate under them read
 * as a different app. ماهی keeps a desaturated sea teal and
 * the drinks row takes pomegranate (شربت), the only cool
 * tones left, both deliberately muted so the spread holds.
 */
object FoodVisuals {
    private data class Visual(val accent: Color)

    private val visuals = mapOf(
        1  to Visual(Color(0xFFA0561A)),   // خورش — braised amber
        2  to Visual(Color(0xFFB07C10)),   // پلو — turmeric
        3  to Visual(Color(0xFFA63A17)),   // کباب — ember
        4  to Visual(Color(0xFF5F6B33)),   // آش — herb brown
        5  to Visual(Color(0xFFC4611C)),   // سوپ — carrot
        6  to Visual(Color(0xFFB0791A)),   // کوکو — fried gold
        7  to Visual(Color(0xFFB3382C)),   // املت — tomato
        8  to Visual(Color(0xFF4E7A3A)),   // دلمه — sabzi
        9  to Visual(Color(0xFF8F5A3C)),   // آبگوشت — clay
        10 to Visual(Color(0xFF2F6E7E)),   // ماهی — sea teal
        11 to Visual(Color(0xFFB03A2E)),   // پاستا — tomato sauce
        12 to Visual(Color(0xFF9E2B25)),   // پیتزا — deep tomato
        13 to Visual(Color(0xFFA2611F)),   // برگر — grilled
        14 to Visual(Color(0xFF3F7D46)),   // سالاد — sabzi fresh
        15 to Visual(Color(0xFF6E7238)),   // مزه — olive
        16 to Visual(Color(0xFFA97B3F)),   // نان — wheat
        17 to Visual(Color(0xFF98842F)),   // پنیر — cream gold
        18 to Visual(Color(0xFFA8761C)),   // صبحانه — amber
        19 to Visual(Color(0xFF8A5A2B)),   // حلوا — date
        20 to Visual(Color(0xFFA34A62)),   // شیرینی — rose
        21 to Visual(Color(0xFF4F8A72)),   // بستنی — pistachio mint
        22 to Visual(Color(0xFF7A5230)),   // آجیل — walnut
        23 to Visual(Color(0xFF8E1B2E)),   // نوشیدنی — anar sharbat
        24 to Visual(Color(0xFF5C8A2E)),   // میوه — leaf
        25 to Visual(Color(0xFF6E5138)),   // خوراک — clay brown
        26 to Visual(Color(0xFFB04A24)),   // بین‌المللی — paprika
        27 to Visual(Color(0xFF6E8E4A)),   // کودک — pistachio
    )

    private val defaultVisual = Visual(Color(0xFF6E5138))

    fun accent(categoryId: Long): Color = visuals[categoryId.toInt()]?.accent ?: defaultVisual.accent

    /**
     * Category accent, overridden by the user's chosen accent (#128).
     *
     * The override is a parameter rather than a read of SettingsStore from in
     * here: FoodVisuals is a pure lookup table, and callers already hold either
     * the composition local (UI) or the store's current value (canvas), so
     * reaching into prefs would couple the two without buying anything.
     * A blank/invalid override falls back to the category color.
     */
    fun accent(categoryId: Long, overrideHex: String): Color {
        val parsed = com.erfanbagheri.tahdig.ui.theme.ThemeTokens.parseHex(overrideHex)
            ?: return accent(categoryId)
        return parsed
    }
}
