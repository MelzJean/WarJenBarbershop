package com.business.haircut.warjenbarbershop

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenModalHost
import com.business.haircut.warjenbarbershop.core.designsystem.touchTapHaptics
import com.business.haircut.warjenbarbershop.core.di.LocalAppContainer
import com.business.haircut.warjenbarbershop.ui.navigation.WarJenAppHost
import com.business.haircut.warjenbarbershop.ui.theme.WarJenBarbershopTheme

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { (application as WarJenApp).container }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestMissingManifestPermissions()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            WarJenBarbershopTheme {
                CompositionLocalProvider(LocalAppContainer provides appContainer) {
                    Box(modifier = Modifier.fillMaxSize().touchTapHaptics()) {
                        WarJenModalHost {
                            WarJenAppHost()
                        }
                    }
                }
            }
        }
    }

    private fun requestMissingManifestPermissions() {
        val needed = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }.filter { perm ->
            ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }
}
