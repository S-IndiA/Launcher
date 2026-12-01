package com.minimal.launcher.ui.components

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextSecondary

@Composable
fun WidgetPickerDialog(
    onDismiss: () -> Unit,
    onSelectProvider: (AppWidgetProviderInfo) -> Unit
) {
    val context = LocalContext.current
    val pm = context.packageManager
    val providers = remember {
        val manager = AppWidgetManager.getInstance(context)
        manager.installedProviders
            .sortedBy { it.loadLabel(pm).lowercase() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Add Widget") },
        text = {
            if (providers.isEmpty()) {
                Text(
                    text = "No widgets available on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(providers, key = { "${it.provider.packageName}/${it.provider.className}" }) { info ->
                        val label = remember(info) { info.loadLabel(pm) }
                        val appLabel = remember(info) {
                            try {
                                val appInfo = pm.getApplicationInfo(info.provider.packageName, 0)
                                pm.getApplicationLabel(appInfo).toString()
                            } catch (_: Exception) {
                                info.provider.packageName
                            }
                        }
                        val icon = remember(info) {
                            try {
                                info.loadIcon(context, 0)
                            } catch (_: Exception) {
                                null
                            }
                        }

                        Surface(
                            onClick = { onSelectProvider(info) },
                            shape = RoundedCornerShape(10.dp),
                            color = PureBlack,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconImage(
                                    drawable = icon,
                                    contentDescription = label,
                                    size = 32.dp,
                                    cacheKey = "widget_${info.provider.packageName}_${info.provider.className}"
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = appLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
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
}
