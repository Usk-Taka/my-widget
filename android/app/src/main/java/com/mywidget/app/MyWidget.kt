package com.mywidget.app

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.BatteryManager
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.layout.*
import androidx.glance.text.FontFamily
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

private val BATTERY = intPreferencesKey("battery")
private val UPDATED = longPreferencesKey("updated")
private val CUSTOM = stringPreferencesKey("custom")

class MyWidget : GlanceAppWidget(errorUiLayout = R.layout.widget_error) {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        saveSnapshot(context, id)
        provideContent { Content(currentState<Preferences>()) }
    }

    companion object {
        /** 端末内の情報だけを使うためオフラインでも動く */
        private suspend fun saveSnapshot(context: Context, id: GlanceId) {
            val level = context.getSystemService(BatteryManager::class.java)
                ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
            updateAppWidgetState(context, id) {
                it[BATTERY] = level
                it[UPDATED] = System.currentTimeMillis()
                it[CUSTOM] = WidgetSettings.customText(context)
            }
        }

        suspend fun refresh(context: Context, id: GlanceId) {
            saveSnapshot(context, id)
            MyWidget().update(context, id)
        }

        suspend fun refreshAll(context: Context) {
            GlanceAppWidgetManager(context).getGlanceIds(MyWidget::class.java)
                .forEach { refresh(context, it) }
        }
    }
}

private fun style(color: androidx.compose.ui.graphics.Color, size: Int, font: FontFamily? = null) =
    TextStyle(color = ColorProvider(color), fontSize = size.sp, fontFamily = font)

@Composable
private fun Content(state: Preferences) {
    val size: DpSize = LocalSize.current
    val compact = size.height < 150.dp
    val wide = size.width >= 250.dp
    val battery = batteryLabel(state[BATTERY])

    Column(
        GlanceModifier.fillMaxSize()
            .background(Palette.Black)
            .cornerRadius(28.dp)
            .padding(horizontal = 18.dp, vertical = if (compact) 10.dp else 18.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(GlanceModifier.width(16.dp).height(2.dp).background(Palette.Gold)) {}
            Spacer(GlanceModifier.width(8.dp))
            Text("MY WIDGET", style = style(Palette.Gold, 11, FontFamily.Serif), maxLines = 1)
            Spacer(GlanceModifier.defaultWeight())
            Text(
                "↻",
                style = style(Palette.Gold, 18),
                modifier = GlanceModifier.padding(horizontal = 8.dp)
                    .clickable(actionRunCallback<RefreshAction>()),
            )
        }
        Row(
            GlanceModifier.fillMaxWidth().defaultWeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(GlanceModifier.defaultWeight()) { Clock(compact) }
            if (wide) {
                Column(
                    GlanceModifier.width(130.dp)
                        .background(Palette.Charcoal)
                        .cornerRadius(16.dp)
                        .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 12.dp),
                ) {
                    Battery(battery)
                    Text(state[CUSTOM] ?: WidgetSettings.DEFAULT_TEXT, style = style(Palette.White, 11), maxLines = if (compact) 1 else 2)
                }
            }
        }
        val footer = updatedLabel(state[UPDATED])
        Text(if (wide) footer else "$battery ・ $footer", style = style(Palette.Gray, 10), maxLines = 1)
    }
}

@Composable
private fun Clock(compact: Boolean) {
    val views = RemoteViews(LocalContext.current.packageName, R.layout.widget_clock)
    views.setTextViewTextSize(R.id.clock_time, TypedValue.COMPLEX_UNIT_SP, if (compact) 34f else 48f)
    AndroidRemoteViews(views)
}

@Composable
private fun Battery(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(ImageProvider(R.drawable.ic_battery), contentDescription = "バッテリー", modifier = GlanceModifier.size(16.dp))
        Spacer(GlanceModifier.width(6.dp))
        Text(label, style = style(Palette.White, 18, FontFamily.Serif), maxLines = 1)
    }
    if (label == "--%") Text("取得できません", style = style(Palette.Gray, 10), maxLines = 1)
}

class RefreshAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) =
        MyWidget.refresh(context, glanceId)
}

class MyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MyWidget()

    // 定期更新でも最新の値を保存し直す
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        MainScope().launch { MyWidget.refreshAll(context.applicationContext) }
    }
}
