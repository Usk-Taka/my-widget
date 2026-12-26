package com.mywidget.app

import android.content.Context

/** カスタム情報の保存先。変更後は MyWidget.refreshAll() を呼ぶ。 */
object WidgetSettings {
    const val DEFAULT_TEXT = "PERSONAL SPACE"
    private const val KEY = "custom_text"

    private fun prefs(context: Context) = context.getSharedPreferences("widget", Context.MODE_PRIVATE)

    fun customText(context: Context): String =
        prefs(context).getString(KEY, null)?.takeIf { it.isNotBlank() } ?: DEFAULT_TEXT

    fun setCustomText(context: Context, text: String) =
        prefs(context).edit().putString(KEY, text.trim()).apply()
}
