package br.com.wallmeter.feature.camerameasurement

import kotlin.math.hypot

object ArucoMarkerConfig {
    const val EXPECTED_ID = 0
    const val PHYSICAL_SIZE_METERS = 0.15
    const val DICTIONARY_NAME = "DICT_4X4_50"
}

data class MarkerDetectionResult(
    val id: Int,
    val corners: List<QuadPoint>,
    val center: QuadPoint,
    val widthPixels: Double,
    val heightPixels: Double,
    val orientationDegrees: Double,
    val quality: Double,
    val frameWidth: Int,
    val frameHeight: Int,
    val timestampMillis: Long = System.currentTimeMillis(),
)

data class MeasurementScale(
    val pixelsPerMeter: Double,
    val markerSizeMeters: Double,
)

sealed interface CameraMeasurementState {
    data object Searching : CameraMeasurementState
    data class Detected(val result: MarkerDetectionResult, val scale: MeasurementScale) : CameraMeasurementState
    data class Unstable(val reason: String, val lastResult: MarkerDetectionResult? = null) : CameraMeasurementState
    data class Error(val message: String) : CameraMeasurementState
}

object MeasurementScaleCalculator {
    private const val MIN_MARKER_PIXELS = 12.0

    fun fromMarker(markerPixelSize: Double, physicalSizeMeters: Double): MeasurementScale? {
        if (!markerPixelSize.isFinite() || !physicalSizeMeters.isFinite()) return null
        if (markerPixelSize < MIN_MARKER_PIXELS || physicalSizeMeters <= 0.0) return null
        val pixelsPerMeter = markerPixelSize / physicalSizeMeters
        return pixelsPerMeter.takeIf { it.isFinite() && it > 0.0 }?.let {
            MeasurementScale(it, physicalSizeMeters)
        }
    }

    fun wallMeasurements(quad: WallQuad, scale: MeasurementScale): Pair<Double, Double>? {
        if (!scale.pixelsPerMeter.isFinite() || scale.pixelsPerMeter <= 0.0) return null
        val widthPixels = average(
            distance(quad.topLeft, quad.topRight),
            distance(quad.bottomLeft, quad.bottomRight),
        )
        val heightPixels = average(
            distance(quad.topLeft, quad.bottomLeft),
            distance(quad.topRight, quad.bottomRight),
        )
        val width = widthPixels / scale.pixelsPerMeter
        val height = heightPixels / scale.pixelsPerMeter
        return if (width.isFinite() && height.isFinite() && width > 0.0 && height > 0.0) width to height else null
    }

    private fun average(a: Double, b: Double) = (a + b) / 2.0
    private fun distance(a: QuadPoint, b: QuadPoint) = hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble())
}
