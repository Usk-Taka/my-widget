package com.mywidget.app

fun versionLabel(versionName: String?): String =
    "バージョン " + (versionName?.takeIf { it.isNotBlank() } ?: "不明")
