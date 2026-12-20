package com.carlauncher.minimal

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.carlauncher.minimal.data.model.ThemeColorMode
import com.carlauncher.minimal.ui.components.OemToastBanner
import com.carlauncher.minimal.ui.drawer.AppDrawerScreen
import com.carlauncher.minimal.ui.home.HomePagerScreen
import com.carlauncher.minimal.ui.onboarding.OnboardingScreen
import com.carlauncher.minimal.ui.settings.SettingsScreen
import com.carlauncher.minimal.ui.theme.CarLauncherTheme
import com.carlauncher.minimal.ui.welcome.WelcomeSplashOverlay
import com.carlauncher.minimal.viewmodel.LauncherViewModel
import com.carlauncher.minimal.viewmodel.SettingsTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow

private sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data class Drawer(val selectingSlot: Int? = null) : ScreenRoute
    data class Settings(val initialTab: SettingsTab = SettingsTab.PANEL) : ScreenRoute
}

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private val homePressedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private var currentFullscreen = true
    private var currentIsDark = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applySystemBars(fullscreen = true, isDark = true)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val navigationState by viewModel.navigationState.collectAsStateWithLifecycle()
            val mediaState by viewModel.mediaState.collectAsStateWithLifecycle()
            val systemStatus by viewModel.systemStatus.collectAsStateWithLifecycle()
            val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
            val permissions by viewModel.permissions.collectAsStateWithLifecycle()
            val hasDndAccess by viewModel.hasDndAccess.collectAsStateWithLifecycle()
            val diagnosticLogs by viewModel.diagnosticLogs.collectAsStateWithLifecycle()
            val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
            val isFetchingHomeLocation by viewModel.isFetchingHomeLocation.collectAsStateWithLifecycle()
            val isFetchingWorkLocation by viewModel.isFetchingWorkLocation.collectAsStateWithLifecycle()
            val homeSavedFeedback by viewModel.homeSavedFeedback.collectAsStateWithLifecycle()
            val workSavedFeedback by viewModel.workSavedFeedback.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeColorMode) {
                ThemeColorMode.DARK -> true
                ThemeColorMode.LIGHT -> false
                ThemeColorMode.AUTO -> systemDark
            }

            LaunchedEffect(settings.fullscreenMode, isDark) {
                currentFullscreen = settings.fullscreenMode
                currentIsDark = isDark
                applySystemBars(fullscreen = settings.fullscreenMode, isDark = isDark)
            }

            // Auto-dismiss OEM toast banner after 2.6s
            LaunchedEffect(toastMessage) {
                if (toastMessage != null) {
                    delay(2600L)
                    viewModel.clearToast()
                }
            }

            // Cold-start Welcome splash (shown once per process launch)
            var splashDismissed by remember { mutableStateOf(false) }

            val locationLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                viewModel.refreshPermissions()
                viewModel.onResume()
            }

            val requestLocation = {
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }

            val resolvedAccent = remember(
                settings.useAlbumAccentColor,
                settings.fixedAccentColorHex,
                mediaState.isActive,
                mediaState.accentColor
            ) {
                val dynamicInt = if (settings.useAlbumAccentColor && mediaState.isActive) {
                    mediaState.accentColor
                } else {
                    null
                }
                if (dynamicInt != null) Color(dynamicInt) else Color(settings.fixedAccentColorHex)
            }

            val idleMusicApp = remember(
                settings.lastMediaPackage,
                settings.defaultMusicPackage,
                installedApps
            ) {
                val pkg = settings.defaultMusicPackage ?: settings.lastMediaPackage ?: return@remember null
                installedApps.firstOrNull { it.packageName == pkg }
            }

            var currentRoute by remember { mutableStateOf<ScreenRoute>(ScreenRoute.Home) }
            val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
            var homeResetCounter by remember { mutableIntStateOf(0) }

            LaunchedEffect(Unit) {
                homePressedEvents.collect {
                    currentRoute = ScreenRoute.Home
                    homeResetCounter++
                }
            }

            LaunchedEffect(homeResetCounter) {
                if (homeResetCounter > 0 && pagerState.currentPage != 0) {
                    pagerState.animateScrollToPage(0)
                }
            }

            CarLauncherTheme(
                themeId = settings.themeId,
                colorMode = settings.themeColorMode,
                accentColor = resolvedAccent,
                fontPreset = settings.fontPreset,
                customFontPath = settings.customFontPath,
                readingScale = settings.readingScale
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!settings.onboardingCompleted) {
                        OnboardingScreen(
                            permissions = permissions,
                            onRequestNotificationAccess = viewModel::openNotificationListenerSettings,
                            onRequestLocationPermission = requestLocation,
                            onRequestDefaultLauncher = viewModel::openHomeSettings,
                            onFinish = {
                                splashDismissed = true
                                viewModel.completeOnboarding()
                            }
                        )
                    } else {
                        AnimatedContent(
                            targetState = currentRoute,
                            transitionSpec = {
                                if (targetState == ScreenRoute.Home) {
                                    (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 12 }) togetherWith
                                        (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 12 })
                                } else {
                                    (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 }) togetherWith
                                        (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 12 })
                                }
                            },
                            label = "screen_transition"
                        ) { route ->
                            when (route) {
                                ScreenRoute.Home -> HomePagerScreen(
                                    pagerState = pagerState,
                                    settings = settings,
                                    navigationState = navigationState,
                                    mediaState = mediaState,
                                    idleMusicApp = idleMusicApp,
                                    systemStatus = systemStatus,
                                    hasMissingPermission = permissions.hasAnyMissing,
                                    installedApps = installedApps,
                                    onOpenActiveNav = viewModel::openActiveNavApp,
                                    onHomeClick = {
                                        viewModel.navigateHome(
                                            onMissingAddress = {
                                                currentRoute = ScreenRoute.Settings(SettingsTab.VEHICLE)
                                            }
                                        )
                                    },
                                    onWorkClick = {
                                        viewModel.navigateWork(
                                            onMissingAddress = {
                                                currentRoute = ScreenRoute.Settings(SettingsTab.VEHICLE)
                                            }
                                        )
                                    },
                                    onOpenMapClick = viewModel::openDefaultMap,
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onPrevious = viewModel::skipToPrevious,
                                    onNext = viewModel::skipToNext,
                                    onOpenMusicApp = viewModel::openCurrentMusicApp,
                                    onPlayIdleApp = viewModel::playIdleMusicApp,
                                    onLaunchApp = viewModel::launchApp,
                                    onPickFavoriteSlot = { slot ->
                                        currentRoute = ScreenRoute.Drawer(selectingSlot = slot)
                                    },
                                    onRemoveFavoriteSlot = { slot ->
                                        viewModel.setFavoriteSlot(slot, null)
                                    },
                                    onOpenDrawer = {
                                        currentRoute = ScreenRoute.Drawer(selectingSlot = null)
                                    },
                                    onOpenSettings = {
                                        currentRoute = ScreenRoute.Settings(SettingsTab.PANEL)
                                    }
                                )

                                is ScreenRoute.Drawer -> AppDrawerScreen(
                                    allApps = installedApps,
                                    hiddenApps = settings.hiddenApps,
                                    customOrder = settings.drawerCustomOrder,
                                    iconSize = settings.drawerIconSize,
                                    useOemIcons = settings.useOemIcons,
                                    isSelectionMode = route.selectingSlot != null,
                                    onSelectApp = { app ->
                                        val slot = route.selectingSlot
                                        if (slot != null) {
                                            viewModel.setFavoriteSlot(slot, app.componentName)
                                            currentRoute = ScreenRoute.Home
                                        } else {
                                            viewModel.launchApp(app.componentName)
                                        }
                                    },
                                    onSaveHiddenApps = viewModel::setHiddenApps,
                                    onSaveCustomOrder = viewModel::setDrawerCustomOrder,
                                    onResetOrder = viewModel::resetDrawerOrder,
                                    onIconSizeChange = viewModel::setDrawerIconSize,
                                    onBack = { currentRoute = ScreenRoute.Home }
                                )

                                is ScreenRoute.Settings -> SettingsScreen(
                                    initialTab = route.initialTab,
                                    settings = settings,
                                    permissions = permissions,
                                    installedApps = installedApps,
                                    diagnosticLogs = diagnosticLogs,
                                    hasDndAccess = hasDndAccess,
                                    isFetchingHomeLocation = isFetchingHomeLocation,
                                    isFetchingWorkLocation = isFetchingWorkLocation,
                                    homeSavedFeedback = homeSavedFeedback,
                                    workSavedFeedback = workSavedFeedback,
                                    onBack = { currentRoute = ScreenRoute.Home },
                                    onUseAlbumAccentChange = viewModel::setUseAlbumAccentColor,
                                    onFixedAccentChange = viewModel::setFixedAccentColorHex,
                                    onUseOemIconsChange = viewModel::setUseOemIcons,
                                    onFontPresetChange = viewModel::setFontPreset,
                                    onImportFont = viewModel::importCustomFont,
                                    onReadingScaleChange = viewModel::setReadingScale,
                                    onSwapHomeSidesChange = viewModel::setSwapHomeSides,
                                    onPrimaryCardSlotChange = viewModel::setPrimaryCardSlot,
                                    onSecondaryTopSlotChange = viewModel::setSecondaryTopSlot,
                                    onSecondaryBottomSlotChange = viewModel::setSecondaryBottomSlot,
                                    onClockFormatChange = viewModel::setClockFormat,
                                    onClockAlignmentChange = viewModel::setClockAlignment,
                                    onClockSizeChange = viewModel::setClockSize,
                                    onThemeChange = viewModel::setThemeId,
                                    onThemeColorModeChange = viewModel::setThemeColorMode,
                                    onHomeDisplayModeChange = viewModel::setHomeDisplayMode,
                                    onFullscreenChange = viewModel::setFullscreenMode,
                                    onDefaultNavChange = viewModel::setDefaultNavPackage,
                                    onSaveHomeAddress = viewModel::saveHomeAddress,
                                    onSaveWorkAddress = viewModel::saveWorkAddress,
                                    onUseCurrentLocationHome = viewModel::useCurrentLocationForHome,
                                    onUseCurrentLocationWork = viewModel::useCurrentLocationForWork,
                                    onImportVehicleImage = viewModel::importVehicleImage,
                                    onRemoveVehicleImage = viewModel::removeVehicleImage,
                                    onRestoreDefaultVehicleImage = viewModel::restoreDefaultVehicleImage,
                                    onWelcomeEnabledChange = viewModel::setWelcomeEnabled,
                                    onVehicleNameChange = viewModel::setVehicleName,
                                    onImportBrandLogo = viewModel::importBrandLogo,
                                    onRemoveBrandLogo = viewModel::removeBrandLogo,
                                    onDrivingModeBlockPopupsChange = viewModel::setDrivingModeBlockPopups,
                                    onOpenMapsNotificationSettings = viewModel::openMapsNotificationSettings,
                                    onDefaultMusicChange = viewModel::setDefaultMusicPackage,
                                    onImportFallbackCover = viewModel::importFallbackCover,
                                    onRemoveFallbackCover = viewModel::removeFallbackCover,
                                    onRequestNotificationAccess = viewModel::openNotificationListenerSettings,
                                    onRequestLocationPermission = requestLocation,
                                    onRequestDefaultLauncher = viewModel::openHomeSettings,
                                    onSendBugReportEmail = viewModel::sendBugReportEmail,
                                    onClearDiagnostics = viewModel::clearDiagnosticLogs
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = settings.welcomeEnabled && !splashDismissed,
                            enter = fadeIn(tween(150)),
                            exit = fadeOut(tween(420))
                        ) {
                            WelcomeSplashOverlay(
                                vehicleName = settings.vehicleName,
                                vehicleImagePath = settings.vehicleImagePath,
                                hideDefaultVehicleImage = settings.hideDefaultVehicleImage,
                                brandLogoPath = settings.vehicleBrandLogoPath,
                                onFinished = { splashDismissed = true }
                            )
                        }
                    }

                    // Global OEM Toast banner at top center
                    OemToastBanner(message = toastMessage)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME) || intent.action == Intent.ACTION_MAIN) {
            homePressedEvents.tryEmit(Unit)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
        applySystemBars(currentFullscreen, currentIsDark)
    }

    override fun onPause() {
        viewModel.onPause()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applySystemBars(currentFullscreen, currentIsDark)
        }
    }

    private fun applySystemBars(fullscreen: Boolean, isDark: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
        if (fullscreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
