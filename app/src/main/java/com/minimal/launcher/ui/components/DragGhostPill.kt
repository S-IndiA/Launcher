package com.minimal.launcher.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.PureBlack
import kotlin.math.roundToInt

@Composable
fun DragGhostPill(
    stackedApps: List<InstalledApp>,
    totalCount: Int,
    offsetX: Float,
    offsetY: Float,
    customContent: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = CircleShape,
        color = AccentWhite.copy(alpha = 0.95f),
        shadowElevation = 8.dp,
        modifier = Modifier
            .offset {
                IntOffset(
                    (offsetX - 42f).roundToInt(),
                    (offsetY - 42f).roundToInt()
                )
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (customContent != null) {
                customContent()
            } else if (stackedApps.isNotEmpty()) {
                Box(
                    modifier = Modifier.width((30 + (stackedApps.size - 1) * 12).dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    stackedApps.asReversed().forEachIndexed { revIdx, ghostApp ->
                        val stackIdx = stackedApps.size - 1 - revIdx
                        Box(modifier = Modifier.offset(x = (stackIdx * 12).dp)) {
                            AppIconImage(
                                drawable = ghostApp.icon,
                                contentDescription = ghostApp.label,
                                size = 30.dp,
                                cacheKey = ghostApp.packageName
                            )
                        }
                    }
                }
                if (totalCount > 1) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$totalCount",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureBlack
                    )
                }
            }
        }
    }
}
