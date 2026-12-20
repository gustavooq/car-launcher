package com.carlauncher.minimal.ui.settings

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.carlauncher.minimal.data.model.AppInfo
import com.carlauncher.minimal.data.model.ClockAlignment
import com.carlauncher.minimal.data.model.ClockFormat
import com.carlauncher.minimal.data.model.ClockSize
import com.carlauncher.minimal.data.model.FontPreset
import com.carlauncher.minimal.data.model.HomeDisplayMode
import com.carlauncher.minimal.data.model.LauncherSettings
import com.carlauncher.minimal.data.model.NotificationDiagnosticEntry
import com.carlauncher.minimal.data.model.ReadingScale
import com.carlauncher.minimal.data.model.SecondaryBottomSlot
import com.carlauncher.minimal.data.model.SecondaryTopSlot
import com.carlauncher.minimal.data.model.ThemeColorMode
import com.carlauncher.minimal.ui.components.DefaultAlbumArt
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
    isFetchingHomeLocation: Boolean,
    isFetchingWorkLocation: Boolean,
    homeSavedFeedback: Boolean,
    workSavedFeedback: Boolean,
    onBack: () -> Unit,
    onUseAlbumAccentChange: (Boolean) -> Unit,
    onFixedAccentChange: (Long) -> Unit,
    onFontPresetChange: (FontPreset) -> Unit,
    onImportFont: (Uri) -> Unit,
    onReadingScaleChange: (ReadingScale) -> Unit,
    onSwapHomeSidesChange: (Boolean) -> Unit,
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
    onDefaultMusicChange: (String?) -> Unit,
    onImportFallbackCover: (Uri) -> Unit,
    onRemoveFallbackCover: () -> Unit,
    onRequestNotificationAccess: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onClearDiagnostics: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    var editingOemTheme by remember { mutableStateOf(false) }

    BackHandler {
        if (editingOemTheme) editingOemTheme = false
        else onBack()
    }

    val visibleTabs = remember(permissions.hasAnyMissing) {
        buildList {
            add(SettingsTab.APPEARANCE)
            add(SettingsTab.THEMES)
            add(SettingsTab.NAVIGATION_VEHICLE)
            add(SettingsTab.MUSIC)
            if (permissions.hasAnyMissing) {
                add(SettingsTab.PERMISSIONS)
            }
        }
    }

    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    LaunchedEffect(visibleTabs) {
        if (selectedTab !in visibleTabs) {
            selectedTab = SettingsTab.APPEARANCE
        }
    }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportFont(uri) }

    val vehicleImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportVehicleImage(uri) }

    val fallbackCoverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportFallbackCover(uri) }

    var showDiagnosticsDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(cfg.backgroundColor)
    ) {
        // Left sidebar (~30%)
        Column(
            modifier = Modifier
                .weight(0.30f)
                .fillMaxHeight()
                .background(cfg.surfaceColor.copy(alpha = 0.45f))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 20.dp)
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
                    fontSize = (22 * theme.scaleFactor).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleTabs.forEach { tab ->
                    val isSelected = selectedTab == tab
                    val icon = when (tab) {
                        SettingsTab.APPEARANCE -> Icons.Outlined.Palette
                        SettingsTab.THEMES -> Icons.Outlined.Style
                        SettingsTab.NAVIGATION_VEHICLE -> Icons.Outlined.Navigation
                        SettingsTab.MUSIC -> Icons.Outlined.MusicNote
                        SettingsTab.PERMISSIONS -> Icons.Outlined.Security
                    }
                    SidebarItem(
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

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(cfg.borderColor)
        )

        Column(
            modifier = Modifier
                .weight(0.70f)
                .fillMaxHeight()
                .padding(horizontal = 30.dp, vertical = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedTab == SettingsTab.THEMES && editingOemTheme) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    IconButton(onClick = { editingOemTheme = false }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Voltar", tint = cfg.textPrimary)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Configurações do Tema OEM Clean",
                        color = cfg.textPrimary,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (24 * theme.scaleFactor).sp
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
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (26 * theme.scaleFactor).sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                when (selectedTab) {
                    SettingsTab.APPEARANCE -> AppearanceSection(
                        settings = settings,
                        onUseAlbumAccentChange = onUseAlbumAccentChange,
                        onFixedAccentChange = onFixedAccentChange,
                        onFontPresetChange = onFontPresetChange,
                        onImportFontClick = { fontPicker.launch(arrayOf("font/*", "application/octet-stream")) },
                        onReadingScaleChange = onReadingScaleChange,
                        onSwapHomeSidesChange = onSwapHomeSidesChange,
                        onSecondaryTopSlotChange = onSecondaryTopSlotChange,
                        onSecondaryBottomSlotChange = onSecondaryBottomSlotChange,
                        onClockFormatChange = onClockFormatChange,
                        onClockAlignmentChange = onClockAlignmentChange,
                        onClockSizeChange = onClockSizeChange,
                        onFullscreenChange = onFullscreenChange
                    )
                    SettingsTab.THEMES -> ThemesSection(
                        selectedThemeId = settings.themeId,
                        settings = settings,
                        onSelectTheme = onThemeChange,
                        onOpenOemThemeConfig = { editingOemTheme = true }
                    )
                    SettingsTab.NAVIGATION_VEHICLE -> NavigationVehicleSection(
                        settings = settings,
                        isFetchingHomeLocation = isFetchingHomeLocation,
                        isFetchingWorkLocation = isFetchingWorkLocation,
                        homeSavedFeedback = homeSavedFeedback,
                        workSavedFeedback = workSavedFeedback,
                        onDefaultNavChange = onDefaultNavChange,
                        onSaveHomeAddress = onSaveHomeAddress,
                        onSaveWorkAddress = onSaveWorkAddress,
                        onUseCurrentLocationHome = onUseCurrentLocationHome,
                        onUseCurrentLocationWork = onUseCurrentLocationWork,
                        onImportVehicleClick = { vehicleImagePicker.launch(arrayOf("image/png", "image/*")) },
                        onRemoveVehicleImage = onRemoveVehicleImage,
                        onOpenDiagnostics = { showDiagnosticsDialog = true }
                    )
                    SettingsTab.MUSIC -> MusicSection(
                        installedApps = installedApps,
                        selectedPackage = settings.defaultMusicPackage,
                        customFallbackCoverPath = settings.customFallbackCoverPath,
                        onSelectPackage = onDefaultMusicChange,
                        onImportFallbackCoverClick = { fallbackCoverPicker.launch(arrayOf("image/*")) },
                        onRemoveFallbackCover = onRemoveFallbackCover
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

    if (showDiagnosticsDialog) {
        DiagnosticsDialog(
            entries = diagnosticLogs,
            onClear = onClearDiagnostics,
            onDismiss = { showDiagnosticsDialog = false }
        )
    }
}

@Composable
private fun SidebarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    showDot: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) cfg.surfaceElevatedColor else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, cfg.borderColor) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) theme.accent else cfg.textSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                color = if (selected) cfg.textPrimary else cfg.textSecondary,
                fontFamily = theme.uiFont,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = (15 * theme.scaleFactor).sp,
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
private fun SettingsCard(content: @Composable () -> Unit) {
    val cfg = LocalLauncherTheme.current.config
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cfg.surfaceColor,
        border = BorderStroke(1.dp, cfg.borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun CompactPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) theme.accent.copy(alpha = 0.16f) else cfg.surfaceElevatedColor,
        border = BorderStroke(1.dp, if (selected) theme.accent else cfg.borderColor)
    ) {
        Text(
            text = label,
            color = if (selected) cfg.textPrimary else cfg.textSecondary,
            fontFamily = theme.uiFont,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = (14 * theme.scaleFactor).sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSection(
    settings: LauncherSettings,
    onUseAlbumAccentChange: (Boolean) -> Unit,
    onFixedAccentChange: (Long) -> Unit,
    onFontPresetChange: (FontPreset) -> Unit,
    onImportFontClick: () -> Unit,
    onReadingScaleChange: (ReadingScale) -> Unit,
    onSwapHomeSidesChange: (Boolean) -> Unit,
    onSecondaryTopSlotChange: (SecondaryTopSlot) -> Unit,
    onSecondaryBottomSlotChange: (SecondaryBottomSlot) -> Unit,
    onClockFormatChange: (ClockFormat) -> Unit,
    onClockAlignmentChange: (ClockAlignment) -> Unit,
    onClockSizeChange: (ClockSize) -> Unit,
    onFullscreenChange: (Boolean) -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cor dinâmica pela capa do álbum",
                color = cfg.textPrimary,
                fontFamily = theme.uiFont,
                fontSize = (16 * theme.scaleFactor).sp
            )
            Switch(
                checked = settings.useAlbumAccentColor,
                onCheckedChange = onUseAlbumAccentChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = theme.accent,
                    checkedThumbColor = Color.White
                )
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Cor de reserva (usada quando não há música/capa)",
            color = cfg.textTertiary,
            fontFamily = theme.uiFont,
            fontSize = (13 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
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

    // Layout da Tela Inicial (#3, #10, #11)
    SettingsCard {
        Text(
            text = "Layout da Tela Inicial",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = cfg.textSecondary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Inverter lados (Esquerda ↔ Direita)",
                    color = cfg.textPrimary,
                    fontFamily = theme.uiFont,
                    fontSize = (14 * theme.scaleFactor).sp
                )
            }
            Switch(
                checked = settings.swapHomeSides,
                onCheckedChange = onSwapHomeSidesChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = theme.accent,
                    checkedThumbColor = Color.White
                )
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text("Card Superior", color = cfg.textSecondary, fontFamily = theme.uiFont, fontSize = (13 * theme.scaleFactor).sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryTopSlot.entries.forEach { slot ->
                CompactPill(
                    label = slot.label,
                    selected = settings.secondaryTopSlot == slot,
                    onClick = { onSecondaryTopSlotChange(slot) }
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text("Card Inferior", color = cfg.textSecondary, fontFamily = theme.uiFont, fontSize = (13 * theme.scaleFactor).sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryBottomSlot.entries.forEach { slot ->
                CompactPill(
                    label = slot.label,
                    selected = settings.secondaryBottomSlot == slot,
                    onClick = { onSecondaryBottomSlotChange(slot) }
                )
            }
        }
    }

    // Relógio (#2)
    SettingsCard {
        Text(
            text = "Relógio",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClockFormat.entries.forEach { fmt ->
                CompactPill(
                    label = fmt.label,
                    selected = settings.clockFormat == fmt,
                    onClick = { onClockFormatChange(fmt) }
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            ClockAlignment.entries.forEach { align ->
                CompactPill(
                    label = align.label,
                    selected = settings.clockAlignment == align,
                    onClick = { onClockAlignmentChange(align) }
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ClockSize.entries.forEach { sz ->
                CompactPill(
                    label = sz.label,
                    selected = settings.clockSize == sz,
                    onClick = { onClockSizeChange(sz) }
                )
            }
        }
    }

    SettingsCard {
        Text(
            text = "Tipografia",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                FontPreset.OEM_CLEAN,
                FontPreset.GEOMETRIC,
                FontPreset.CONDENSED,
                FontPreset.TECH
            ).forEach { preset ->
                CompactPill(
                    label = preset.label,
                    selected = settings.fontPreset == preset,
                    onClick = { onFontPresetChange(preset) }
                )
            }
            if (settings.customFontPath != null) {
                CompactPill(
                    label = "Personalizada",
                    selected = settings.fontPreset == FontPreset.CUSTOM,
                    onClick = { onFontPresetChange(FontPreset.CUSTOM) }
                )
            }
            OutlinedButton(
                onClick = onImportFontClick,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, cfg.borderColor),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = "Importar fonte (.ttf / .otf)",
                    color = cfg.textPrimary,
                    fontFamily = theme.uiFont,
                    fontSize = (13 * theme.scaleFactor).sp
                )
            }
        }
    }

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Escala de leitura",
                color = cfg.textPrimary,
                fontFamily = theme.uiFont,
                fontSize = (16 * theme.scaleFactor).sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReadingScale.entries.forEach { scale ->
                    CompactPill(
                        label = scale.label,
                        selected = settings.readingScale == scale,
                        onClick = { onReadingScaleChange(scale) }
                    )
                }
            }
        }
    }

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Modo Tela Cheia",
                color = cfg.textPrimary,
                fontFamily = theme.uiFont,
                fontSize = (16 * theme.scaleFactor).sp
            )
            Switch(
                checked = settings.fullscreenMode,
                onCheckedChange = onFullscreenChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = theme.accent,
                    checkedThumbColor = Color.White
                )
            )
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
            shape = RoundedCornerShape(18.dp),
            color = cfg.surfaceColor,
            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) theme.accent else cfg.borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        color = cfg.textPrimary,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (17 * theme.scaleFactor).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        color = cfg.textSecondary,
                        fontFamily = theme.uiFont,
                        fontSize = (14 * theme.scaleFactor).sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${settings.themeColorMode.label} • ${settings.homeDisplayMode.label}",
                        color = theme.accent,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = (12 * theme.scaleFactor).sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactPill(
                        label = if (isSelected) "Ativo" else "Usar",
                        selected = isSelected,
                        onClick = { onSelectTheme(item.id) }
                    )
                    Surface(
                        onClick = onOpenOemThemeConfig,
                        shape = CircleShape,
                        color = cfg.surfaceElevatedColor,
                        border = BorderStroke(1.dp, cfg.borderColor),
                        modifier = Modifier.size(40.dp)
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

    SettingsCard {
        Text(
            text = "Mais temas em breve",
            color = cfg.textSecondary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (15 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "A arquitetura de cores, bordas e tipografia já está desacoplada para receber novos temas.",
            color = cfg.textTertiary,
            fontFamily = theme.uiFont,
            fontSize = (13 * theme.scaleFactor).sp
        )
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

    SettingsCard {
        Text(
            text = "Modo de cor",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeColorMode.entries.forEach { mode ->
                CompactPill(
                    label = mode.label,
                    selected = settings.themeColorMode == mode,
                    onClick = { onThemeColorModeChange(mode) }
                )
            }
        }
    }

    SettingsCard {
        Text(
            text = "Tela Inicial",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Escolha se deseja o painel completo ou uma visualização focada em tela cheia.",
            color = cfg.textTertiary,
            fontFamily = theme.uiFont,
            fontSize = (13 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeDisplayMode.entries.forEach { mode ->
                val isSelected = settings.homeDisplayMode == mode
                Surface(
                    onClick = { onHomeDisplayModeChange(mode) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) theme.accent.copy(alpha = 0.14f) else cfg.surfaceElevatedColor,
                    border = BorderStroke(1.dp, if (isSelected) theme.accent else cfg.borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.label,
                                color = cfg.textPrimary,
                                fontFamily = theme.uiFont,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = (15 * theme.scaleFactor).sp
                            )
                            Text(
                                text = mode.description,
                                color = cfg.textSecondary,
                                fontFamily = theme.uiFont,
                                fontSize = (12 * theme.scaleFactor).sp
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = theme.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationVehicleSection(
    settings: LauncherSettings,
    isFetchingHomeLocation: Boolean,
    isFetchingWorkLocation: Boolean,
    homeSavedFeedback: Boolean,
    workSavedFeedback: Boolean,
    onDefaultNavChange: (String) -> Unit,
    onSaveHomeAddress: (String) -> Unit,
    onSaveWorkAddress: (String) -> Unit,
    onUseCurrentLocationHome: () -> Unit,
    onUseCurrentLocationWork: () -> Unit,
    onImportVehicleClick: () -> Unit,
    onRemoveVehicleImage: () -> Unit,
    onOpenDiagnostics: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    var homeText by remember(settings.homeAddress) { mutableStateOf(settings.homeAddress) }
    var workText by remember(settings.workAddress) { mutableStateOf(settings.workAddress) }

    SettingsCard {
        Text(
            text = "App de navegação padrão",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CompactPill(
                label = "Google Maps",
                selected = settings.defaultNavPackage == LauncherSettings.MAPS_PACKAGE,
                onClick = { onDefaultNavChange(LauncherSettings.MAPS_PACKAGE) }
            )
            CompactPill(
                label = "Waze",
                selected = settings.defaultNavPackage == LauncherSettings.WAZE_PACKAGE,
                onClick = { onDefaultNavChange(LauncherSettings.WAZE_PACKAGE) }
            )
        }
    }

    SettingsCard {
        AddressEditorRow(
            title = "Endereço Casa",
            placeholder = "Ex.: Av. Paulista, 1000",
            value = homeText,
            isFetching = isFetchingHomeLocation,
            savedFeedback = homeSavedFeedback,
            onValueChange = { homeText = it },
            onSave = { onSaveHomeAddress(homeText) },
            onUseCurrentLocation = onUseCurrentLocationHome
        )
        Spacer(modifier = Modifier.height(14.dp))
        AddressEditorRow(
            title = "Endereço Trabalho",
            placeholder = "Ex.: Rua Augusta, 500",
            value = workText,
            isFetching = isFetchingWorkLocation,
            savedFeedback = workSavedFeedback,
            onValueChange = { workText = it },
            onSave = { onSaveWorkAddress(workText) },
            onUseCurrentLocation = onUseCurrentLocationWork
        )
    }

    SettingsCard {
        Text(
            text = "Imagem do Veículo (.png sem fundo)",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(cfg.surfaceElevatedColor),
                contentAlignment = Alignment.Center
            ) {
                val file = settings.vehicleImagePath?.let { File(it) }
                if (file != null && file.exists()) {
                    val context = LocalContext.current
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(file)
                            .allowHardware(false)
                            .allowRgb565(false)
                            .build(),
                        contentDescription = "Preview do veículo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(6.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.DirectionsCar,
                        contentDescription = null,
                        tint = cfg.textTertiary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onImportVehicleClick,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, cfg.borderColor),
                    modifier = Modifier.height(40.dp)
                ) {
                    Text("Trocar imagem", color = cfg.textPrimary, fontFamily = theme.uiFont)
                }
                if (settings.vehicleImagePath != null) {
                    TextButton(onClick = onRemoveVehicleImage) {
                        Text("Remover", color = Color(0xFFEF4444), fontFamily = theme.uiFont)
                    }
                }
            }
        }
    }

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.BugReport, contentDescription = null, tint = cfg.textSecondary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Diagnóstico de Notificações e Rádio",
                        color = cfg.textPrimary,
                        fontFamily = theme.uiFont,
                        fontSize = (15 * theme.scaleFactor).sp
                    )
                    Text(
                        text = "Ver extras reais de Maps, Waze, música e Rádio FM",
                        color = cfg.textTertiary,
                        fontFamily = theme.uiFont,
                        fontSize = (12 * theme.scaleFactor).sp
                    )
                }
            }
            OutlinedButton(
                onClick = onOpenDiagnostics,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, cfg.borderColor),
                modifier = Modifier.height(38.dp)
            ) {
                Text("Abrir", color = cfg.textPrimary, fontFamily = theme.uiFont)
            }
        }
    }
}

@Composable
private fun AddressEditorRow(
    title: String,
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

    Text(
        text = title,
        color = cfg.textPrimary,
        fontFamily = theme.uiFont,
        fontWeight = FontWeight.Medium,
        fontSize = (15 * theme.scaleFactor).sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = cfg.textTertiary) },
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
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (savedFeedback) green else cfg.borderColor),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (savedFeedback) green.copy(alpha = 0.14f) else Color.Transparent
            ),
            modifier = Modifier.height(48.dp)
        ) {
            Text(
                text = if (savedFeedback) "Salvo ✓" else "Salvar",
                color = if (savedFeedback) green else cfg.textPrimary,
                fontFamily = theme.uiFont
            )
        }
        OutlinedButton(
            onClick = onUseCurrentLocation,
            enabled = !isFetching,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, cfg.borderColor),
            modifier = Modifier.height(48.dp)
        ) {
            if (isFetching) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = theme.accent
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Obtendo...", color = cfg.textPrimary, fontFamily = theme.uiFont)
            } else {
                Icon(Icons.Outlined.GpsFixed, contentDescription = null, tint = theme.accent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Local atual", color = cfg.textPrimary, fontFamily = theme.uiFont)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MusicSection(
    installedApps: List<AppInfo>,
    selectedPackage: String?,
    customFallbackCoverPath: String?,
    onSelectPackage: (String?) -> Unit,
    onImportFallbackCoverClick: () -> Unit,
    onRemoveFallbackCover: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    SettingsCard {
        Text(
            text = "App tocador padrão",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Priorizado na tela principal para puxar capa, música e controles (Spotify, player nativo ou rádio).",
            color = cfg.textTertiary,
            fontFamily = theme.uiFont,
            fontSize = (13 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(14.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactPill(
                label = "Automático",
                selected = selectedPackage == null,
                onClick = { onSelectPackage(null) }
            )
            installedApps.forEach { app ->
                CompactPill(
                    label = app.label,
                    selected = selectedPackage == app.packageName,
                    onClick = { onSelectPackage(app.packageName) }
                )
            }
        }
    }

    SettingsCard {
        Text(
            text = "Capa padrão (quando a música não tem foto)",
            color = cfg.textPrimary,
            fontFamily = theme.uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * theme.scaleFactor).sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val file = customFallbackCoverPath?.let { File(it) }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                if (file != null && file.exists()) {
                    val context = LocalContext.current
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(file)
                            .allowHardware(false)
                            .allowRgb565(false)
                            .build(),
                        contentDescription = "Capa padrão personalizada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    DefaultAlbumArt(accent = theme.accent, modifier = Modifier.fillMaxSize())
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onImportFallbackCoverClick,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, cfg.borderColor),
                    modifier = Modifier.height(40.dp)
                ) {
                    Text("Escolher imagem", color = cfg.textPrimary, fontFamily = theme.uiFont)
                }
                if (customFallbackCoverPath != null) {
                    TextButton(onClick = onRemoveFallbackCover) {
                        Text("Restaurar padrão", color = Color(0xFFEF4444), fontFamily = theme.uiFont)
                    }
                }
            }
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
    PermissionRow(
        title = "Acesso a Notificações",
        subtitle = "Lê rotas do Google Maps/Waze e controla a música.",
        granted = permissions.hasNotificationAccess,
        actionLabel = "Permitir",
        onClick = onRequestNotificationAccess
    )
    PermissionRow(
        title = "Localização (GPS)",
        subtitle = "Exibe o velocímetro em tempo real.",
        granted = permissions.hasLocationPermission,
        actionLabel = "Permitir",
        onClick = onRequestLocationPermission
    )
    PermissionRow(
        title = "Launcher Padrão",
        subtitle = "Define este app como tela inicial do sistema.",
        granted = permissions.isDefaultLauncher,
        actionLabel = "Definir",
        onClick = onRequestDefaultLauncher
    )
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config
    val green = Color(0xFF10B981)

    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = cfg.textPrimary,
                    fontFamily = theme.uiFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = (16 * theme.scaleFactor).sp
                )
                Text(
                    text = subtitle,
                    color = cfg.textSecondary,
                    fontFamily = theme.uiFont,
                    fontSize = (13 * theme.scaleFactor).sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            if (granted) {
                Text(
                    text = "Permitido ✓",
                    color = green,
                    fontFamily = theme.uiFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = (14 * theme.scaleFactor).sp
                )
            } else {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(38.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                ) {
                    Text(actionLabel, fontFamily = theme.uiFont, fontSize = (13 * theme.scaleFactor).sp)
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsDialog(
    entries: List<NotificationDiagnosticEntry>,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cfg.surfaceElevatedColor,
        title = {
            Text(
                text = "Diagnóstico (${entries.size})",
                color = cfg.textPrimary,
                fontFamily = theme.uiFont
            )
        },
        text = {
            if (entries.isEmpty()) {
                Text(
                    text = "Nenhum evento capturado ainda.\nAbra o Maps/Waze, toque música ou ligue o Rádio FM com o Acesso a Notificações ativado.",
                    color = cfg.textSecondary,
                    fontFamily = theme.uiFont,
                    fontSize = 13.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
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
                                    text = "${entry.timestamp} • ${entry.packageName} (ongoing=${entry.isOngoing}, cat=${entry.category})",
                                    color = theme.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text("title: ${entry.title}", color = cfg.textPrimary, fontSize = 12.sp)
                                Text("text: ${entry.text}", color = cfg.textPrimary, fontSize = 12.sp)
                                Text("subText: ${entry.subText}", color = cfg.textSecondary, fontSize = 12.sp)
                                Text("bigText: ${entry.bigText} | icon=${entry.hasLargeIcon}", color = cfg.textSecondary, fontSize = 11.sp)
                                Text("keys: ${entry.extraKeys}", color = cfg.textTertiary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = theme.accent)
            }
        },
        dismissButton = {
            if (entries.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text("Limpar", color = Color(0xFFEF4444))
                }
            }
        }
    )
}
