package com.carlauncher.minimal.data.model

import android.graphics.drawable.Drawable

data class AppInfo(
    val label: String,
    val packageName: String,
    val componentName: String,
    val icon: Drawable? = null
)
