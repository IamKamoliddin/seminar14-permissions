package uz.ttpu.permissionslab

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { PermissionsLabScreen() } }
    }
}

@Composable
private fun PermissionsLabScreen() {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Permissions Lab", style = MaterialTheme.typography.headlineMedium)
        Text("Task 2 · Network", style = MaterialTheme.typography.titleMedium)
        NetworkStatus(context)
        Text("Task 3 · Camera", style = MaterialTheme.typography.titleMedium)
        CameraSection(context)
        Text("Task 4 · Overlay permission", style = MaterialTheme.typography.titleMedium)
        OverlaySection(context)
        Text("Task 5 · Location", style = MaterialTheme.typography.titleMedium)
        LocationSection(context)
        Text("Task 6 · Notifications", style = MaterialTheme.typography.titleMedium)
        NotificationSection(context)
    }
}

@Composable
private fun NetworkStatus(context: Context) {
    var online by remember { mutableStateOf(isOnline(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { online = isOnline(context) }
    Button(onClick = { online = isOnline(context) }) {
        Text("Network: ${if (online) "Online" else "Offline"} · Refresh")
    }
}

private fun isOnline(context: Context): Boolean {
    val manager = context.getSystemService(ConnectivityManager::class.java)
    return manager.activeNetwork != null
}

@Composable
private fun CameraSection(context: Context) {
    var cameraGranted by remember { mutableStateOf(hasPermission(context, Manifest.permission.CAMERA)) }
    var deniedTwice by remember { mutableStateOf(false) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        cameraGranted = granted
        if (!granted) {
            deniedTwice = !ActivityCompat.shouldShowRequestPermissionRationale(
                context as ComponentActivity, Manifest.permission.CAMERA
            )
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        cameraGranted = hasPermission(context, Manifest.permission.CAMERA)
    }

    when {
        cameraGranted -> Text("Camera permission granted!")
        ActivityCompat.shouldShowRequestPermissionRationale(
            context as ComponentActivity, Manifest.permission.CAMERA
        ) -> {
            Text("Camera access is needed for the camera feature.")
            Button(onClick = { cameraLauncher.launch(Manifest.permission.CAMERA) }) { Text("Grant permission") }
        }
        deniedTwice -> Button(onClick = { openAppSettings(context) }) { Text("Open Settings") }
        else -> Button(onClick = { cameraLauncher.launch(Manifest.permission.CAMERA) }) {
            Text("Request camera permission")
        }
    }
}

@Composable
private fun OverlaySection(context: Context) {
    var canDraw by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { canDraw = Settings.canDrawOverlays(context) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Allow display over other apps")
        Switch(checked = canDraw, onCheckedChange = {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
            context.startActivity(intent)
        })
    }
}

@Composable
private fun LocationSection(context: Context) {
    var precise by remember { mutableStateOf(hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)) }
    var approximate by remember { mutableStateOf(hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)) }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result: Map<String, Boolean> ->
        precise = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        approximate = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        precise = hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        approximate = hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    }
    Text("Location: ${when { precise -> "precise"; approximate -> "approximate"; else -> "none" }}")
    Button(onClick = {
        locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }) { Text("Request location") }
}

@Composable
private fun NotificationSection(context: Context) {
    var granted by remember { mutableStateOf(Build.VERSION.SDK_INT < 33 || hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    if (Build.VERSION.SDK_INT < 33) {
        Text("Notifications do not need a runtime request on this Android version.")
        Button(onClick = { sendNotification(context) }) { Text("Send test notification") }
    } else if (granted) {
        Button(onClick = { sendNotification(context) }) { Text("Send test notification") }
    } else {
        Button(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Request notification permission") }
    }
}

private fun hasPermission(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
    context.startActivity(intent)
}

private fun sendNotification(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java)
    val channelId = "permission_lab"
    if (Build.VERSION.SDK_INT >= 26) {
        manager.createNotificationChannel(NotificationChannel(channelId, "Test notifications", NotificationManager.IMPORTANCE_DEFAULT))
    }
    if (Build.VERSION.SDK_INT >= 33 && !hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)) return
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Permissions Lab")
        .setContentText("Test notification sent successfully.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()
    manager.notify(1, notification)
}
