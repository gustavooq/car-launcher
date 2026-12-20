package com.carlauncher.minimal.ui.settings

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.carlauncher.minimal.R
import com.carlauncher.minimal.data.model.AppInfo
import com.carlauncher.minimal.data.model.ClockAlignment
import com.carlauncher.minimal.data.model.ClockFormat
import com.carlauncher.minimal.data.model.ClockSize
import com.carlauncher.minimal.data.model.FontPreset
import com.carlauncher.minimal.data.model.HomeDisplayMode
import com.carlauncher.minimal.data.model.LauncherSettings
import com.carlauncher.minimal.data.model.NotificationDiagnosticEntry
import com.carlauncher.minimal.data.model.PrimaryCardSlot
import com.carlauncher.minimal.data.model.ReadingScale
import com.carlauncher.minimal.data.model.SecondaryBottomSlot
import com.carlauncher.minimal.data.model.SecondaryTopSlot
import com.carlauncher.minimal.data.model.ThemeColorMode
import com.carlauncher.minimal.ui.components.DefaultAlbumArt
import com.carlauncher.minimal.ui.components.OemBottomSheetPanel
import com.carlauncher.minimal.ui.components.OemSegmentedControl
import com.carlauncher.minimal.ui.components.OemSettingRow
import com.carlauncher.minimal.ui.theme.LauncherThemes
import com.carlauncher.minimal.ui.theme.LocalLauncherTheme
import com.carlauncher.minimal.viewmodel.PermissionsStatus
import com.carlauncher.minimal.viewmodel.SettingsTab
import java.io.File

