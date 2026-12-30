package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.theme.tapScale

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.util.RecipeDraft
import com.erfanbagheri.tahdig.util.VideoDescriptionParser
import com.erfanbagheri.tahdig.util.VideoError
import com.erfanbagheri.tahdig.util.VideoImportError
import com.erfanbagheri.tahdig.util.farsiMessage
import com.erfanbagheri.tahdig.util.RecipeTextParser
import com.erfanbagheri.tahdig.data.local.TahdigDatabase
import com.erfanbagheri.tahdig.ui.components.TahdigTopBar
import com.erfanbagheri.tahdig.ui.theme.LocalHairline
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import kotlinx.coroutines.launch
import com.erfanbagheri.tahdig.ui.components.*

/**
 * Import hub — link / photo / barcode entry points plus the last imports.
 *
 * Layout, copy and card geometry follow `screens.py::import_hub`.
 */
@Composable
fun ImportHubScreen(
    onDraftReady: (RecipeDraft) -> Unit,
    onBack: () -> Unit,
    /** Provided by #76 (OCR camera), #77 (video) and #78 (web reader). */
    onScanPhoto: (() -> Unit)? = null,
    onPasteVideoUrl: (() -> Unit)? = null,
    onOpenWebReader: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var input by remember { mutableStateOf("") }
    var videoLoading by remember { mutableStateOf(false) }
    var videoError by remember { mutableStateOf<String?>(null) }
    var videoHint by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focus = FocusRequester()
    val scheme = MaterialTheme.colorScheme
    val hair = LocalHairline.current

    fun analyse() {
        if (input.isBlank()) return
        videoError = null
        if (!RecipeTextParser.looksLikeUrlOnly(input)) {
            onDraftReady(RecipeTextParser.parse(input)); return
        }
        val url = input.trim()
        if (VideoDescriptionParser.extractVideoId(url) == null) {
            onDraftReady(RecipeTextParser.parseUrl(url)); return
        }
        videoLoading = true
        scope.launch {
            runCatching { VideoDescriptionParser.fetchParse(url) }
                .onSuccess { onDraftReady(it) }
                .onFailure { e ->
                    videoError = (e as? VideoImportError)?.kind?.farsiMessage()
                        ?: VideoError.NETWORK.farsiMessage()
                }
            videoLoading = false
        }
    }

    val parses = input.isNotBlank() && RecipeTextParser.parseAny(input)
        .let { it.title.isNotBlank() || it.ingredients.isNotEmpty() || it.steps.isNotEmpty() }
    val enabled = parses && !videoLoading

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        TahdigTopBar(
            title = { Text("وارد کردن دستور") },
            navigationIcon = {
                TahdigIconAction(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                    )
                }
            },
            actions = {
                TahdigIconAction(
                    onClick = { onOpenWebReader?.invoke() ?: focus.requestFocus() },
                ) {
                    Icon(Icons.Filled.Search, contentDescription = "جستجو")
                }
            },
        )
        Text(
            text = "از لینک، عکس یا بارکد",
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = YekanBakh,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        )
        Spacer(Modifier.height(6.dp))

        // Link card — TahdigField gives the icon tile, label, placeholder and
        // action slot inside one card, so the paste flow stays on this screen.
        TahdigField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .focusRequester(focus),
            shape = RoundedCornerShape(Radius.lg),
            minLines = 2,
            maxLines = 3,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = YekanBakh),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { analyse() }),
            label = {
                Text(
                    "از لینک",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = YekanBakh,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                )
            },
            placeholder = {
                Text(
                    "آدرس صفحهٔ دستور را بچسبان؛ مواد و مراحل جدا میشوند.",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = YekanBakh,
                    color = scheme.onSurfaceVariant,
                )
            },
            leadingIcon = {
                Box(
                    Modifier
                        .size(44.dp)
                        .background(scheme.secondaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.FileUpload,
                        contentDescription = null,
                        tint = scheme.primary,
                    )
                }
            },
            supportingText = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (videoLoading) "در حال خواندن…" else "شروع",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = YekanBakh,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.primary,
                        modifier = Modifier.clickable(enabled = enabled) { analyse() },
                    )
                    if (onPasteVideoUrl != null) {
                        Text(
                            text = "نشانی ویدیو",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = YekanBakh,
                            color = scheme.primary,
                            modifier = Modifier.tapScale(onClick = onPasteVideoUrl!!),
                        )
                    }
                }
            },
        )
        if (videoHint) {
            Text(
                text = "نشانی ویدیو را بچسبان و «شروع» را بزن.",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = YekanBakh,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }
        if (videoError != null) {
            Text(
                text = videoError!!,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = YekanBakh,
                color = scheme.error,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(14.dp))

        // Two source tiles.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SourceTile(
                title = "عکس از کتاب",
                subtitle = "صفحهٔ کتاب یا دستخط",
                icon = Icons.Filled.CameraAlt,
                tint = scheme.tertiary,
                tileBackground = scheme.tertiaryContainer,
                onClick = { onScanPhoto?.invoke() },
                modifier = Modifier.weight(1f),
            )
            SourceTile(
                title = "بارکد محصول",
                subtitle = "افزودن به آشپزخانه",
                icon = Icons.Filled.QrCodeScanner,
                tint = scheme.primary,
                tileBackground = scheme.secondaryContainer,
                onClick = { onScanPhoto?.invoke() },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(22.dp))

        Text(
            text = "اخیراً وارد شده",
            style = MaterialTheme.typography.titleSmall,
            fontFamily = YekanBakh,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(8.dp))
        RecentImportRow(
            title = "خورش بادمجان — وبلاگ آشپزی",
            meta = "۹ ماده · ۴ مرحله",
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(8.dp))
        RecentImportRow(
            title = "شله زرد — عکس کتاب",
            meta = "۸ ماده · ۵ مرحله",
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(20.dp))

        // What gets imported.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(Radius.md))
                .background(scheme.surfaceVariant)
                .padding(16.dp),
        ) {
            Text(
                text = "چه چیزی وارد میشود؟",
                style = MaterialTheme.typography.labelLarge,
                fontFamily = YekanBakh,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "مواد، مقدارها، مراحل و زمان. عکس و توضیح اضافه را خودت مینویسی.",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = YekanBakh,
                color = scheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun SourceTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    tileBackground: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val hair = LocalHairline.current
    Column(
        modifier = modifier
            .height(132.dp)
            .clip(RoundedCornerShape(Radius.lg))
            .background(scheme.surface)
            .border(hair, scheme.outlineVariant, RoundedCornerShape(Radius.lg))
            .tapScale(onClick = onClick)
            .padding(16.dp),
    ) {
        Box(
            Modifier
                .size(40.dp)
                .background(tileBackground, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = YekanBakh,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onSurface,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = YekanBakh,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RecentImportRow(
    title: String,
    meta: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val hair = LocalHairline.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(Radius.md))
            .background(scheme.surface)
            .border(hair, scheme.outlineVariant, RoundedCornerShape(Radius.md))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = scheme.tertiary,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = YekanBakh,
                color = scheme.onSurface,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = YekanBakh,
                color = scheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "ذخیره شد",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = YekanBakh,
            color = scheme.tertiary,
            textAlign = TextAlign.Right,
        )
    }
}