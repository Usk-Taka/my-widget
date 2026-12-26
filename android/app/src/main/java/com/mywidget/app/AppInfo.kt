package com.mywidget.app

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun versionLabel(versionName: String?): String =
    "バージョン " + (versionName?.takeIf { it.isNotBlank() } ?: "不明")

fun batteryLabel(level: Int?): String =
    if (level != null && level in 0..100) "$level%" else "--%"

fun updatedLabel(millis: Long?, zone: ZoneId = ZoneId.systemDefault()): String =
    if (millis == null) "最終更新 --"
    else "最終更新 " + DateTimeFormatter.ofPattern("M/d HH:mm").format(Instant.ofEpochMilli(millis).atZone(zone))
