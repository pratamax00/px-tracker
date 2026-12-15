package com.pratamax.pxtracker

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pratamax.pxtracker.core.updater.GitHubUpdater
import com.pratamax.pxtracker.data.PxTrackerStore
import com.pratamax.pxtracker.ui.PxTrackerApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        enableHighestRefreshRate()

        val appCtx = applicationContext
        val store = PxTrackerStore(appCtx)
        val updater = GitHubUpdater(appCtx)
        Thread { updater.cleanupCachedUpdates() }.start()

        setContent {
            PxTrackerApp(
                store = store,
                updater = updater
            )
        }
    }

    private fun enableHighestRefreshRate() {
        runCatching {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            }
            val bestMode = display?.supportedModes?.maxByOrNull { it.refreshRate }
            if (bestMode != null) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = bestMode.modeId
                window.attributes = attrs
            }
        }
    }
}
