package com.example.ui.screens

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.webkit.MimeTypeMap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.R
import com.example.core.AeroAccent
import com.example.core.UrlUtils
import com.example.data.DownloadEntity
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlassWindow
import com.example.ui.components.AeroGlossPill
import com.example.ui.components.AeroSplitGlossButton
import com.example.ui.components.aeroSplitGlossBrush
import com.example.ui.theme.AeroAmberBottom
import com.example.ui.theme.AeroAmberMid
import com.example.ui.theme.AeroAmberTop
import com.example.ui.theme.AeroCloseBottom
import com.example.ui.theme.AeroCloseLowerMid
import com.example.ui.theme.AeroCloseTop
import com.example.ui.theme.AeroCloseUpperMid
import com.example.ui.theme.AeroErrorRed
import com.example.ui.theme.AeroGelGreenBottom
import com.example.ui.theme.AeroGelGreenLowerMid
import com.example.ui.theme.AeroGelGreenTop
import com.example.ui.theme.AeroGelGreenUpperMid
import com.example.ui.theme.AeroGlassDivider
import com.example.ui.theme.AeroInkMuted
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary
import com.example.ui.theme.AeroPrivateBottom
import com.example.ui.theme.AeroPrivateLowerMid
import com.example.ui.theme.AeroPrivateTop
import com.example.ui.theme.AeroPrivateUpperMid
import com.example.ui.theme.AeroTitleBottom
import com.example.ui.theme.AeroTitleLowerMid
import com.example.ui.theme.AeroTitleTop
import com.example.ui.theme.AeroTitleUpperMid
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class DownloadFilter { ALL, APKS, FILES }

private enum class FileBadgeKind {
    APK,
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT,
    ARCHIVE,
    GENERIC,
    FAILED
}

private data class DownloadDateSection(
    val header: String,
    val items: List<DownloadEntity>
)

