package dev.ell.pillora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.ell.pillora.data.PilloraDatabase
import dev.ell.pillora.navigation.AppNavigation
import dev.ell.pillora.notifications.WaterReminderScheduler
import dev.ell.pillora.ui.theme.PilloraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        PilloraDatabase.getDatabase(applicationContext)
        WaterReminderScheduler.initializeIfNeeded(applicationContext)

        setContent {
            PilloraTheme {
                AppNavigation()
            }
        }
    }
}