@Composable
fun SettingsScreen(
    initialTab: SettingsTab,
    settings: LauncherSettings,
    permissions: PermissionsStatus,
    installedApps: List<AppInfo>,
    diagnosticLogs: List<NotificationDiagnosticEntry>,
    hasDndAccess: Boolean,
    isFetchingHomeLocation: Boolean,
    isFetchingWorkLocation: Boolean,
    homeSavedFeedback: Boolean,
    workSavedFeedback: Boolean,
    onBack: () -> Unit,
    onUseAlbumAccentChange: (Boolean) -> Unit,
    onFixedAccentChange: (Long) -> Unit,
    onUseOemIconsChange: (Boolean) -> Unit,
    onFontPresetChange: (FontPreset) -> Unit,
    onImportFont: (Uri) -> Unit,
    onReadingScaleChange: (ReadingScale) -> Unit,
    onSwapHomeSidesChange: (Boolean) -> Unit,
    onPrimaryCardSlotChange: (PrimaryCardSlot) -> Unit,
    onSecondaryTopSlotChange: (SecondaryTopSlot) -> Unit,
    onSecondaryBottomSlotChange: (SecondaryBottomSlot) -> Unit,
    onClockFormatChange: (ClockFormat) -> Unit,
    onClockAlignmentChange: (ClockAlignment) -> Unit,
    onClockSizeChange: (ClockSize) -> Unit,
    onThemeChange: (String) -> Unit,
    onThemeColorModeChange: (ThemeColorMode) -> Unit,
    onHomeDisplayModeChange: (HomeDisplayMode) -> Unit,
    onFullscreenChange: (Boolean) -> Unit,
    onDefaultNavChange: (String) -> Unit,
    onSaveHomeAddress: (String) -> Unit,
    onSaveWorkAddress: (String) -> Unit,
    onUseCurrentLocationHome: () -> Unit,
    onUseCurrentLocationWork: () -> Unit,
    onImportVehicleImage: (Uri) -> Unit,
    onRemoveVehicleImage: () -> Unit,
    onRestoreDefaultVehicleImage: () -> Unit,
    onWelcomeEnabledChange: (Boolean) -> Unit,
    onVehicleNameChange: (String) -> Unit,
    onImportBrandLogo: (Uri) -> Unit,
    onRemoveBrandLogo: () -> Unit,
    onDrivingModeBlockPopupsChange: (Boolean) -> Unit,
    onOpenMapsNotificationSettings: () -> Unit,
    onDefaultMusicChange: (String?) -> Unit,
    onImportFallbackCover: (Uri) -> Unit,
    onRemoveFallbackCover: () -> Unit,
    onRequestNotificationAccess: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onSendBugReportEmail: () -> Unit,
    onClearDiagnostics: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    var editingOemTheme by remember { mutableStateOf(false) }
    var showMusicPickerSheet by remember { mutableStateOf(false) }
    var showDiagnosticsSheet by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showMusicPickerSheet -> showMusicPickerSheet = false
            showDiagnosticsSheet -> showDiagnosticsSheet = false
            editingOemTheme -> editingOemTheme = false
            else -> onBack()
        }
    }

    val visibleTabs = remember(permissions.hasAnyMissing) {
        buildList {
            add(SettingsTab.PANEL)
            add(SettingsTab.APPEARANCE)
            add(SettingsTab.VEHICLE)
            add(SettingsTab.THEMES)
            add(SettingsTab.INFO)
            if (permissions.hasAnyMissing) {
                add(SettingsTab.PERMISSIONS)
            }
        }
    }

    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    LaunchedEffect(visibleTabs) {
        if (selectedTab !in visibleTabs) {
            selectedTab = SettingsTab.PANEL
        }
    }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportFont(uri) }

    val vehicleImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportVehicleImage(uri) }

    val brandLogoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportBrandLogo(uri) }

    val fallbackCoverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportFallbackCover(uri) }

    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(cfg.backgroundColor)
        ) {
            // Left sidebar — exact 29% width matching user's reference image
            val sidebarBg = if (theme.isDark) Color(0xFF12151B) else Color(0xFFE5E9F0)
            Column(
                modifier = Modifier
                    .weight(0.29f)
                    .fillMaxHeight()
                    .background(sidebarBg)
                    .padding(vertical = 22.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 14.dp, end = 16.dp, bottom = 22.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Voltar",
                            tint = cfg.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Configurações",
                        color = cfg.textPrimary,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (22 * theme.scaleFactor).coerceAtMost(26f).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    visibleTabs.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val icon = when (tab) {
                            SettingsTab.PANEL -> Icons.Outlined.Speed
                            SettingsTab.APPEARANCE -> Icons.Outlined.Dashboard
                            SettingsTab.VEHICLE -> Icons.Outlined.DirectionsCar
                            SettingsTab.THEMES -> Icons.Outlined.Palette
                            SettingsTab.INFO -> Icons.Outlined.Info
                            SettingsTab.PERMISSIONS -> Icons.Outlined.Security
                        }
                        SidebarNavItem(
                            label = tab.label,
                            icon = icon,
                            selected = isSelected,
                            showDot = tab == SettingsTab.PERMISSIONS && permissions.hasAnyMissing,
                            onClick = {
                                selectedTab = tab
                                editingOemTheme = false
                            }
                        )
                    }
                }
            }

            // Hairline vertical divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(cfg.borderColor.copy(alpha = 0.7f))
            )

            // Right flat detail panel (71%)
            Column(
                modifier = Modifier
                    .weight(0.71f)
                    .fillMaxHeight()
                    .padding(horizontal = 38.dp, vertical = 26.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (selectedTab == SettingsTab.THEMES && editingOemTheme) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        IconButton(onClick = { editingOemTheme = false }, modifier = Modifier.size(38.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Voltar",
                                tint = cfg.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tema OEM Clean",
                            color = cfg.textPrimary,
                            fontFamily = theme.uiFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = (26 * theme.scaleFactor).coerceAtMost(32f).sp
                        )
                    }
                    OemThemeConfigSection(
                        settings = settings,
                        onThemeColorModeChange = onThemeColorModeChange,
                        onHomeDisplayModeChange = onHomeDisplayModeChange
                    )
                } else {
                    Text(
                        text = selectedTab.label,
                        color = cfg.textPrimary,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = (28 * theme.scaleFactor).coerceAtMost(34f).sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    when (selectedTab) {
                        SettingsTab.PANEL -> PanelSection(
                            settings = settings,
                            installedApps = installedApps,
                            onPrimaryCardSlotChange = onPrimaryCardSlotChange,
                            onSecondaryTopSlotChange = onSecondaryTopSlotChange,
                            onSecondaryBottomSlotChange = onSecondaryBottomSlotChange,
                            onClockFormatChange = onClockFormatChange,
                            onClockAlignmentChange = onClockAlignmentChange,
                            onClockSizeChange = onClockSizeChange,
                            onOpenMusicPicker = { showMusicPickerSheet = true },
                            onImportFallbackCoverClick = { fallbackCoverPicker.launch(arrayOf("image/*")) },
                            onRemoveFallbackCover = onRemoveFallbackCover,
                            onFullscreenChange = onFullscreenChange,
                            onSwapHomeSidesChange = onSwapHomeSidesChange
                        )
                        SettingsTab.APPEARANCE -> AppearanceSection(
                            settings = settings,
                            onUseAlbumAccentChange = onUseAlbumAccentChange,
                            onFixedAccentChange = onFixedAccentChange,
                            onUseOemIconsChange = onUseOemIconsChange,
                            onFontPresetChange = onFontPresetChange,
                            onImportFontClick = { fontPicker.launch(arrayOf("font/*", "application/octet-stream")) },
                            onReadingScaleChange = onReadingScaleChange
                        )
                        SettingsTab.VEHICLE -> VehicleSection(
                            settings = settings,
                            hasDndAccess = hasDndAccess,
                            isFetchingHomeLocation = isFetchingHomeLocation,
                            isFetchingWorkLocation = isFetchingWorkLocation,
                            homeSavedFeedback = homeSavedFeedback,
                            workSavedFeedback = workSavedFeedback,
                            onImportVehicleClick = { vehicleImagePicker.launch(arrayOf("image/png", "image/*")) },
                            onRemoveVehicleImage = onRemoveVehicleImage,
                            onRestoreDefaultVehicleImage = onRestoreDefaultVehicleImage,
                            onWelcomeEnabledChange = onWelcomeEnabledChange,
                            onVehicleNameChange = onVehicleNameChange,
                            onImportBrandLogoClick = { brandLogoPicker.launch(arrayOf("image/png", "image/*")) },
                            onRemoveBrandLogo = onRemoveBrandLogo,
                            onDefaultNavChange = onDefaultNavChange,
                            onSaveHomeAddress = onSaveHomeAddress,
                            onSaveWorkAddress = onSaveWorkAddress,
                            onUseCurrentLocationHome = onUseCurrentLocationHome,
                            onUseCurrentLocationWork = onUseCurrentLocationWork,
                            onDrivingModeBlockPopupsChange = onDrivingModeBlockPopupsChange,
                            onOpenMapsNotificationSettings = onOpenMapsNotificationSettings
                        )
                        SettingsTab.THEMES -> ThemesSection(
                            selectedThemeId = settings.themeId,
                            settings = settings,
                            onSelectTheme = onThemeChange,
                            onOpenOemThemeConfig = { editingOemTheme = true }
                        )
                        SettingsTab.INFO -> InfoSection(
                            onSendBugReportEmail = onSendBugReportEmail,
                            onOpenHiddenDiagnostics = { showDiagnosticsSheet = true }
                        )
                        SettingsTab.PERMISSIONS -> PermissionsSection(
                            permissions = permissions,
                            onRequestNotificationAccess = onRequestNotificationAccess,
                            onRequestLocationPermission = onRequestLocationPermission,
                            onRequestDefaultLauncher = onRequestDefaultLauncher
                        )
                    }
                }
            }
        }

        // OEM Bottom Sheet: Pick Default Music App
        if (showMusicPickerSheet) {
            MusicAppPickerSheet(
                installedApps = installedApps,
                selectedPackage = settings.defaultMusicPackage,
                onSelect = { pkg ->
                    onDefaultMusicChange(pkg)
                    showMusicPickerSheet = false
                },
                onDismiss = { showMusicPickerSheet = false }
            )
        }

        // OEM Bottom Sheet: Hidden Notification/Radio Diagnostics (long press on version)
        if (showDiagnosticsSheet) {
            DiagnosticsSheet(
                entries = diagnosticLogs,
                onClear = onClearDiagnostics,
                onDismiss = { showDiagnosticsSheet = false }
            )
        }
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    showDot: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) cfg.surfaceElevatedColor.copy(alpha = 0.85f) else Color.Transparent)
            .clickable(onClick = onClick)
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(3.5.dp)
                    .height(48.dp)
                    .background(theme.accent)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) cfg.textPrimary else cfg.textTertiary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                color = if (selected) cfg.textPrimary else cfg.textSecondary,
                fontFamily = theme.uiFont,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = (16 * theme.scaleFactor).coerceAtMost(20f).sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                )
            }
        }
    }
}

