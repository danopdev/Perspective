package com.dan.perspective

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import org.opencv.core.Mat

object ImageSaveManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun save(
        context: Context,
        input: Mat?,
        cached: Bitmap?,
        points: PerspectivePoints,
        width: Int,
        height: Int,
        crop: Boolean,
        quality: Int,
        name: String,
        metadata: Result<Map<String, String>>,
        settings: Settings
    ): Deferred<Uri> {
        val appContext = context.applicationContext
        return scope.async {
            try {
                val exif = metadata.getOrThrow()
                val bitmap = cached ?: ImageProcessor.render(requireNotNull(input), points, crop)
                val uri = try {
                    ImageOutputStore.save(appContext, bitmap, quality, name, exif)
                } finally {
                    if (cached == null) bitmap.recycle()
                }
                withContext(Dispatchers.Main) {
                    settings.savePerspective(points, width, height)
                    Toast.makeText(appContext, "Saved to Pictures/Perspective", Toast.LENGTH_LONG).show()
                }
                uri
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ImageSaveManager", "Failed to save image", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(appContext, "Failed to save", Toast.LENGTH_LONG).show()
                }
                throw e
            } finally {
                input?.release()
            }
        }
    }
}
