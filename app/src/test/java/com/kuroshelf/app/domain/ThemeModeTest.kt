package com.kuroshelf.app.domain

import com.kuroshelf.app.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `fromStorageValue parses valid values`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("system"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorageValue("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageValue("dark"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorageValue(" DARK "))
    }

    @Test
    fun `fromStorageValue defaults to SYSTEM for null blank or unknown values`() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue(""))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("   "))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorageValue("amoled"))
    }

    @Test
    fun `isDark resolves all six mode and system combinations`() {
        assertFalse(ThemeMode.SYSTEM.isDark(isSystemDark = false))
        assertTrue(ThemeMode.SYSTEM.isDark(isSystemDark = true))

        assertFalse(ThemeMode.LIGHT.isDark(isSystemDark = false))
        assertFalse(ThemeMode.LIGHT.isDark(isSystemDark = true))

        assertTrue(ThemeMode.DARK.isDark(isSystemDark = false))
        assertTrue(ThemeMode.DARK.isDark(isSystemDark = true))
    }
}
