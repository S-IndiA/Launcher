package com.minimal.launcher.ui.components

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object WallpaperGenerator {

    private enum class Style(val label: String) {
        AURORA("Aurora Mesh"),
        ORBS("Luminous Orbs"),
        WAVES("Minimal Waves"),
        PRISM("Horizon Prism"),
        OBSIDIAN("Obsidian Silk")
    }

    private data class Palette(
        val name: String,
        val colors: IntArray
    )

    private val palettes = listOf(
        Palette("Cosmic Indigo", intArrayOf(0xFF090B1A.toInt(), 0xFF1D1B4B.toInt(), 0xFF4338CA.toInt(), 0xFF06B6D4.toInt())),
        Palette("Northern Aurora", intArrayOf(0xFF071318.toInt(), 0xFF0F3D3E.toInt(), 0xFF10B981.toInt(), 0xFF6366F1.toInt())),
        Palette("Obsidian Ember", intArrayOf(0xFF0B090A.toInt(), 0xFF370617.toInt(), 0xFF9D0208.toInt(), 0xFFF48C06.toInt())),
        Palette("Velvet Dusk", intArrayOf(0xFF100818.toInt(), 0xFF3B0764.toInt(), 0xFF9D174D.toInt(), 0xFFF472B6.toInt())),
        Palette("Nordic Slate", intArrayOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF475569.toInt(), 0xFF94A3B8.toInt())),
        Palette("Deep Ocean", intArrayOf(0xFF030712.toInt(), 0xFF0C4A6E.toInt(), 0xFF0284C7.toInt(), 0xFF2DD4BF.toInt())),
        Palette("Warm Sand", intArrayOf(0xFF1C1917.toInt(), 0xFF44403C.toInt(), 0xFFB45309.toInt(), 0xFFFBBF24.toInt())),
        Palette("Monochrome Mist", intArrayOf(0xFF050507.toInt(), 0xFF18181B.toInt(), 0xFF3F3F46.toInt(), 0xFFA1A1AA.toInt()))
    )

    fun generateRandomBitmap(
        width: Int = 1080,
        height: Int = 2400,
        seed: Long = System.nanoTime()
    ): Pair<Bitmap, String> {
        val rng = Random(seed)
        val style = Style.entries[rng.nextInt(Style.entries.size)]
        val palette = palettes[rng.nextInt(palettes.size)]
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val wf = width.toFloat()
        val hf = height.toFloat()

        // Base angled linear gradient
        val angle = rng.nextFloat() * 360f
        val rad = Math.toRadians(angle.toDouble())
        val dx = (cos(rad) * wf * 0.6).toFloat()
        val dy = (sin(rad) * hf * 0.6).toFloat()
        paint.shader = LinearGradient(
            wf * 0.5f - dx,
            hf * 0.5f - dy,
            wf * 0.5f + dx,
            hf * 0.5f + dy,
            intArrayOf(palette.colors[0], palette.colors[1], palette.colors[0]),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, wf, hf, paint)
        paint.shader = null

        when (style) {
            Style.AURORA -> {
                val blobCount = 4 + rng.nextInt(3)
                for (i in 0 until blobCount) {
                    val cx = rng.nextFloat() * wf
                    val cy = rng.nextFloat() * hf
                    val radius = wf * (0.55f + rng.nextFloat() * 0.65f)
                    val color = palette.colors[1 + (i % (palette.colors.size - 1))]
                    val alphaColor = withAlpha(color, 110 + rng.nextInt(70))
                    paint.shader = RadialGradient(
                        cx, cy, radius,
                        intArrayOf(alphaColor, withAlpha(color, 0)),
                        floatArrayOf(0f, 1f),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawCircle(cx, cy, radius, paint)
                }
                paint.shader = null
            }

            Style.ORBS -> {
                val orbCount = 5 + rng.nextInt(4)
                for (i in 0 until orbCount) {
                    val cx = rng.nextFloat() * wf
                    val cy = rng.nextFloat() * hf
                    val radius = wf * (0.22f + rng.nextFloat() * 0.42f)
                    val base = palette.colors[1 + rng.nextInt(palette.colors.size - 1)]
                    paint.shader = RadialGradient(
                        cx - radius * 0.25f,
                        cy - radius * 0.25f,
                        radius,
                        intArrayOf(withAlpha(base, 190), withAlpha(base, 65), withAlpha(base, 0)),
                        floatArrayOf(0f, 0.65f, 1f),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawCircle(cx, cy, radius, paint)
                }
                paint.shader = null
            }

            Style.WAVES -> {
                val layers = 5
                for (i in 0 until layers) {
                    val baseY = hf * (0.28f + i * 0.14f)
                    val amp = hf * (0.04f + rng.nextFloat() * 0.05f)
                    val phase = rng.nextFloat() * 6.28f
                    val path = Path().apply {
                        moveTo(0f, hf)
                        lineTo(0f, baseY)
                        val steps = 24
                        for (s in 0..steps) {
                            val x = wf * s / steps.toFloat()
                            val y = baseY + (sin((s / steps.toFloat()) * 4.5f + phase) * amp)
                            lineTo(x, y)
                        }
                        lineTo(wf, hf)
                        close()
                    }
                    val col = palette.colors[1 + (i % (palette.colors.size - 1))]
                    paint.shader = LinearGradient(
                        0f, baseY - amp, 0f, hf,
                        withAlpha(col, 135),
                        withAlpha(palette.colors[0], 220),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawPath(path, paint)
                }
                paint.shader = null
            }

            Style.PRISM -> {
                val bands = 6
                for (i in 0 until bands) {
                    val y0 = hf * (i / bands.toFloat()) - hf * 0.1f
                    val y1 = y0 + hf * (0.35f + rng.nextFloat() * 0.25f)
                    val path = Path().apply {
                        moveTo(0f, y0)
                        lineTo(wf, y0 + (rng.nextFloat() - 0.5f) * hf * 0.28f)
                        lineTo(wf, y1 + (rng.nextFloat() - 0.5f) * hf * 0.28f)
                        lineTo(0f, y1)
                        close()
                    }
                    val col = palette.colors[1 + (i % (palette.colors.size - 1))]
                    paint.shader = LinearGradient(
                        0f, y0, wf, y1,
                        withAlpha(col, 85),
                        withAlpha(col, 15),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawPath(path, paint)
                }
                paint.shader = null
            }

            Style.OBSIDIAN -> {
                val cx = wf * (0.25f + rng.nextFloat() * 0.5f)
                val cy = hf * (0.25f + rng.nextFloat() * 0.5f)
                val r = maxOf(wf, hf) * 0.75f
                paint.shader = RadialGradient(
                    cx, cy, r,
                    intArrayOf(
                        withAlpha(palette.colors[3], 150),
                        withAlpha(palette.colors[2], 95),
                        withAlpha(palette.colors[0], 245)
                    ),
                    floatArrayOf(0f, 0.42f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, wf, hf, paint)
                paint.shader = null
            }
        }

        return bitmap to "${style.label} · ${palette.name}"
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return AndroidColor.argb(
            alpha.coerceIn(0, 255),
            AndroidColor.red(color),
            AndroidColor.green(color),
            AndroidColor.blue(color)
        )
    }

    fun applyAsLauncherWallpaper(context: Context, bitmap: Bitmap): Boolean {
        return try {
            val target = WallpaperStorage.customWallpaperFile(context)
            FileOutputStream(target).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun saveToGallery(context: Context, bitmap: Bitmap): Boolean {
        val fileName = "mini_launcher_${System.currentTimeMillis()}.jpg"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/mini-Launcher")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                } ?: return false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                @Suppress("DEPRECATION")
                val picturesDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "mini-Launcher"
                )
                if (!picturesDir.exists()) picturesDir.mkdirs()
                val file = File(picturesDir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DATA, file.absolutePath)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                }
                context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                true
            }
        } catch (_: Exception) {
            false
        }
    }
}

@Composable
fun WallpaperGeneratorDialog(
    onDismiss: () -> Unit,
    onApplyWallpaper: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var seed by remember { mutableLongStateOf(System.nanoTime()) }
    var generatedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var styleLabel by remember { mutableStateOf("Generating...") }
    var isGenerating by remember { mutableStateOf(true) }

    LaunchedEffect(seed) {
        isGenerating = true
        val (bmp, label) = withContext(Dispatchers.Default) {
            WallpaperGenerator.generateRandomBitmap(seed = seed)
        }
        generatedBitmap = bmp
        styleLabel = label
        isGenerating = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PureBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Wallpaper Generator",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = styleLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = generatedBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = styleLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (isGenerating) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = AccentWhite)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        enabled = !isGenerating,
                        onClick = { seed = System.nanoTime() },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Random", color = TextPrimary)
                    }

                    OutlinedButton(
                        enabled = generatedBitmap != null && !isGenerating,
                        onClick = {
                            val bmp = generatedBitmap ?: return@OutlinedButton
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    WallpaperGenerator.saveToGallery(context, bmp)
                                }
                                Toast.makeText(
                                    context,
                                    if (ok) "Saved to Gallery" else "Unable to save to Gallery",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save", color = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    enabled = generatedBitmap != null && !isGenerating,
                    onClick = {
                        val bmp = generatedBitmap ?: return@Button
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) {
                                WallpaperGenerator.applyAsLauncherWallpaper(context, bmp)
                            }
                            if (ok) {
                                onApplyWallpaper()
                                onDismiss()
                            } else {
                                Toast.makeText(context, "Failed to apply wallpaper", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentWhite,
                        contentColor = PureBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = PureBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set as Wallpaper", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
