package br.com.wallmeter.feature.camerameasurement

import org.opencv.core.Mat
import org.opencv.core.Point
import org.opencv.objdetect.Objdetect
import kotlin.math.atan2
import kotlin.math.hypot

class ArucoDetector(
    private val expectedId: Int = ArucoMarkerConfig.EXPECTED_ID,
) {
    private val dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_4X4_50)
    private val detector = org.opencv.objdetect.ArucoDetector(dictionary)

    fun detect(frame: Mat, timestampMillis: Long = System.currentTimeMillis()): MarkerDetectionResult? {
        if (frame.empty()) return null
        val corners = mutableListOf<Mat>()
        val ids = Mat()
        val rejected = mutableListOf<Mat>()
        return try {
            detector.detectMarkers(frame, corners, ids, rejected)
            val row = (0 until ids.rows()).firstOrNull { ids.get(it, 0)?.firstOrNull()?.toInt() == expectedId }
                ?: return null
            val ordered = readCorners(corners[row]) ?: return null
            val top = distance(ordered[0], ordered[1])
            val right = distance(ordered[1], ordered[2])
            val bottom = distance(ordered[2], ordered[3])
            val left = distance(ordered[3], ordered[0])
            val width = (top + bottom) / 2.0
            val height = (left + right) / 2.0
            val minEdge = minOf(top, right, bottom, left)
            val maxEdge = maxOf(top, right, bottom, left)
            MarkerDetectionResult(
                id = expectedId,
                corners = ordered,
                center = QuadPoint(ordered.map { it.x }.average().toFloat(), ordered.map { it.y }.average().toFloat()),
                widthPixels = width,
                heightPixels = height,
                orientationDegrees = Math.toDegrees(atan2((ordered[1].y - ordered[0].y).toDouble(), (ordered[1].x - ordered[0].x).toDouble())),
                quality = if (maxEdge > 0.0) (minEdge / maxEdge).coerceIn(0.0, 1.0) else 0.0,
                frameWidth = frame.cols(),
                frameHeight = frame.rows(),
                timestampMillis = timestampMillis,
            )
        } finally {
            ids.release()
            corners.forEach(Mat::release)
            rejected.forEach(Mat::release)
        }
    }

    private fun readCorners(mat: Mat): List<QuadPoint>? {
        val points = mutableListOf<QuadPoint>()
        for (index in 0 until 4) {
            val value = when {
                mat.rows() == 1 -> mat.get(0, index)
                mat.cols() == 1 -> mat.get(index, 0)
                else -> null
            } ?: return null
            if (value.size < 2) return null
            points += QuadPoint(value[0].toFloat(), value[1].toFloat())
        }
        return PerspectiveCalculator.orderCorners(points)
    }

    private fun distance(a: QuadPoint, b: QuadPoint) = hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble())
}
