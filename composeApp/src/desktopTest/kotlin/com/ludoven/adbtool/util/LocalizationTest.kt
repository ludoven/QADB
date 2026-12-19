package com.ludoven.adbtool.util

import com.ludoven.adbtool.domain.adb.AdbCommandParser
import com.ludoven.adbtool.domain.adb.ParsedCommand
import com.ludoven.adbtool.viewmodel.FileBrowserViewModel
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalizationTest {
    @Test
    fun startupHonorsSavedPreferenceThenSystemLanguage() {
        assertEquals("en", LanguageManager.resolve("en", Locale.CHINA).code)
        assertEquals("zh", LanguageManager.resolve("zh", Locale.ENGLISH).code)
        assertEquals("zh", LanguageManager.resolve(null, Locale.TAIWAN).code)
        assertEquals("en", LanguageManager.resolve("invalid", Locale.FRANCE).code)
    }

    @Test
    fun existingObjectsFollowLocaleWithoutReevaluatingUserText() {
        val original = Locale.getDefault()
        val parser = AdbCommandParser()
        val checking = AdbPathManager.AdbEnvironment(isChecking = true)
        try {
            for ((locale, label, prefix) in listOf(
                Triple(Locale.CHINA, "下载", "未知命令"),
                Triple(Locale.ENGLISH, "Downloads", "Unknown command"),
                Triple(Locale.CHINA, "下载", "未知命令")
            )) {
                Locale.setDefault(locale)
                assertEquals(label, FileBrowserViewModel.QUICK_PATHS.toMap()["/sdcard/Download"])
                val error = parser.parse("test{0}", null) as ParsedCommand.Invalid
                assertTrue(error.message.startsWith(prefix))
                assertTrue("test{0}" in error.message)
                assertTrue('\n' in error.message)
                assertEquals(locale.language == "zh", checking.message!!.contains("检测"))
                assertTrue((parser.parse("shell", null) as ParsedCommand.Invalid).missingDevice)
            }
        } finally {
            Locale.setDefault(original)
        }
    }
}
