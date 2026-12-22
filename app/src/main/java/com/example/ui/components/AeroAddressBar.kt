package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.UrlUtils
import com.example.data.BookmarkEntity
import com.example.data.HistoryEntity
import com.example.ui.theme.AeroGlassDivider
import com.example.ui.theme.AeroInkMuted
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary
import com.example.ui.theme.AeroInsecureAmber
import com.example.ui.theme.AeroSecureGreen
import com.example.viewmodel.BrowserTab

/**
 * Translucent glossy Aero omnibox with SSL status padlock, live tracker shield badge,
 * autocomplete suggestions from bookmarks & history, and glossy orb Go/Reload/Stop control.
 */
@Composable
fun AeroAddressBar(
    tab: BrowserTab,
    inputValue: String,
    isFocused: Boolean,
    isBookmarked: Boolean,
    shieldEnabled: Boolean,
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    onInputChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onSubmit: (String) -> Unit,
    onReloadOrStop: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHome = UrlUtils.isHomeUrl(tab.url)
    val pillShape = RoundedCornerShape(24.dp)

    val suggestions = remember(inputValue, isFocused, bookmarks, history) {
        if (!isFocused || inputValue.isBlank()) {
            emptyList()
        } else {
            val q = inputValue.trim().lowercase()
            val bmMatches = bookmarks
                .filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
                .take(3)
                .map { SuggestionItem(title = it.title, url = it.url, isBookmark = true) }
            val histMatches = history
                .filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
                .distinctBy { it.url }
                .filterNot { h -> bmMatches.any { it.url == h.url } }
                .take(3)
                .map { SuggestionItem(title = it.title, url = it.url, isBookmark = false) }
            bmMatches + histMatches
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Frosted pearl URL bar field
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(pillShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFAFFFFFF), Color(0xEAF0F8FF))
                        )
                    )
                    .border(
                        width = if (isFocused) 1.5.dp else 1.dp,
                        color = if (isFocused) Color(0xFF1576D1) else Color(0xFF6B9ECA),
                        shape = pillShape
                    )
                    .padding(start = 12.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // SSL / Home / Shield leading icon
                when {
                    isHome -> Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = Color(0xFF126EC4),
                        modifier = Modifier.size(18.dp)
                    )
                    tab.isSecure -> Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Secure HTTPS",
                        tint = AeroSecureGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = "Unencrypted HTTP",
                        tint = AeroInsecureAmber,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (inputValue.isEmpty()) {
                        Text(
                            text = stringResource(R.string.address_placeholder),
                            style = MaterialTheme.typography.bodyMedium.copy(color = AeroInkMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = inputValue,
                        onValueChange = onInputChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = AeroInkPrimary),
                        cursorBrush = SolidColor(Color(0xFF0E6BC4)),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Go,
                            keyboardType = KeyboardType.Uri
                        ),
                        keyboardActions = KeyboardActions(
                            onGo = { onSubmit(inputValue) }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("address_bar_input")
                            .onFocusChanged { onFocusChange(it.isFocused) }
                    )
                }

                // Live blocked tracker badge when browsing with shield enabled
                if (!isFocused && !isHome && shieldEnabled && tab.blockedCount > 0) {
                    Row(
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFD7F2D9))
                            .border(1.dp, Color(0xFF6AB86F), RoundedCornerShape(10.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = stringResource(R.string.shield_blocked_format, tab.blockedCount),
                            tint = AeroSecureGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = tab.blockedCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = AeroSecureGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                // Clear or Bookmark button inside pill (full 48dp IconButton touch target)
                if (isFocused && inputValue.isNotEmpty()) {
                    IconButton(
                        onClick = { onInputChange("") },
                        modifier = Modifier.testTag("address_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear address",
                            tint = AeroInkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else if (!isHome) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("address_bookmark_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = stringResource(R.string.action_bookmark),
                            tint = if (isBookmarked) Color(0xFFD99000) else Color(0xFF7CA0BE),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Glossy Orb Go / Reload / Stop button
            when {
                isFocused && inputValue.isNotBlank() -> {
                    AeroGlossyOrb(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = stringResource(R.string.action_go),
                        onClick = { onSubmit(inputValue) },
                        visualSize = 40.dp,
                        variant = AeroGelVariant.GREEN,
                        testTag = "address_go_button"
                    )
                }
                tab.isLoading -> {
                    AeroGlossyOrb(
                        icon = Icons.Rounded.Stop,
                        contentDescription = stringResource(R.string.nav_stop),
                        onClick = onReloadOrStop,
                        visualSize = 40.dp,
                        variant = AeroGelVariant.RED,
                        testTag = "address_stop_button"
                    )
                }
                else -> {
                    AeroGlossyOrb(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.nav_reload),
                        onClick = onReloadOrStop,
                        visualSize = 40.dp,
                        enabled = !isHome,
                        variant = AeroGelVariant.BLUE,
                        testTag = "address_reload_button"
                    )
                }
            }
        }

        // Autocomplete frosted dropdown
        if (suggestions.isNotEmpty()) {
            AeroFrostedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                backgroundColor = Color(0xF7F5FBFF)
            ) {
                suggestions.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSubmit(item.url) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isBookmark) Icons.Rounded.Star else Icons.Rounded.History,
                            contentDescription = null,
                            tint = if (item.isBookmark) Color(0xFFD99000) else AeroInkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = UrlUtils.extractHost(item.url),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (idx < suggestions.lastIndex) {
                        HorizontalDivider(color = AeroGlassDivider)
                    }
                }
            }
        }
    }
}

private data class SuggestionItem(
    val title: String,
    val url: String,
    val isBookmark: Boolean
)
