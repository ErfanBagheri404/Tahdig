package com.erfanbagheri.tahdig.ui.screen
import com.erfanbagheri.tahdig.ui.theme.tapScale

import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erfanbagheri.tahdig.ui.components.minTouchTarget
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.YekanBakh
import com.erfanbagheri.tahdig.util.OcrConfidence
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * OCR capture for recipe cards (#76) as a launcher factory.
 *
 * Gallery pick rather than camera: `GetContent` needs no runtime permission, so
 * this ships without touching the permission surface — swap in
 * `TakePicturePreview` when the camera permission lands and nothing else here
 * changes.
 *
 * Recognition is ML Kit's **bundled** on-device model (not the Play-services
 * download), so a card can be scanned with no network, no API key, and no bytes
 * leaving the phone — the same offline-first guarantee the rest of the app makes.
 *
 * The caller gets three things and nothing else: the raw text (to parse), the
 * flagged low-confidence lines (to warn about), and the photo URI (to keep as
 * the card's «کارت اصلی» provenance image). No DB access happens here.
 */
@Composable
fun rememberOcrLauncher(
    /** (rawText, lowConfidenceLines, photoUri) */
    onRecognized: (String, List<String>, Uri) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bitmap: Bitmap = runCatching {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }.getOrNull() ?: return@rememberLauncherForActivityResult

        val task = runCatching {
            recognizer.process(InputImage.fromBitmap(bitmap, 0))
        }.getOrNull() ?: return@rememberLauncherForActivityResult

        task.addOnSuccessListener { text ->
            val lines = text.textBlocks.flatMap { block ->
                block.lines.map { line ->
                    OcrConfidence.OcrLine(
                        text = line.text,
                        confidences = line.elements.flatMap { el ->
                            el.symbols.map { sym -> sym.confidence.takeIf { it >= 0 } }
                        },
                    )
                }
            }
            onRecognized(
                lines.joinToString("\n") { it.text },
                OcrConfidence.lowConfidenceLines(lines),
                uri,
            )
        }
    }

    return { picker.launch("image/*") }
}

/**
 * «عکس از BOOK» viewfinder (#28, design frame `ocr_camera`).
 *
 * ponytail: no CameraX preview — the app's capture path is a gallery pick with
 * no camera permission. This screen is the designed capture chrome; the shutter
 * and gallery buttons call the same [rememberOcrLauncher] used before. Upgrade
 * when camera permission ships, not before.
 */
@Composable
fun OcrCaptureScreen(
    onRecognized: (String, List<String>, Uri) -> Unit,
    onClose: () -> Unit,
) {
    val capture = rememberOcrLauncher(onRecognized)
    val fg = MaterialTheme.colorScheme.onPrimary
    val primary = MaterialTheme.colorScheme.primary
    val clock = remember {
        SimpleDateFormat("h:mm", Locale("fa", "IR")).format(Date())
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.TopStart,
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f)),
            )

            // --- top chrome: clock left, close right; sun left, title right ---
            Text(
                text = clock,
                modifier = Modifier.absoluteOffset(20.dp, 45.dp),
                fontFamily = YekanBakh,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = fg,
                    textAlign = TextAlign.Left,
                ),
            )
            Icon(
                Icons.Filled.Close,
                contentDescription = "بستن",
                tint = fg,
                modifier = Modifier
                    .absoluteOffset(336.dp, 45.dp)
                    .size(28.dp)
                    .minTouchTarget()
                    .clip(RoundedCornerShape(Radius.pill))
                    .tapScale(onClick = onClose),
            )
            Icon(
                Icons.Filled.WbSunny,
                contentDescription = null,
                tint = fg,
                modifier = Modifier
                    .absoluteOffset(22.dp, 82.dp)
                    .size(22.dp),
            )
            Text(
                text = "عکس از کتاب",
                modifier = Modifier
                    .absoluteOffset(20.dp, 85.dp)
                    .width(300.dp),
                fontFamily = YekanBakh,
                textAlign = TextAlign.Right,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                ),
            )

            // --- capture guide: frame + saffron corner brackets --------------
            Box(
                Modifier
                    .absoluteOffset(40.dp, 160.dp)
                    .size(310.dp, 380.dp)
                    .border(2.dp, fg.copy(alpha = 0.7f), RoundedCornerShape(Radius.md)),
            )
            // Horizontal bracket arms (34x3), flush with each edge.
            for (x in listOf(40.dp, 306.dp)) for (y in listOf(160.dp, 537.dp)) {
                Box(
                    Modifier
                        .absoluteOffset(x, y)
                        .size(34.dp, 3.dp)
                        .background(primary),
                )
            }
            // Vertical bracket arms (3x34).
            for (x in listOf(40.dp, 347.dp)) for (y in listOf(160.dp, 506.dp)) {
                Box(
                    Modifier
                        .absoluteOffset(x, y)
                        .size(3.dp, 34.dp)
                        .background(primary),
                )
            }

            Box(
                Modifier
                    .absoluteOffset(40.dp, 554.dp)
                    .size(310.dp, 1.dp)
                    .background(fg.copy(alpha = 0.25f)),
            )
            Text(
                text = "صفحه را داخل کادر بگیر؛ نور کافی باشد",
                modifier = Modifier
                    .absoluteOffset(40.dp, 561.dp)
                    .width(310.dp),
                fontFamily = YekanBakh,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = fg.copy(alpha = 0.8f),
                ),
            )
            Text(
                text = "تشخیص دست‌خط و متن چاپی",
                modifier = Modifier
                    .absoluteOffset(40.dp, 579.dp)
                    .width(310.dp),
                fontFamily = YekanBakh,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 9.sp,
                    color = fg.copy(alpha = 0.55f),
                ),
            )

            // --- shutter + gallery / multi-page ------------------------------
            Box(
                Modifier
                    .absoluteOffset(157.dp, 622.dp)
                    .size(76.dp)
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(fg.copy(alpha = 0.2f))
                    .border(2.dp, fg, RoundedCornerShape(Radius.pill))
                    .tapScale(onClick = capture),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(fg),
                )
            }
            Icon(
                Icons.Filled.Image,
                contentDescription = "گالری",
                tint = fg,
                modifier = Modifier
                    .absoluteOffset(28.dp, 700.dp)
                    .size(40.dp)
                    .minTouchTarget()
                    .clip(RoundedCornerShape(Radius.pill))
                    .tapScale(onClick = capture),
            )
            Icon(
                Icons.Filled.Checklist,
                contentDescription = "چند صفحه",
                tint = fg,
                modifier = Modifier
                    .absoluteOffset(322.dp, 700.dp)
                    .size(40.dp)
                    .minTouchTarget()
                    .clip(RoundedCornerShape(Radius.pill))
                    .tapScale(onClick = capture),
            )
            Text(
                text = "گالری",
                modifier = Modifier
                    .absoluteOffset(20.dp, 760.dp)
                    .width(120.dp),
                fontFamily = YekanBakh,
                textAlign = TextAlign.Right,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = fg.copy(alpha = 0.7f),
                ),
            )
            Text(
                text = "چند صفحه",
                modifier = Modifier
                    .absoluteOffset(250.dp, 760.dp)
                    .width(120.dp),
                fontFamily = YekanBakh,
                textAlign = TextAlign.Left,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = fg.copy(alpha = 0.7f),
                ),
            )
        }
    }
}
