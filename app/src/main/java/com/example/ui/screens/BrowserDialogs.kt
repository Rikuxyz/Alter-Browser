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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AeroAccent
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlassWindow
import com.example.ui.components.AeroSplitGlossButton
import com.example.ui.components.AeroWindowCaptionButton
import com.example.ui.components.WindowCaptionKind
import com.example.ui.theme.AeroErrorRed
import com.example.ui.theme.AeroInkMuted
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary
import com.example.ui.theme.AeroSecureGreen
import com.example.ui.theme.AeroTitleLowerMid
import com.example.viewmodel.BookmarkEditorState
import com.example.viewmodel.FindInPageState
import com.example.viewmodel.SitePermissionKind
import com.example.viewmodel.SitePermissionRequest
import com.example.viewmodel.SslWarningState

@Composable
fun QuickMenuSheet(
    accent: AeroAccent,
    glassOpacity: Float,
    isOnWebPage: Boolean,
    isDesktopMode: Boolean,
    isReaderActive: Boolean,
    shieldEnabled: Boolean,
    blockedOnTab: Int,
    downloadCount: Int,
    onNewTab: (Boolean) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenExtensions: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenSettings: () -> Unit,
    onFindInPage: () -> Unit,
    onToggleReader: () -> Unit,
    onToggleDesktop: () -> Unit,
    onShare: () -> Unit,
    onCopyUrl: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AeroGlassWindow(
        title = "Alter Browser Menu",
        subtitle = if (shieldEnabled) {
            stringResource(R.string.shield_blocked_format, blockedOnTab)
        } else {
            "Tracker Shield Off"
        },
        accent = accent,
        glassOpacity = glassOpacity,
        onClose = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
            .testTag("quick_menu_window")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuTile(
                    icon = Icons.Rounded.Add,
                    label = "New Tab",
                    onClick = { onNewTab(false) },
                    modifier = Modifier.weight(1f),
                    testTag = "menu_new_tab"
                )
                MenuTile(
                    icon = Icons.Rounded.VisibilityOff,
                    label = "Private",
                    onClick = { onNewTab(true) },
                    modifier = Modifier.weight(1f),
                    accent = Color(0xFF0B746C),
                    testTag = "menu_private_tab"
                )
                MenuTile(
                    icon = Icons.Rounded.Bookmark,
                    label = "Bookmarks",
                    onClick = onOpenBookmarks,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_bookmarks"
                )
                MenuTile(
                    icon = Icons.Rounded.History,
                    label = "History",
                    onClick = onOpenHistory,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_history"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuTile(
                    icon = Icons.Rounded.FindInPage,
                    label = "Find",
                    enabled = isOnWebPage,
                    onClick = onFindInPage,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_find"
                )
                MenuTile(
                    icon = Icons.Rounded.MenuBook,
                    label = if (isReaderActive) "Reader On" else "Reader",
                    enabled = isOnWebPage,
                    accent = if (isReaderActive) AeroSecureGreen else AeroTitleLowerMid,
                    onClick = onToggleReader,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_reader"
                )
                MenuTile(
                    icon = Icons.Rounded.DesktopWindows,
                    label = if (isDesktopMode) "Desktop On" else "Desktop",
                    accent = if (isDesktopMode) AeroSecureGreen else AeroTitleLowerMid,
                    onClick = onToggleDesktop,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_desktop"
                )
                MenuTile(
                    icon = Icons.Rounded.Palette,
                    label = "Customize",
                    accent = Color(0xFF2B8C20),
                    onClick = onOpenCustomize,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_customize"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AeroSplitGlossButton(
                    text = if (downloadCount > 0) {
                        "${stringResource(R.string.action_downloads)} ($downloadCount)"
                    } else {
                        stringResource(R.string.action_downloads)
                    },
                    icon = Icons.Rounded.Download,
                    variant = AeroGelVariant.GREEN,
                    onClick = onOpenDownloads,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_downloads"
                )
                AeroSplitGlossButton(
                    text = stringResource(R.string.action_extensions),
                    icon = Icons.Rounded.Extension,
                    variant = AeroGelVariant.BLUE,
                    onClick = onOpenExtensions,
                    modifier = Modifier.weight(1f),
                    testTag = "menu_extensions"
                )
            }

            AeroSplitGlossButton(
                text = stringResource(R.string.action_settings),
                icon = Icons.Rounded.Settings,
                variant = AeroGelVariant.PEARL,
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
                testTag = "menu_settings"
            )

            if (isOnWebPage) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AeroSplitGlossButton(
                        text = stringResource(R.string.action_share),
                        icon = Icons.Rounded.Share,
                        variant = AeroGelVariant.BLUE,
                        onClick = onShare,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_share"
                    )
                    AeroSplitGlossButton(
                        text = stringResource(R.string.action_copy_url),
                        icon = Icons.Rounded.ContentCopy,
                        variant = AeroGelVariant.PEARL,
                        onClick = onCopyUrl,
                        modifier = Modifier.weight(1f),
                        testTag = "menu_copy_url"
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = AeroTitleLowerMid,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(shape)
            .background(if (enabled) Color(0xF0FFFFFF) else Color(0x88E6F0F8))
            .border(1.dp, if (enabled) Color(0xFF9AC0E0) else Color(0x66B0CBE0), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) accent else Color(0xFF92ABBF),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (enabled) AeroInkPrimary else AeroInkMuted,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun FindInPageBar(
    state: FindInPageState,
    onQueryChange: (String) -> Unit,
    onNext: (Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xF0E6F3FF))
            .border(width = 1.dp, color = Color(0xFF6B9ECA))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.FindInPage,
            contentDescription = null,
            tint = AeroTitleLowerMid,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFF6B9ECA), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (state.query.isEmpty()) {
                Text(
                    text = "Find text on page…",
                    style = MaterialTheme.typography.bodySmall.copy(color = AeroInkMuted)
                )
            }
            BasicTextField(
                value = state.query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = AeroInkPrimary),
                cursorBrush = SolidColor(AeroTitleLowerMid),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("find_in_page_input")
            )
        }
        if (state.query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${state.activeMatch}/${state.totalMatches}",
                style = MaterialTheme.typography.labelMedium.copy(color = AeroInkSecondary)
            )
        }
        IconButton(onClick = { onNext(false) }) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Previous match", tint = AeroInkPrimary)
        }
        IconButton(onClick = { onNext(true) }) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Next match", tint = AeroInkPrimary)
        }
        AeroWindowCaptionButton(
            kind = WindowCaptionKind.CLOSE,
            contentDescription = "Close find bar",
            onClick = onClose,
            testTag = "find_close_button"
        )
    }
}

