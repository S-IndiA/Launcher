package com.minimal.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextSecondary

/**
 * Shared dialog for choosing built-in wallpapers, picking a custom image, or opening the system wallpaper picker.
 */
@Composable
fun WallpaperPickerDialog(
    selectedId: String,
    wallpaperRevision: Int,
    onDismiss: () -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onPickCustomWallpaperImage: () -> Unit,
    onCustomWallpaperGenerated: () -> Unit = {},
    onOpenSystemWallpaperPicker: () -> Unit
) {
    var showGenerator by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Choose Wallpaper") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LauncherWallpaper.entries, key = { it.id }) { wp ->
                    val isSelected = wp.id == selectedId
                    Surface(
                        onClick = {
                            if (wp == LauncherWallpaper.CUSTOM_IMAGE) {
                                onDismiss()
                                onPickCustomWallpaperImage()
                            } else {
                                onSelectWallpaper(wp.id)
                                onDismiss()
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = PureBlack,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) AccentWhite else HairlineBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 34.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                WallpaperBackground(
                                    wallpaper = wp,
                                    revision = wallpaperRevision
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = wp.title, style = MaterialTheme.typography.bodyLarge)
                                Text(text = wp.subtitle, style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { showGenerator = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text("Generate Random Wallpaper")
                    }
                }
                item {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenSystemWallpaperPicker()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text("Change Device Wallpaper")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )

    if (showGenerator) {
        WallpaperGeneratorDialog(
            onDismiss = { showGenerator = false },
            onApplyWallpaper = {
                onCustomWallpaperGenerated()
                onDismiss()
            }
        )
    }
}
