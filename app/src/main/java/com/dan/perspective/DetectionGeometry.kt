package com.dan.perspective

internal data class DetectedPoint(val x: Float, val y: Float)

internal fun validatedDetection(
    corners: List<DetectedPoint?>,
    width: Int,
    height: Int
): List<DetectedPoint>? {
    if (corners.size != 4 || width <= 0 || height <= 0 || corners.any { it == null }) return null
    val points = corners.filterNotNull()
    if (points.any { !it.x.isFinite() || !it.y.isFinite() || it.x < 0f || it.y < 0f ||
                it.x > width || it.y > height }) return null

    val (leftTop, rightTop, rightBottom, leftBottom) = points
    if (leftTop.x >= rightTop.x || leftBottom.x >= rightBottom.x ||
        leftTop.y >= leftBottom.y || rightTop.y >= rightBottom.y) return null

    for (i in points.indices) {
        val a = points[i]
        val b = points[(i + 1) % points.size]
        val c = points[(i + 2) % points.size]
        val dx = b.x.toDouble() - a.x
        val dy = b.y.toDouble() - a.y
        val cross = dx * (c.y.toDouble() - b.y) - dy * (c.x.toDouble() - b.x)
        // A corner less than one pixel from an edge is effectively degenerate.
        if (cross <= 0.0 || cross * cross < dx * dx + dy * dy) return null
    }

    val left = (leftTop.x + leftBottom.x) / 2.0
    val right = (rightTop.x + rightBottom.x) / 2.0
    val top = (leftTop.y + rightTop.y) / 2.0
    val bottom = (leftBottom.y + rightBottom.y) / 2.0
    if (right.toInt() - left.toInt() <= 3 || bottom.toInt() - top.toInt() <= 3) return null

    return points
}