@Composable
fun SslWarningDialog(
    warning: SslWarningState,
    accent: AeroAccent,
    glassOpacity: Float,
    onBackToSafety: () -> Unit,
    onProceedAtRisk: () -> Unit
) {
    AeroGlassWindow(
        title = stringResource(R.string.ssl_warning_title),
        subtitle = warning.host,
        accent = accent,
        glassOpacity = glassOpacity,
        onClose = onBackToSafety,
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("ssl_warning_dialog")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = AeroErrorRed,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = warning.reason,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = AeroInkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.ssl_warning_body),
                style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkSecondary)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AeroSplitGlossButton(
                    text = stringResource(R.string.ssl_continue_risk),
                    variant = AeroGelVariant.PEARL,
                    onClick = onProceedAtRisk,
                    modifier = Modifier.weight(1f),
                    testTag = "ssl_proceed_button"
                )
                AeroSplitGlossButton(
                    text = stringResource(R.string.ssl_back_safety),
                    icon = Icons.Rounded.Shield,
                    variant = AeroGelVariant.GREEN,
                    onClick = onBackToSafety,
                    modifier = Modifier.weight(1f),
                    testTag = "ssl_back_safety_button"
                )
            }
        }
    }
}

@Composable
fun BookmarkEditorDialog(
    editor: BookmarkEditorState,
    accent: AeroAccent,
    glassOpacity: Float,
    onSave: (title: String, url: String, isPinned: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(editor) { mutableStateOf(editor.initialTitle) }
    var url by remember(editor) { mutableStateOf(editor.initialUrl) }
    var isPinned by remember(editor) { mutableStateOf(editor.isPinned) }

    val textColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AeroTitleLowerMid,
        unfocusedBorderColor = Color(0xFF7CA5CA),
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color(0xF5FFFFFF),
        focusedTextColor = AeroInkPrimary,
        unfocusedTextColor = AeroInkPrimary
    )

    AeroGlassWindow(
        title = "Save Shortcut",
        subtitle = "Add to Bookmarks or Quick Access",
        accent = accent,
        glassOpacity = glassOpacity,
        onClose = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("bookmark_editor_dialog")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Site name") },
                singleLine = true,
                colors = textColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bookmark_title_input")
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Website URL") },
                singleLine = true,
                colors = textColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bookmark_url_input")
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { isPinned = !isPinned }
            ) {
                Checkbox(
                    checked = isPinned,
                    onCheckedChange = { isPinned = it },
                    colors = CheckboxDefaults.colors(checkedColor = AeroTitleLowerMid)
                )
                Text(
                    text = "Pin to Home Quick Access",
                    style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkPrimary)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AeroSplitGlossButton(
                    text = stringResource(R.string.action_cancel),
                    variant = AeroGelVariant.PEARL,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 10.dp)
                )
                AeroSplitGlossButton(
                    text = stringResource(R.string.action_save),
                    variant = AeroGelVariant.GREEN,
                    enabled = url.isNotBlank() && url != "https://",
                    onClick = { onSave(title, url, isPinned) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    testTag = "bookmark_save_button"
                )
            }
        }
    }
}

@Composable
fun SitePermissionDialog(
    request: SitePermissionRequest,
    accent: AeroAccent,
    glassOpacity: Float,
    onAllow: () -> Unit,
    onBlock: () -> Unit
) {
    val labelText = request.labels.joinToString(" & ")
    val icon = when {
        request.kind == SitePermissionKind.LOCATION -> Icons.Rounded.LocationOn
        request.labels.contains("Camera") -> Icons.Rounded.CameraAlt
        request.labels.contains("Microphone") -> Icons.Rounded.Mic
        else -> Icons.Rounded.Security
    }

    AeroGlassWindow(
        title = "Site Permission Request",
        subtitle = request.host,
        accent = accent,
        glassOpacity = glassOpacity,
        onClose = onBlock,
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("site_permission_dialog")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AeroTitleLowerMid,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${request.host} wants to use $labelText",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = AeroInkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Only allow permissions on websites you trust. You can manage browser permissions anytime in Settings.",
                style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkSecondary)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AeroSplitGlossButton(
                    text = "Block",
                    variant = AeroGelVariant.PEARL,
                    onClick = onBlock,
                    modifier = Modifier.weight(1f),
                    testTag = "site_permission_block"
                )
                AeroSplitGlossButton(
                    text = "Allow",
                    variant = AeroGelVariant.GREEN,
                    onClick = onAllow,
                    modifier = Modifier.weight(1f),
                    testTag = "site_permission_allow"
                )
            }
        }
    }
}