@Composable
private fun PanelSection(
    settings: LauncherSettings,
    installedApps: List<AppInfo>,
    onPrimaryCardSlotChange: (PrimaryCardSlot) -> Unit,
    onSecondaryTopSlotChange: (SecondaryTopSlot) -> Unit,
    onSecondaryBottomSlotChange: (SecondaryBottomSlot) -> Unit,
    onClockFormatChange: (ClockFormat) -> Unit,
    onClockAlignmentChange: (ClockAlignment) -> Unit,
    onClockSizeChange: (ClockSize) -> Unit,
    onOpenMusicPicker: () -> Unit,
    onImportFallbackCoverClick: () -> Unit,
    onRemoveFallbackCover: () -> Unit,
    onFullscreenChange: (Boolean) -> Unit,
    onSwapHomeSidesChange: (Boolean) -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    val selectedMusicApp = remember(settings.defaultMusicPackage, installedApps) {
        installedApps.firstOrNull { it.packageName == settings.defaultMusicPackage }
    }

    OemSettingRow(title = "Card Grande") {
        OemSegmentedControl(
            options = PrimaryCardSlot.entries,
            selected = settings.primaryCardSlot,
            labelProvider = { it.label },
            onSelect = onPrimaryCardSlotChange
        )
    }

    OemSettingRow(title = "Card Superior") {
        OemSegmentedControl(
            options = SecondaryTopSlot.entries,
            selected = settings.secondaryTopSlot,
            labelProvider = { it.label },
            onSelect = onSecondaryTopSlotChange
        )
    }

    OemSettingRow(title = "Card Inferior") {
        OemSegmentedControl(
            options = SecondaryBottomSlot.entries,
            selected = settings.secondaryBottomSlot,
            labelProvider = { it.label },
            onSelect = onSecondaryBottomSlotChange
        )
    }

    OemSettingRow(title = "Relógio") {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OemSegmentedControl(
                options = ClockFormat.entries,
                selected = settings.clockFormat,
                labelProvider = { it.label },
                onSelect = onClockFormatChange
            )
            OemSegmentedControl(
                options = ClockAlignment.entries,
                selected = settings.clockAlignment,
                labelProvider = { if (it == ClockAlignment.LEFT) "Esquerda" else "Centro" },
                onSelect = onClockAlignmentChange
            )
            OemSegmentedControl(
                options = ClockSize.entries,
                selected = settings.clockSize,
                labelProvider = { if (it == ClockSize.EXTRA_LARGE) "Extra" else it.label },
                onSelect = onClockSizeChange
            )
        }
    }

    OemSettingRow(
        title = "App tocador padrão",
        onClick = onOpenMusicPicker
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selectedMusicApp?.icon != null) {
                AsyncImage(
                    model = selectedMusicApp.icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = selectedMusicApp?.label ?: "Automático",
                color = cfg.textSecondary,
                fontFamily = theme.uiFont,
                fontSize = (14 * theme.scaleFactor).coerceAtMost(18f).sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = cfg.textTertiary,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    OemSettingRow(title = "Capa padrão (sem foto)") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val file = settings.customFallbackCoverPath?.let { File(it) }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                if (file != null && file.exists()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(file)
                            .allowHardware(false)
                            .allowRgb565(false)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    DefaultAlbumArt(accent = theme.accent, modifier = Modifier.fillMaxSize())
                }
            }
            OutlinedButton(
                onClick = onImportFallbackCoverClick,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, cfg.borderColor),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("Trocar", color = cfg.textPrimary, fontFamily = theme.uiFont, fontSize = 13.sp)
            }
            if (settings.customFallbackCoverPath != null) {
                TextButton(onClick = onRemoveFallbackCover) {
                    Text("Restaurar", color = Color(0xFFEF4444), fontFamily = theme.uiFont, fontSize = 13.sp)
                }
            }
        }
    }

    OemSettingRow(title = "Modo Tela Cheia") {
        Switch(
            checked = settings.fullscreenMode,
            onCheckedChange = onFullscreenChange,
            colors = SwitchDefaults.colors(checkedTrackColor = theme.accent, checkedThumbColor = Color.White)
        )
    }

    // Requested at the very end of the list with only the word "Inverter"
    OemSettingRow(title = "Inverter", showDivider = false) {
        Switch(
            checked = settings.swapHomeSides,
            onCheckedChange = onSwapHomeSidesChange,
            colors = SwitchDefaults.colors(checkedTrackColor = theme.accent, checkedThumbColor = Color.White)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSection(
    settings: LauncherSettings,
    onUseAlbumAccentChange: (Boolean) -> Unit,
    onFixedAccentChange: (Long) -> Unit,
    onUseOemIconsChange: (Boolean) -> Unit,
    onFontPresetChange: (FontPreset) -> Unit,
    onImportFontClick: () -> Unit,
    onReadingScaleChange: (ReadingScale) -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    OemSettingRow(title = "Cor dinâmica pela capa do álbum") {
        Switch(
            checked = settings.useAlbumAccentColor,
            onCheckedChange = onUseAlbumAccentChange,
            colors = SwitchDefaults.colors(checkedTrackColor = theme.accent, checkedThumbColor = Color.White)
        )
    }

    OemSettingRow(title = "Cor") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LauncherThemes.accentSwatches.forEach { hex ->
                val isSelected = settings.fixedAccentColorHex == hex
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (isSelected) 2.5.dp else 0.dp,
                            color = if (isSelected) cfg.textPrimary else Color.Transparent,
                            shape = CircleShape
                        )
                        .padding(if (isSelected) 3.dp else 0.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .clickable { onFixedAccentChange(hex) }
                )
            }
        }
    }

    OemSettingRow(
        title = "Padronizar Ícones",
        subtitle = "Ícones monocromáticos em Favoritos e na Gaveta"
    ) {
        Switch(
            checked = settings.useOemIcons,
            onCheckedChange = onUseOemIconsChange,
            colors = SwitchDefaults.colors(checkedTrackColor = theme.accent, checkedThumbColor = Color.White)
        )
    }

    OemSettingRow(title = "Tipografia") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val options = buildList {
                add(FontPreset.OEM_CLEAN)
                add(FontPreset.GEOMETRIC)
                add(FontPreset.CONDENSED)
                add(FontPreset.TECH)
                if (settings.customFontPath != null) add(FontPreset.CUSTOM)
            }
            OemSegmentedControl(
                options = options,
                selected = settings.fontPreset,
                labelProvider = { if (it == FontPreset.CUSTOM) "Custom" else it.label },
                onSelect = onFontPresetChange
            )
            OutlinedButton(
                onClick = onImportFontClick,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, cfg.borderColor),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text("Importar .ttf", color = cfg.textPrimary, fontFamily = theme.uiFont, fontSize = 13.sp)
            }
        }
    }

    OemSettingRow(title = "Escala de leitura", showDivider = false) {
        OemSegmentedControl(
            options = ReadingScale.entries,
            selected = settings.readingScale,
            labelProvider = { it.label },
            onSelect = onReadingScaleChange
        )
    }
}

