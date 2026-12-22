package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AeroAccent
import com.example.core.UrlUtils
import com.example.data.BookmarkEntity
import com.example.data.HistoryEntity
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlassWindow
import com.example.ui.components.AeroSplitGlossButton
import com.example.ui.theme.AeroGlassDivider
import com.example.ui.theme.AeroInkMuted
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LibraryTab { BOOKMARKS, HISTORY }

@Composable
fun LibrarySheet(
    initialTab: LibraryTab,
    accent: AeroAccent,
    glassOpacity: Float,
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    onOpenUrl: (String) -> Unit,
    onAddBookmark: () -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onDeleteHistory: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredBookmarks = remember(bookmarks, searchQuery) {
        if (searchQuery.isBlank()) bookmarks
        else bookmarks.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.url.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredHistory = remember(history, searchQuery) {
        if (searchQuery.isBlank()) history
        else history.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.url.contains(searchQuery, ignoreCase = true)
        }
    }

    val timeFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.ENGLISH) }

    AeroGlassWindow(
        title = if (activeTab == LibraryTab.BOOKMARKS) "Saved Bookmarks" else "Browsing History",
        subtitle = if (activeTab == LibraryTab.BOOKMARKS) {
            "${bookmarks.size} saved sites"
        } else {
            "${history.size} visited pages"
        },
        accent = accent,
        glassOpacity = glassOpacity,
        onClose = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
            .testTag("library_sheet_window")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AeroSplitGlossButton(
                    text = stringResource(R.string.action_bookmark),
                    icon = Icons.Rounded.Bookmark,
                    variant = if (activeTab == LibraryTab.BOOKMARKS) AeroGelVariant.BLUE else AeroGelVariant.PEARL,
                    onClick = { activeTab = LibraryTab.BOOKMARKS },
                    modifier = Modifier.weight(1f),
                    testTag = "library_tab_bookmarks"
                )
                AeroSplitGlossButton(
                    text = stringResource(R.string.action_history),
                    icon = Icons.Rounded.History,
                    variant = if (activeTab == LibraryTab.HISTORY) AeroGelVariant.BLUE else AeroGelVariant.PEARL,
                    onClick = { activeTab = LibraryTab.HISTORY },
                    modifier = Modifier.weight(1f),
                    testTag = "library_tab_history"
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
                    .padding(horizontal = 12.dp),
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
                            text = "Filter by title or domain…",
                            style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkMuted)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = AeroInkPrimary),
                        cursorBrush = SolidColor(Color(0xFF0E6BC4)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        HorizontalDivider(color = AeroGlassDivider)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 340.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (activeTab == LibraryTab.BOOKMARKS) {
                if (filteredBookmarks.isEmpty()) {
                    item {
                        EmptyLibraryState(
                            icon = Icons.Rounded.Bookmark,
                            message = stringResource(R.string.empty_bookmarks)
                        )
                    }
                } else {
                    items(filteredBookmarks, key = { it.id }) { bm ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenUrl(bm.url) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(bm.accentHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = bm.shortCode.take(2),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bm.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = UrlUtils.extractHost(bm.url),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ${bm.title}",
                                    tint = AeroInkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = AeroGlassDivider)
                    }
                }
            } else {
                if (filteredHistory.isEmpty()) {
                    item {
                        EmptyLibraryState(
                            icon = Icons.Rounded.History,
                            message = stringResource(R.string.empty_history)
                        )
                    }
                } else {
                    items(filteredHistory, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenUrl(item.url) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = AeroInkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${UrlUtils.extractHost(item.url)} • ${timeFormat.format(Date(item.visitedAt))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDeleteHistory(item.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ${item.title}",
                                    tint = AeroInkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = AeroGlassDivider)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xD8DCECFA))
                .padding(12.dp),
            horizontalArrangement = Arrangement.End
        ) {
            if (activeTab == LibraryTab.BOOKMARKS) {
                AeroSplitGlossButton(
                    text = "Add Bookmark",
                    icon = Icons.Rounded.Add,
                    variant = AeroGelVariant.GREEN,
                    onClick = onAddBookmark,
                    testTag = "library_add_bookmark_button"
                )
            } else {
                AeroSplitGlossButton(
                    text = "Clear History",
                    icon = Icons.Rounded.DeleteSweep,
                    variant = AeroGelVariant.RED,
                    enabled = history.isNotEmpty(),
                    onClick = onClearHistory,
                    testTag = "library_clear_history_button"
                )
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF5D9BD1),
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkSecondary),
            textAlign = TextAlign.Center
        )
    }
}
