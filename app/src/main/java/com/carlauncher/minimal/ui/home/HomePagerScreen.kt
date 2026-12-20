package com.carlauncher.minimal.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.carlauncher.minimal.data.model.AppInfo
import com.carlauncher.minimal.data.model.LauncherSettings
import com.carlauncher.minimal.data.model.MediaState
import com.carlauncher.minimal.data.model.NavigationState
import com.carlauncher.minimal.service.system.SystemStatus
import com.carlauncher.minimal.ui.theme.LocalLauncherTheme
import kotlinx.coroutines.launch

@Composable
fun HomePagerScreen(
    pagerState: PagerState,
    settings: LauncherSettings,
    navigationState: NavigationState,
    mediaState: MediaState,
    idleMusicApp: AppInfo?,
    systemStatus: SystemStatus,
    hasMissingPermission: Boolean,
    installedApps: List<AppInfo>,
    onOpenActiveNav: () -> Unit,
    onHomeClick: () -> Unit,
    onWorkClick: () -> Unit,
    onOpenMapClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenMusicApp: () -> Unit,
    onPlayIdleApp: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onPickFavoriteSlot: (Int) -> Unit,
    onRemoveFavoriteSlot: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config
    val scope = rememberCoroutineScope()

    BackHandler {
        if (pagerState.currentPage != 0) {
            scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cfg.backgroundColor)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> DashboardPage(
                    settings = settings,
                    navigationState = navigationState,
                    mediaState = mediaState,
                    idleMusicApp = idleMusicApp,
                    systemStatus = systemStatus,
                    onOpenActiveNav = onOpenActiveNav,
                    onHomeClick = onHomeClick,
                    onWorkClick = onWorkClick,
                    onOpenMapClick = onOpenMapClick,
                    onTogglePlayPause = onTogglePlayPause,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onOpenMusicApp = onOpenMusicApp,
                    onPlayIdleApp = onPlayIdleApp
                )
                else -> FavoritesPage(
                    systemStatus = systemStatus,
                    useOemIcons = settings.useOemIcons,
                    hasMissingPermission = hasMissingPermission,
                    favoriteSlots = settings.favoriteApps,
                    installedApps = installedApps,
                    onLaunchApp = onLaunchApp,
                    onPickFavoriteSlot = onPickFavoriteSlot,
                    onRemoveFavoriteSlot = onRemoveFavoriteSlot,
                    onOpenDrawer = onOpenDrawer,
                    onOpenSettings = onOpenSettings
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp, top = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(2) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .size(if (active) 9.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) cfg.textPrimary else cfg.textTertiary.copy(alpha = 0.5f)
                        )
                )
            }
        }
    }
}