@Composable
private fun VehicleSection(
    settings: LauncherSettings,
    hasDndAccess: Boolean,
    isFetchingHomeLocation: Boolean,
    isFetchingWorkLocation: Boolean,
    homeSavedFeedback: Boolean,
    workSavedFeedback: Boolean,
    onImportVehicleClick: () -> Unit,
    onRemoveVehicleImage: () -> Unit,
    onRestoreDefaultVehicleImage: () -> Unit,
    onWelcomeEnabledChange: (Boolean) -> Unit,
    onVehicleNameChange: (String) -> Unit,
    onImportBrandLogoClick: () -> Unit,
    onRemoveBrandLogo: () -> Unit,
    onDefaultNavChange: (String) -> Unit,
    onSaveHomeAddress: (String) -> Unit,
    onSaveWorkAddress: (String) -> Unit,
    onUseCurrentLocationHome: () -> Unit,
    onUseCurrentLocationWork: () -> Unit,
    onDrivingModeBlockPopupsChange: (Boolean) -> Unit,
    onOpenMapsNotificationSettings: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config
    val context = LocalContext.current

    var vehicleNameText by remember(settings.vehicleName) { mutableStateOf(settings.vehicleName) }
    var homeText by remember(settings.homeAddress) { mutableStateOf(settings.homeAddress) }
    var workText by remember(settings.workAddress) { mutableStateOf(settings.workAddress) }

    OemSettingRow(title = "Foto do veículo") {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(cfg.surfaceColor),
                contentAlignment = Alignment.Center
            ) {
                val file = settings.vehicleImagePath?.let { File(it) }
                when {
                    file != null && file.exists() -> AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(file)
                            .allowHardware(false)
                            .allowRgb565(false)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(4.dp)
                    )
                    !settings.hideDefaultVehicleImage -> Image(
                        painter = painterResource(id = R.drawable.default_vehicle),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(4.dp)
                    )
                    else -> Icon(Icons.Outlined.DirectionsCar, contentDescription = null, tint = cfg.textTertiary)
                }
            }
            OutlinedButton(
                onClick = onImportVehicleClick,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, cfg.borderColor),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text("Trocar PNG", color = cfg.textPrimary, fontFamily = theme.uiFont, fontSize = 13.sp)
            }
            if (settings.vehicleImagePath != null || !settings.hideDefaultVehicleImage) {
                TextButton(onClick = onRemoveVehicleImage) {
                    Text("Remover", color = Color(0xFFEF4444), fontFamily = theme.uiFont, fontSize = 13.sp)
                }
            } else {
                TextButton(onClick = onRestoreDefaultVehicleImage) {
                    Text("Restaurar", color = theme.accent, fontFamily = theme.uiFont, fontSize = 13.sp)
                }
            }
        }
    }

    OemSettingRow(
        title = "Tela de boas-vindas",
        subtitle = "Saudação, nome e foto ao ligar"
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = vehicleNameText,
                onValueChange = { vehicleNameText = it },
                placeholder = { Text("Ex.: Onix LT", color = cfg.textTertiary, fontSize = 13.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = theme.accent,
                    unfocusedBorderColor = cfg.borderColor,
                    focusedTextColor = cfg.textPrimary,
                    unfocusedTextColor = cfg.textPrimary
                ),
                modifier = Modifier.width(135.dp)
            )
            OutlinedButton(
                onClick = { onVehicleNameChange(vehicleNameText) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, cfg.borderColor),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text("Salvar", color = cfg.textPrimary, fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = if (settings.vehicleBrandLogoPath == null) onImportBrandLogoClick else onRemoveBrandLogo,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, cfg.borderColor),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = if (settings.vehicleBrandLogoPath == null) "Logo" else "Tirar logo",
                    color = if (settings.vehicleBrandLogoPath == null) cfg.textPrimary else Color(0xFFEF4444),
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = settings.welcomeEnabled,
                onCheckedChange = onWelcomeEnabledChange,
                colors = SwitchDefaults.colors(checkedTrackColor = theme.accent, checkedThumbColor = Color.White)
            )
        }
    }

    OemSettingRow(title = "Navegação padrão") {
        OemSegmentedControl(
            options = listOf(LauncherSettings.MAPS_PACKAGE, LauncherSettings.WAZE_PACKAGE),
            selected = settings.defaultNavPackage,
            labelProvider = { if (it == LauncherSettings.WAZE_PACKAGE) "Waze" else "Google Maps" },
            onSelect = onDefaultNavChange
        )
    }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(
            text = "Atalhos Casa e Trabalho",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).coerceAtMost(21f).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        CompactAddressRow(
            placeholder = "Casa (Ex.: Av. Paulista, 1000)",
            value = homeText,
            isFetching = isFetchingHomeLocation,
            savedFeedback = homeSavedFeedback,
            onValueChange = { homeText = it },
            onSave = { onSaveHomeAddress(homeText) },
            onUseCurrentLocation = onUseCurrentLocationHome
        )
        Spacer(modifier = Modifier.height(8.dp))
        CompactAddressRow(
            placeholder = "Trabalho (Ex.: Rua Augusta, 500)",
            value = workText,
            isFetching = isFetchingWorkLocation,
            savedFeedback = workSavedFeedback,
            onValueChange = { workText = it },
            onSave = { onSaveWorkAddress(workText) },
            onUseCurrentLocation = onUseCurrentLocationWork
        )
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 0.5.dp, color = cfg.borderColor.copy(alpha = 0.7f))
    }

    OemSettingRow(
        title = "Modo Direção — bloquear pop-ups",
        subtitle = if (hasDndAccess) {
            "Oculta banners do Maps sem cortar som"
        } else {
            "Requer permissão Não Perturbe (toque para ativar)"
        },
        showDivider = false
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onOpenMapsNotificationSettings) {
                Text(
                    text = "Notificações do Maps >",
                    color = theme.accent,
                    fontFamily = theme.uiFont,
                    fontSize = 13.sp
                )
            }
            Switch(
                checked = settings.drivingModeBlockPopups,
                onCheckedChange = onDrivingModeBlockPopupsChange,
                colors = SwitchDefaults.colors(checkedTrackColor = theme.accent, checkedThumbColor = Color.White)
            )
        }
    }
}

