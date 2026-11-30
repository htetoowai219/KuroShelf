package com.kuroshelf.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.kuroshelf.app.ui.navigation.KuroShelfNavHost
import com.kuroshelf.app.ui.navigation.PendingAppIntent
import com.kuroshelf.app.ui.navigation.parsePendingAppIntent
import com.kuroshelf.app.ui.theme.KuroShelfTheme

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
            KuroShelfTheme {
                KuroShelfNavHost(
                    container = container,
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
