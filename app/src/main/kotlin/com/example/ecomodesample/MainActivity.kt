package com.example.ecomodesample

import android.animation.ValueAnimator
import android.os.Build
import android.os.Bundle
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.ecomodesample.mvi.EcoViewModel
import com.example.ecomodesample.ui.navigation.EcoNavHost
import com.example.ecomodesample.ui.theme.EcoSampleTheme

class MainActivity : ComponentActivity() {

    private val viewModel: EcoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(android.R.style.Theme_Material_Light_NoActionBar)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splash ->
                if (!ValueAnimator.areAnimatorsEnabled()) {
                    splash.remove()
                    return@setOnExitAnimationListener
                }

                val pauseMs = 150L
                val revealMs = 620L
                splash.iconView?.animate()
                    ?.rotationBy(360f)
                    ?.scaleX(1.16f)
                    ?.scaleY(1.16f)
                    ?.setInterpolator(DecelerateInterpolator())
                    ?.setStartDelay(pauseMs)
                    ?.setDuration(revealMs)
                    ?.start()
                splash.animate()
                    .alpha(0f)
                    .setInterpolator(android.view.animation.AccelerateDecelerateInterpolator())
                    .setStartDelay(pauseMs)
                    .setDuration(revealMs)
                    .withEndAction { splash.remove() }
                    .start()
            }
        }
        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val darkTheme = uiState.isDarkTheme ?: androidx.compose.foundation.isSystemInDarkTheme()
            LaunchedEffect(darkTheme) {
                val bars = SystemBarStyle.auto(0, 0) { darkTheme }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            EcoSampleTheme(darkTheme = darkTheme) {
                EcoNavHost(
                    state = uiState,
                    effectFlow = viewModel.effect,
                    onIntent = viewModel::processIntent
                )
            }
        }
    }
}
