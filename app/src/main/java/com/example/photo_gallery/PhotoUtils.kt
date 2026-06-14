package com.example.photo_gallery

import android.content.Context
import android.net.Uri
import android.provider.MediaStore

fun loadImagesFromMediaStore(context: Context): List<Uri> {
    // list to hold image uris retrieved from media store
    val images = mutableListOf<Uri>()

    // define which columns we want to query (id + date added)
    val projection = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.DATE_ADDED
    )

    // sort images so newest appear first
    val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

    // query the device's shared image storage
    context.contentResolver.query(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        projection,
        null,
        null,
        sortOrder
    )?.use { cursor ->

        // get column index for image id
        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)

        // iterate through results and build uri list
        while (cursor.moveToNext()) {
            val id = cursor.getLong(idColumn)

            // construct uri for each image using its id
            val uri = Uri.withAppendedPath(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                id.toString()
            )

            images.add(uri)
        }
    }

    return images
}