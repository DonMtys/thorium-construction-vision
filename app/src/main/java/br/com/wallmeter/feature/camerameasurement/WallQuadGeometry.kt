package br.com.wallmeter.feature.camerameasurement

import kotlin.math.hypot

data class QuadPoint(val x: Float, val y: Float)

data class WallQuad(
    val topLeft: QuadPoint,
    val topRight: QuadPoint,
    val bottomRight: QuadPoint,
    val bottomLeft: QuadPoint,
) {
    fun estimatedHeightMeters(referenceWidthMeters: Double): Double {
        if (referenceWidthMeters <= 0.0) return 0.0
        val widthPixels = (distance(topLeft, topRight) + distance(bottomLeft, bottomRight)) / 2.0
        val heightPixels = (distance(topLeft, bottomLeft) + distance(topRight, bottomRight)) / 2.0
        if (widthPixels <= 0.0) return 0.0
        return referenceWidthMeters * heightPixels / widthPixels
    }

    fun points(): List<QuadPoint> = listOf(topLeft, topRight, bottomRight, bottomLeft)

    fun withPoint(index: Int, point: QuadPoint): WallQuad = when (index) {
        0 -> copy(topLeft = point)
        1 -> copy(topRight = point)
        2 -> copy(bottomRight = point)
        3 -> copy(bottomLeft = point)
        else -> this
    }

    private fun distance(a: QuadPoint, b: QuadPoint): Double =
        hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble())
}
