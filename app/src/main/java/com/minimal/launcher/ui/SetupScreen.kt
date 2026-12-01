package com.minimal.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary

@Composable
fun SetupScreen(
    uiState: LauncherUiState,
    onAddCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAssignApp: (String, String) -> Unit,
    onHideApp: (String) -> Unit,
    onAutoCategorizeRemaining: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onFinishSetup: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        color = PureBlack
    ) {
        when (step) {
            0 -> WelcomeStep(
                appCount = uiState.visibleApps.size,
                onNext = { step = 1 }
            )
            1 -> CategoriesStep(
                uiState = uiState,
                onAddCategory = onAddCategory,
                onDeleteCategory = onDeleteCategory,
                onBack = { step = 0 },
                onNext = { step = 2 }
            )
            2 -> CategorizeAppsStep(
                uiState = uiState,
                onAssignApp = onAssignApp,
                onHideApp = onHideApp,
                onAutoCategorizeRemaining = onAutoCategorizeRemaining,
                onBack = { step = 1 },
                onNext = { step = 3 }
            )
            else -> DefaultLauncherStep(
                isDefaultLauncher = uiState.isDefaultLauncher,
                onSetDefaultLauncher = onSetDefaultLauncher,
                onFinishSetup = onFinishSetup
            )
        }
    }
}

@Composable
private fun WelcomeStep(
    appCount: Int,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Column {
            Text(
                text = "FOLDR",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Less clutter.\nPurposeful categories.",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Instead of an endless grid of $appCount icons, Foldr groups your apps by their core nature—banking in one folder, shopping in another, work in its own.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentWhite,
                contentColor = PureBlack
            )
        ) {
            Text("Set up categories", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CategoriesStep(
    uiState: LauncherUiState,
    onAddCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Text(
            text = "STEP 1 OF 3",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Choose your folders",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Keep the categories that match how you use your phone, or add your own.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.categories, key = { it.id }) { category ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (category.description.isNotBlank()) {
                                Text(
                                    text = category.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (uiState.categories.size > 1) {
                            IconButton(onClick = { onDeleteCategory(category.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove ${category.name}",
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add custom category")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Text("Back")
            }
            Button(
                onClick = onNext,
                modifier = Modifier
                    .weight(2f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentWhite,
                    contentColor = PureBlack
                )
            ) {
                Text("Categorize apps", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showAddDialog) {
        AddCategoryDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, desc ->
                onAddCategory(name, desc)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategorizeAppsStep(
    uiState: LauncherUiState,
    onAssignApp: (String, String) -> Unit,
    onHideApp: (String) -> Unit,
    onAutoCategorizeRemaining: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val uncategorized = uiState.uncategorizedApps
    val totalVisible = uiState.visibleApps.size.coerceAtLeast(1)
    val categorizedCount = totalVisible - uncategorized.size
    val progress = categorizedCount.toFloat() / totalVisible.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STEP 2 OF 3",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
            Text(
                text = "$categorizedCount / $totalVisible organized",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp),
            color = AccentWhite,
            trackColor = HairlineBorder
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Categorize by core nature",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Tap a category to file the app away, or hide apps you don't want in your drawer.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        val currentApp = uncategorized.firstOrNull()
        if (currentApp != null) {
            val suggested = remember(currentApp.packageName, uiState.categories) {
                uiState.suggestCategoryFor(currentApp)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIconImage(
                                drawable = currentApp.icon,
                                contentDescription = currentApp.label,
                                size = 48.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentApp.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentApp.packageName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (suggested != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceElevated,
                                border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAssignApp(currentApp.packageName, suggested.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = AccentWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Suggested: ${suggested.name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "Tap to accept",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        TextButton(
                            onClick = { onHideApp(currentApp.packageName) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = TextSecondary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hide from drawer", color = TextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "WHAT IS ITS CORE NATURE?",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.categories.forEach { category ->
                        val isSuggested = suggested?.id == category.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSuggested) SurfaceElevated else SurfaceDark,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSuggested) AccentWhite.copy(alpha = 0.6f) else HairlineBorder
                            ),
                            modifier = Modifier.clickable {
                                onAssignApp(currentApp.packageName, category.id)
                            }
                        ) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = AccentWhite,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "All apps categorized",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your drawer is clean and organized.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uncategorized.isNotEmpty()) {
            TextButton(
                onClick = onAutoCategorizeRemaining,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = TextSecondary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Auto-categorize remaining (${uncategorized.size})",
                    color = TextSecondary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Text("Back")
            }
            Button(
                onClick = onNext,
                modifier = Modifier
                    .weight(2f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentWhite,
                    contentColor = PureBlack
                )
            ) {
                Text(
                    text = if (uncategorized.isEmpty()) "Continue" else "Finish later",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DefaultLauncherStep(
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onFinishSetup: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Column {
            Text(
                text = "STEP 3 OF 3",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isDefaultLauncher) "Foldr is your Home app" else "Set as default launcher",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isDefaultLauncher) {
                    "You're all set. Pressing the Home button will always bring you to your minimalist workspace."
                } else {
                    "Make Foldr your default Home app so pressing Home opens your clutter-free, categorized drawer."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )

            if (!isDefaultLauncher) {
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedButton(
                    onClick = onSetDefaultLauncher,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.5f))
                ) {
                    Text("Choose Default Home App", color = TextPrimary)
                }
            }
        }

        Button(
            onClick = onFinishSetup,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentWhite,
                contentColor = PureBlack
            )
        ) {
            Text("Enter Foldr", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("New Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category name") },
                    placeholder = { Text("e.g., Crypto, News, Work") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short description (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, description) },
                enabled = name.trim().isNotEmpty()
            ) {
                Text("Add", color = AccentWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
