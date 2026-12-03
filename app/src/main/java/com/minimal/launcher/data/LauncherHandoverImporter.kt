package com.minimal.launcher.data

import android.content.ComponentName
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

/**
 * Parses external launcher backup archives (.zip, SQLite .db, and .xml layout files)
 * into a normalized internal layout model for preview and smooth handover.
 */
object LauncherHandoverImporter {

    data class ImportedHomeApp(
        val packageName: String,
        val pageIndex: Int,
        val col: Int,
        val row: Int
    )

    data class ImportedLayoutPreview(
        val sourceFormat: String,
        val pageCount: Int,
        val gridCols: Int,
        val gridRows: Int,
        val homeApps: List<ImportedHomeApp>,
        val dockPackages: List<String>,
        val folders: List<HomeFolderItem>,
        val widgetPlaceholders: List<HomeWidgetItem>,
        val unmatchedPackagesCount: Int
    )

    fun parseFromUri(
        context: Context,
        uri: Uri,
        installedPackages: Set<String>
    ): ImportedLayoutPreview {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Unable to open selected backup archive")
        val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
        val pathHint = uri.lastPathSegment.orEmpty().lowercase()

        return when {
            isZipHeader(rawBytes) || pathHint.endsWith(".zip") || mime.contains("zip") ->
                parseZipArchive(context, rawBytes, installedPackages)
            isSqliteHeader(rawBytes) || pathHint.endsWith(".db") ->
                parseSqliteDatabase(context, rawBytes, installedPackages)
            pathHint.endsWith(".xml") || mime.contains("xml") || looksLikeXml(rawBytes) ->
                parseXmlLayout(rawBytes.inputStream(), installedPackages, "XML Layout")
            else -> error("Unsupported handover format. Select a .zip, .db, or .xml layout file.")
        }
    }

