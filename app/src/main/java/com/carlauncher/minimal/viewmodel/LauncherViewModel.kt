package com.carlauncher.minimal.viewmodel

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.carlauncher.minimal.data.apps.InstalledAppsRepository
import com.carlauncher.minimal.data.model.AppInfo
import com.carlauncher.minimal.data.model.ClockAlignment
import com.carlauncher.minimal.data.model.ClockFormat
import com.carlauncher.minimal.data.model.ClockSize
import com.carlauncher.minimal.data.model.DrawerIconSize
import com.carlauncher.minimal.data.model.FontPreset
import com.carlauncher.minimal.data.model.HomeDisplayMode
import com.carlauncher.minimal.data.model.LauncherSettings
import com.carlauncher.minimal.data.model.MediaState
import com.carlauncher.minimal.data.model.NavigationState
import com.carlauncher.minimal.data.model.NotificationDiagnosticEntry
import com.carlauncher.minimal.data.model.PrimaryCardSlot
import com.carlauncher.minimal.data.model.ReadingScale
import com.carlauncher.minimal.data.model.SecondaryBottomSlot
import com.carlauncher.minimal.data.model.SecondaryTopSlot
import com.carlauncher.minimal.data.model.ThemeColorMode
import com.carlauncher.minimal.data.preferences.SettingsRepository
import com.carlauncher.minimal.data.storage.InternalFileStorage
import com.carlauncher.minimal.service.NotificationBridge
import com.carlauncher.minimal.service.location.SpeedometerTracker
import com.carlauncher.minimal.service.media.MediaSessionController
import com.carlauncher.minimal.service.system.DrivingModeController
import com.carlauncher.minimal.service.system.SystemStatus
import com.carlauncher.minimal.service.system.SystemStatusMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class PermissionsStatus(
    val hasNotificationAccess: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val isDefaultLauncher: Boolean = false
) {
    val hasAnyMissing: Boolean
        get() = !hasNotificationAccess || !hasLocationPermission || !isDefaultLauncher
}

enum class SettingsTab(val label: String) {
    PANEL("Painel"),
    APPEARANCE("Aparência"),
    VEHICLE("Veículo"),
    THEMES("Temas"),
    INFO("Informações"),
    PERMISSIONS("Permissões")
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val settingsRepo = SettingsRepository(context)
    private val appsRepo = InstalledAppsRepository(context)
    private val fileStorage = InternalFileStorage(context)
    private val speedometer = SpeedometerTracker(context)
    private val systemMonitor = SystemStatusMonitor(context)
    private val drivingMode = DrivingModeController(context)
    private val mediaController = MediaSessionController(
        context = context,
        preferredPackageProvider = { settings.value.defaultMusicPackage },
        onActivePackageChanged = { pkg ->
            viewModelScope.launch {
                settingsRepo.setLastMediaPackage(pkg)
            }
        }
    )

