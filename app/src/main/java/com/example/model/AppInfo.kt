package com.example.model

import android.graphics.drawable.Drawable

enum class AppCategory(val title: String) {
    SOCIAL("Social Media"),
    GAMES("Games"),
    ENTERTAINMENT("Entertainment & Video"),
    SHOPPING("Shopping"),
    PRODUCTIVITY("Productivity"),
    SYSTEM("Essential / System"),
    OTHER("Other Apps");

    val displayName: String get() = title
}

data class AppInfo(
    val packageName: String,
    val appName: String,
    val category: AppCategory = AppCategory.OTHER,
    val isBlocked: Boolean = false,
    val isSystemWhitelisted: Boolean = false, // Camera, Phone, Settings, REMINDERSHI
    val icon: Drawable? = null
)
