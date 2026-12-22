package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AeroAccent
import com.example.core.UrlUtils
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlassWindow
import com.example.ui.components.AeroSplitGlossButton
import com.example.ui.components.AeroWindowCaptionButton
import com.example.ui.components.WindowCaptionKind
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary
import com.example.ui.theme.AeroSecureGreen
import com.example.viewmodel.BrowserTab

/**
 * Aero Glass Window tab switcher in English respecting selected Aero accent & frost opacity.
 */
@Composable
fun TabsSheet(
    tabs: List<BrowserTab>,
    activeTabId: String,
    accent: AeroAccent,
    glassOpacity: Float,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AeroGlassWindow(
        title = "Open Tabs (${tabs.size})",
        subtitle = "Tap any tab to switch instantly",
        accent = accent,
        glassOpacity = glassOpacity,
        onClose = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
            .testTag("tabs_sheet_window")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs, key = { it.id }) { tab ->
                val isActive = tab.id == activeTabId
                val cardShape = RoundedCornerShape(10.dp)
                val borderColor = when {
                    isActive && tab.isPrivate -> Color(0xFF0E8077)
                    isActive -> Color(0xFF1370C7)
                    else -> Color(0xFF8DB6D9)
                }
                val bgColor = when {
                    isActive && tab.isPrivate -> Color(0xFFE0F7F5)
                    isActive -> Color(0xFFD9EEFF)
                    else -> Color(0xECFFFFFF)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(bgColor)
                        .border(if (isActive) 2.dp else 1.dp, borderColor, cardShape)
                        .clickable { onSelectTab(tab.id) }
                        .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (tab.isPrivate) Color(0xFF0D7A72) else Color(0xFF1976D2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (tab.isPrivate) Icons.Rounded.VisibilityOff else Icons.Rounded.Public,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = AeroInkPrimary,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = UrlUtils.extractHost(tab.url),
                                style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (tab.blockedCount > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = AeroSecureGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = " ${tab.blockedCount}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = AeroSecureGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                    AeroWindowCaptionButton(
                        kind = WindowCaptionKind.CLOSE,
                        contentDescription = "Close tab ${tab.title}",
                        onClick = { onCloseTab(tab.id) },
                        testTag = "close_tab_${tab.id}"
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xD8DCECFA))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AeroSplitGlossButton(
                text = stringResource(R.string.action_new_tab),
                icon = Icons.Rounded.Add,
                variant = AeroGelVariant.BLUE,
                onClick = { onNewTab(false) },
                modifier = Modifier.weight(1f),
                testTag = "tabs_new_public_button"
            )
            AeroSplitGlossButton(
                text = stringResource(R.string.action_new_private),
                icon = Icons.Rounded.VisibilityOff,
                variant = AeroGelVariant.TEAL,
                onClick = { onNewTab(true) },
                modifier = Modifier.weight(1f),
                testTag = "tabs_new_private_button"
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}
