package com.minimal.launcher.ui.components

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary

private data class WidgetEntry(
    val info: AppWidgetProviderInfo,
    val label: String,
    val colSpan: Int,
    val rowSpan: Int
)

private data class WidgetAppGroup(
    val packageName: String,
    val appLabel: String,
    val appIcon: Drawable?,
    val widgets: List<WidgetEntry>
)

@Composable
fun WidgetPickerDialog(
    onDismiss: () -> Unit,
    onSelectProvider: (AppWidgetProviderInfo) -> Unit
) {
    val context = LocalContext.current
    val pm = context.packageManager
    var searchQuery by remember { mutableStateOf("") }
    var collapsedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }

    val groups = remember(context) {
        val manager = AppWidgetManager.getInstance(context)
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)

        fun inferSpan(info: AppWidgetProviderInfo): Pair<Int, Int> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                info.targetCellWidth > 0 &&
                info.targetCellHeight > 0
            ) {
                return info.targetCellWidth.coerceIn(1, 4) to info.targetCellHeight.coerceIn(1, 5)
            }
            val widthDp = (info.minWidth / density).toInt().coerceAtLeast(1)
            val heightDp = (info.minHeight / density).toInt().coerceAtLeast(1)
            val cols = ((widthDp + 30) / 70).coerceIn(1, 4)
            val rows = ((heightDp + 30) / 70).coerceIn(1, 5)
            return cols to rows
        }

        manager.installedProviders
            .groupBy { it.provider.packageName }
            .map { (pkg, pkgProviders) ->
                val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull()
                val appLabel = if (appInfo != null) {
                    runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrNull().orEmpty().ifBlank { pkg }
                } else {
                    pkg
                }
                val appIcon = if (appInfo != null) {
                    runCatching { pm.getApplicationIcon(appInfo) }.getOrNull()
                } else {
                    null
                }
                val entries = pkgProviders
                    .map { info ->
                        val (cols, rows) = inferSpan(info)
                        WidgetEntry(
                            info = info,
                            label = info.loadLabel(pm).orEmpty().ifBlank { appLabel },
                            colSpan = cols,
                            rowSpan = rows
                        )
                    }
                    .sortedWith(compareBy<WidgetEntry> { it.label.lowercase() }.thenBy { it.colSpan * it.rowSpan })
                WidgetAppGroup(
                    packageName = pkg,
                    appLabel = appLabel,
                    appIcon = appIcon,
                    widgets = entries
                )
            }
            .sortedBy { it.appLabel.lowercase() }
    }

    val filteredGroups = remember(groups, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            groups
        } else {
            groups.mapNotNull { group ->
                if (group.appLabel.contains(q, ignoreCase = true)) {
                    group
                } else {
                    val matchingWidgets = group.widgets.filter { it.label.contains(q, ignoreCase = true) }
                    if (matchingWidgets.isEmpty()) null else group.copy(widgets = matchingWidgets)
                }
            }
        }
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
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp, bottom = 10.dp)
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
                    Text(
                        text = "Add Widget",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search apps or widgets...", color = TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear",
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark,
                        focusedBorderColor = HairlineBorder,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (filteredGroups.isEmpty()) {
                    Text(
                        text = "No matching widgets found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    val forceExpanded = searchQuery.isNotBlank()
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 56.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredGroups, key = { it.packageName }) { group ->
                            val expanded = forceExpanded || group.packageName !in collapsedPackages
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                collapsedPackages = if (group.packageName in collapsedPackages) {
                                                    collapsedPackages - group.packageName
                                                } else {
                                                    collapsedPackages + group.packageName
                                                }
                                            }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AppIconImage(
                                            drawable = group.appIcon,
                                            contentDescription = group.appLabel,
                                            size = 30.dp,
                                            cacheKey = "widget_group_${group.packageName}"
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = group.appLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${group.widgets.size} widget${if (group.widgets.size == 1) "" else "s"}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextMuted
                                            )
                                        }
                                        Icon(
                                            imageVector = if (expanded) {
                                                Icons.Outlined.ExpandLess
                                            } else {
                                                Icons.Outlined.ExpandMore
                                            },
                                            contentDescription = if (expanded) "Collapse" else "Expand",
                                            tint = TextSecondary
                                        )
                                    }

                                    if (expanded) {
                                        group.widgets.forEachIndexed { index, entry ->
                                            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.65f))
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onSelectProvider(entry.info) }
                                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = entry.label,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = PureBlack,
                                                        border = BorderStroke(1.dp, HairlineBorder)
                                                    ) {
                                                        Text(
                                                            text = "${entry.colSpan}×${entry.rowSpan}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = TextSecondary,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(10.dp))
                                                WidgetVisualPreview(
                                                    info = entry.info,
                                                    label = entry.label,
                                                    appIcon = group.appIcon
                                                )
                                                if (index < group.widgets.lastIndex) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetVisualPreview(
    info: AppWidgetProviderInfo,
    label: String,
    appIcon: Drawable?
) {
    val context = LocalContext.current
    var layoutPreviewFailed by remember(info) { mutableStateOf(false) }
    val hasLayoutPreview = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        info.previewLayout != 0 &&
        !layoutPreviewFailed

    val previewBitmap = remember(info, layoutPreviewFailed) {
        if (hasLayoutPreview) {
            null
        } else {
            runCatching {
                info.loadPreviewImage(context, 0)?.let { drawableToSafeBitmap(it) }
            }.getOrNull()
        }
    }
    val widgetIcon = remember(info) {
        runCatching { info.loadIcon(context, 0) }.getOrNull() ?: appIcon
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp, max = 160.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(PureBlack.copy(alpha = 0.72f))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            hasLayoutPreview -> {
                AndroidView(
                    factory = { ctx ->
                        val holder = TouchBlockingFrameLayout(ctx)
                        val previewView = runCatching {
                            val providerContext = ctx.createPackageContext(info.provider.packageName, 0)
                            val remoteViews = RemoteViews(info.provider.packageName, info.previewLayout)
                            remoteViews.apply(providerContext, holder)
                        }.getOrNull()
                        if (previewView != null) {
                            holder.addView(
                                previewView,
                                FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    Gravity.CENTER
                                )
                            )
                        } else {
                            holder.post { layoutPreviewFailed = true }
                        }
                        holder
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp, max = 140.dp)
                )
            }

            previewBitmap != null -> {
                Image(
                    bitmap = previewBitmap,
                    contentDescription = "$label preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp, max = 140.dp)
                )
            }

            else -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AppIconImage(
                            drawable = widgetIcon,
                            contentDescription = label,
                            size = 40.dp,
                            cacheKey = "widget_fallback_${info.provider.packageName}_${info.provider.className}"
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AccentWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private class TouchBlockingFrameLayout(context: Context) : FrameLayout(context) {
    init {
        descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        isClickable = false
        isFocusable = false
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean = true
}

private fun drawableToSafeBitmap(drawable: Drawable, maxSidePx: Int = 560): ImageBitmap? {
    if (drawable is BitmapDrawable) {
        val raw = drawable.bitmap ?: return null
        return raw.asImageBitmap()
    }
    val intrinsicW = drawable.intrinsicWidth.takeIf { it > 0 } ?: 240
    val intrinsicH = drawable.intrinsicHeight.takeIf { it > 0 } ?: 160
    val scale = (maxSidePx.toFloat() / maxOf(intrinsicW, intrinsicH).coerceAtLeast(1)).coerceAtMost(1f)
    val targetW = (intrinsicW * scale).toInt().coerceIn(48, maxSidePx)
    val targetH = (intrinsicH * scale).toInt().coerceIn(48, maxSidePx)
    val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap.asImageBitmap()
}
