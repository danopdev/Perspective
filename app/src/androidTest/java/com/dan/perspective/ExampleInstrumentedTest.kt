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
import org.opencv.core.Range
import org.opencv.core.CvType
import org.opencv.core.Scalar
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

        @Test
        fun imageSnapshotSurvivesOriginalRelease() {
            System.loadLibrary("opencv_java4")
            val source = Mat(10, 10, CvType.CV_8UC4, Scalar(255.0, 0.0, 0.0, 255.0))
            val snapshot = Mat(source, Range.all(), Range.all())
            val points = PerspectivePoints(
                android.graphics.PointF(0f, 0f), android.graphics.PointF(9f, 0f),
                android.graphics.PointF(0f, 9f), android.graphics.PointF(9f, 9f)
            )
            try {
                source.release()
                val bitmap = ImageProcessor.render(snapshot, points, false)
                try {
                    assertEquals(10, bitmap.width)
                    assertEquals(10, bitmap.height)
                    assertEquals(Color.RED, bitmap.getPixel(5, 5))
                } finally {
                    bitmap.recycle()
                }
            } finally {
                snapshot.release()
                source.release()
            }
        }
    }
}