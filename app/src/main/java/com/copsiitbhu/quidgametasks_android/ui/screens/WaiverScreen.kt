package com.copsiitbhu.quidgametasks_android.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.fonts.FontStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.copsiitbhu.quidgametasks_android.R
import com.copsiitbhu.quidgametasks_android.ui.theme.AppColors

@Composable
fun WaiverScreen(onAccept: () -> Unit) {
    var checked by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // ignore result here
    }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Consent Form", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))
        Text("By accepting you agree to notifications and reminders for tasks.")
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
            tonalElevation = 4.dp,
            shape = RoundedCornerShape(10.dp),
            color = AppColors.gray,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = AppColors.hotPink,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("ENABLE NOTIFICATIONS", style = MaterialTheme.typography.bodyLarge.copy(letterSpacing = 1.5.sp))
                    Text("Required for high-priority alerts.", style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.width(12.dp))
                Checkbox(checked = checked, onCheckedChange = { checked = it }, colors = CheckboxDefaults.colors(checkmarkColor = AppColors.background))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            if (checked) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                onAccept()
            }
        },modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F))
        ) {
            Text("GRANT PERMISSION", style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp))
        }

        Text("\"I understand that failure has consequences.\nI accept the rules of The Task Game.\"",
            style = MaterialTheme.typography.bodyLarge.copy(color = AppColors.hotPink, textAlign = TextAlign.Center),
            modifier = Modifier.padding(top = 18.dp)
        )

    }
}
