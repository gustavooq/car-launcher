package com.carlauncher.minimal.data.model

enum class FontPreset(val id: String, val label: String) {
    OEM_CLEAN("oem_clean", "OEM Clean"),
    GEOMETRIC("geometric", "Geométrica"),
    CONDENSED("condensed", "Condensada"),
    TECH("tech", "Tech"),
    CUSTOM("custom", "Personalizada");

    companion object {
        fun fromId(id: String?): FontPreset =
            entries.firstOrNull { it.id == id } ?: OEM_CLEAN
    }
}

enum class ReadingScale(val id: String, val label: String, val factor: Float) {
    NORMAL("normal", "Normal", 1.0f),
    LARGE("large", "Grande", 1.15f),
    HUGE("huge", "Enorme", 1.30f);

    companion object {
        fun fromId(id: String?): ReadingScale =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

enum class PrimaryCardSlot(val id: String, val label: String) {
    GPS_VEHICLE("gps_vehicle", "GPS / Veículo"),
    PLAYER("player", "Player"),
    CLOCK("clock", "Relógio");

    companion object {
        fun fromId(id: String?): PrimaryCardSlot =
            entries.firstOrNull { it.id == id } ?: GPS_VEHICLE
    }
}

enum class ThemeColorMode(val id: String, val label: String) {
    DARK("dark", "Escuro"),
    LIGHT("light", "Claro"),
    AUTO("auto", "Automático");

    companion object {
        fun fromId(id: String?): ThemeColorMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class HomeDisplayMode(val id: String, val label: String, val description: String) {
    DEFAULT("default", "Painel Completo", "Navegação/veículo + música + hora"),
    MUSIC_ONLY("music_only", "Somente Música", "Player em tela cheia com iluminação dinâmica"),
    GPS_ONLY("gps_only", "Somente GPS", "Navegação ou veículo ocupando toda a tela"),
    CLOCK_ONLY("clock_only", "Somente Hora", "Relógio gigante centralizado em tela cheia"),
    SPEED_ONLY("speed_only", "Somente Velocidade", "Velocímetro GPS gigante em tela cheia");

    companion object {
        fun fromId(id: String?): HomeDisplayMode =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

enum class SecondaryTopSlot(val id: String, val label: String) {
    MEDIA("media", "Música"),
    SPEEDOMETER("speedometer", "Velocímetro GPS");

    companion object {
        fun fromId(id: String?): SecondaryTopSlot =
            entries.firstOrNull { it.id == id } ?: MEDIA
    }
}

enum class SecondaryBottomSlot(val id: String, val label: String) {
    CLOCK("clock", "Relógio"),
    MINI_MEDIA("mini_media", "Mini-player");

    companion object {
        fun fromId(id: String?): SecondaryBottomSlot =
            entries.firstOrNull { it.id == id } ?: CLOCK
    }
}

enum class ClockFormat(val id: String, val label: String) {
    H24("24h", "24h"),
    H12("12h", "12h");

    companion object {
        fun fromId(id: String?): ClockFormat =
            entries.firstOrNull { it.id == id } ?: H24
    }
}

enum class ClockAlignment(val id: String, val label: String) {
    LEFT("left", "Esquerda + Dia"),
    CENTER("center", "Centralizado");

    companion object {
        fun fromId(id: String?): ClockAlignment =
            entries.firstOrNull { it.id == id } ?: LEFT
    }
}

enum class ClockSize(val id: String, val label: String, val fontSp: Int) {
    NORMAL("normal", "Normal", 44),
    LARGE("large", "Grande", 56),
    EXTRA_LARGE("extra_large", "Extra Grande", 68);

    companion object {
        fun fromId(id: String?): ClockSize =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

enum class DrawerIconSize(val id: String, val label: String, val sizeDp: Int) {
    SMALL("small", "Pequeno", 44),
    MEDIUM("medium", "Médio", 56),
    LARGE("large", "Grande", 72);

    companion object {
        fun fromId(id: String?): DrawerIconSize =
            entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

data class LauncherSettings(
    val useAlbumAccentColor: Boolean = true,
    val fixedAccentColorHex: Long = 0xFF3B82F6L,
    val fontPreset: FontPreset = FontPreset.OEM_CLEAN,
    val customFontPath: String? = null,
    val readingScale: ReadingScale = ReadingScale.NORMAL,
    val themeId: String = "oem_clean",
    val themeColorMode: ThemeColorMode = ThemeColorMode.DARK,
    val homeDisplayMode: HomeDisplayMode = HomeDisplayMode.DEFAULT,
    val swapHomeSides: Boolean = false,
    val primaryCardSlot: PrimaryCardSlot = PrimaryCardSlot.GPS_VEHICLE,
    val secondaryTopSlot: SecondaryTopSlot = SecondaryTopSlot.MEDIA,
    val secondaryBottomSlot: SecondaryBottomSlot = SecondaryBottomSlot.CLOCK,
    val clockFormat: ClockFormat = ClockFormat.H24,
    val clockAlignment: ClockAlignment = ClockAlignment.LEFT,
    val clockSize: ClockSize = ClockSize.NORMAL,
    val useOemIcons: Boolean = false,
    val welcomeEnabled: Boolean = true,
    val vehicleName: String = "",
    val vehicleBrandLogoPath: String? = null,
    val hideDefaultVehicleImage: Boolean = false,
    val drivingModeBlockPopups: Boolean = false,
    val fullscreenMode: Boolean = true,
    val homeAddress: String = "",
    val homeLat: Double? = null,
    val homeLng: Double? = null,
    val workAddress: String = "",
    val workLat: Double? = null,
    val workLng: Double? = null,
    val defaultNavPackage: String = MAPS_PACKAGE,
    val vehicleImagePath: String? = null,
    val defaultMusicPackage: String? = null,
    val customFallbackCoverPath: String? = null,
    val lastMediaPackage: String? = null,
    val favoriteApps: Map<Int, String> = emptyMap(),
    val hiddenApps: Set<String> = emptySet(),
    val drawerCustomOrder: List<String> = emptyList(),
    val drawerIconSize: DrawerIconSize = DrawerIconSize.MEDIUM,
    val onboardingCompleted: Boolean = false
) {
    val hasHomeDestination: Boolean
        get() = homeAddress.isNotBlank() || (homeLat != null && homeLng != null)

    val hasWorkDestination: Boolean
        get() = workAddress.isNotBlank() || (workLat != null && workLng != null)

    companion object {
        const val MAPS_PACKAGE = "com.google.android.apps.maps"
        const val WAZE_PACKAGE = "com.waze"
        const val MAX_FAVORITE_SLOTS = 7
    }
}
