package com.minimal.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.os.Build
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

data class ThirdPartyIconPack(
    val packageName: String,
    val label: String,
    val icon: Drawable?
)

/**
 * Discovers installed third-party Android icon packs (ADW / Nova / Apex / Go)
 * and resolves app icons from their appfilter.xml mappings.
 */
class IconPackManager(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val filterCache = mutableMapOf<String, Map<String, String>>()
    private val packageFallbackCache = mutableMapOf<String, Map<String, String>>()

    fun getInstalledIconPacks(): List<ThirdPartyIconPack> {
        val found = linkedMapOf<String, ThirdPartyIconPack>()
        for (action in THEME_ACTIONS) {
            val intent = Intent(action)
            val infos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
            for (info in infos) {
                val pkg = info.activityInfo.packageName
                if (pkg == context.packageName || pkg in found) continue
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                val icon = try {
                    info.loadIcon(pm)
                } catch (_: Exception) {
                    null
                }
                found[pkg] = ThirdPartyIconPack(
                    packageName = pkg,
                    label = label,
                    icon = icon
                )
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    fun loadIconForApp(
        iconPackPackage: String,
        appPackage: String,
        appActivity: String
    ): Drawable? {
        return try {
            val packRes = pm.getResourcesForApplication(iconPackPackage)
            ensureParsed(iconPackPackage, packRes)
            val componentKey = "$appPackage/$appActivity"
            val drawableName = filterCache[iconPackPackage]?.get(componentKey)
                ?: packageFallbackCache[iconPackPackage]?.get(appPackage)
                ?: return null
            val resId = packRes.getIdentifier(drawableName, "drawable", iconPackPackage)
            if (resId != 0) packRes.getDrawable(resId, null) else null
        } catch (_: Exception) {
            null
        }
    }

    private fun ensureParsed(iconPackPackage: String, packRes: Resources) {
        if (iconPackPackage in filterCache) return

        val componentMap = mutableMapOf<String, String>()
        val pkgFallbackMap = mutableMapOf<String, String>()

        try {
            val xmlResId = packRes.getIdentifier("appfilter", "xml", iconPackPackage)
            if (xmlResId != 0) {
                val parser = packRes.getXml(xmlResId)
                parseAppFilter(parser, componentMap, pkgFallbackMap)
            } else {
                packRes.assets.open("appfilter.xml").use { stream ->
                    val factory = XmlPullParserFactory.newInstance()
                    val parser = factory.newPullParser()
                    parser.setInput(stream, "UTF-8")
                    parseAppFilter(parser, componentMap, pkgFallbackMap)
                }
            }
        } catch (_: Exception) {
        }

        filterCache[iconPackPackage] = componentMap
        packageFallbackCache[iconPackPackage] = pkgFallbackMap
    }

    private fun parseAppFilter(
        parser: XmlPullParser,
        componentMap: MutableMap<String, String>,
        pkgFallbackMap: MutableMap<String, String>
    ) {
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                    val inner = component
                        .removePrefix("ComponentInfo{")
                        .removeSuffix("}")
                    if (inner.contains("/")) {
                        componentMap[inner] = drawable
                        val pkg = inner.substringBefore("/")
                        pkgFallbackMap.putIfAbsent(pkg, drawable)
                    }
                }
            }
            eventType = parser.next()
        }
    }

    companion object {
        private val THEME_ACTIONS = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "com.gau.go.launcherex.theme"
        )
    }
}
