package com.dan.perspective

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ImageOutputStoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun writesDocumentAndCopiesExif() {
        val source = File.createTempFile("source_", ".jpg", context.cacheDir)
        val directory = requireNotNull(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES))
        val destination = File.createTempFile("destination_", ".jpg", directory)
        val bitmap = Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888)
        try {
            source.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
            ExifInterface(source).apply {
                setAttribute(ExifInterface.TAG_MAKE, "Perspective test")
                saveAttributes()
            }
            val destinationUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", destination)
            ImageOutputStore.save(context, bitmap, 90, "test", Uri.fromFile(source), destinationUri)
            assertNotNull(BitmapFactory.decodeFile(destination.path))
            assertEquals("Perspective test", ExifInterface(destination).getAttribute(ExifInterface.TAG_MAKE))
        } finally {
            bitmap.recycle()
            source.delete()
            destination.delete()
        }
    }

    @Test
    fun publishesSeparateImagesInPictures() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
        val bitmap = Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888)
        val name = "perspective-test-${UUID.randomUUID()}"
        val uris = mutableListOf<Uri>()
        try {
            repeat(2) {
                uris += ImageOutputStore.save(context, bitmap, 90, name, null, null)
            }
            assertNotEquals(uris[0], uris[1])
            val names = uris.map { uri ->
                context.contentResolver.query(
                    uri,
                    arrayOf(MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.RELATIVE_PATH, MediaStore.Images.Media.IS_PENDING),
                    null, null, null
                )!!.use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("Pictures/Perspective/", cursor.getString(1))
                    assertEquals(0, cursor.getInt(2))
                    cursor.getString(0)
                }
            }
            assertNotEquals(names[0], names[1])
        } finally {
            uris.forEach { context.contentResolver.delete(it, null, null) }
            bitmap.recycle()
        }
    }

    @Test
    fun metadataFailureDoesNotOverwriteDocument() {
        val directory = requireNotNull(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES))
        val destination = File.createTempFile("destination_", ".jpg", directory)
        val bitmap = Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888)
        try {
            destination.writeText("existing")
            val destinationUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", destination)
            val missingSource = Uri.fromFile(File(context.cacheDir, "missing-${UUID.randomUUID()}.jpg"))
            try {
                ImageOutputStore.save(context, bitmap, 90, "test", missingSource, destinationUri)
                fail("Expected metadata read to fail")
            } catch (_: java.io.FileNotFoundException) {
                assertEquals("existing", destination.readText())
            }
        } finally {
            bitmap.recycle()
            destination.delete()
        }
    }
}
