package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.core.designsystem.DrovaRtlProvider
import com.example.core.di.ServiceLocator
import com.example.core.notifications.DrovaNotifier
import com.example.presentation.navigation.DrovaNavHost
import com.example.ui.theme.DrovaBackground
import com.example.ui.theme.DrovaTheme

class MainActivity : ComponentActivity() {

    // Every step rings on a channel of its own, so the app asks once for the right to post them.
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServiceLocator.initialize(applicationContext)
        DrovaNotifier.install(applicationContext)
        askForNotificationPermission()
        enableEdgeToEdge()
        setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = DrovaBackground
                    ) {
                        DrovaNavHost()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // On screen the step plays in the app; in the background the notification carries the sound.
        DrovaNotifier.setForeground(true)
    }

    override fun onPause() {
        DrovaNotifier.setForeground(false)
        super.onPause()
    }

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
