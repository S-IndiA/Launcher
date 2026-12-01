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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextSecondary

val LocalIconPackMode = compositionLocalOf { IconPackMode.DEFAULT }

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
    val packMode = LocalIconPackMode.current
    val cornerRadius = (size.value * 0.26f).dp

    when (packMode) {
        IconPackMode.DEFAULT -> {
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
        }

        IconPackMode.WHITE_ON_BLACK -> {
            val glyph = remember(cacheKey, drawable) {
                AppIconCache.getOrCreateGlyph(cacheKey, drawable)
            }
            Surface(
                modifier = modifier.size(size),
                shape = RoundedCornerShape(cornerRadius),
                color = Color(0xFF0E0E10),
                border = BorderStroke(0.75.dp, Color(0xFF2C2C32))
            ) {
                if (glyph != null) {
                    val (bitmap, isAdaptiveFg) = glyph
                    Image(
                        bitmap = bitmap,
                        contentDescription = contentDescription,
                        colorFilter = if (isAdaptiveFg) {
                            ColorFilter.tint(Color(0xFFF4F4F5), BlendMode.SrcIn)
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
                            color = Color(0xFFF4F4F5)
                        )
                    }
                }
            }
        }

        IconPackMode.BLACK_ON_WHITE -> {
            val glyph = remember(cacheKey, drawable) {
                AppIconCache.getOrCreateGlyph(cacheKey, drawable)
            }
            Surface(
                modifier = modifier.size(size),
                shape = RoundedCornerShape(cornerRadius),
                color = Color(0xFFF4F4F6),
                border = BorderStroke(0.75.dp, Color(0xFFD4D4D8))
            ) {
                if (glyph != null) {
                    val (bitmap, isAdaptiveFg) = glyph
                    Image(
                        bitmap = bitmap,
                        contentDescription = contentDescription,
                        colorFilter = if (isAdaptiveFg) {
                            ColorFilter.tint(Color(0xFF09090B), BlendMode.SrcIn)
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
                            color = Color(0xFF09090B)
                        )
                    }
                }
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
