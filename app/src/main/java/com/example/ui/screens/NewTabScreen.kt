package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.UrlUtils
import com.example.data.BookmarkEntity
import com.example.data.BrowserSettings
import com.example.data.HistoryEntity
import com.example.ui.components.AeroFrostedCard
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlossPill
import com.example.ui.components.AeroGlossyOrb
import com.example.ui.components.AeroSplitGlossButton
import com.example.ui.components.aeroSplitGlossBrush
import com.example.ui.theme.AeroGlassDivider
import com.example.ui.theme.AeroGlassTextShadow
import com.example.ui.theme.AeroInkMuted
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary

/**
 * Luminous Frutiger Aero New Tab / Start Page with English copy, customizable layout sections,
 * Quick Access shortcuts (no Servo GitHub link), and a direct Customize button.
 */
@Composable
fun NewTabScreen(
    isPrivate: Boolean,
    settings: BrowserSettings,
    quickDials: List<BookmarkEntity>,
    recentHistory: List<HistoryEntity>,
    onNavigate: (String) -> Unit,
    onAddBookmark: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    var homeQuery by remember { mutableStateOf("") }
    val cardBg = Color(0xFFF2F9FF).copy(alpha = settings.glassOpacity.coerceIn(0.72f, 0.94f))

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = 4

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Frutiger Aero brand banner & search box
            item {
                AeroFrostedCard(
                    cornerRadius = 16.dp,
                    backgroundColor = cardBg
                ) {
                    if (settings.showHeroBanner) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_aero_banner_1797950562232),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0x6609498A), Color(0x88073B73))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_alter_browser_fg_1797950560785),
                                            contentDescription = "Alter Browser Logo",
                                            modifier = Modifier
                                                .size(44.dp)
                                                .shadow(4.dp, CircleShape)
                                                .clip(CircleShape)
                                                .border(1.5.dp, Color.White, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = if (isPrivate) {
                                                    stringResource(R.string.private_tab_title)
                                                } else {
                                                    stringResource(R.string.app_name)
                                                },
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    shadow = AeroGlassTextShadow
                                                )
                                            )
                                            Text(
                                                text = if (isPrivate) {
                                                    "History & cookies are not saved"
                                                } else {
                                                    stringResource(R.string.brand_tagline)
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = Color(0xFFEAF7FF),
                                                    shadow = AeroGlassTextShadow
                                                )
                                            )
                                        }
                                    }
                                    if (isPrivate) {
                                        Icon(
                                            imageVector = Icons.Rounded.VisibilityOff,
                                            contentDescription = "Private Mode",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                if (settings.showStatusPills) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AeroGlossPill(
                                            text = if (settings.shieldEnabled) {
                                                stringResource(R.string.shield_blocked_format, settings.totalBlockedEver)
                                            } else {
                                                "Shield Off"
                                            },
                                            icon = Icons.Rounded.Shield,
                                            variant = if (settings.shieldEnabled) AeroGelVariant.GREEN else AeroGelVariant.PEARL
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick search box inside glass card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White)
                                .border(1.2.dp, Color(0xFF5D9BD1), RoundedCornerShape(24.dp))
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = Color(0xFF1472C9),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (homeQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.search_home_placeholder, settings.searchEngine.label),
                                        style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkMuted),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = homeQuery,
                                    onValueChange = { homeQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = AeroInkPrimary),
                                    cursorBrush = SolidColor(Color(0xFF0E6BC4)),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            if (homeQuery.isNotBlank()) onNavigate(homeQuery)
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("home_search_input")
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        AeroGlossyOrb(
                            icon = Icons.Rounded.Search,
                            contentDescription = "Search now",
                            onClick = {
                                if (homeQuery.isNotBlank()) {
                                    onNavigate(homeQuery)
                                } else {
                                    onNavigate(settings.searchEngine.homeUrl)
                                }
                            },
                            visualSize = 42.dp,
                            variant = AeroGelVariant.GREEN,
                            testTag = "home_search_button"
                        )
                    }
                }
            }

            // Quick Access Grid inside frosted glass card
            if (settings.showQuickAccess) {
                item {
                    AeroFrostedCard(
                        cornerRadius = 14.dp,
                        backgroundColor = cardBg
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.quick_dial_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = AeroInkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                AeroSplitGlossButton(
                                    text = stringResource(R.string.action_add),
                                    icon = Icons.Rounded.Add,
                                    variant = AeroGelVariant.PEARL,
                                    onClick = onAddBookmark,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    testTag = "home_add_quick_dial"
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (quickDials.isEmpty()) {
                                Text(
                                    text = "No pinned shortcuts yet. Tap Add to pin your favorite websites.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary),
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            } else {
                                val rows = quickDials.chunked(columns)
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    rows.forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowItems.forEach { bm ->
                                                QuickDialTile(
                                                    bookmark = bm,
                                                    onClick = { onNavigate(bm.url) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            repeat(columns - rowItems.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AeroSplitGlossButton(
                                    text = stringResource(R.string.action_bookmark),
                                    icon = Icons.Rounded.Bookmark,
                                    variant = AeroGelVariant.BLUE,
                                    onClick = onOpenBookmarks,
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_open_bookmarks"
                                )
                                AeroSplitGlossButton(
                                    text = stringResource(R.string.action_customize),
                                    icon = Icons.Rounded.Palette,
                                    variant = AeroGelVariant.GREEN,
                                    onClick = onOpenCustomize,
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_open_customize"
                                )
                            }
                        }
                    }
                }
            } else {
                // Compact floating Customize shortcut when Quick Access is hidden
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        AeroSplitGlossButton(
                            text = stringResource(R.string.action_customize),
                            icon = Icons.Rounded.Palette,
                            variant = AeroGelVariant.BLUE,
                            onClick = onOpenCustomize,
                            testTag = "home_open_customize_compact"
                        )
                    }
                }
            }

            // Recent History Strip
            if (settings.showRecentHistory && recentHistory.isNotEmpty()) {
                item {
                    AeroFrostedCard(
                        cornerRadius = 14.dp,
                        backgroundColor = cardBg
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.recent_history_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = AeroInkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                AeroSplitGlossButton(
                                    text = "View All",
                                    icon = Icons.Rounded.History,
                                    variant = AeroGelVariant.PEARL,
                                    onClick = onOpenHistory,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    testTag = "home_open_history"
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            recentHistory.take(4).forEachIndexed { idx, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onNavigate(entry.url) }
                                        .padding(horizontal = 6.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD6ECFF))
                                            .border(1.dp, Color(0xFF7CB0DE), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = AeroInkSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = UrlUtils.extractHost(entry.url),
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (idx < recentHistory.take(4).lastIndex) {
                                    HorizontalDivider(color = AeroGlassDivider)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDialTile(
    bookmark: BookmarkEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = Color(bookmark.accentHex)
    val lighterColor = Color(
        red = (baseColor.red + 0.24f).coerceAtMost(1f),
        green = (baseColor.green + 0.24f).coerceAtMost(1f),
        blue = (baseColor.blue + 0.24f).coerceAtMost(1f),
        alpha = 1f
    )
    val deeperColor = Color(
        red = (baseColor.red * 0.72f).coerceIn(0f, 1f),
        green = (baseColor.green * 0.72f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 0.72f).coerceIn(0f, 1f),
        alpha = 1f
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(4.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(
                    aeroSplitGlossBrush(
                        top = lighterColor,
                        upperMid = baseColor,
                        lowerMid = deeperColor,
                        bottom = deeperColor
                    )
                )
                .border(1.dp, Color(0xCCFFFFFF), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = bookmark.shortCode.take(2),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    shadow = AeroGlassTextShadow
                )
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = bookmark.title,
            style = MaterialTheme.typography.labelSmall.copy(
                color = AeroInkPrimary,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
