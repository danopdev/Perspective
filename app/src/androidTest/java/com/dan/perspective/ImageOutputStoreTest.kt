package com.dan.perspective

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ImageOutputStoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun savesImageAndCopiesExif() {
        val source = File.createTempFile("source_", ".jpg", context.cacheDir)
        val bitmap = Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888)
        var savedUri: Uri? = null
        try {
            source.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
            ExifInterface(source).apply {
                setAttribute(ExifInterface.TAG_MAKE, "Perspective test")
                saveAttributes()
            }
            val uri = ImageOutputStore.save(context, bitmap, 90, "perspective-test-${UUID.randomUUID()}", Uri.fromFile(source))
            savedUri = uri
            context.contentResolver.openInputStream(uri)!!.use { assertNotNull(BitmapFactory.decodeStream(it)) }
            context.contentResolver.openInputStream(uri)!!.use {
                assertEquals("Perspective test", ExifInterface(it).getAttribute(ExifInterface.TAG_MAKE))
            }
        } finally {
            bitmap.recycle()
            source.delete()
            savedUri?.let { context.contentResolver.delete(it, null, null) }
        }
    }

    @Test
    fun publishesSeparateImagesInPictures() {
        val bitmap = Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888)
        val name = "perspective-test-${UUID.randomUUID()}"
        val uris = mutableListOf<Uri>()
        try {
            repeat(2) {
                uris += ImageOutputStore.save(context, bitmap, 90, name, null)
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
    fun metadataFailureDoesNotPublishImage() {
        val bitmap = Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888)
        val name = "perspective-test-${UUID.randomUUID()}"
        try {
            val missingSource = Uri.fromFile(File(context.cacheDir, "missing-${UUID.randomUUID()}.jpg"))
            try {
                ImageOutputStore.save(context, bitmap, 90, name, missingSource)
                fail("Expected metadata read to fail")
            } catch (_: java.io.FileNotFoundException) {
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    arrayOf(MediaStore.Images.Media._ID),
                    "${MediaStore.Images.Media.DISPLAY_NAME} = ?",
                    arrayOf("$name.jpg"),
                    null
                )!!.use { assertEquals(0, it.count) }
            }
        } finally {
            bitmap.recycle()
        }
    }
}
