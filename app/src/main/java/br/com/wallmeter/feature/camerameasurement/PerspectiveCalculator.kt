package br.com.wallmeter.feature.camerameasurement

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

object PerspectiveCalculator {
    fun orderCorners(points: List<QuadPoint>): List<QuadPoint>? {
        if (points.size != 4 || points.any { !it.x.isFinite() || !it.y.isFinite() }) return null
        val centerX = points.map { it.x }.average()
        val centerY = points.map { it.y }.average()
        val circular = points.sortedBy { atan2((it.y - centerY).toDouble(), (it.x - centerX).toDouble()) }
        val start = circular.indices.minByOrNull { circular[it].x + circular[it].y } ?: return null
        val rotated = List(4) { circular[(start + it) % 4] }
        val ordered = if (signedArea(rotated) > 0.0) rotated else listOf(rotated[0], rotated[3], rotated[2], rotated[1])
        return ordered.takeIf(::isValidQuad)
    }

    fun isValidQuad(points: List<QuadPoint>): Boolean {
        if (points.size != 4 || abs(signedArea(points)) < 25.0) return false
        return points.indices.all { i -> distance(points[i], points[(i + 1) % 4]) >= 5.0 }
    }

    fun isHeavilyDeformed(points: List<QuadPoint>, ratioLimit: Double = 3.0): Boolean {
        if (!isValidQuad(points)) return true
        val edges = points.indices.map { distance(points[it], points[(it + 1) % 4]) }
        return edges.maxOrNull()!! / edges.minOrNull()!! > ratioLimit
    }

    fun edgeDistances(points: List<QuadPoint>): List<Double> =
        if (points.size == 4) points.indices.map { distance(points[it], points[(it + 1) % 4]) } else emptyList()

    private fun signedArea(points: List<QuadPoint>): Double = points.indices.sumOf { index ->
        val current = points[index]
        val next = points[(index + 1) % points.size]
        current.x.toDouble() * next.y - next.x.toDouble() * current.y
    } / 2.0

    private fun distance(a: QuadPoint, b: QuadPoint) = hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble())
}
