package com.dan.perspective

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DetectionGeometryTest {
    private val valid = listOf(
        DetectedPoint(10f, 20f), DetectedPoint(90f, 10f),
        DetectedPoint(80f, 90f), DetectedPoint(20f, 80f)
    )

    @Test
    fun acceptsValidPerspectiveAndImageEdges() {
        assertEquals(valid, validatedDetection(valid, 100, 100))
        val edges = listOf(
            DetectedPoint(0f, 0f), DetectedPoint(100f, 0f),
            DetectedPoint(100f, 100f), DetectedPoint(0f, 100f)
        )
        assertEquals(edges, validatedDetection(edges, 100, 100))
    }

    @Test
    fun rejectsMissingNonFiniteAndOutOfBoundsIntersections() {
        for (corner in listOf(null, DetectedPoint(Float.NaN, 0f), DetectedPoint(0f, Float.POSITIVE_INFINITY),
                DetectedPoint(-0.1f, 20f), DetectedPoint(101f, 20f), DetectedPoint(20f, 101f))) {
            assertNull(validatedDetection(listOf(corner) + valid.drop(1), 100, 100))
        }
    }

    @Test
    fun rejectsCrossedConcaveAndDegenerateCorners() {
        val invalid = listOf(
            listOf(valid[0], valid[2], valid[1], valid[3]),
            listOf(DetectedPoint(0f, 0f), DetectedPoint(90f, 0f),
                DetectedPoint(10f, 10f), DetectedPoint(0f, 90f)),
            listOf(DetectedPoint(0f, 0f), DetectedPoint(50f, 0f),
                DetectedPoint(100f, 0f), DetectedPoint(0f, 90f)),
            listOf(DetectedPoint(10f, 10f), DetectedPoint(90f, 10f),
                DetectedPoint(90f, 10.1f), DetectedPoint(10f, 90f))
        )
        for (corners in invalid) assertNull(validatedDetection(corners, 100, 100))
    }

    @Test
    fun rejectsPerspectiveTooSmallToCrop() {
        val narrow = listOf(
            DetectedPoint(10f, 10f), DetectedPoint(13f, 10f),
            DetectedPoint(13f, 90f), DetectedPoint(10f, 90f)
        )
        assertNull(validatedDetection(narrow, 100, 100))
        val minimum = listOf(
            DetectedPoint(10f, 10f), DetectedPoint(14f, 10f),
            DetectedPoint(14f, 90f), DetectedPoint(10f, 90f)
        )
        assertEquals(minimum, validatedDetection(minimum, 100, 100))
        val short = listOf(
            DetectedPoint(10f, 10f), DetectedPoint(90f, 10f),
            DetectedPoint(90f, 13f), DetectedPoint(10f, 13f)
        )
        assertNull(validatedDetection(short, 100, 100))
    }

    @Test
    fun requiresAtLeastOnePixelBetweenCornerAndEdge() {
        fun corners(y: Float) = listOf(
            DetectedPoint(0f, 0f), DetectedPoint(90f, 0f),
            DetectedPoint(90f, y), DetectedPoint(0f, 90f)
        )
        assertNull(validatedDetection(corners(0.9f), 100, 100))
        assertEquals(corners(1f), validatedDetection(corners(1f), 100, 100))
    }
}
