package com.dan.perspective

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

object ImageOutputStore {
    fun save(
        context: Context,
        bitmap: Bitmap,
        quality: Int,
        name: String,
        sourceUri: Uri?,
        destinationUri: Uri?
    ): Uri {
        val resolver = context.contentResolver
        val tempFile = File.createTempFile("perspective_", ".jpg", context.cacheDir)
        try {
            tempFile.outputStream().use { output ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) {
                    throw IOException("Could not encode output image")
                }
            }
            sourceUri?.let { ExifTools.copyExif(resolver, it, tempFile) }

            var createdUri: Uri? = null
            try {
                val uri = destinationUri ?: run {
                    check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        "A destination is required on Android 9 and earlier"
                    }
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, "$name.jpg")
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Perspective")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    (resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IOException("Could not create output image")).also { createdUri = it }
                }
                val output = resolver.openOutputStream(uri, "wt")
                    ?: throw FileNotFoundException("Could not open output image")
                output.use { dest -> tempFile.inputStream().use { it.copyTo(dest) } }
                if (createdUri != null) {
                    val published = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                    check(resolver.update(uri, published, null, null) == 1) { "Could not publish output image" }
                }
                return uri
            } catch (e: Exception) {
                createdUri?.let { uri ->
                    try {
                        if (resolver.delete(uri, null, null) != 1) {
                            e.addSuppressed(IOException("Could not remove incomplete output image"))
                        }
                    } catch (cleanupError: Exception) {
                        e.addSuppressed(cleanupError)
                    }
                }
                throw e
            }
        } finally {
            if (!tempFile.delete()) {
                android.util.Log.w("ImageOutputStore", "Could not delete temporary image: $tempFile")
            }
        }
    }
}
