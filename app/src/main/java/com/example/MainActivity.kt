package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.app.AppContainer
import com.example.app.configureAppCheck
import com.example.media.AudioPlayerManager
import com.example.ui.navigation.StudioApp
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioTheme

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer
    private lateinit var audioPlayerManager: AudioPlayerManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(PureWhite.toArgb(), PureWhite.toArgb()),
            navigationBarStyle = SystemBarStyle.light(PureWhite.toArgb(), PureWhite.toArgb()),
        )

        appContainer = AppContainer(applicationContext)
        audioPlayerManager = AudioPlayerManager()

        setContent {
            val language by appContainer.studioPreferences.language.collectAsStateWithLifecycle()
            StudioTheme(language = language) {
                StudioApp(
                    appContainer = appContainer,
                    audioPlayerManager = audioPlayerManager,
                    language = language,
                )
            }
        }
    }

    override fun onDestroy() {
        audioPlayerManager.stop()
        super.onDestroy()
    }
}
