package com.minimal.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

enum class LauncherWallpaper(
    val id: String,
    val title: String,
    val subtitle: String
) {
    PURE_BLACK("pure_black", "Pure Black", "True AMOLED black canvas"),
    MIDNIGHT_HORIZON("midnight_horizon", "Midnight Horizon", "Deep slate to obsidian gradient"),
    AURORA_MIST("aurora_mist", "Aurora Mist", "Subtle indigo & teal ambient glow"),
    WARM_DUSK("warm_dusk", "Warm Dusk", "Muted charcoal & dusk amber"),
    MINIMAL_GRID("minimal_grid", "Minimal Grid", "Architectural matte dot matrix"),
    ZEN_RINGS("zen_rings", "Zen Rings", "Concentric minimalist ripples"),
    SYSTEM("system", "System Wallpaper", "Use your device wallpaper");

    companion object {
        fun fromId(id: String?): LauncherWallpaper =
            entries.firstOrNull { it.id == id } ?: MIDNIGHT_HORIZON
    }
}

@Composable
fun WallpaperBackground(
    wallpaper: LauncherWallpaper,
    modifier: Modifier = Modifier
) {
    when (wallpaper) {
        LauncherWallpaper.SYSTEM -> {
            // Transparent window lets Android's system wallpaper show through;
            // add a subtle dark scrim so minimalist white typography stays crisp.
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
        }

        LauncherWallpaper.PURE_BLACK -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF000000))
            )
        }

        LauncherWallpaper.MIDNIGHT_HORIZON -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F172A),
                                Color(0xFF090D16),
                                Color(0xFF000000)
                            )
                        )
                    )
            )
        }

        LauncherWallpaper.AURORA_MIST -> {
            Canvas(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF05070B))
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF134E4A).copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.2f),
                        radius = size.maxDimension * 0.6f
                    ),
                    radius = size.maxDimension * 0.6f,
                    center = Offset(size.width * 0.25f, size.height * 0.2f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF312E81).copy(alpha = 0.40f), Color.Transparent),
                        center = Offset(size.width * 0.8f, size.height * 0.75f),
                        radius = size.maxDimension * 0.55f
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.8f, size.height * 0.75f)
                )
            }
        }

        LauncherWallpaper.WARM_DUSK -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1C1917),
                                Color(0xFF291D18),
                                Color(0xFF09090B)
                            )
                        )
                    )
            )
        }

        LauncherWallpaper.MINIMAL_GRID -> {
            Canvas(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF09090B))
            ) {
                val step = 48f
                val dotColor = Color(0xFFFFFFFF).copy(alpha = 0.08f)
                var x = step / 2f
                while (x < size.width) {
                    var y = step / 2f
                    while (y < size.height) {
                        drawCircle(color = dotColor, radius = 1.6f, center = Offset(x, y))
                        y += step
                    }
                    x += step
                }
            }
        }

        LauncherWallpaper.ZEN_RINGS -> {
            Canvas(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF070709))
            ) {
                val center = Offset(size.width * 0.5f, size.height * 0.38f)
                val ringColor = Color(0xFFFFFFFF).copy(alpha = 0.06f)
                val maxR = size.maxDimension * 0.65f
                var r = 80f
                while (r < maxR) {
                    drawCircle(
                        color = ringColor,
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )
                    r += 76f
                }
            }
        }
    }
}
