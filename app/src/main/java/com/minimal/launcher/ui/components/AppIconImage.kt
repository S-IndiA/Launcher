package com.minimal.launcher.ui.components

import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextSecondary

data class IconPackStyle(
    val mode: IconPackMode = IconPackMode.DEFAULT,
    val tonePercent: Int = 8,
    val useMaterialYou: Boolean = false
)

val LocalIconPackStyle = compositionLocalOf { IconPackStyle() }

private object AppIconCache {
    private val fullCache = LruCache<String, ImageBitmap>(120)
    private val foregroundCache = LruCache<String, Pair<ImageBitmap, Boolean>>(120)

    fun getOrCreateFull(key: String, drawable: Drawable?): ImageBitmap? {
        if (drawable == null) return null
        val fullKey = "${key}_${System.identityHashCode(drawable)}"
        fullCache.get(fullKey)?.let { return it }
        return try {
            val bitmap = drawable.toBitmap(width = 96, height = 96).asImageBitmap()
            fullCache.put(fullKey, bitmap)
            bitmap
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Returns (bitmap, isAdaptiveForeground). Adaptive foregrounds have transparent
     * backgrounds so tinting produces crisp monochrome glyphs.
     */
    fun getOrCreateGlyph(key: String, drawable: Drawable?): Pair<ImageBitmap, Boolean>? {
        if (drawable == null) return null
        val glyphKey = "${key}_${System.identityHashCode(drawable)}"
        foregroundCache.get(glyphKey)?.let { return it }
        return try {
            val adaptiveFg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                drawable is AdaptiveIconDrawable
            ) {
                drawable.foreground
            } else {
                null
            }
            val targetDrawable = adaptiveFg ?: drawable
            val bitmap = targetDrawable.toBitmap(width = 96, height = 96).asImageBitmap()
            val entry = bitmap to (adaptiveFg != null)
            foregroundCache.put(glyphKey, entry)
            entry
        } catch (_: Exception) {
            null
        }
    }
}

private val GrayscaleFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) }
)

@Composable
fun AppIconImage(
    drawable: Drawable?,
    contentDescription: String,
    size: Dp = 32.dp,
    cacheKey: String = contentDescription,
    modifier: Modifier = Modifier
) {
    val style = LocalIconPackStyle.current
    val context = LocalContext.current
    val cornerRadius = (size.value * 0.26f).dp

    if (style.mode == IconPackMode.DEFAULT) {
        val bitmap = remember(cacheKey, drawable) {
            AppIconCache.getOrCreateFull(cacheKey, drawable)
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(cornerRadius))
            )
        } else {
            FallbackLetterIcon(contentDescription, size, cornerRadius, modifier)
        }
        return
    }

    val effectiveTone = when (style.mode) {
        IconPackMode.WHITE_ON_BLACK -> 5
        IconPackMode.BLACK_ON_WHITE -> 96
        else -> style.tonePercent.coerceIn(0, 100)
    }
    val t = effectiveTone / 100f

    val tileColor: Color
    val glyphColor: Color
    if (style.useMaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val scheme = dynamicDarkColorScheme(context)
        val midAccent = scheme.primaryContainer
        tileColor = if (t <= 0.5f) {
            lerp(Color(0xFF000000), midAccent, t * 2f)
        } else {
            lerp(midAccent, Color(0xFFFFFFFF), (t - 0.5f) * 2f)
        }
        glyphColor = if (tileColor.luminance() < 0.45f) {
            lerp(Color(0xFFFFFFFF), scheme.onPrimaryContainer, 0.25f)
        } else {
            lerp(Color(0xFF000000), scheme.primary, 0.20f)
        }
    } else {
        tileColor = lerp(Color(0xFF000000), Color(0xFFFFFFFF), t)
        glyphColor = if (tileColor.luminance() < 0.48f) Color(0xFFFFFFFF) else Color(0xFF000000)
    }

    val borderColor = lerp(Color(0xFF2A2A2E), Color(0xFFD4D4D8), t)
    val glyph = remember(cacheKey, drawable) {
        AppIconCache.getOrCreateGlyph(cacheKey, drawable)
    }

    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = tileColor,
        border = BorderStroke(0.75.dp, borderColor)
    ) {
        if (glyph != null) {
            val (bitmap, isAdaptiveFg) = glyph
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                colorFilter = if (isAdaptiveFg) {
                    ColorFilter.tint(glyphColor, BlendMode.SrcIn)
                } else {
                    GrayscaleFilter
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isAdaptiveFg) (size.value * 0.14f).dp else 2.dp)
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = contentDescription.take(1).uppercase(),
                    color = glyphColor
                )
            }
        }
    }
}

@Composable
private fun FallbackLetterIcon(
    contentDescription: String,
    size: Dp,
    cornerRadius: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(SurfaceElevated),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = contentDescription.take(1).uppercase(),
            color = TextSecondary
        )
    }
}
