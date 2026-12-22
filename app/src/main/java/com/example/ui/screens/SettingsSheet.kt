package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.components.AeroGlossPill
import com.example.core.BrowserConstants
import com.example.core.SearchEngine
import com.example.data.BrowserSettings
import com.example.ui.components.AeroFrostedCard
import com.example.ui.components.AeroGelVariant
import com.example.ui.components.AeroGlassWindow
import com.example.ui.components.AeroSplitGlossButton
import com.example.ui.theme.AeroGlassDivider
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroInkSecondary
import com.example.ui.theme.AeroSecureGreen
import com.example.ui.theme.AeroTitleLowerMid

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: BrowserSettings,
    systemReducedMotion: Boolean,
    onSearchEngineChange: (SearchEngine) -> Unit,
    onShieldToggle: (Boolean) -> Unit,
    onJavaScriptToggle: (Boolean) -> Unit,
    onLoadImagesToggle: (Boolean) -> Unit,
    onDesktopModeToggle: (Boolean) -> Unit,
    onDoNotTrackToggle: (Boolean) -> Unit,
    onReducedMotionToggle: (Boolean) -> Unit,
    onTextZoomChange: (Int) -> Unit,
    onOpenCustomize: () -> Unit,
    onClearData: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var permissionTick by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionTick++
    }

    val cameraGranted = remember(permissionTick) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
    }
    val micGranted = remember(permissionTick) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
    }
    val locationGranted = remember(permissionTick) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    }
    val notificationsGranted = remember(permissionTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
    val installPackagesGranted = remember(permissionTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    val openAppPermissionSettings = {
        runCatching {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
        Unit
    }

    AeroGlassWindow(
        title = "Alter Browser Settings",
        subtitle = "com.alterbrowser.dev • Light & Private",
        accent = settings.accent,
        glassOpacity = settings.glassOpacity,
        onClose = onDismiss,
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
            .testTag("settings_sheet_window")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 450.dp),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Appearance shortcut card
            item {
                AeroFrostedCard(backgroundColor = Color(0xFFE7F5FF)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Appearance & Start Page",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = AeroInkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "${settings.wallpaper.label} • ${settings.accent.label}",
                                style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        AeroSplitGlossButton(
                            text = stringResource(R.string.action_customize),
                            icon = Icons.Rounded.Palette,
                            variant = AeroGelVariant.GREEN,
                            onClick = onOpenCustomize,
                            testTag = "settings_open_customize"
                        )
                    }
                }
            }

            // Search Engine Section
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Default Search Engine",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = AeroInkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SearchEngine.entries.forEach { engine ->
                                AeroSplitGlossButton(
                                    text = engine.label,
                                    variant = if (settings.searchEngine == engine) {
                                        AeroGelVariant.BLUE
                                    } else {
                                        AeroGelVariant.PEARL
                                    },
                                    onClick = { onSearchEngineChange(engine) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    testTag = "engine_chip_${engine.id}"
                                )
                            }
                        }
                    }
                }
            }

            // Privacy & Performance Switches
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        SettingSwitchRow(
                            icon = Icons.Rounded.Shield,
                            iconTint = AeroSecureGreen,
                            title = "Tracker & Ad Shield",
                            subtitle = stringResource(R.string.shield_blocked_format, settings.totalBlockedEver),
                            checked = settings.shieldEnabled,
                            onCheckedChange = onShieldToggle,
                            testTag = "switch_shield"
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                        SettingSwitchRow(
                            icon = Icons.Rounded.PrivacyTip,
                            iconTint = AeroTitleLowerMid,
                            title = "Send Do Not Track Header",
                            subtitle = "Ask websites not to track your visits",
                            checked = settings.doNotTrack,
                            onCheckedChange = onDoNotTrackToggle,
                            testTag = "switch_dnt"
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                        SettingSwitchRow(
                            icon = Icons.Rounded.DesktopWindows,
                            iconTint = AeroTitleLowerMid,
                            title = "Desktop Site Mode",
                            subtitle = "Request desktop layouts with a desktop User-Agent",
                            checked = settings.desktopMode,
                            onCheckedChange = onDesktopModeToggle,
                            testTag = "switch_desktop"
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                        SettingSwitchRow(
                            icon = Icons.Rounded.Image,
                            iconTint = AeroTitleLowerMid,
                            title = "Auto-load Images",
                            subtitle = "Turn off to save mobile data & memory",
                            checked = settings.loadImages,
                            onCheckedChange = onLoadImagesToggle,
                            testTag = "switch_images"
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                        SettingSwitchRow(
                            icon = Icons.Rounded.Code,
                            iconTint = AeroTitleLowerMid,
                            title = "Enable JavaScript",
                            subtitle = "Disable for ultra-lightweight reading",
                            checked = settings.javaScriptEnabled,
                            onCheckedChange = onJavaScriptToggle,
                            testTag = "switch_js"
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                        SettingSwitchRow(
                            icon = Icons.Rounded.Animation,
                            iconTint = AeroTitleLowerMid,
                            title = "Reduce Motion",
                            subtitle = if (systemReducedMotion) {
                                "Active via system accessibility setting"
                            } else {
                                "Pause floating water bubble animations"
                            },
                            checked = settings.reducedMotion || systemReducedMotion,
                            onCheckedChange = onReducedMotionToggle,
                            testTag = "switch_reduced_motion"
                        )
                    }
                }
            }

            // Text Zoom Slider
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.FormatSize,
                                    contentDescription = null,
                                    tint = AeroTitleLowerMid,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Web Text Size",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = AeroInkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Text(
                                text = "${settings.textZoom}%",
                                style = MaterialTheme.typography.labelLarge.copy(color = AeroTitleLowerMid)
                            )
                        }
                        Slider(
                            value = settings.textZoom.toFloat(),
                            onValueChange = { onTextZoomChange(it.toInt()) },
                            valueRange = BrowserConstants.MIN_TEXT_ZOOM.toFloat()..BrowserConstants.MAX_TEXT_ZOOM.toFloat(),
                            steps = 16,
                            colors = SliderDefaults.colors(
                                thumbColor = AeroTitleLowerMid,
                                activeTrackColor = AeroTitleLowerMid,
                                inactiveTrackColor = Color(0xFFBBD8F2)
                            ),
                            modifier = Modifier.testTag("slider_text_zoom")
                        )
                    }
                }
            }

            // Site & App Permissions (Browser-style)
            item {
                AeroFrostedCard {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Site & App Permissions",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = AeroInkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Manage file uploads, site hardware access, and APK installs.",
                            style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        PermissionStatusRow(
                            icon = Icons.Rounded.UploadFile,
                            title = "File Uploads & Media Picker",
                            subtitle = "System document & photo picker (no storage permission needed)",
                            granted = true,
                            statusText = "Ready",
                            onClick = null,
                            testTag = "perm_row_upload"
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                        PermissionStatusRow(
                            icon = Icons.Rounded.CameraAlt,
                            title = "Camera",
                            subtitle = "For video calls, QR scanners, and camera capture",
                            granted = cameraGranted,
                            statusText = if (cameraGranted) "Allowed" else "Allow",
                            onClick = {
                                if (cameraGranted) openAppPermissionSettings()
                                else permLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                            },
                            testTag = "perm_row_camera"
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                        PermissionStatusRow(
                            icon = Icons.Rounded.Mic,
                            title = "Microphone",
                            subtitle = "For voice input, audio messages, and web calls",
                            granted = micGranted,
                            statusText = if (micGranted) "Allowed" else "Allow",
                            onClick = {
                                if (micGranted) openAppPermissionSettings()
                                else permLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                            },
                            testTag = "perm_row_mic"
                        )
                        HorizontalDivider(color = AeroGlassDivider)
                        PermissionStatusRow(
                            icon = Icons.Rounded.LocationOn,
                            title = "Location",
                            subtitle = "Shared only when you allow a website's request",
                            granted = locationGranted,
                            statusText = if (locationGranted) "Allowed" else "Allow",
                            onClick = {
                                if (locationGranted) {
                                    openAppPermissionSettings()
                                } else {
                                    permLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            testTag = "perm_row_location"
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            HorizontalDivider(color = AeroGlassDivider)
                            PermissionStatusRow(
                                icon = Icons.Rounded.Notifications,
                                title = "Download Notifications",
                                subtitle = "Show progress and completion alerts in status bar",
                                granted = notificationsGranted,
                                statusText = if (notificationsGranted) "Allowed" else "Allow",
                                onClick = {
                                    if (notificationsGranted) openAppPermissionSettings()
                                    else permLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                                },
                                testTag = "perm_row_notifications"
                            )
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            HorizontalDivider(color = AeroGlassDivider)
                            PermissionStatusRow(
                                icon = Icons.Rounded.InstallMobile,
                                title = "Install Unknown Apps (APKs)",
                                subtitle = "Required to install APK files directly from Downloads",
                                granted = installPackagesGranted,
                                statusText = if (installPackagesGranted) "Allowed" else "Allow",
                                onClick = {
                                    runCatching {
                                        val intent = Intent(
                                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                            Uri.parse("package:${context.packageName}")
                                        ).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                                testTag = "perm_row_install_apks"
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        AeroSplitGlossButton(
                            text = "App Permissions in Android Settings",
                            icon = Icons.Rounded.Settings,
                            variant = AeroGelVariant.PEARL,
                            onClick = openAppPermissionSettings,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "perm_open_android_settings"
                        )
                    }
                }
            }

            // Browser Engine Architecture Note
            item {
                AeroFrostedCard(backgroundColor = Color(0xFFE7F5FF)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = AeroTitleLowerMid,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Browser Engine Status",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = AeroInkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.about_engine_note),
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
            horizontalArrangement = Arrangement.End
        ) {
            AeroSplitGlossButton(
                text = "Clear Cache, Cookies & History",
                icon = Icons.Rounded.DeleteSweep,
                variant = AeroGelVariant.RED,
                onClick = onClearData,
                testTag = "settings_clear_data_button"
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(color = AeroInkPrimary)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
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

@Composable
private fun PermissionStatusRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    statusText: String,
    onClick: (() -> Unit)?,
    testTag: String
) {
    val baseModifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(vertical = 8.dp, horizontal = 2.dp)
        .testTag(testTag)

    Row(
        modifier = baseModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (granted) AeroSecureGreen else AeroTitleLowerMid,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(color = AeroInkPrimary)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = AeroInkSecondary)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        AeroGlossPill(
            text = statusText,
            variant = if (granted) AeroGelVariant.GREEN else AeroGelVariant.BLUE
        )
    }
}
