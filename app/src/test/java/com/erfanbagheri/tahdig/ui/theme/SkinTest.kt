package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrast guard for the «دفتر آشپزی» skin roles that aren't already covered by
 * PaletteTest (deep paper, pomegranate, the cook-mode highlight).
 */
class SkinTest {
    private fun lum(c: Color): Double {
        fun ch(v: Float): Double {
            val d = v.toDouble()
            return if (d <= 0.03928) d / 12.92 else Math.pow((d + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
    }

    private fun ratio(a: Color, b: Color): Double {
        val l1 = lum(a)
        val l2 = lum(b)
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }

    private fun check(skin: SkinColors, tag: String) {
        assertTrue("$tag ink/paper", ratio(skin.ink, skin.paper) >= 7.0)
        assertTrue("$tag ink/paperDeep", ratio(skin.ink, skin.paperDeep) >= 7.0)
        assertTrue("$tag ink2/paper", ratio(skin.ink2, skin.paper) >= 4.5)
        assertTrue("$tag ink2/paperDeep", ratio(skin.ink2, skin.paperDeep) >= 4.5)
        assertTrue("$tag saffron/paper", ratio(skin.saffron, skin.paper) >= 4.5)
        assertTrue("$tag onSaffron/saffron", ratio(skin.onSaffron, skin.saffron) >= 4.5)
        assertTrue("$tag onSaffronSoft/saffronSoft", ratio(skin.onSaffronSoft, skin.saffronSoft) >= 4.5)
        assertTrue("$tag pomegranate/paper", ratio(skin.pomegranate, skin.paper) >= 4.5)
        assertTrue("$tag onPomegranate/pomegranate", ratio(skin.onPomegranate, skin.pomegranate) >= 4.5)
        assertTrue("$tag turquoise/paper", ratio(skin.turquoise, skin.paper) >= 4.5)
        assertTrue("$tag onTurquoiseSoft/turquoiseSoft", ratio(skin.onTurquoiseSoft, skin.turquoiseSoft) >= 4.5)
        // ink3 is a decorative / AA-large role only (documented in Palette).
        assertTrue("$tag ink3/paper", ratio(skin.ink3, skin.paper) >= 3.0)
    }

    @Test fun lightSkinHoldsContrast() = check(LightSkin, "light")

    @Test fun nightSkinHoldsContrast() = check(NightSkin, "night")
}
