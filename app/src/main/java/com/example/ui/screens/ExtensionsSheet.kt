package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BrowserSettings
import com.example.ui.components.AeroFrostedCard
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlassWindow
import com.example.ui.components.AeroGlossPill
import com.example.ui.components.AeroSplitGlossButton
import com.example.ui.components.aeroSplitGlossBrush
import com.example.ui.theme.AeroGlassDivider
import com.example.ui.theme.AeroGlassTextShadow
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary
import com.example.ui.theme.AeroSecureGreen
import com.example.ui.theme.AeroTitleBottom
import com.example.ui.theme.AeroTitleLowerMid
import com.example.ui.theme.AeroTitleTop
import com.example.ui.theme.AeroTitleUpperMid

/**
 * Aero Glass Extensions manager featuring the built-in Bypass Bridge extension
 * with no author credits or external links.
 */
@Composable
fun ExtensionsSheet(
    settings: BrowserSettings,
    bridgeStatus: String,
    capturedApkCount: Int,
    lastCapturedApkName: String?,
    onToggleBypassAiBridge: (Boolean) -> Unit,
    onToggleAllSitesMode: (Boolean) -> Unit,
    onReloadActivePage: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AeroGlassWindow(
        title = "Extensions",
        subtitle = if (settings.bypassAiBridgeEnabled) "1 built-in extension active" else "0 extensions active",
        accent = settings.accent,
        glassOpacity = settings.glassOpacity,
        onClose = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
            .testTag("extensions_sheet_window")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 430.dp),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Built-in Extension: Bypass Bridge
            item {
                AeroFrostedCard(
                    cornerRadius = 14.dp,
                    backgroundColor = Color(0xF2FFFFFF)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        aeroSplitGlossBrush(
                                            AeroTitleTop,
                                            AeroTitleUpperMid,
                                            AeroTitleLowerMid,
                                            AeroTitleBottom
                                        )
                                    )
                                    .border(1.dp, Color(0xCCFFFFFF), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Usb,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bypass Bridge",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = AeroInkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AeroGlossPill(
                                        text = "Built-in",
                                        variant = AeroGelVariant.BLUE
                                    )
                                    AeroGlossPill(
                                        text = if (settings.bypassAiBridgeEnabled) "Active" else "Paused",
                                        variant = if (settings.bypassAiBridgeEnabled) AeroGelVariant.GREEN else AeroGelVariant.PEARL
                                    )
                                }
                            }

                            Switch(
                                checked = settings.bypassAiBridgeEnabled,
                                onCheckedChange = onToggleBypassAiBridge,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AeroSecureGreen,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color(0xFF9EB9D4)
                                ),
                                modifier = Modifier.testTag("switch_bypass_ai_bridge")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Virtual WebUSB and ADB bridge that intercepts direct APK install pushes and saves them straight to your device — no PC or USB cable required.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkSecondary)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = AeroGlassDivider)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Live bridge status pill
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xFFE7F4FF))
                                .border(1.dp, Color(0xFF9CC2E3), RoundedCornerShape(9.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (settings.bypassAiBridgeEnabled) AeroSecureGreen else Color(0xFF7D97AD),
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (settings.bypassAiBridgeEnabled) bridgeStatus else "Disabled",
                                    style = MaterialTheme.typography.labelLarge.copy(color = AeroInkPrimary)
                                )
                                Text(
                                    text = if (capturedApkCount > 0 && lastCapturedApkName != null) {
                                        "$capturedApkCount APK saved • Last: $lastCapturedApkName"
                                    } else {
                                        "Scope: ${if (settings.bypassAiBridgeAllSites) "All websites" else "aistudio.google.com & ai.studio"}"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Scope switch: Run on all sites vs default host
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Run on all websites",
                                    style = MaterialTheme.typography.labelLarge.copy(color = AeroInkPrimary)
                                )
                                Text(
                                    text = "Off by default to keep browsing light (aistudio.google.com & ai.studio)",
                                    style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = settings.bypassAiBridgeAllSites,
                                enabled = settings.bypassAiBridgeEnabled,
                                onCheckedChange = onToggleAllSitesMode,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AeroSecureGreen,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color(0xFF9EB9D4)
                                ),
                                modifier = Modifier.testTag("switch_bridge_all_sites")
                            )
                        }
                    }
                }
            }

            // Neutral local privacy note
            item {
                AeroFrostedCard(backgroundColor = Color(0xDDE9F5FF)) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Extension,
                            contentDescription = null,
                            tint = AeroTitleLowerMid,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Built-in extensions execute locally inside the browser with zero external telemetry.",
                            style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary)
                        )
                    }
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
                text = "Reload Page",
                variant = AeroGelVariant.BLUE,
                onClick = onReloadActivePage,
                modifier = Modifier.weight(1f),
                testTag = "extensions_reload_button"
            )
            AeroSplitGlossButton(
                text = "Done",
                variant = AeroGelVariant.GREEN,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                testTag = "extensions_done_button"
            )
        }
    }
}