@Composable
private fun CompactAddressRow(
    placeholder: String,
    value: String,
    isFetching: Boolean,
    savedFeedback: Boolean,
    onValueChange: (String) -> Unit,
    onSave: () -> Unit,
    onUseCurrentLocation: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config
    val green = Color(0xFF10B981)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = cfg.textTertiary, fontSize = 13.sp) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = theme.accent,
                unfocusedBorderColor = cfg.borderColor,
                focusedTextColor = cfg.textPrimary,
                unfocusedTextColor = cfg.textPrimary
            ),
            modifier = Modifier.weight(1f)
        )
        OutlinedButton(
            onClick = onSave,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (savedFeedback) green else cfg.borderColor),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (savedFeedback) green.copy(alpha = 0.14f) else Color.Transparent
            ),
            modifier = Modifier.height(48.dp)
        ) {
            Text(
                text = if (savedFeedback) "Salvo ✓" else "Salvar",
                color = if (savedFeedback) green else cfg.textPrimary,
                fontFamily = theme.uiFont,
                fontSize = 13.sp
            )
        }
        OutlinedButton(
            onClick = onUseCurrentLocation,
            enabled = !isFetching,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, cfg.borderColor),
            modifier = Modifier.height(48.dp)
        ) {
            if (isFetching) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = theme.accent)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Obtendo...", color = cfg.textPrimary, fontSize = 13.sp)
            } else {
                Icon(Icons.Outlined.GpsFixed, contentDescription = null, tint = theme.accent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Local atual", color = cfg.textPrimary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun ThemesSection(
    selectedThemeId: String,
    settings: LauncherSettings,
    onSelectTheme: (String) -> Unit,
    onOpenOemThemeConfig: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    LauncherThemes.availableThemes.forEach { item ->
        val isSelected = selectedThemeId == item.id
        Surface(
            onClick = { onSelectTheme(item.id) },
            shape = RoundedCornerShape(20.dp),
            color = cfg.surfaceColor,
            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) theme.accent else cfg.borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        color = cfg.textPrimary,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (18 * theme.scaleFactor).coerceAtMost(24f).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        color = cfg.textSecondary,
                        fontFamily = theme.uiFont,
                        fontSize = (14 * theme.scaleFactor).coerceAtMost(18f).sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${settings.themeColorMode.label} • ${settings.homeDisplayMode.label}",
                        color = theme.accent,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = theme.accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, theme.accent)
                    ) {
                        Text(
                            text = if (isSelected) "Ativo" else "Usar",
                            color = cfg.textPrimary,
                            fontFamily = theme.uiFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    Surface(
                        onClick = onOpenOemThemeConfig,
                        shape = CircleShape,
                        color = cfg.surfaceElevatedColor,
                        border = BorderStroke(1.dp, cfg.borderColor),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Configurar tema OEM",
                                tint = cfg.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    val dashColor = cfg.borderColor
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f))
                )
            }
            .padding(26.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Mais temas em breve",
                color = cfg.textSecondary,
                fontFamily = theme.uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Novos temas e layouts poderão ser adicionados sem alterar suas configurações.",
                color = cfg.textTertiary,
                fontFamily = theme.uiFont,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun OemThemeConfigSection(
    settings: LauncherSettings,
    onThemeColorModeChange: (ThemeColorMode) -> Unit,
    onHomeDisplayModeChange: (HomeDisplayMode) -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    OemSettingRow(title = "Modo de cor") {
        OemSegmentedControl(
            options = ThemeColorMode.entries,
            selected = settings.themeColorMode,
            labelProvider = { it.label },
            onSelect = onThemeColorModeChange
        )
    }

    Spacer(modifier = Modifier.height(18.dp))
    Text(
        text = "TELA INICIAL",
        color = cfg.textTertiary,
        fontFamily = theme.uiFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 6.dp)
    )

    HomeDisplayMode.entries.forEachIndexed { index, mode ->
        val isSelected = settings.homeDisplayMode == mode
        OemSettingRow(
            title = mode.label,
            subtitle = mode.description,
            showDivider = index < HomeDisplayMode.entries.lastIndex,
            onClick = { onHomeDisplayModeChange(mode) }
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = theme.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun InfoSection(
    onSendBugReportEmail: () -> Unit,
    onOpenHiddenDiagnostics: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    val guides = remember {
        listOf(
            "Como ativar música e rádio nativo" to "Em Configurações → Painel → App tocador padrão, escolha seu player principal. Se a central usar Rádio FM nativo, mantenha o Acesso a Notificações ativado para captar as informações automaticamente.",
            "Como remover pop-ups do Google Maps" to "Em Configurações → Veículo, ative 'Modo Direção — bloquear pop-ups' (oculta banners sem cortar o som) ou toque em 'Notificações do Maps >' para desligar os pop-ups direto no app do Maps.",
            "Preparar foto PNG sem fundo do veículo" to "Use uma imagem PNG em ângulo 3/4 com fundo transparente ou sólido uniforme. O launcher remove automaticamente fundos sólidos chapados nas bordas ao importar.",
            "Definir como Launcher Padrão" to "Abra Configurações do sistema → Apps padrão → App de início e selecione 'Car Launcher' para que ele abra automaticamente ao ligar a multimídia."
        )
    }
    var expandedGuideIndex by remember { mutableStateOf<Int?>(null) }

    // Separate box for Quick Guide (as explicitly requested by user)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cfg.surfaceColor,
        border = BorderStroke(1.dp, cfg.borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(
                text = "GUIA RÁPIDO",
                color = cfg.textTertiary,
                fontFamily = theme.uiFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            guides.forEachIndexed { index, (title, body) ->
                val expanded = expandedGuideIndex == index
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedGuideIndex = if (expanded) null else index }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = title,
                            color = cfg.textPrimary,
                            fontFamily = theme.uiFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = cfg.textSecondary
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = body,
                            color = cfg.textSecondary,
                            fontFamily = theme.uiFont,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                    if (index < guides.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = cfg.borderColor.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Separate Donation box
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cfg.surfaceColor,
        border = BorderStroke(1.dp, theme.accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = theme.accent,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Apoiar o desenvolvimento",
                        color = cfg.textPrimary,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Ajude a manter o launcher gratuito e em evolução.",
                        color = cfg.textSecondary,
                        fontFamily = theme.uiFont,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cfg.surfaceElevatedColor,
                border = BorderStroke(1.dp, cfg.borderColor)
            ) {
                Text(
                    text = "Pix / Link em breve",
                    color = cfg.textSecondary,
                    fontFamily = theme.uiFont,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // System / Version + Report Bug via Email
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Versão 1.1.0",
            color = cfg.textSecondary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            modifier = Modifier.combinedClickable(
                onClick = {},
                onLongClick = onOpenHiddenDiagnostics
            )
        )

        OutlinedButton(
            onClick = onSendBugReportEmail,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, cfg.borderColor),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(Icons.Outlined.Email, contentDescription = null, tint = theme.accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Reportar bug / Feedback",
                color = cfg.textPrimary,
                fontFamily = theme.uiFont,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun PermissionsSection(
    permissions: PermissionsStatus,
    onRequestNotificationAccess: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestDefaultLauncher: () -> Unit
) {
    PermissionItemRow(
        title = "Acesso a Notificações",
        subtitle = "Lê rotas do Google Maps/Waze e controla a música.",
        granted = permissions.hasNotificationAccess,
        actionLabel = "Permitir",
        onClick = onRequestNotificationAccess
    )
    PermissionItemRow(
        title = "Localização (GPS)",
        subtitle = "Exibe o velocímetro em tempo real.",
        granted = permissions.hasLocationPermission,
        actionLabel = "Permitir",
        onClick = onRequestLocationPermission
    )
    PermissionItemRow(
        title = "Launcher Padrão",
        subtitle = "Define este app como tela inicial do sistema.",
        granted = permissions.isDefaultLauncher,
        actionLabel = "Definir",
        showDivider = false,
        onClick = onRequestDefaultLauncher
    )
}

@Composable
private fun PermissionItemRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val green = Color(0xFF10B981)

    OemSettingRow(title = title, subtitle = subtitle, showDivider = showDivider) {
        if (granted) {
            Text(
                text = "Permitido ✓",
                color = green,
                fontFamily = theme.uiFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        } else {
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = Color.White),
                modifier = Modifier.height(38.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
            ) {
                Text(actionLabel, fontFamily = theme.uiFont, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun MusicAppPickerSheet(
    installedApps: List<AppInfo>,
    selectedPackage: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    OemBottomSheetPanel(
        title = "Escolher app tocador padrão",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(null) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Automático", color = cfg.textPrimary, fontFamily = theme.uiFont, fontSize = 16.sp)
                    if (selectedPackage == null) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = theme.accent)
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = cfg.borderColor.copy(alpha = 0.6f))
            }
            items(installedApps, key = { it.componentName }) { app ->
                val isSelected = selectedPackage == app.packageName
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(app.packageName) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (app.icon != null) {
                            AsyncImage(
                                model = app.icon,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        Text(
                            text = app.label,
                            color = cfg.textPrimary,
                            fontFamily = theme.uiFont,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isSelected) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = theme.accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsSheet(
    entries: List<NotificationDiagnosticEntry>,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    OemBottomSheetPanel(
        title = "Diagnóstico (${entries.size})",
        onDismiss = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (entries.isNotEmpty()) {
                    TextButton(onClick = onClear) {
                        Text("Limpar", color = Color(0xFFEF4444))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Fechar", color = theme.accent)
                }
            }
        }
    ) {
        if (entries.isEmpty()) {
            Text(
                text = "Nenhum evento capturado ainda.",
                color = cfg.textSecondary,
                fontFamily = theme.uiFont,
                fontSize = 14.sp
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries) { entry ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = cfg.surfaceColor,
                        border = BorderStroke(1.dp, cfg.borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${entry.timestamp} • ${entry.packageName}",
                                color = theme.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("title=${entry.title} | text=${entry.text}", color = cfg.textPrimary, fontSize = 12.sp)
                            Text("keys=${entry.extraKeys}", color = cfg.textTertiary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