    private fun parseZipArchive(
        context: Context,
        zipBytes: ByteArray,
        installedPackages: Set<String>
    ): ImportedLayoutPreview {
        var dbBytes: ByteArray? = null
        var xmlBytes: ByteArray? = null
        ZipInputStream(zipBytes.inputStream()).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                if (entry.isDirectory) continue
                val name = entry.name.lowercase()
                when {
                    name.endsWith(".db") && dbBytes == null -> dbBytes = zis.readBytes()
                    name.endsWith(".xml") && xmlBytes == null -> xmlBytes = zis.readBytes()
                }
            }
        }
        return when {
            dbBytes != null -> parseSqliteDatabase(context, dbBytes!!, installedPackages, "ZIP Archive (SQLite)")
            xmlBytes != null -> parseXmlLayout(xmlBytes!!.inputStream(), installedPackages, "ZIP Archive (XML)")
            else -> error("Archive does not contain a supported .db or .xml layout file.")
        }
    }

    private fun parseSqliteDatabase(
        context: Context,
        dbBytes: ByteArray,
        installedPackages: Set<String>,
        sourceFormat: String = "SQLite Database"
    ): ImportedLayoutPreview {
        val tempFile = File.createTempFile("handover_import_", ".db", context.cacheDir)
        return try {
            tempFile.writeBytes(dbBytes)
            val db = SQLiteDatabase.openDatabase(tempFile.path, null, SQLiteDatabase.OPEN_READONLY)
            db.use { database ->
                val tables = mutableListOf<String>()
                database.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table'",
                    null
                ).use { c ->
                    while (c.moveToNext()) tables.add(c.getString(0))
                }
                val favoritesTable = tables.firstOrNull {
                    it.equals("favorites", ignoreCase = true) ||
                        it.equals("workspace", ignoreCase = true) ||
                        it.equals("items", ignoreCase = true)
                } ?: error("No recognizable workspace table found in database.")

                val homeApps = mutableListOf<ImportedHomeApp>()
                val dockPackages = mutableListOf<String>()
                val foldersById = mutableMapOf<String, MutableList<String>>()
                val folderMeta = mutableMapOf<String, Triple<String, Int, Pair<Int, Int>>>()
                val widgetPlaceholders = mutableListOf<HomeWidgetItem>()
                var maxCol = 3
                var maxRow = 4
                var maxPage = 0
                var unmatched = 0
                var nextPlaceholderId = -1000

                database.rawQuery("SELECT * FROM $favoritesTable", null).use { cursor ->
                    val colIdx = { names: List<String> ->
                        names.firstNotNullOfOrNull { n ->
                            val idx = cursor.getColumnIndex(n)
                            if (idx >= 0) idx else null
                        }
                    }
                    val idxItemType = colIdx(listOf("itemType", "item_type", "type"))
                    val idxContainer = colIdx(listOf("container"))
                    val idxScreen = colIdx(listOf("screen", "page", "screen_id"))
                    val idxCellX = colIdx(listOf("cellX", "cell_x", "x"))
                    val idxCellY = colIdx(listOf("cellY", "cell_y", "y"))
                    val idxSpanX = colIdx(listOf("spanX", "span_x"))
                    val idxSpanY = colIdx(listOf("spanY", "span_y"))
                    val idxIntent = colIdx(listOf("intent", "component"))
                    val idxTitle = colIdx(listOf("title", "label"))
                    val idxId = colIdx(listOf("_id", "id"))

                    while (cursor.moveToNext()) {
                        val itemType = idxItemType?.let { cursor.getInt(it) } ?: 0
                        val container = idxContainer?.let { cursor.getInt(it) } ?: -100
                        val page = (idxScreen?.let { cursor.getInt(it) } ?: 0).coerceAtLeast(0)
                        val cellX = (idxCellX?.let { cursor.getInt(it) } ?: 0).coerceAtLeast(0)
                        val cellY = (idxCellY?.let { cursor.getInt(it) } ?: 0).coerceAtLeast(0)
                        val spanX = (idxSpanX?.let { cursor.getInt(it) } ?: 1).coerceAtLeast(1)
                        val spanY = (idxSpanY?.let { cursor.getInt(it) } ?: 1).coerceAtLeast(1)
                        val intentStr = idxIntent?.let { cursor.getString(it) }.orEmpty()
                        val title = idxTitle?.let { cursor.getString(it) }.orEmpty()
                        val rowId = idxId?.let { cursor.getLong(it).toString() } ?: "${page}_${cellX}_$cellY"

                        maxPage = maxOf(maxPage, page)
                        maxCol = maxOf(maxCol, cellX + spanX - 1)
                        maxRow = maxOf(maxRow, cellY + spanY - 1)

                        when (itemType) {
                            2 -> {
                                // Folder
                                folderMeta[rowId] = Triple(title.ifBlank { "Folder" }, page, cellX to cellY)
                            }
                            4, 5 -> {
                                // Widget -> interactive span-matched placeholder
                                widgetPlaceholders.add(
                                    HomeWidgetItem(
                                        appWidgetId = nextPlaceholderId--,
                                        pageIndex = page,
                                        col = cellX,
                                        row = cellY,
                                        colSpan = spanX.coerceAtLeast(1),
                                        rowSpan = spanY.coerceAtLeast(1),
                                        isPlaceholder = true,
                                        placeholderLabel = title.ifBlank { "Tap to bind widget (${spanX}x$spanY)" }
                                    )
                                )
                            }
                            else -> {
                                val pkg = extractPackageName(intentStr)
                                if (pkg != null) {
                                    if (pkg !in installedPackages) {
                                        unmatched++
                                    } else if (container == -101) {
                                        if (pkg !in dockPackages) dockPackages.add(pkg)
                                    } else if (container > 0) {
                                        foldersById.getOrPut(container.toString()) { mutableListOf() }.add(pkg)
                                    } else {
                                        homeApps.add(ImportedHomeApp(pkg, page, cellX, cellY))
                                    }
                                }
                            }
                        }
                    }
                }

                val cols = (maxCol + 1).coerceIn(4, 8)
                val rows = (maxRow + 1).coerceIn(4, 10)
                val folders = folderMeta.mapNotNull { (fid, meta) ->
                    val pkgs = foldersById[fid].orEmpty().distinct()
                    if (pkgs.isEmpty()) null else {
                        val (name, page, coords) = meta
                        HomeFolderItem(
                            id = "handover_folder_$fid",
                            name = name,
                            pageIndex = page,
                            packages = pkgs,
                            xFraction = (coords.first.toFloat() / (cols - 1).coerceAtLeast(1)).coerceIn(0f, 1f),
                            yFraction = (coords.second.toFloat() / (rows - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
                        )
                    }
                }

                ImportedLayoutPreview(
                    sourceFormat = sourceFormat,
                    pageCount = (maxPage + 1).coerceAtLeast(1),
                    gridCols = cols,
                    gridRows = rows,
                    homeApps = homeApps,
                    dockPackages = dockPackages,
                    folders = folders,
                    widgetPlaceholders = widgetPlaceholders,
                    unmatchedPackagesCount = unmatched
                )
            }
        } finally {
            tempFile.delete()
        }
    }

    fun parseXmlLayout(
        input: InputStream,
        installedPackages: Set<String>,
        sourceFormat: String = "XML Layout"
    ): ImportedLayoutPreview {
        val parser = Xml.newPullParser().apply { setInput(input, null) }
        val homeApps = mutableListOf<ImportedHomeApp>()
        val dockPackages = mutableListOf<String>()
        val folders = mutableListOf<HomeFolderItem>()
        val widgetPlaceholders = mutableListOf<HomeWidgetItem>()
        var currentFolderName: String? = null
        var currentFolderPage = 0
        var currentFolderCol = 0
        var currentFolderRow = 0
        val currentFolderPkgs = mutableListOf<String>()
        var maxCol = 3
        var maxRow = 4
        var maxPage = 0
        var unmatched = 0
        var nextPlaceholderId = -2000
        var folderIdx = 0

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.orEmpty().lowercase()
                    val pkgAttr = parser.getAttributeValue(null, "packageName")
                        ?: parser.getAttributeValue(null, "package")
                        ?: extractPackageName(parser.getAttributeValue(null, "component") ?: parser.getAttributeValue(null, "intent").orEmpty())
                    val page = parser.getAttributeValue(null, "screen")?.toIntOrNull()?.coerceAtLeast(0)
                        ?: parser.getAttributeValue(null, "page")?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    val col = parser.getAttributeValue(null, "x")?.toIntOrNull()?.coerceAtLeast(0)
                        ?: parser.getAttributeValue(null, "cellX")?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    val row = parser.getAttributeValue(null, "y")?.toIntOrNull()?.coerceAtLeast(0)
                        ?: parser.getAttributeValue(null, "cellY")?.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    val spanX = parser.getAttributeValue(null, "spanX")?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val spanY = parser.getAttributeValue(null, "spanY")?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val container = parser.getAttributeValue(null, "container").orEmpty()
                    val title = parser.getAttributeValue(null, "title")
                        ?: parser.getAttributeValue(null, "name") ?: ""

                    maxPage = maxOf(maxPage, page)
                    maxCol = maxOf(maxCol, col + spanX - 1)
                    maxRow = maxOf(maxRow, row + spanY - 1)

                    when (tag) {
                        "folder" -> {
                            currentFolderName = title.ifBlank { "Folder" }
                            currentFolderPage = page
                            currentFolderCol = col
                            currentFolderRow = row
                            currentFolderPkgs.clear()
                        }
                        "widget", "appwidget" -> {
                            widgetPlaceholders.add(
                                HomeWidgetItem(
                                    appWidgetId = nextPlaceholderId--,
                                    pageIndex = page,
                                    col = col,
                                    row = row,
                                    colSpan = spanX,
                                    rowSpan = spanY,
                                    isPlaceholder = true,
                                    placeholderLabel = title.ifBlank { "Tap to bind widget (${spanX}x$spanY)" }
                                )
                            )
                        }
                        "favorite", "app", "shortcut" -> {
                            if (pkgAttr != null) {
                                if (pkgAttr !in installedPackages) {
                                    unmatched++
                                } else if (currentFolderName != null) {
                                    currentFolderPkgs.add(pkgAttr)
                                } else if (container.equals("hotseat", ignoreCase = true) || container == "-101") {
                                    if (pkgAttr !in dockPackages) dockPackages.add(pkgAttr)
                                } else {
                                    homeApps.add(ImportedHomeApp(pkgAttr, page, col, row))
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("folder", ignoreCase = true) && currentFolderName != null) {
                        if (currentFolderPkgs.isNotEmpty()) {
                            val cols = (maxCol + 1).coerceIn(4, 8)
                            val rows = (maxRow + 1).coerceIn(4, 10)
                            folders.add(
                                HomeFolderItem(
                                    id = "handover_xml_folder_${folderIdx++}",
                                    name = currentFolderName!!,
                                    pageIndex = currentFolderPage,
                                    packages = currentFolderPkgs.distinct(),
                                    xFraction = (currentFolderCol.toFloat() / (cols - 1).coerceAtLeast(1)).coerceIn(0f, 1f),
                                    yFraction = (currentFolderRow.toFloat() / (rows - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
                                )
                            )
                        }
                        currentFolderName = null
                        currentFolderPkgs.clear()
                    }
                }
            }
            eventType = parser.next()
        }

        val cols = (maxCol + 1).coerceIn(4, 8)
        val rows = (maxRow + 1).coerceIn(4, 10)
        return ImportedLayoutPreview(
            sourceFormat = sourceFormat,
            pageCount = (maxPage + 1).coerceAtLeast(1),
            gridCols = cols,
            gridRows = rows,
            homeApps = homeApps,
            dockPackages = dockPackages,
            folders = folders,
            widgetPlaceholders = widgetPlaceholders,
            unmatchedPackagesCount = unmatched
        )
    }

    private fun extractPackageName(raw: String): String? {
        if (raw.isBlank()) return null
        val componentMarker = "component="
        val idx = raw.indexOf(componentMarker)
        val candidate = if (idx >= 0) {
            raw.substring(idx + componentMarker.length).substringBefore(';').substringBefore('/')
        } else {
            raw.substringBefore('/')
        }.trim()
        ComponentName.unflattenFromString(raw.trim())?.packageName?.let { return it }
        return candidate.takeIf { it.contains('.') && !it.contains(' ') }
    }

    private fun isZipHeader(bytes: ByteArray): Boolean =
        bytes.size >= 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()

    private fun isSqliteHeader(bytes: ByteArray): Boolean =
        bytes.size >= 16 && String(bytes.copyOfRange(0, 15)) == "SQLite format 3"

    private fun looksLikeXml(bytes: ByteArray): Boolean =
        String(bytes.copyOfRange(0, minOf(bytes.size, 64))).trimStart().startsWith("<")
}
