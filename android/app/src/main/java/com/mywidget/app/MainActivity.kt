package com.mywidget.app

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { MyWidget.refreshAll(applicationContext) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(TRANSPARENT),
        )
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Palette.Gold,
                    onPrimary = Palette.Black,
                    background = Palette.Black,
                    onBackground = Palette.White,
                ),
            ) {
                Surface(Modifier.fillMaxSize(), color = Palette.Black) { App() }
            }
        }
    }
}

@Composable
private fun App() {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showSettings) { showSettings = false }
    Column(
        Modifier
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            if (showSettings) "設定" else "My Widget",
            fontFamily = FontFamily.Serif,
            fontSize = 36.sp,
            color = Palette.White,
        )
        if (showSettings) Settings { showSettings = false } else Home { showSettings = true }
    }
}

@Composable
private fun Home(openSettings: () -> Unit) {
    val context = LocalContext.current
    // ウィジェットの見た目を示すプレビュー
    Box(
        Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(Palette.Charcoal, RoundedCornerShape(28.dp))
            .border(1.dp, Palette.Gold, RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text("My Widget", fontFamily = FontFamily.Serif, fontSize = 28.sp, color = Palette.Gold)
    }
    Button(
        onClick = {
            val manager = context.getSystemService(AppWidgetManager::class.java)
            val provider = ComponentName(context, MyWidgetReceiver::class.java)
            val accepted = manager.isRequestPinAppWidgetSupported &&
                manager.requestPinAppWidget(provider, null, null)
            if (!accepted) {
                Toast.makeText(context, "ホーム画面を長押しして追加してください", Toast.LENGTH_LONG).show()
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) { Text("ホーム画面に追加") }
    OutlinedButton(onClick = openSettings, modifier = Modifier.fillMaxWidth()) { Text("設定を開く") }
}

@Composable
private fun Settings(back: () -> Unit) {
    val context = LocalContext.current
    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName
    Text(versionLabel(version), color = Palette.White)
    Text("ウィジェットの設定項目は今後追加します。", color = Palette.Gray)
    OutlinedButton(onClick = back) { Text("戻る") }
}
