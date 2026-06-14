package com.example.photo_gallery

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    onOpenCamera: () -> Unit
) {
    // access android context for media store query
    val context = LocalContext.current

    // holds list of image uris to display
    var images by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // load images once when screen is first composed
    LaunchedEffect(Unit) {
        images = loadImagesFromMediaStore(context)
    }

    Scaffold(
        // top app bar for screen title
        topBar = {
            TopAppBar(
                title = { Text("Photo Gallery") }
            )
        },
        // floating button to open camera screen
        floatingActionButton = {
            FloatingActionButton(onClick = onOpenCamera) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Open camera"
                )
            }
        }
    ) { padding ->

        // show empty state if no images are found
        if (images.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
            ) {
                Text("No photos found. Tap the camera button to take one.")
            }
        } else {
            // display images in a responsive grid layout
            LazyVerticalGrid(
                columns = GridCells.Adaptive(120.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(images) { uri ->
                    Card {
                        // coil loads images asynchronously with caching
                        AsyncImage(
                            model = uri,
                            contentDescription = "Gallery image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                    }
                }
            }
        }
    }
}