    val settings: StateFlow<LauncherSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LauncherSettings()
    )

    val installedApps: StateFlow<List<AppInfo>> = appsRepo.observeInstalledApps().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    // 3-layer media state: 1) MediaSession, 2) Notification fallback, 3) Head-unit FM/native broadcast
    val mediaState: StateFlow<MediaState> = combine(
        mediaController.sessionMediaState,
        NotificationBridge.notificationMedia,
        mediaController.radioMediaState
    ) { session, notifFallback, radio ->
        when {
            session.isActive && session.isPlaying -> session
            notifFallback != null && notifFallback.isPlaying -> MediaState(
                isActive = true,
                isPlaying = true,
                title = notifFallback.title,
                artist = notifFallback.artist,
                albumArt = notifFallback.albumArt,
                packageName = notifFallback.packageName,
                isFromNotificationFallback = true
            )
            radio != null && radio.isPlaying -> radio
            session.isActive -> session
            notifFallback != null -> MediaState(
                isActive = true,
                isPlaying = notifFallback.isPlaying,
                title = notifFallback.title,
                artist = notifFallback.artist,
                albumArt = notifFallback.albumArt,
                packageName = notifFallback.packageName,
                isFromNotificationFallback = true
            )
            radio != null && radio.isActive -> radio
            else -> MediaState()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MediaState()
    )

    val systemStatus: StateFlow<SystemStatus> = systemMonitor.status
    val diagnosticLogs: StateFlow<List<NotificationDiagnosticEntry>> = NotificationBridge.diagnosticLogs

    val navigationState: StateFlow<NavigationState> = combine(
        NotificationBridge.activeNavigation,
        speedometer.telemetry
    ) { activeNav, telemetry ->
        activeNav ?: NavigationState.Idle(
            speedKmh = telemetry.speedKmh,
            hasGpsSignal = telemetry.hasGpsSignal,
            showVehicleImage = telemetry.showVehicleImage,
            isGpsLostWhileMoving = telemetry.isGpsLostWhileMoving
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = NavigationState.Idle()
    )

    private val _permissions = MutableStateFlow(PermissionsStatus())
    val permissions: StateFlow<PermissionsStatus> = _permissions.asStateFlow()

    private val _hasDndAccess = MutableStateFlow(drivingMode.hasPolicyAccess())
    val hasDndAccess: StateFlow<Boolean> = _hasDndAccess.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isFetchingHomeLocation = MutableStateFlow(false)
    val isFetchingHomeLocation: StateFlow<Boolean> = _isFetchingHomeLocation.asStateFlow()

    private val _isFetchingWorkLocation = MutableStateFlow(false)
    val isFetchingWorkLocation: StateFlow<Boolean> = _isFetchingWorkLocation.asStateFlow()

    private val _homeSavedFeedback = MutableStateFlow(false)
    val homeSavedFeedback: StateFlow<Boolean> = _homeSavedFeedback.asStateFlow()

    private val _workSavedFeedback = MutableStateFlow(false)
    val workSavedFeedback: StateFlow<Boolean> = _workSavedFeedback.asStateFlow()

    init {
        refreshPermissions()
        viewModelScope.launch {
            settings.collect { s ->
                NotificationBridge.preferredMusicPackage = s.defaultMusicPackage
            }
        }
    }

    fun onResume() {
        refreshPermissions()
        speedometer.start()
        systemMonitor.start()
        mediaController.start()
        mediaController.refreshSessions()
        if (settings.value.drivingModeBlockPopups) {
            drivingMode.applyDrivingMode(true)
        }
    }

    fun onPause() {
        drivingMode.restore()
        speedometer.stop()
        systemMonitor.stop()
        mediaController.stop()
    }

    override fun onCleared() {
        speedometer.stop()
        systemMonitor.stop()
        mediaController.release()
        super.onCleared()
    }

    fun refreshPermissions() {
        _permissions.value = PermissionsStatus(
            hasNotificationAccess = NotificationBridge.hasNotificationAccess(context),
            hasLocationPermission = SpeedometerTracker.hasLocationPermission(context),
            isDefaultLauncher = checkIsDefaultLauncher()
        )
        _hasDndAccess.value = drivingMode.hasPolicyAccess()
    }

    private fun checkIsDefaultLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = context.packageManager.resolveActivity(
            intent,
            PackageManager.MATCH_DEFAULT_ONLY
        )
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(message: String) {
        _toastMessage.value = message
    }

    // Navigation actions
    fun openActiveNavApp() {
        val active = navigationState.value as? NavigationState.Active ?: return
        appsRepo.launchPackage(active.sourcePackage)
    }

    fun openDefaultMap() {
        val pkg = settings.value.defaultNavPackage
        if (!appsRepo.launchPackage(pkg)) {
            showToast("App de mapa não instalado")
        }
    }

    fun navigateHome(onMissingAddress: () -> Unit) {
        val s = settings.value
        if (!s.hasHomeDestination) {
            onMissingAddress()
            return
        }
        appsRepo.launchNavigation(s.defaultNavPackage, s.homeAddress, s.homeLat, s.homeLng)
    }

    fun navigateWork(onMissingAddress: () -> Unit) {
        val s = settings.value
        if (!s.hasWorkDestination) {
            onMissingAddress()
            return
        }
        appsRepo.launchNavigation(s.defaultNavPackage, s.workAddress, s.workLat, s.workLng)
    }

    // Media actions
    fun togglePlayPause() = mediaController.togglePlayPause(NotificationBridge.notificationMedia.value)
    fun skipToNext() = mediaController.skipToNext(NotificationBridge.notificationMedia.value)
    fun skipToPrevious() = mediaController.skipToPrevious(NotificationBridge.notificationMedia.value)

    fun openCurrentMusicApp() {
        val fallback = NotificationBridge.notificationMedia.value
        if (mediaState.value.isFromNotificationFallback && fallback?.contentIntent != null) {
            if (runCatching { fallback.contentIntent.send() }.isSuccess) return
        }
        val pkg = mediaState.value.packageName
            ?: settings.value.lastMediaPackage
            ?: settings.value.defaultMusicPackage
            ?: return
        appsRepo.launchPackage(pkg)
    }

    fun playIdleMusicApp(packageName: String) {
        mediaController.playIdleApp(packageName) { pkg ->
            if (!appsRepo.launchPackage(pkg)) {
                showToast("Não foi possível abrir o app de música")
            }
        }
    }

    // Apps actions
    fun launchApp(componentName: String) {
        if (!appsRepo.launchComponent(componentName)) {
            showToast("Não foi possível abrir o aplicativo")
        }
    }

    fun setFavoriteSlot(slot: Int, componentName: String?) {
        viewModelScope.launch { settingsRepo.setFavoriteSlot(slot, componentName) }
    }

    fun setHiddenApps(hidden: Set<String>) {
        viewModelScope.launch { settingsRepo.setHiddenApps(hidden) }
    }

    fun setDrawerCustomOrder(order: List<String>) {
        viewModelScope.launch { settingsRepo.setDrawerCustomOrder(order) }
    }

    fun resetDrawerOrder() {
        viewModelScope.launch {
            settingsRepo.setDrawerCustomOrder(emptyList())
            showToast("Ordem alfabética restaurada")
        }
    }

    fun setDrawerIconSize(size: DrawerIconSize) {
        viewModelScope.launch { settingsRepo.setDrawerIconSize(size) }
    }

    // Appearance & Theme actions
    fun setUseAlbumAccentColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setUseAlbumAccentColor(enabled) }
    }

    fun setFixedAccentColorHex(colorHex: Long) {
        viewModelScope.launch { settingsRepo.setFixedAccentColorHex(colorHex) }
    }

    fun setFontPreset(preset: FontPreset) {
        viewModelScope.launch { settingsRepo.setFontPreset(preset) }
    }

    fun importCustomFont(uri: Uri) {
        viewModelScope.launch {
            val path = fileStorage.importCustomFont(uri)
            if (path != null) {
                settingsRepo.setCustomFontPath(path)
                showToast("Fonte importada com sucesso")
            } else {
                showToast("Arquivo de fonte inválido (.ttf / .otf)")
            }
        }
    }

    fun setReadingScale(scale: ReadingScale) {
        viewModelScope.launch { settingsRepo.setReadingScale(scale) }
    }

    fun setThemeId(themeId: String) {
        viewModelScope.launch { settingsRepo.setThemeId(themeId) }
    }

    fun setThemeColorMode(mode: ThemeColorMode) {
        viewModelScope.launch { settingsRepo.setThemeColorMode(mode) }
    }

    fun setHomeDisplayMode(mode: HomeDisplayMode) {
        viewModelScope.launch { settingsRepo.setHomeDisplayMode(mode) }
    }

    fun setSwapHomeSides(swap: Boolean) {
        viewModelScope.launch { settingsRepo.setSwapHomeSides(swap) }
    }

    fun setPrimaryCardSlot(slot: PrimaryCardSlot) {
        viewModelScope.launch { settingsRepo.setPrimaryCardSlot(slot) }
    }

    fun setUseOemIcons(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setUseOemIcons(enabled) }
    }

    fun setWelcomeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setWelcomeEnabled(enabled) }
    }

    fun setVehicleName(name: String) {
        viewModelScope.launch {
            settingsRepo.setVehicleName(name)
            showToast("Nome do veículo salvo ✓")
        }
    }

    fun importBrandLogo(uri: Uri) {
        viewModelScope.launch {
            val path = fileStorage.importBrandLogoImage(uri)
            if (path != null) {
                settingsRepo.setVehicleBrandLogoPath(path)
                showToast("Logo da marca salvo ✓")
            } else {
                showToast("Não foi possível importar o logo")
            }
        }
    }

    fun removeBrandLogo() {
        viewModelScope.launch {
            fileStorage.removeBrandLogoImage()
            settingsRepo.setVehicleBrandLogoPath(null)
            showToast("Logo removido")
        }
    }

    fun setDrivingModeBlockPopups(enabled: Boolean) {
        if (enabled && !drivingMode.hasPolicyAccess()) {
            showToast("Autorize 'Não Perturbe' para bloquear pop-ups")
            drivingMode.openPolicyAccessSettings()
            return
        }
        viewModelScope.launch { settingsRepo.setDrivingModeBlockPopups(enabled) }
        drivingMode.applyDrivingMode(enabled)
        showToast(if (enabled) "Modo Direção ativado ✓" else "Modo Direção desativado")
    }

    fun openMapsNotificationSettings() {
        drivingMode.openGoogleMapsNotificationSettings()
    }

    fun sendBugReportEmail() {
        val body = buildString {
            appendLine("Olá! Gostaria de reportar um bug ou sugerir uma melhoria no Car Launcher:")
            appendLine()
            appendLine("[Descreva aqui o que aconteceu ou sua sugestão]")
            appendLine()
            appendLine("---")
            appendLine("Versão do app: 1.1.0")
            appendLine("Aparelho: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        }
        val mailtoIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:suporteprontobot@gmail.com")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("suporteprontobot@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Feedback / Bug — Car Launcher v1.1.0")
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(mailtoIntent) }.isFailure) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(Intent.EXTRA_EMAIL, arrayOf("suporteprontobot@gmail.com"))
                putExtra(Intent.EXTRA_SUBJECT, "Feedback / Bug — Car Launcher v1.1.0")
                putExtra(Intent.EXTRA_TEXT, body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(fallback) }.isFailure) {
                showToast("Nenhum app de e-mail encontrado. Envie para suporteprontobot@gmail.com")
            }
        }
    }

    fun setSecondaryTopSlot(slot: SecondaryTopSlot) {
        viewModelScope.launch { settingsRepo.setSecondaryTopSlot(slot) }
    }

    fun setSecondaryBottomSlot(slot: SecondaryBottomSlot) {
        viewModelScope.launch { settingsRepo.setSecondaryBottomSlot(slot) }
    }

    fun setClockFormat(format: ClockFormat) {
        viewModelScope.launch { settingsRepo.setClockFormat(format) }
    }

    fun setClockAlignment(alignment: ClockAlignment) {
        viewModelScope.launch { settingsRepo.setClockAlignment(alignment) }
    }

    fun setClockSize(size: ClockSize) {
        viewModelScope.launch { settingsRepo.setClockSize(size) }
    }

    fun setFullscreenMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setFullscreenMode(enabled) }
    }

    // Navigation & Vehicle actions
    fun setDefaultNavPackage(packageName: String) {
        viewModelScope.launch { settingsRepo.setDefaultNavPackage(packageName) }
    }

    fun saveHomeAddress(address: String) {
        viewModelScope.launch {
            settingsRepo.setHomeDestination(address, null, null)
            showToast("Endereço de Casa salvo ✓")
            _homeSavedFeedback.value = true
            delay(2000L)
            _homeSavedFeedback.value = false
        }
    }

    fun saveWorkAddress(address: String) {
        viewModelScope.launch {
            settingsRepo.setWorkDestination(address, null, null)
            showToast("Endereço de Trabalho salvo ✓")
            _workSavedFeedback.value = true
            delay(2000L)
            _workSavedFeedback.value = false
        }
    }

    fun useCurrentLocationForHome() {
        if (!SpeedometerTracker.hasLocationPermission(context)) {
            showToast("Conceda a permissão de Localização (GPS) primeiro")
            return
        }
        if (!speedometer.isAnyLocationProviderEnabled()) {
            showToast("Ative o GPS da multimídia para obter o local atual")
            return
        }
        if (_isFetchingHomeLocation.value) return
        viewModelScope.launch {
            _isFetchingHomeLocation.value = true
            val loc = speedometer.fetchFreshLocation()
            _isFetchingHomeLocation.value = false
            if (loc == null) {
                showToast("Não foi possível obter o sinal GPS agora")
            } else {
                val label = String.format(Locale.US, "%.5f, %.5f", loc.latitude, loc.longitude)
                settingsRepo.setHomeDestination(label, loc.latitude, loc.longitude)
                showToast("Localização atual salva em Casa ✓")
                _homeSavedFeedback.value = true
                delay(2000L)
                _homeSavedFeedback.value = false
            }
        }
    }

    fun useCurrentLocationForWork() {
        if (!SpeedometerTracker.hasLocationPermission(context)) {
            showToast("Conceda a permissão de Localização (GPS) primeiro")
            return
        }
        if (!speedometer.isAnyLocationProviderEnabled()) {
            showToast("Ative o GPS da multimídia para obter o local atual")
            return
        }
        if (_isFetchingWorkLocation.value) return
        viewModelScope.launch {
            _isFetchingWorkLocation.value = true
            val loc = speedometer.fetchFreshLocation()
            _isFetchingWorkLocation.value = false
            if (loc == null) {
                showToast("Não foi possível obter o sinal GPS agora")
            } else {
                val label = String.format(Locale.US, "%.5f, %.5f", loc.latitude, loc.longitude)
                settingsRepo.setWorkDestination(label, loc.latitude, loc.longitude)
                showToast("Localização atual salva em Trabalho ✓")
                _workSavedFeedback.value = true
                delay(2000L)
                _workSavedFeedback.value = false
            }
        }
    }

    fun importVehicleImage(uri: Uri) {
        viewModelScope.launch {
            val path = fileStorage.importVehicleImage(uri)
            if (path != null) {
                settingsRepo.setVehicleImagePath(path)
                settingsRepo.setHideDefaultVehicleImage(false)
                showToast("Imagem do veículo atualizada ✓")
            } else {
                showToast("Não foi possível importar a imagem")
            }
        }
    }

    fun removeVehicleImage() {
        viewModelScope.launch {
            fileStorage.removeVehicleImage()
            settingsRepo.setVehicleImagePath(null)
            settingsRepo.setHideDefaultVehicleImage(true)
            showToast("Imagem do veículo removida")
        }
    }

    fun restoreDefaultVehicleImage() {
        viewModelScope.launch {
            fileStorage.removeVehicleImage()
            settingsRepo.setVehicleImagePath(null)
            settingsRepo.setHideDefaultVehicleImage(false)
            showToast("Foto padrão restaurada ✓")
        }
    }

    // Music settings
    fun setDefaultMusicPackage(packageName: String?) {
        viewModelScope.launch {
            settingsRepo.setDefaultMusicPackage(packageName)
            NotificationBridge.preferredMusicPackage = packageName
            mediaController.refreshSessions()
            showToast("App de música padrão atualizado ✓")
        }
    }

    fun importFallbackCover(uri: Uri) {
        viewModelScope.launch {
            val path = fileStorage.importFallbackCoverImage(uri)
            if (path != null) {
                settingsRepo.setCustomFallbackCoverPath(path)
                showToast("Capa padrão atualizada ✓")
            } else {
                showToast("Não foi possível importar a imagem")
            }
        }
    }

    fun removeFallbackCover() {
        viewModelScope.launch {
            fileStorage.removeFallbackCoverImage()
            settingsRepo.setCustomFallbackCoverPath(null)
            showToast("Capa padrão restaurada")
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch { settingsRepo.setOnboardingCompleted(true) }
    }

    fun clearDiagnosticLogs() {
        NotificationBridge.clearDiagnostics()
    }

    // Safe system intents
    fun openNotificationListenerSettings() {
        launchSystemSettings(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
            "Abra Configurações → Apps → Acesso especial → Acesso a notificações"
        )
    }

    fun openHomeSettings() {
        launchSystemSettings(
            Intent(Settings.ACTION_HOME_SETTINGS),
            "Abra Configurações → Apps padrão → App de início"
        )
    }

    private fun launchSystemSettings(intent: Intent, fallbackHint: String) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(intent) }.isFailure) {
            val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(fallback) }
            showToast(fallbackHint)
        }
    }
}
