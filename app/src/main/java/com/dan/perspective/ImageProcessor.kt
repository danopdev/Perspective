package com.dan.perspective

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.CvType.CV_32FC2
import org.opencv.core.Mat
import org.opencv.core.Rect
import org.opencv.imgproc.Imgproc.INTER_LANCZOS4
import org.opencv.imgproc.Imgproc.getPerspectiveTransform
import org.opencv.imgproc.Imgproc.warpPerspective

object ImageProcessor {
    private inline fun <T> withWarped(input: Mat, points: PerspectivePoints, block: (Mat, Mat) -> T): T {
        val source = Mat(4, 1, CV_32FC2)
        val destination = Mat(4, 1, CV_32FC2)
        val output = Mat()
        var transform: Mat? = null
        var cropped: Mat? = null
        try {
            source.put(
                0, 0,
                points.pointLeftTop.x.toDouble(), points.pointLeftTop.y.toDouble(),
                points.pointRightTop.x.toDouble(), points.pointRightTop.y.toDouble(),
                points.pointRightBottom.x.toDouble(), points.pointRightBottom.y.toDouble(),
                points.pointLeftBottom.x.toDouble(), points.pointLeftBottom.y.toDouble()
            )
            val left = (points.pointLeftTop.x + points.pointLeftBottom.x) / 2.0
            val right = (points.pointRightTop.x + points.pointRightBottom.x) / 2.0
            val top = (points.pointLeftTop.y + points.pointRightTop.y) / 2.0
            val bottom = (points.pointLeftBottom.y + points.pointRightBottom.y) / 2.0
            destination.put(0, 0, left, top, right, top, right, bottom, left, bottom)
            transform = getPerspectiveTransform(source, destination)
            warpPerspective(input, output, transform, input.size(), INTER_LANCZOS4)

            val leftInt = left.toInt() + 1
            val rightInt = right.toInt() - 1
            val topInt = top.toInt() + 1
            val bottomInt = bottom.toInt() - 1
            cropped = Mat(output, Rect(leftInt, topInt, rightInt - leftInt - 1, bottomInt - topInt - 1))
            return block(output, cropped)
        } finally {
            cropped?.release()
            transform?.release()
            output.release()
            destination.release()
            source.release()
        }
    }

    private fun toBitmap(image: Mat): Bitmap {
        val bitmap = Bitmap.createBitmap(image.cols(), image.rows(), Bitmap.Config.ARGB_8888)
        try {
            Utils.matToBitmap(image, bitmap)
            return bitmap
        } catch (e: Exception) {
            bitmap.recycle()
            throw e
        }
    }

    fun preview(input: Mat, points: PerspectivePoints): Pair<Bitmap, Bitmap> =
        withWarped(input, points) { full, cropped ->
            val bitmap = toBitmap(full)
            try {
                Pair(bitmap, toBitmap(cropped))
            } catch (e: Exception) {
                bitmap.recycle()
                throw e
            }
        }

    fun render(input: Mat, points: PerspectivePoints, crop: Boolean): Bitmap =
        withWarped(input, points) { full, cropped -> toBitmap(if (crop) cropped else full) }
}
