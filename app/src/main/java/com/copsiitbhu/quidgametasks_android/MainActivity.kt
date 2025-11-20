package com.copsiitbhu.quidgametasks_android


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.copsiitbhu.quidgametasks_android.ui.nav.AppNavHost
import com.copsiitbhu.quidgametasks_android.ui.theme.SquidGameTasksTheme
import dagger.hilt.android.AndroidEntryPoint
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.setContent
import androidx.core.content.ContextCompat
import com.copsiitbhu.quidgametasks_android.ui.nav.NavRoutes
import com.copsiitbhu.quidgametasks_android.ui.theme.SquidGameTasksTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private fun notificationsPermissionGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startDestination = if (notificationsPermissionGranted()) NavRoutes.HOME else NavRoutes.WAIVER

        setContent {
            SquidGameTasksTheme {
                AppNavHost(startDestination = startDestination)
            }
        }

        window.statusBarColor = ContextCompat.getColor(this, R.color.background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.background)

        // handle deep-link notification intent if app launched by notification
        intent?.let { handleNotificationIntent(it) }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { handleNotificationIntent(it) }
    }

    private fun handleNotificationIntent(intent: Intent) {
        if (intent.action == "com.copsiitbhu.quidgametasks_android.ACTION_SHOW_DO_DENY") {
            val taskId = intent.getStringExtra("taskId") ?: return
            // set global request; TaskScreen will pick it up and open modal
            DoDenyDeepLinkHandler.showTaskId = taskId
            // we add a tiny delay to allow NavHost composition if needed
            MainScope().launch {
                delay(150)
                // no-op; value is already set
            }
        }
    }
}
