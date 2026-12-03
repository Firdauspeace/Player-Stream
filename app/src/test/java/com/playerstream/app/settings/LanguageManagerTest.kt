package com.playerstream.app.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageManagerTest {
    @Test fun malayDeviceDefaultsToMalay() = assertEquals("ms", LanguageManager.defaultTag("ms"))

    @Test fun otherDevicesDefaultToEnglish() =
        listOf("en", "zh", "ta", "id").forEach { assertEquals("en", LanguageManager.defaultTag(it)) }
}
