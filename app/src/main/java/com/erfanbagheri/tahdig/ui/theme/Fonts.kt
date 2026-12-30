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
 * Type scale — design tokens: display 46, h1 28, h2 24, h3 19,
 * title 16, body 13, meta 12, label 11, micro 10.
 *
 * Line-height: ~1.55 for body (Persian dot stacks need the room),
 * ~1.35 for headings. Material's intermediate steps are interpolated
 * from those two anchors, not invented per slot.
 *
 * `letterSpacing` is ZEROED everywhere. Vazirmatn is a connected
 * script: tracking pulls the joins apart and the word stops reading as
 * a word. Material's default scale carries positive tracking on labels
 * — every one of those is removed, not retuned.
 */
val TahdigTypography = Typography(
    displayLarge   = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold,     fontSize = 46.sp, lineHeight = 62.sp, letterSpacing = 0.sp),
    displayMedium  = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold,     fontSize = 38.sp, lineHeight = 51.sp, letterSpacing = 0.sp),
    displaySmall   = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold,     fontSize = 32.sp, lineHeight = 43.sp, letterSpacing = 0.sp),
    headlineLarge  = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Bold,     fontSize = 28.sp, lineHeight = 38.sp, letterSpacing = 0.sp),
    headlineMedium = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    headlineSmall  = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
    titleLarge     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.sp),
    titleMedium    = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.sp),
    titleSmall     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Medium,   fontSize = 13.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    bodyLarge      = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Normal,   fontSize = 13.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    bodyMedium     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Normal,   fontSize = 13.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    bodySmall      = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Normal,   fontSize = 12.sp, lineHeight = 19.sp, letterSpacing = 0.sp),
    labelLarge     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.sp),
    labelMedium    = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Medium,   fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.sp),
    labelSmall     = TextStyle(fontFamily = YekanBakh, fontWeight = FontWeight.Medium,   fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.sp),
)
