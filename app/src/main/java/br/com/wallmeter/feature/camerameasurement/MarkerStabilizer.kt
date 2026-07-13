package br.com.wallmeter.feature.camerameasurement

import kotlin.math.abs

class MarkerStabilizer(
    private val windowSize: Int = 5,
    private val maxRelativeDeviation: Double = 0.12,
    private val lossTimeoutMillis: Long = 900L,
) {
    sealed interface Result {
        data class Stable(val detection: MarkerDetectionResult) : Result
        data class Unstable(val lastDetection: MarkerDetectionResult?) : Result
        data object Searching : Result
    }

    private val samples = ArrayDeque<MarkerDetectionResult>()
    private var lastSeenMillis = Long.MIN_VALUE

    fun update(detection: MarkerDetectionResult?, nowMillis: Long): Result {
        if (detection == null) {
            return if (lastSeenMillis != Long.MIN_VALUE && nowMillis - lastSeenMillis <= lossTimeoutMillis) {
                Result.Unstable(samples.lastOrNull())
            } else {
                samples.clear()
                Result.Searching
            }
        }
        val currentMedian = samples.map { it.widthPixels }.medianOrNull()
        if (currentMedian != null && relativeDifference(detection.widthPixels, currentMedian) > maxRelativeDeviation * 2.0) {
            return Result.Unstable(samples.lastOrNull())
        }
        lastSeenMillis = nowMillis
        samples.addLast(detection)
        while (samples.size > windowSize) samples.removeFirst()
        if (samples.size < 3) return Result.Unstable(detection)

        val medianWidth = samples.map { it.widthPixels }.medianOrNull()!!
        val medianHeight = samples.map { it.heightPixels }.medianOrNull()!!
        val stable = samples.all {
            relativeDifference(it.widthPixels, medianWidth) <= maxRelativeDeviation &&
                relativeDifference(it.heightPixels, medianHeight) <= maxRelativeDeviation
        }
        if (!stable) return Result.Unstable(detection)
        val representative = samples.minByOrNull { abs(it.widthPixels - medianWidth) + abs(it.heightPixels - medianHeight) }!!
        return Result.Stable(representative.copy(widthPixels = medianWidth, heightPixels = medianHeight))
    }

    private fun relativeDifference(value: Double, reference: Double): Double =
        if (reference <= 0.0) Double.POSITIVE_INFINITY else abs(value - reference) / reference

    private fun List<Double>.medianOrNull(): Double? {
        if (isEmpty()) return null
        val sorted = sorted()
        return if (sorted.size % 2 == 1) sorted[sorted.size / 2]
        else (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2.0
    }
}
