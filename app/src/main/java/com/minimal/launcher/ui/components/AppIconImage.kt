package com.minimal.launcher.ui.components

import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextSecondary

private object AppIconCache {
    private val cache = LruCache<String, ImageBitmap>(120)

    fun getOrCreate(key: String, drawable: Drawable?): ImageBitmap? {
        if (drawable == null) return null
        cache.get(key)?.let { return it }
        return try {
            val bitmap = drawable.toBitmap(width = 96, height = 96).asImageBitmap()
            cache.put(key, bitmap)
            bitmap
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun AppIconImage(
    drawable: Drawable?,
    contentDescription: String,
    size: Dp = 32.dp,
    cacheKey: String = contentDescription,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(cacheKey, drawable) {
        AppIconCache.getOrCreate(cacheKey, drawable)
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contentDescription.take(1).uppercase(),
                color = TextSecondary
            )
        }
    }
}
