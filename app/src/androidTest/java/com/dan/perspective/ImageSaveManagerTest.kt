package com.dan.perspective

import android.graphics.Bitmap
import android.graphics.PointF
import android.net.Uri
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class ImageSaveManagerTest {
    @Test
    fun saveContinuesAfterActivityCloses() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val started = CountDownLatch(1)
        val proceed = CountDownLatch(1)
        var task: Deferred<Uri>? = null
        var saved: Uri? = null
        var closed = false
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            val metadata = object : AbstractMap<String, String>() {
                override val entries: Set<Map.Entry<String, String>>
                    get() {
                        started.countDown()
                        if (!proceed.await(30, TimeUnit.SECONDS)) throw IOException("Timed out waiting for activity close")
                        return emptySet()
                    }
            }
            scenario.onActivity { activity ->
                val points = PerspectivePoints(
                    PointF(0f, 0f), PointF(7f, 0f), PointF(0f, 7f), PointF(7f, 7f)
                )
                task = ImageSaveManager.save(
                    activity.applicationContext, null, bitmap, points, 8, 8, false, 90,
                    "perspective-test-${UUID.randomUUID()}", Result.success(metadata), Settings(activity)
                )
            }
            assertTrue("Save did not start", started.await(20, TimeUnit.SECONDS))
            scenario.close()
            closed = true
            proceed.countDown()
            saved = runBlocking { withTimeout(30_000) { requireNotNull(task).await() } }
            assertTrue(context.contentResolver.openInputStream(saved!!)?.use { it.read() >= 0 } == true)
        } finally {
            proceed.countDown()
            if (!closed) scenario.close()
            if (saved == null && task != null) {
                saved = runBlocking { runCatching { withTimeout(30_000) { task!!.await() } }.getOrNull() }
            }
            saved?.let { context.contentResolver.delete(it, null, null) }
            bitmap.recycle()
        }
    }
}
