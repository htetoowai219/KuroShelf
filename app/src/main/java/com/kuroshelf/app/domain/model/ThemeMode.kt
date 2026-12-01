package com.kuroshelf.app.domain.model

enum class ThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    fun isDark(isSystemDark: Boolean): Boolean = when (this) {
        SYSTEM -> isSystemDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        fun fromStorageValue(raw: String?): ThemeMode {
            if (raw.isNullOrBlank()) return SYSTEM
            return entries.firstOrNull { it.storageValue.equals(raw.trim(), ignoreCase = true) }
                ?: SYSTEM
        }
    }
}
