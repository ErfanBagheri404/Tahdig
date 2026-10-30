package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.erfanbagheri.tahdig.R

val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_light,    FontWeight.Light),
    Font(R.font.vazirmatn_regular,  FontWeight.Normal),
    Font(R.font.vazirmatn_medium,   FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold,     FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.W800),
)

/**
 * Pre-rename handle. One family for the whole app; call sites import
 * this name so switching faces never needs a mass edit.
 */
val YekanBakh: FontFamily = Vazirmatn

/**
 * Type scale.
 *
 * Persian metrics, not Latin ones: body line-height sits at 1.8–1.9
 * (Latin's 1.5 clips ascenders/descenders and dot stacks), headings at
 * ~1.4, and body is one step larger than Latin convention because
 * Persian reads smaller at equal px.
 *
 * `letterSpacing` is ZEROED everywhere. Vazirmatn is a connected
 * script: tracking pulls the joins apart and the word stops reading as
 * a word. Material's default scale carries positive tracking on labels
 * — every one of those is removed, not retuned.
 */
val TahdigTypography = Typography(
    displayLarge   = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold,  fontSize = 57.sp, lineHeight = 74.sp, letterSpacing = 0.sp),
    displayMedium  = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold,  fontSize = 45.sp, lineHeight = 58.sp, letterSpacing = 0.sp),
    displaySmall   = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold,  fontSize = 36.sp, lineHeight = 48.sp, letterSpacing = 0.sp),
    headlineLarge  = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold,  fontSize = 32.sp, lineHeight = 45.sp, letterSpacing = 0.sp),
    headlineMedium = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 40.sp, letterSpacing = 0.sp),
    headlineSmall  = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 34.sp, letterSpacing = 0.sp),
    titleLarge     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    titleMedium    = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.sp),
    titleSmall     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 21.sp, letterSpacing = 0.sp),
    bodyLarge      = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 30.sp, letterSpacing = 0.sp),
    bodyMedium     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
    bodySmall      = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    labelLarge     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 24.sp, letterSpacing = 0.sp),
    labelMedium    = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    labelSmall     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
)
