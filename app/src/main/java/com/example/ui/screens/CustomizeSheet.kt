package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AeroAccent
import com.example.core.AeroWallpaper
import com.example.core.BrowserConstants
import com.example.core.BubbleMotion
import com.example.core.UrlUtils
import com.example.data.BookmarkEntity
import com.example.data.BrowserSettings
import com.example.ui.components.AeroFrostedCard
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlassWindow
import com.example.ui.components.AeroSplitGlossButton
import com.example.ui.components.aeroSplitGlossBrush
import com.example.ui.theme.AeroGlassDivider
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary
import com.example.ui.theme.AeroSecureGreen
import com.example.ui.theme.AeroTitleLowerMid

/**
 * Full Frutiger Aero Customize Studio panel:
 * - Sky & hills wallpaper presets
 * - Window split-gloss accent colors
 * - Frosted glass opacity slider
 * - Water bubble animation speed
 * - New Tab section visibility toggles
 * - Quick Access shortcut pinning & management
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeSheet(
    settings: BrowserSettings,
    bookmarks: List<BookmarkEntity>,
    onWallpaperChange: (AeroWallpaper) -> Unit,
    onAccentChange: (AeroAccent) -> Unit,
    onBubbleMotionChange: (BubbleMotion) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onShowHeroBannerChange: (Boolean) -> Unit,
    onShowStatusPillsChange: (Boolean) -> Unit,
    onShowQuickAccessChange: (Boolean) -> Unit,
    onShowRecentHistoryChange: (Boolean) -> Unit,
    onTogglePinBookmark: (BookmarkEntity) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onAddShortcut: () -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AeroGlassWindow(
        title = "Customize Alter Browser",
        subtitle = "Personalize your Frutiger Aero look & start page",
        accent = settings.accent,
        glassOpacity = settings.glassOpacity,
        onClose = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
            .testTag("customize_sheet_window")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Sky & Hills Wallpaper Selector
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Wallpaper,
                                contentDescription = null,
                                tint = AeroTitleLowerMid,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Aero Scene Wallpaper",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = AeroInkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val rows = AeroWallpaper.entries.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { preset ->
                                        WallpaperPreviewTile(
                                            preset = preset,
                                            isSelected = settings.wallpaper == preset,
                                            onClick = { onWallpaperChange(preset) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Split-Gloss Accent Color Selector
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Window Gloss Accent",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = AeroInkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AeroAccent.entries.forEach { accent ->
                                val selected = settings.accent == accent
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            aeroSplitGlossBrush(
                                                Color(accent.topHex),
                                                Color(accent.upperMidHex),
                                                Color(accent.lowerMidHex),
                                                Color(accent.bottomHex)
                                            )
                                        )
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) Color.White else Color(accent.borderHex),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { onAccentChange(accent) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("accent_chip_${accent.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = accent.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Glass Opacity & Bubbles Motion
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Glass Window Frost",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = AeroInkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "${(settings.glassOpacity * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(color = AeroTitleLowerMid)
                            )
                        }
                        Slider(
                            value = settings.glassOpacity,
                            onValueChange = onGlassOpacityChange,
                            valueRange = BrowserConstants.MIN_GLASS_OPACITY..BrowserConstants.MAX_GLASS_OPACITY,
                            colors = SliderDefaults.colors(
                                thumbColor = AeroTitleLowerMid,
                                activeTrackColor = AeroTitleLowerMid,
                                inactiveTrackColor = Color(0xFFBBD8F2)
                            ),
                            modifier = Modifier.testTag("slider_glass_opacity")
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Water Bubble Animation",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = AeroInkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BubbleMotion.entries.forEach { motion ->
                                AeroSplitGlossButton(
                                    text = motion.label,
                                    variant = if (settings.bubbleMotion == motion) {
                                        AeroGelVariant.BLUE
                                    } else {
                                        AeroGelVariant.PEARL
                                    },
                                    onClick = { onBubbleMotionChange(motion) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                    testTag = "bubble_motion_${motion.id}"
                                )
                            }
                        }
                    }
                }
            }

            // New Tab Section Visibility Toggles
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(
                            text = "Start Page Layout",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = AeroInkPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                        CustomizeToggleRow("Show Hero Banner", settings.showHeroBanner, onShowHeroBannerChange, "toggle_hero_banner")
                        HorizontalDivider(color = AeroGlassDivider)
                        CustomizeToggleRow("Show Status Pills", settings.showStatusPills, onShowStatusPillsChange, "toggle_status_pills")
                        HorizontalDivider(color = AeroGlassDivider)
                        CustomizeToggleRow("Show Quick Access Grid", settings.showQuickAccess, onShowQuickAccessChange, "toggle_quick_access")
                        HorizontalDivider(color = AeroGlassDivider)
                        CustomizeToggleRow("Show Recent History", settings.showRecentHistory, onShowRecentHistoryChange, "toggle_recent_history")
                    }
                }
            }

            // Manage Quick Access Shortcuts
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Quick Access Shortcuts",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = AeroInkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            AeroSplitGlossButton(
                                text = "Add",
                                icon = Icons.Rounded.Add,
                                variant = AeroGelVariant.GREEN,
                                onClick = onAddShortcut,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                testTag = "customize_add_shortcut"
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        bookmarks.forEachIndexed { idx, bm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(bm.accentHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = bm.shortCode.take(2),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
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
                                IconButton(onClick = { onTogglePinBookmark(bm) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = if (bm.isPinned) "Unpin ${bm.title}" else "Pin ${bm.title}",
                                        tint = if (bm.isPinned) AeroSecureGreen else Color(0xFF93ADC4),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete ${bm.title}",
                                        tint = AeroInkSecondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            if (idx < bookmarks.lastIndex) {
                                HorizontalDivider(color = AeroGlassDivider)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Reset / Done bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xD8DCECFA))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AeroSplitGlossButton(
                text = "Reset",
                icon = Icons.Rounded.RestartAlt,
                variant = AeroGelVariant.PEARL,
                onClick = onResetDefaults,
                modifier = Modifier.weight(1f),
                testTag = "customize_reset_button"
            )
            AeroSplitGlossButton(
                text = "Done",
                icon = Icons.Rounded.Check,
                variant = AeroGelVariant.GREEN,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                testTag = "customize_done_button"
            )
        }
    }
}

@Composable
private fun WallpaperPreviewTile(
    preset: AeroWallpaper,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (isSelected) Color(0xFFD5ECFF) else Color(0xECFFFFFF))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) AeroTitleLowerMid else Color(0xFF8DB6D9),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(6.dp)
            .testTag("wallpaper_tile_${preset.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(7.dp))
        ) {
            when (preset) {
                AeroWallpaper.CLASSIC_MEADOW -> Image(
                    painter = painterResource(R.drawable.img_aero_wallpaper_1797950560166),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                AeroWallpaper.WATER_SPLASH -> Image(
                    painter = painterResource(R.drawable.img_aero_banner_1797950562232),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                AeroWallpaper.AQUA_AURORA -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0A66C2), Color(0xFF28B1E8), Color(0xFF23AE72))
                            )
                        )
                )
                AeroWallpaper.MINT_HORIZON -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1784B8), Color(0xFF56D1DE), Color(0xFF49C143))
                            )
                        )
                )
                AeroWallpaper.GOLDEN_DAYLIGHT -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1A78D4), Color(0xFFFFF3C4), Color(0xFF59BF31))
                            )
                        )
                )
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(AeroSecureGreen)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = preset.label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = AeroInkPrimary,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = preset.description,
            style = MaterialTheme.typography.labelSmall.copy(color = AeroInkSecondary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CustomizeToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AeroInkPrimary,
                fontWeight = FontWeight.Medium
            )
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AeroSecureGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFF9EB9D4)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
