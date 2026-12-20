# ProGuard / R8 rules for CarLauncherMinimal

# Keep ViewModel constructor instantiated by reflection via by viewModels()
-keep class com.carlauncher.minimal.viewmodel.LauncherViewModel {
    public <init>(android.app.Application);
}

# Keep NotificationListenerService bound by the Android system
-keep class com.carlauncher.minimal.service.CarNotificationListener { *; }

# Keep MediaBrowserCompat / MediaControllerCompat Parcelables and callbacks
-keep class android.support.v4.media.** { *; }
-keep class androidx.media.** { *; }

# Suppress harmless warnings for optional/missing references
-dontwarn android.support.v4.media.**
-dontwarn androidx.media.**
-dontwarn androidx.datastore.**
