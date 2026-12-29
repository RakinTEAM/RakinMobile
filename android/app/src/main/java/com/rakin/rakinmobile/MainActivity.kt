package com.rakin.rakinmobile

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import com.rakin.rakinmobile.ui.RakinMobileRoot
import com.rakin.rakinmobile.ui.theme.RakinMobileTheme
import com.rakin.rakinmobile.viewmodel.MainViewModel

class MainActivity : AppCompatActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Keep splash briefly until DataStore emits the persisted theme/settings
        splashScreen.setKeepOnScreenCondition {
            mainViewModel.isInitializing.value
        }

        enableEdgeToEdge()

        // Optimize punch-hole cutout & edge-to-edge rendering on OPPO ColorOS displays
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    } else {
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
            }
        }

        setContent {
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()

            RakinMobileTheme(
                themeMode = settings.themeMode,
                palette = settings.palette,
                dynamicColor = settings.useDynamicColor
            ) {
                RakinMobileRoot(viewModel = mainViewModel)
            }
        }
    }
}
