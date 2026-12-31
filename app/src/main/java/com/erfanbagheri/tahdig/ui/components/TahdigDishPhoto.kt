package com.erfanbagheri.tahdig.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.erfanbagheri.tahdig.R
import com.erfanbagheri.tahdig.ui.theme.LocalSkin
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.util.FoodVisuals

/**
 * Bundled, licensed dish photography for the redesigned skin.
 *
 * Every photo here is real food photography from Wikimedia Commons with a
 * recorded licence and author — see docs/skin/PHOTO-CREDITS.md. Nothing is
 * generated, stock or gradient-faked. Dishes without a licensed photo are
 * simply not shown in photo-led rails (and get a quiet typographic plate on
 * detail), never a fake image.
 */
object DishPhotos {
    private val map: Map<Long, Int> = mapOf(
        1L to R.drawable.dish_ghormeh_sabzi,
        2L to R.drawable.dish_fesenjan,
        3L to R.drawable.dish_gheymeh,
        49L to R.drawable.dish_zereshk_polo,
        50L to R.drawable.dish_baghali_polo,
        57L to R.drawable.dish_tahchin,
        89L to R.drawable.dish_koobideh,
        90L to R.drawable.dish_joojeh_kabab,
        109L to R.drawable.dish_ash_reshteh,
        168L to R.drawable.dish_abgoosht,
        252L to R.drawable.dish_kashk_bademjan,
        270L to R.drawable.dish_sangak,
    )

    @DrawableRes
    fun resFor(foodId: Long): Int? = map[foodId]

    fun hasPhoto(foodId: Long): Boolean = map.containsKey(foodId)
}

/**
 * Photo-led dish image for the redesigned skin.
 *
 * Resolution order: bundled licensed photo → remote seed URL → a quiet
 * typographic plate (category glyph on deep paper). Never an emoji, never a
 * gradient pretending to be a photo.
 */
@Composable
fun TahdigDishPhoto(
    foodId: Long?,
    imageUrl: String?,
    categoryId: Long,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = Radius.xl,
    contentDescription: String? = null,
) {
    val skin = LocalSkin.current
    val shape = RoundedCornerShape(cornerRadius)
    val local = foodId?.let { DishPhotos.resFor(it) }
    val accent = FoodVisuals.accent(categoryId)
    Box(
        modifier = modifier
            .clip(shape)
            .background(skin.paperDeep),
        contentAlignment = Alignment.Center,
    ) {
        when {
            local != null -> Image(
                painter = painterResource(local),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            !imageUrl.isNullOrBlank() -> AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            else -> {
                // No licensed photo for this dish: a calm plate, not a fake image.
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = CategoryIcons.of(categoryId),
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.85f),
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
    }
}
