package com.example.photo_gallery

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // apply material theme to entire app
            MaterialTheme {

                // controls whether we show camera screen or gallery
                var showCamera by remember { mutableStateOf(false) }

                // build permission list based on android version
                val permissions = buildList {
                    add(Manifest.permission.CAMERA)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        // android 13+ uses new media permission
                        add(Manifest.permission.READ_MEDIA_IMAGES)
                    } else {
                        // older versions use external storage permission
                        add(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }.toTypedArray()

                // tracks whether all required permissions are granted
                var hasPermissions by remember { mutableStateOf(false) }

                // launcher to request multiple permissions at runtime
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { results ->
                    // check if all permissions were granted
                    hasPermissions = results.values.all { it }
                }

                // request permissions when the composable is first launched
                LaunchedEffect(Unit) {
                    permissionLauncher.launch(permissions)
                }

                // show permission UI if not granted
                if (!hasPermissions) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Camera and image permissions are required.")
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { permissionLauncher.launch(permissions) }) {
                            Text("Grant Permissions")
                        }
                    }
                }
                // show camera screen when user taps fab
                else if (showCamera) {
                    CameraScreen(
                        onPhotoCaptured = { showCamera = false },
                        onBack = { showCamera = false }
                    )
                }
                // default screen is gallery
                else {
                    GalleryScreen(
                        onOpenCamera = { showCamera = true }
                    )
                }
            }
        }
    }
}