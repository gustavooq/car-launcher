package com.carlauncher.minimal.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.GpsOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlauncher.minimal.data.model.AppInfo
import com.carlauncher.minimal.service.system.SystemStatus
import com.carlauncher.minimal.ui.components.OemAppIcon
import com.carlauncher.minimal.ui.components.OemBottomSheetPanel
import com.carlauncher.minimal.ui.theme.LocalLauncherTheme

@Composable
fun FavoritesPage(
    systemStatus: SystemStatus,
    useOemIcons: Boolean,
    hasMissingPermission: Boolean,
    favoriteSlots: Map<Int, String>,
    installedApps: List<AppInfo>,
    onLaunchApp: (String) -> Unit,
    onPickFavoriteSlot: (Int) -> Unit,
    onRemoveFavoriteSlot: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config
    val appsByComponent = remember(installedApps) {
        installedApps.associateBy { it.componentName }
    }
    var menuSlot by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top header bar: "21 de dezembro" left | Wi-Fi, BT, GPS + Settings pill right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = systemStatus.dateShort,
                color = cfg.textPrimary,
                fontFamily = theme.uiFont,
                fontWeight = FontWeight.Medium,
                fontSize = (22 * theme.scaleFactor).sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = if (systemStatus.isWifiConnected) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                    contentDescription = "Wi-Fi",
                    tint = if (systemStatus.isWifiConnected) cfg.textPrimary else cfg.textTertiary,
                    modifier = Modifier.size(22.dp)
                )

                if (systemStatus.isBluetoothEnabled != null) {
                    Icon(
                        imageVector = Icons.Outlined.Bluetooth,
                        contentDescription = "Bluetooth",
                        tint = if (systemStatus.isBluetoothEnabled) cfg.textPrimary else cfg.textTertiary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Icon(
                    imageVector = if (systemStatus.isGpsEnabled) Icons.Outlined.GpsFixed else Icons.Outlined.GpsOff,
                    contentDescription = "GPS",
                    tint = if (systemStatus.isGpsEnabled) cfg.textPrimary else cfg.textTertiary,
                    modifier = Modifier.size(22.dp)
                )

                Box {
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(24.dp),
                        color = cfg.surfaceColor,
                        border = BorderStroke(1.dp, cfg.borderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = null,
                                tint = cfg.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Configurações",
                                color = cfg.textPrimary,
                                fontFamily = theme.uiFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = (15 * theme.scaleFactor).sp
                            )
                        }
                    }

                    if (hasMissingPermission) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-2).dp, y = 2.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                        )
                    }
                }
            }
        }

        // Spacious 4x2 grid: 7 favorites + fixed 8th tile "Gaveta de Apps"
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            for (row in 0 until 2) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    for (col in 0 until 4) {
                        val slot = row * 4 + col
                        if (slot == 7) {
                            DrawerFixedTile(
                                onClick = onOpenDrawer,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        } else {
                            val app = favoriteSlots[slot]?.let { appsByComponent[it] }
                            FavoriteSlotTile(
                                app = app,
                                useOemIcons = useOemIcons,
                                onClick = {
                                    if (app != null) onLaunchApp(app.componentName)
                                    else onPickFavoriteSlot(slot)
                                },
                                onLongClick = {
                                    if (app != null) menuSlot = slot
                                    else onPickFavoriteSlot(slot)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }

    val selectedSlot = menuSlot
    if (selectedSlot != null) {
        val currentApp = favoriteSlots[selectedSlot]?.let { appsByComponent[it] }
        OemBottomSheetPanel(
            title = currentApp?.label ?: "Atalho",
            onDismiss = { menuSlot = null },
            footer = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = {
                            menuSlot = null
                            onRemoveFavoriteSlot(selectedSlot)
                        }
                    ) {
                        Text("Remover", color = Color(0xFFEF4444), fontFamily = theme.uiFont)
                    }
                    Surface(
                        onClick = {
                            menuSlot = null
                            onPickFavoriteSlot(selectedSlot)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = theme.accent
                    ) {
                        Text(
                            text = "Trocar app",
                            color = Color.White,
                            fontFamily = theme.uiFont,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        ) {
            Text(
                text = "Escolha se deseja substituir este atalho ou remover da tela de favoritos.",
                color = cfg.textSecondary,
                fontFamily = theme.uiFont,
                fontSize = (15 * theme.scaleFactor).sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoriteSlotTile(
    app: AppInfo?,
    useOemIcons: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config
    val shape = RoundedCornerShape(cfg.cardCornerRadius)

    if (app == null) {
        val dashColor = cfg.borderColor
        Box(
            modifier = modifier
                .clip(shape)
                .drawBehind {
                    drawRoundRect(
                        color = dashColor,
                        cornerRadius = CornerRadius(cfg.cardCornerRadius.toPx(), cfg.cardCornerRadius.toPx()),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    )
                }
                .combinedClickable(onClick = onClick, onLongClick = onLongClick),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Adicionar",
                    tint = cfg.textTertiary,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Adicionar",
                    color = cfg.textTertiary,
                    fontFamily = theme.uiFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = (16 * theme.scaleFactor).sp
                )
            }
        }
    } else {
        Surface(
            modifier = modifier
                .clip(shape)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick),
            shape = shape,
            color = cfg.surfaceColor,
            border = BorderStroke(cfg.cardBorderWidth, cfg.borderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                OemAppIcon(
                    app = app,
                    useOemIcons = useOemIcons,
                    size = 64.dp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = app.label,
                    color = cfg.textPrimary,
                    fontFamily = theme.uiFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = (16 * theme.scaleFactor).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun DrawerFixedTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(cfg.cardCornerRadius),
        color = cfg.surfaceColor,
        border = BorderStroke(cfg.cardBorderWidth, cfg.borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Apps,
                contentDescription = "Gaveta de Apps",
                tint = cfg.textSecondary,
                modifier = Modifier.size(58.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Gaveta de Apps",
                color = cfg.textPrimary,
                fontFamily = theme.uiFont,
                fontWeight = FontWeight.Medium,
                fontSize = (16 * theme.scaleFactor).sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
