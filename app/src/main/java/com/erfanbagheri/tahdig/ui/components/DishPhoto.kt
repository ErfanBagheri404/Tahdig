package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.util.FoodVisuals

/**
 * Dish photo with a vector fallback.
 *
 * Offline-first: when the URL is null or the fetch fails (no network / not cached yet)
 * we render the category's vector icon, so the UI never shows a broken-image
 * placeholder. It used to render a category *emoji* at 64sp, which is a color
 * font: it ignores the type scale, cannot be tinted to the palette, and is the
 * single loudest "this was not designed" tell on the busiest card in the app.
 *
 * ponytail: Coil's disk cache handles offline replay; we do not pre-download images.
 * Upgrade path: a Settings toggle to prefetch all URLs on Wi-Fi.
 */
@Composable
fun DishPhoto(
    imageUrl: String?,
    categoryId: Long,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
    cornerRadius: Dp = 20.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    // A no-photo dish used to render a small grey icon on 200dp of bare
    // surface — a blank hole on the hero card. The category accent now
    // tints the box into a designed "plate" behind the icon. A flat
    // two-stop gradient, not a blur or shadow: same look, no render cost.
    val accent = FoodVisuals.accent(categoryId)
    val plate = remember(accent) {
        Brush.verticalGradient(
            listOf(accent.copy(alpha = 0.14f), accent.copy(alpha = 0.04f)),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(plate),
        contentAlignment = Alignment.Center,
    ) {
        // A soft disc behind the icon: the fallback reads as a designed
        // plate, not a missing image. Flat fill, no shadow — free.
        Box(
            modifier = Modifier
                .size(height * 0.52f)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            // Icon layer doubles as the loading + error state.
            Icon(
                imageVector = CategoryIcons.of(categoryId),
                contentDescription = null,
                tint = accent.copy(alpha = 0.90f),
                modifier = Modifier.size(height * 0.30f),
            )
        }

        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Compact variant for list rows. */
@Composable
fun DishThumb(
    imageUrl: String?,
    categoryId: Long,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val shape = RoundedCornerShape(Radius.md)
    val accent = FoodVisuals.accent(categoryId)

    Box(
        modifier = modifier
            .height(size)
            .clip(shape)
            .background(accent.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CategoryIcons.of(categoryId),
            contentDescription = null,
            tint = accent.copy(alpha = 0.90f),
            modifier = Modifier.size(size / 2.2f),
        )

        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
