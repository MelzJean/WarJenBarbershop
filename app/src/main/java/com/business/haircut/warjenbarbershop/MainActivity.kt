package com.business.haircut.warjenbarbershop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.business.haircut.warjenbarbershop.core.di.LocalAppContainer
import com.business.haircut.warjenbarbershop.ui.navigation.WarJenAppHost
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { (application as WarJenApp).container }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            WarJenBarbershopTheme {
                CompositionLocalProvider(LocalAppContainer provides appContainer) {
                    WarJenAppHost()
                }
            }
        }
    }
}
