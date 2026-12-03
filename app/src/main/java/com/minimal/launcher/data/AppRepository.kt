package com.minimal.launcher.data

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings

/**
 * Queries installed launchable applications and handles launching, app info,
 * uninstalling, and default home role checks.
 */
class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    fun loadInstalledApps(): List<InstalledApp> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val personalApps = resolveInfos
            .asSequence()
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val appInfo = info.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val androidCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appInfo.category
                } else {
                    ApplicationInfo.CATEGORY_UNDEFINED
                }
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                    .ifEmpty { info.activityInfo.packageName }
                val icon = try {
                    info.loadIcon(pm)
                } catch (_: Exception) {
                    null
                }
                InstalledApp(
                    packageName = info.activityInfo.packageName,
                    activityName = info.activityInfo.name,
                    label = label,
                    androidCategory = androidCategory,
                    isSystemApp = isSystem,
                    icon = icon,
                    isWorkProfile = false
                )
            }
            .toList()

        val workApps = loadWorkProfileApps()
        return (personalApps + workApps).sortedBy { it.label.lowercase() }
    }

    private fun loadWorkProfileApps(): List<InstalledApp> {
        val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager ?: return emptyList()
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps ?: return emptyList()
        val myHandle = Process.myUserHandle()
        val profiles = try {
            userManager.userProfiles
        } catch (_: Exception) {
            emptyList()
        }
        val result = mutableListOf<InstalledApp>()
        for (profile in profiles) {
            if (profile == myHandle) continue
            val serial = try {
                userManager.getSerialNumberForUser(profile)
            } catch (_: Exception) {
                continue
            }
            val activities = try {
                launcherApps.getActivityList(null, profile)
            } catch (_: Exception) {
                emptyList()
            }
            for (activityInfo in activities) {
                val appInfo = activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val androidCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appInfo.category
                } else {
                    ApplicationInfo.CATEGORY_UNDEFINED
                }
                val label = activityInfo.label?.toString()?.trim().orEmpty()
                    .ifEmpty { activityInfo.componentName.packageName }
                val icon = try {
                    activityInfo.getBadgedIcon(0)
                } catch (_: Exception) {
                    null
                }
                result.add(
                    InstalledApp(
                        packageName = "${activityInfo.componentName.packageName}#work_$serial",
                        activityName = activityInfo.componentName.className,
                        label = label,
                        androidCategory = androidCategory,
                        isSystemApp = isSystem,
                        icon = icon,
                        userHandleSerial = serial,
                        isWorkProfile = true
                    )
                )
            }
        }
        return result
    }

    fun launchApp(app: InstalledApp): Boolean {
        val rawPackage = app.packageName.substringBefore("#")
        if (app.isWorkProfile && app.userHandleSerial != null) {
            val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            val targetHandle: UserHandle? = userManager?.getUserForSerialNumber(app.userHandleSerial)
            if (launcherApps != null && targetHandle != null) {
                return try {
                    launcherApps.startMainActivity(
                        ComponentName(rawPackage, app.activityName),
                        targetHandle,
                        null,
                        null
                    )
                    true
                } catch (_: Exception) {
                    false
                }
            }
        }
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(rawPackage, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            val fallback = pm.getLaunchIntentForPackage(rawPackage)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            } else {
                false
            }
        }
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun requestUninstall(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun isDefaultLauncher(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == context.packageName
    }

    fun createSetDefaultLauncherIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }
}
