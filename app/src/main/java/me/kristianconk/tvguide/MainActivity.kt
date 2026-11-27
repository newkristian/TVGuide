package me.kristianconk.tvguide

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import me.kristianconk.tvguide.presentation.navigation.AppNavigation
import me.kristianconk.tvguide.presentation.theme.TVGuideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.dark(scrim = Color.TRANSPARENT)
        )
        setContent {
            TVGuideTheme {
                AppNavigation(activity = this@MainActivity)
            }
        }
    }
}
