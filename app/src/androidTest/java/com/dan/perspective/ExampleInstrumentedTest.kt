package com.dan.perspective

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.graphics.Bitmap
import android.graphics.Color
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.dan.perspective", appContext.packageName)
    }

    @Test
    fun nativePerspectiveTransformPreservesImage() {
        System.loadLibrary("opencv_java4")
        val bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
        val source = Mat()
        val output = Mat()
        val points = MatOfPoint2f(Point(0.0, 0.0), Point(3.0, 0.0), Point(3.0, 3.0), Point(0.0, 3.0))
        var transform: Mat? = null
        try {
            bitmap.eraseColor(Color.RED)
            Utils.bitmapToMat(bitmap, source)
            transform = Imgproc.getPerspectiveTransform(points, points)
            Imgproc.warpPerspective(source, output, transform, Size(4.0, 4.0))
            assertEquals(0.0, Core.norm(source, output, Core.NORM_INF), 0.0)
        } finally {
            transform?.release()
            points.release()
            output.release()
            source.release()
            bitmap.recycle()
        }
    }
}