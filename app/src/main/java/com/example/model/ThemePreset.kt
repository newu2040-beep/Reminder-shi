package com.example.model

import androidx.compose.ui.graphics.Color

enum class ThemePreset(
    val title: String,
    val description: String,
    val primaryLight: Color,
    val secondaryLight: Color,
    val tertiaryLight: Color,
    val backgroundLight: Color,
    val surfaceLight: Color,
    val surfaceVariantLight: Color,
    val primaryDark: Color,
    val secondaryDark: Color,
    val tertiaryDark: Color,
    val backgroundDark: Color,
    val surfaceDark: Color,
    val surfaceVariantDark: Color
) {
    NATURAL_TONES(
        title = "Natural Tones",
        description = "M3 Natural palette with soft lavender, sage teal, and warm amber",
        primaryLight = Color(0xFF6750A4),
        secondaryLight = Color(0xFF319795),
        tertiaryLight = Color(0xFF9A3412),
        backgroundLight = Color(0xFFFEF7FF),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFF3E8FF),
        primaryDark = Color(0xFFD0BCFF),
        secondaryDark = Color(0xFF4FD1C5),
        tertiaryDark = Color(0xFFFFB4A2),
        backgroundDark = Color(0xFF141218),
        surfaceDark = Color(0xFF1D1A22),
        surfaceVariantDark = Color(0xFF2B2533)
    ),
    CORAL_EMBER(
        title = "Coral Ember",
        description = "Vibrant energy with warm coral accents",
        primaryLight = Color(0xFFE64A19),
        secondaryLight = Color(0xFFFF7043),
        tertiaryLight = Color(0xFFFFB74D),
        backgroundLight = Color(0xFFFAF7F5),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFF5EBE6),
        primaryDark = Color(0xFFFF8A65),
        secondaryDark = Color(0xFFFFAB91),
        tertiaryDark = Color(0xFFFFD54F),
        backgroundDark = Color(0xFF141113),
        surfaceDark = Color(0xFF1F1B1E),
        surfaceVariantDark = Color(0xFF2D262C)
    ),
    ELECTRIC_INDIGO(
        title = "Electric Indigo",
        description = "Deep cognitive focus and clarity",
        primaryLight = Color(0xFF4F46E5),
        secondaryLight = Color(0xFF6366F1),
        tertiaryLight = Color(0xFF06B6D4),
        backgroundLight = Color(0xFFF6F8FC),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFECEFF8),
        primaryDark = Color(0xFF818CF8),
        secondaryDark = Color(0xFFA5B4FC),
        tertiaryDark = Color(0xFF67E8F9),
        backgroundDark = Color(0xFF0F111A),
        surfaceDark = Color(0xFF181C28),
        surfaceVariantDark = Color(0xFF232838)
    ),
    EMERALD_FOCUS(
        title = "Emerald Focus",
        description = "Calming organic greens for deep work",
        primaryLight = Color(0xFF059669),
        secondaryLight = Color(0xFF10B981),
        tertiaryLight = Color(0xFFF59E0B),
        backgroundLight = Color(0xFFF4F8F5),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFE6F3EB),
        primaryDark = Color(0xFF34D399),
        secondaryDark = Color(0xFF6EE7B7),
        tertiaryDark = Color(0xFFFCD34D),
        backgroundDark = Color(0xFF0D1612),
        surfaceDark = Color(0xFF16231C),
        surfaceVariantDark = Color(0xFF203228)
    ),
    SUNSET_AMBER(
        title = "Sunset Amber",
        description = "Warm golden hues with grounded earthy tones",
        primaryLight = Color(0xFFD97706),
        secondaryLight = Color(0xFFF59E0B),
        tertiaryLight = Color(0xFFEF4444),
        backgroundLight = Color(0xFFFCF9F2),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFF8F0DE),
        primaryDark = Color(0xFFFBBF24),
        secondaryDark = Color(0xFFFDE68A),
        tertiaryDark = Color(0xFFF87171),
        backgroundDark = Color(0xFF18140D),
        surfaceDark = Color(0xFF262016),
        surfaceVariantDark = Color(0xFF362E20)
    ),
    ROSE_QUARTZ(
        title = "Rose Quartz",
        description = "Soft aesthetic rose with plum contrast",
        primaryLight = Color(0xFFBE185D),
        secondaryLight = Color(0xFFEC4899),
        tertiaryLight = Color(0xFF8B5CF6),
        backgroundLight = Color(0xFFFDF7F9),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFFCE9F0),
        primaryDark = Color(0xFFF472B6),
        secondaryDark = Color(0xFFFBCFE8),
        tertiaryDark = Color(0xFFA78BFA),
        backgroundDark = Color(0xFF1A1016),
        surfaceDark = Color(0xFF281922),
        surfaceVariantDark = Color(0xFF3B2533)
    ),
    CYBER_MIDNIGHT(
        title = "Cyber Midnight",
        description = "Ultra high-contrast dark aesthetic",
        primaryLight = Color(0xFF7C3AED),
        secondaryLight = Color(0xFF0284C7),
        tertiaryLight = Color(0xFF10B981),
        backgroundLight = Color(0xFFF8FAFC),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFEDF2F7),
        primaryDark = Color(0xFFA78BFA),
        secondaryDark = Color(0xFF38BDF8),
        tertiaryDark = Color(0xFF34D399),
        backgroundDark = Color(0xFF090A0F),
        surfaceDark = Color(0xFF141722),
        surfaceVariantDark = Color(0xFF1F2435)
    ),
    AMOLED_DARK(
        title = "AMOLED Dark",
        description = "True black for AMOLED displays with bright accents",
        primaryLight = Color(0xFF000000),
        secondaryLight = Color(0xFF000000),
        tertiaryLight = Color(0xFF000000),
        backgroundLight = Color(0xFFF0F0F0),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFE0E0E0),
        primaryDark = Color(0xFFBB86FC),
        secondaryDark = Color(0xFF03DAC6),
        tertiaryDark = Color(0xFFCF6679),
        backgroundDark = Color(0xFF000000),
        surfaceDark = Color(0xFF000000),
        surfaceVariantDark = Color(0xFF121212)
    ),
    OCEAN_BLUE(
        title = "Ocean Blue",
        description = "Deep sea blues and calm wave accents",
        primaryLight = Color(0xFF0277BD),
        secondaryLight = Color(0xFF00838F),
        tertiaryLight = Color(0xFF00695C),
        backgroundLight = Color(0xFFF0F8FF),
        surfaceLight = Color(0xFFFFFFFF),
        surfaceVariantLight = Color(0xFFE1F5FE),
        primaryDark = Color(0xFF81D4FA),
        secondaryDark = Color(0xFF4DD0E1),
        tertiaryDark = Color(0xFF80CBC4),
        backgroundDark = Color(0xFF000A12),
        surfaceDark = Color(0xFF001524),
        surfaceVariantDark = Color(0xFF00223E)
    );

    val displayName: String get() = title
    val primaryColor: Color get() = primaryLight
}

enum class DarkModeConfig(val label: String) {
    SYSTEM("Follow System"),
    LIGHT("Always Light"),
    DARK("Always Dark")
}
