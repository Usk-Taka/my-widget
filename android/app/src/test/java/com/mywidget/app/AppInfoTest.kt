package com.mywidget.app

import org.junit.Assert.assertEquals
import org.junit.Test

class AppInfoTest {
    @Test fun showsVersion() = assertEquals("バージョン 0.1.0", versionLabel("0.1.0"))
    @Test fun handlesMissingVersion() = assertEquals("バージョン 不明", versionLabel(null))
}
