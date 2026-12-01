package com.kuroshelf.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.kuroshelf.app.domain.model.ThemeMode
import com.kuroshelf.app.ui.navigation.KuroShelfNavHost
import com.kuroshelf.app.ui.navigation.PendingAppIntent
import com.kuroshelf.app.ui.navigation.parsePendingAppIntent
import com.kuroshelf.app.ui.theme.KuroShelfTheme
import com.kuroshelf.app.ui.widget.WidgetUpdater
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val pendingIntentState = mutableStateOf<PendingAppIntent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            pendingIntentState.value = parsePendingAppIntent(intent)
        }

        val container = (application as KuroShelfApp).container
        setContent {
            val themeMode by container.appearancePreferences.themeMode.collectAsStateWithLifecycle(
                initialValue = ThemeMode.SYSTEM
            )
            val darkTheme = themeMode.isDark(isSystemInDarkTheme())

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            KuroShelfTheme(darkTheme = darkTheme) {
                KuroShelfNavHost(
                    container = container,
                    themeMode = themeMode,
                    onSelectThemeMode = { mode ->
                        lifecycleScope.launch {
                            container.appearancePreferences.setThemeMode(mode)
                            WidgetUpdater.refreshAll(applicationContext)
                        }
                    },
                    pendingIntent = pendingIntentState.value,
                    onPendingIntentConsumed = { pendingIntentState.value = null },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parsePendingAppIntent(intent)?.let { parsed ->
            pendingIntentState.value = parsed
        }
    }
}