@Composable
fun DownloadsSheet(
    accent: AeroAccent,
    glassOpacity: Float,
    downloads: List<DownloadEntity>,
    onDeleteDownload: (Long) -> Unit,
    onClearDownloads: () -> Unit,
    onRefreshDownloads: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeFilter by remember { mutableStateOf(DownloadFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val activeCount = remember(downloads) {
        downloads.count { it.status == "DOWNLOADING" || it.status == "PENDING" }
    }

    LaunchedEffect(activeCount) {
        while (activeCount > 0) {
            onRefreshDownloads()
            delay(1500L)
        }
    }

    val filteredDownloads = remember(downloads, activeFilter, searchQuery) {
        downloads.filter { entry ->
            val isApk = entry.isApkFile()
            val matchesFilter = when (activeFilter) {
                DownloadFilter.ALL -> true
                DownloadFilter.APKS -> isApk
                DownloadFilter.FILES -> !isApk
            }
            val matchesQuery = searchQuery.isBlank() ||
                entry.fileName.contains(searchQuery, ignoreCase = true) ||
                entry.sourceUrl.contains(searchQuery, ignoreCase = true) ||
                entry.source.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    val groupedSections = remember(filteredDownloads) {
        groupDownloadsByDate(filteredDownloads)
    }

    val apkCount = remember(downloads) { downloads.count { it.isApkFile() } }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.ENGLISH) }
    val subtitleText = remember(downloads.size, activeCount) {
        when {
            activeCount > 0 -> "$activeCount downloading • ${downloads.size} total"
            downloads.size == 1 -> "1 downloaded file"
            else -> "${downloads.size} downloaded files"
        }
    }

    AeroGlassWindow(
        title = "Downloads",
        subtitle = subtitleText,
        accent = accent,
        glassOpacity = glassOpacity,
        onClose = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
            .testTag("downloads_sheet_window")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AeroSplitGlossButton(
                    text = "All (${downloads.size})",
                    variant = if (activeFilter == DownloadFilter.ALL) AeroGelVariant.BLUE else AeroGelVariant.PEARL,
                    onClick = { activeFilter = DownloadFilter.ALL },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    testTag = "downloads_filter_all"
                )
                AeroSplitGlossButton(
                    text = "APKs ($apkCount)",
                    variant = if (activeFilter == DownloadFilter.APKS) AeroGelVariant.GREEN else AeroGelVariant.PEARL,
                    onClick = { activeFilter = DownloadFilter.APKS },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    testTag = "downloads_filter_apks"
                )
                AeroSplitGlossButton(
                    text = "Files (${downloads.size - apkCount})",
                    variant = if (activeFilter == DownloadFilter.FILES) AeroGelVariant.BLUE else AeroGelVariant.PEARL,
                    onClick = { activeFilter = DownloadFilter.FILES },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    testTag = "downloads_filter_files"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFF6B9ECA), RoundedCornerShape(24.dp))
                    .padding(start = 12.dp, end = if (searchQuery.isNotEmpty()) 2.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = AeroInkSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search downloads…",
                            style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkMuted)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = AeroInkPrimary),
                        cursorBrush = SolidColor(Color(0xFF0E6BC4)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("downloads_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("downloads_search_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = AeroInkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = AeroGlassDivider)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 360.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (groupedSections.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = Color(0xFF5D9BD1),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (downloads.isEmpty()) {
                                stringResource(R.string.empty_downloads)
                            } else {
                                "No matching downloads found."
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkSecondary),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                groupedSections.forEach { section ->
                    item(key = "header_${section.header}") {
                        Text(
                            text = section.header,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = AeroInkSecondary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, top = 8.dp, bottom = 4.dp)
                        )
                    }

                    items(section.items, key = { it.id }) { item ->
                        DownloadItemRow(
                            item = item,
                            timeLabel = timeFormat.format(Date(item.downloadedAt)),
                            onClick = {
                                when (item.status) {
                                    "DOWNLOADING", "PENDING" -> {
                                        onShowMessage("Download still in progress…")
                                    }
                                    "FAILED" -> {
                                        val retryUrl = item.sourceUrl
                                        if (retryUrl.startsWith("http://", ignoreCase = true) ||
                                            retryUrl.startsWith("https://", ignoreCase = true)
                                        ) {
                                            onOpenUrl(retryUrl)
                                            onDismiss()
                                        } else {
                                            onShowMessage("Unable to retry this download")
                                        }
                                    }
                                    else -> {
                                        openDownloadEntry(context, item, onShowMessage)
                                    }
                                }
                            },
                            onDelete = { onDeleteDownload(item.id) }
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xD8DCECFA))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (downloads.isEmpty()) {
                    "Downloads appear here"
                } else {
                    "Tap a file to open or install"
                },
                style = MaterialTheme.typography.labelMedium.copy(color = AeroInkSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            )
            AeroSplitGlossButton(
                text = "Clear List",
                icon = Icons.Rounded.DeleteSweep,
                variant = AeroGelVariant.RED,
                enabled = downloads.isNotEmpty(),
                onClick = onClearDownloads,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                testTag = "downloads_clear_button"
            )
        }
    }
}

@Composable
private fun DownloadItemRow(
    item: DownloadEntity,
    timeLabel: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isApk = item.isApkFile()
    val isBridge = item.source == "BYPASS_BRIDGE"
    val isDownloading = item.status == "DOWNLOADING" || item.status == "PENDING"
    val isFailed = item.status == "FAILED"

    val badgeKind = item.fileBadgeKind(isApk = isApk, isFailed = isFailed)
    val originText = if (isBridge) {
        "Bypass Bridge"
    } else {
        UrlUtils.extractHost(item.sourceUrl)
    }

    val progressFraction = if (item.sizeBytes > 0L && item.downloadedBytes > 0L) {
        (item.downloadedBytes.toFloat() / item.sizeBytes.toFloat()).coerceIn(0.02f, 1f)
    } else {
        null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag("download_item_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(badgeBrushFor(badgeKind))
                .border(1.dp, Color(0xCCFFFFFF), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = badgeIconFor(badgeKind),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.fileName,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = AeroInkPrimary,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))

            when {
                isDownloading -> {
                    val progressText = buildString {
                        val doneText = formatFileSize(item.downloadedBytes)
                        val totalText = formatFileSize(item.sizeBytes)
                        if (doneText.isNotEmpty() && totalText.isNotEmpty()) {
                            append("$doneText / $totalText")
                        } else if (doneText.isNotEmpty()) {
                            append(doneText)
                        } else {
                            append(if (item.status == "PENDING") "Starting download…" else "Downloading…")
                        }
                        if (originText.isNotBlank()) {
                            append(" • ")
                            append(originText)
                        }
                    }
                    Text(
                        text = progressText,
                        style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    if (progressFraction != null) {
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF1477D2),
                            trackColor = Color(0xFFCDE3F5),
                            strokeCap = StrokeCap.Round
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF1477D2),
                            trackColor = Color(0xFFCDE3F5),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                isFailed -> {
                    Text(
                        text = "Failed • Tap to retry • $originText",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = AeroErrorRed,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                else -> {
                    val sizeText = formatFileSize(item.sizeBytes)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isBridge) {
                            AeroGlossPill(
                                text = "Bridge",
                                variant = AeroGelVariant.GREEN
                            )
                        }
                        Text(
                            text = buildString {
                                if (sizeText.isNotEmpty()) {
                                    append(sizeText)
                                    append(" • ")
                                }
                                if (originText.isNotBlank()) {
                                    append(originText)
                                    append(" • ")
                                }
                                append(timeLabel)
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (!isDownloading && !isFailed) {
            Spacer(modifier = Modifier.width(6.dp))
            AeroGlossPill(
                text = if (isApk) "Install" else "Open",
                variant = if (isApk) AeroGelVariant.GREEN else AeroGelVariant.BLUE
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_download_${item.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Remove ${item.fileName}",
                tint = AeroInkSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun groupDownloadsByDate(items: List<DownloadEntity>): List<DownloadDateSection> {
    if (items.isEmpty()) return emptyList()
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
    val todayCal = Calendar.getInstance()
    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val itemCal = Calendar.getInstance()

    val orderedMap = linkedMapOf<String, MutableList<DownloadEntity>>()
    for (item in items) {
        itemCal.timeInMillis = item.downloadedAt
        val header = when {
            isSameDay(itemCal, todayCal) -> "Today"
            isSameDay(itemCal, yesterdayCal) -> "Yesterday"
            else -> dateFormat.format(Date(item.downloadedAt))
        }
        orderedMap.getOrPut(header) { mutableListOf() }.add(item)
    }
    return orderedMap.map { (header, group) -> DownloadDateSection(header, group) }
}

private fun isSameDay(a: Calendar, b: Calendar): Boolean {
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

private fun DownloadEntity.isApkFile(): Boolean {
    return fileName.lowercase(Locale.ENGLISH).endsWith(".apk") ||
        mimeType?.lowercase(Locale.ENGLISH)?.contains("android.package-archive") == true
}

private fun DownloadEntity.fileBadgeKind(isApk: Boolean, isFailed: Boolean): FileBadgeKind {
    if (isFailed) return FileBadgeKind.FAILED
    if (isApk) return FileBadgeKind.APK
    val lowerName = fileName.lowercase(Locale.ENGLISH)
    val lowerMime = mimeType?.lowercase(Locale.ENGLISH).orEmpty()
    return when {
        lowerMime.startsWith("image/") ||
            listOf(".png", ".jpg", ".jpeg", ".webp", ".gif", ".bmp", ".svg").any { lowerName.endsWith(it) } ->
            FileBadgeKind.IMAGE
        lowerMime.startsWith("video/") ||
            listOf(".mp4", ".mkv", ".webm", ".mov", ".avi").any { lowerName.endsWith(it) } ->
            FileBadgeKind.VIDEO
        lowerMime.startsWith("audio/") ||
            listOf(".mp3", ".wav", ".ogg", ".flac", ".m4a", ".aac").any { lowerName.endsWith(it) } ->
            FileBadgeKind.AUDIO
        lowerMime == "application/pdf" || lowerMime.startsWith("text/") ||
            listOf(".pdf", ".doc", ".docx", ".txt", ".csv", ".xls", ".xlsx", ".ppt", ".pptx", ".md")
                .any { lowerName.endsWith(it) } ->
            FileBadgeKind.DOCUMENT
        lowerMime.contains("zip") || lowerMime.contains("compressed") || lowerMime.contains("archive") ||
            listOf(".zip", ".rar", ".7z", ".tar", ".gz").any { lowerName.endsWith(it) } ->
            FileBadgeKind.ARCHIVE
        else -> FileBadgeKind.GENERIC
    }
}

private fun badgeIconFor(kind: FileBadgeKind): ImageVector = when (kind) {
    FileBadgeKind.APK -> Icons.Rounded.Android
    FileBadgeKind.IMAGE -> Icons.Rounded.Image
    FileBadgeKind.VIDEO -> Icons.Rounded.Movie
    FileBadgeKind.AUDIO -> Icons.Rounded.AudioFile
    FileBadgeKind.DOCUMENT -> Icons.Rounded.Description
    FileBadgeKind.ARCHIVE -> Icons.Rounded.FolderZip
    FileBadgeKind.GENERIC -> Icons.Rounded.InsertDriveFile
    FileBadgeKind.FAILED -> Icons.Rounded.ErrorOutline
}

private fun badgeBrushFor(kind: FileBadgeKind): Brush = when (kind) {
    FileBadgeKind.APK -> aeroSplitGlossBrush(
        AeroGelGreenTop, AeroGelGreenUpperMid, AeroGelGreenLowerMid, AeroGelGreenBottom
    )
    FileBadgeKind.IMAGE, FileBadgeKind.ARCHIVE -> aeroSplitGlossBrush(
        AeroAmberTop, AeroAmberMid, AeroAmberMid, AeroAmberBottom
    )
    FileBadgeKind.VIDEO, FileBadgeKind.AUDIO -> aeroSplitGlossBrush(
        AeroPrivateTop, AeroPrivateUpperMid, AeroPrivateLowerMid, AeroPrivateBottom
    )
    FileBadgeKind.FAILED -> aeroSplitGlossBrush(
        AeroCloseTop, AeroCloseUpperMid, AeroCloseLowerMid, AeroCloseBottom
    )
    FileBadgeKind.DOCUMENT, FileBadgeKind.GENERIC -> aeroSplitGlossBrush(
        AeroTitleTop, AeroTitleUpperMid, AeroTitleLowerMid, AeroTitleBottom
    )
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.ENGLISH, "%.0f KB", kb.coerceAtLeast(1.0))
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.ENGLISH, "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.ENGLISH, "%.2f GB", gb)
}

private fun resolveDownloadUri(context: Context, item: DownloadEntity): Uri? {
    if (!item.contentUri.isNullOrBlank()) {
        val parsed = runCatching { Uri.parse(item.contentUri) }.getOrNull()
        if (parsed != null) {
            if (parsed.scheme == "file" && parsed.path != null) {
                val file = File(parsed.path!!)
                if (file.exists()) {
                    return runCatching {
                        FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                    }.getOrDefault(parsed)
                }
            }
            return parsed
        }
    }

    if (item.downloadManagerId >= 0L) {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
        val dmUri = runCatching { dm?.getUriForDownloadedFile(item.downloadManagerId) }.getOrNull()
        if (dmUri != null) return dmUri
    }

    return null
}

private fun inferMimeType(context: Context, uri: Uri, item: DownloadEntity): String {
    if (item.isApkFile()) return "application/vnd.android.package-archive"

    val storedMime = item.mimeType?.trim()
    if (!storedMime.isNullOrEmpty() && storedMime != "*/*" && storedMime != "application/octet-stream") {
        return storedMime
    }

    val resolvedMime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
    if (!resolvedMime.isNullOrEmpty() && resolvedMime != "*/*") {
        return resolvedMime
    }

    val extension = item.fileName.substringAfterLast('.', "").lowercase(Locale.ENGLISH)
    if (extension.isNotEmpty()) {
        val guessed = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
        if (!guessed.isNullOrEmpty()) return guessed
    }

    return storedMime?.takeIf { it.isNotEmpty() } ?: "*/*"
}

private fun openDownloadEntry(
    context: Context,
    item: DownloadEntity,
    onShowMessage: (String) -> Unit
) {
    val uri = resolveDownloadUri(context, item)
    if (uri == null) {
        onShowMessage("File is no longer available on this device")
        return
    }

    val isApk = item.isApkFile()
    if (isApk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
        val settingsOpened = runCatching {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(settingsIntent)
            true
        }.getOrDefault(false)
        onShowMessage(
            if (settingsOpened) {
                "Allow 'Install unknown apps' to install APKs"
            } else {
                "Enable 'Install unknown apps' in Settings to install this APK"
            }
        )
        return
    }

    val mime = inferMimeType(context, uri, item)
    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mime)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        context.startActivity(viewIntent)
    } catch (_: ActivityNotFoundException) {
        onShowMessage(
            if (isApk) {
                "No package installer found for this APK"
            } else {
                "No app found to open this file"
            }
        )
    } catch (_: SecurityException) {
        onShowMessage("Permission denied opening this file")
    } catch (_: Throwable) {
        onShowMessage("Could not open ${item.fileName}")
    }
}
