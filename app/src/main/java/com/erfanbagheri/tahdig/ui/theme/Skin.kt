package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The redesigned skin — «دفتر آشپزی» (the cookbook).
 *
 * The Figcraft template was a wireframe wearing a palette; this skin is the
 * editorial layer on top of the same domain tokens. Everything here is
 * additive: [Palette] stays the contrast-verified source of truth, and the
 * extra roles below (deep paper, pomegranate, soft washes) are each checked
 * against paper in [SkinTest].
 */
data class SkinColors(
    val night: Boolean,
    /** Page ground. */
    val paper: Color,
    /** A slightly deeper paper for insets, wells and quiet bands. */
    val paperDeep: Color,
    /** Raised surface — used sparingly; the skin prefers paper + hairlines. */
    val card: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val hairline: Color,
    /** Primary action / the one accent colour. */
    val saffron: Color,
    val saffronDeep: Color,
    val onSaffron: Color,
    val saffronSoft: Color,
    val onSaffronSoft: Color,
    /** Pomegranate: save/heart/celebration only — never body chrome. */
    val pomegranate: Color,
    val onPomegranate: Color,
    /** Persian tile turquoise: secondary marks, freshness/expiry, "done". */
    val turquoise: Color,
    val turquoiseSoft: Color,
    val onTurquoiseSoft: Color,
    /** Fixed foreground for content sitting on a photograph. */
    val onPhoto: Color,
    /** Scrim behind controls that float over a photo. */
    val photoScrim: Color,
)

/** Pomegranate seed — 6.45:1 on light paper, 7.96:1 on night paper. */
private val PomegranateLight = Color(0xFF9E2B3E)
private val OnPomegranateLight = Color(0xFFFFF7EF)
private val PomegranateNight = Color(0xFFE98A9C)
private val OnPomegranateNight = Color(0xFF2A0A12)

private val PaperDeepLight = Color(0xFFF0E7D3)
private val PaperDeepNight = Color(0xFF1A140C)

val LightSkin = SkinColors(
    night = false,
    paper = Palette.Paper,
    paperDeep = PaperDeepLight,
    card = Palette.Card,
    ink = Palette.Ink,
    ink2 = Palette.Ink2,
    ink3 = Palette.Ink3,
    hairline = Palette.Divider,
    saffron = Palette.Saffron,
    saffronDeep = Palette.SaffronDeep,
    onSaffron = Palette.OnSaffron,
    saffronSoft = Palette.SaffronContainer,
    onSaffronSoft = Palette.OnSaffronContainer,
    pomegranate = PomegranateLight,
    onPomegranate = OnPomegranateLight,
    turquoise = Palette.Turquoise,
    turquoiseSoft = Palette.TurquoiseContainer,
    onTurquoiseSoft = Palette.OnTurquoiseContainer,
    onPhoto = Color(0xFFFFFFFF),
    photoScrim = Color(0x99000000),
)

val NightSkin = SkinColors(
    night = true,
    paper = Palette.NightPaper,
    paperDeep = PaperDeepNight,
    card = Palette.NightCard,
    ink = Palette.NightInk,
    ink2 = Palette.NightInk2,
    ink3 = Palette.NightInk3,
    hairline = Palette.NightDivider,
    saffron = Palette.Gold,
    saffronDeep = Palette.Gold,
    onSaffron = Palette.OnGold,
    saffronSoft = Palette.GoldContainer,
    onSaffronSoft = Palette.OnGoldContainer,
    pomegranate = PomegranateNight,
    onPomegranate = OnPomegranateNight,
    turquoise = Palette.NightTurquoise,
    turquoiseSoft = Palette.NightTurquoiseContainer,
    onTurquoiseSoft = Palette.OnNightTurquoiseContainer,
    onPhoto = Color(0xFFFFFBF2),
    photoScrim = Color(0xB3000000),
)

val LocalSkin = staticCompositionLocalOf { LightSkin }

/**
 * Editorial type styles for the skin. Deliberately a wider jump than the old
 * scale: huge ExtraBold display for dish names, calm 14sp body, and small
 * uppercase-feel kickers. No letterSpacing anywhere — Persian is connected.
 */
object SkinType {
    val display = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.ExtraBold, fontSize = 38.sp, lineHeight = 52.sp, letterSpacing = 0.sp)
    val title = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 42.sp, letterSpacing = 0.sp)
    val headline = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 32.sp, letterSpacing = 0.sp)
    val subhead = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 26.sp, letterSpacing = 0.sp)
    val lead = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 27.sp, letterSpacing = 0.sp)
    val body = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 24.sp, letterSpacing = 0.sp)
    val meta = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp)
    val kicker = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.sp)
    val button = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.sp)
    val numeral = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.ExtraBold, fontSize = 56.sp, lineHeight = 64.sp, letterSpacing = 0.sp)
}
