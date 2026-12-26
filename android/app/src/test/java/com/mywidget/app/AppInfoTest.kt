package com.mywidget.app

import org.junit.Assert.assertEquals
import org.junit.Test

class AppInfoTest {
    @Test fun showsVersion() = assertEquals("バージョン 0.1.0", versionLabel("0.1.0"))
    @Test fun handlesMissingVersion() = assertEquals("バージョン 不明", versionLabel(null))
    @Test fun formatsBattery() = assertEquals("85%", batteryLabel(85))
    @Test fun rejectsBadBattery() = assertEquals("--%", batteryLabel(-1))
    @Test fun formatsUpdated() = assertEquals("最終更新 1/1 00:00", updatedLabel(0L, java.time.ZoneOffset.UTC))
    @Test fun missingUpdated() = assertEquals("最終更新 --", updatedLabel(null))
}
