package br.com.wallmeter.feature.camerameasurement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkerStabilizerTest {
    private fun detection(width: Double, time: Long) = MarkerDetectionResult(
        id = 0,
        corners = listOf(QuadPoint(0f, 0f), QuadPoint(width.toFloat(), 0f), QuadPoint(width.toFloat(), width.toFloat()), QuadPoint(0f, width.toFloat())),
        center = QuadPoint((width / 2).toFloat(), (width / 2).toFloat()),
        widthPixels = width,
        heightPixels = width,
        orientationDegrees = 0.0,
        quality = 1.0,
        frameWidth = 640,
        frameHeight = 480,
        timestampMillis = time,
    )

    @Test fun `becomes stable after close samples`() {
        val stabilizer = MarkerStabilizer()
        stabilizer.update(detection(100.0, 0), 0)
        stabilizer.update(detection(102.0, 100), 100)
        val result = stabilizer.update(detection(101.0, 200), 200)
        assertTrue(result is MarkerStabilizer.Result.Stable)
        assertEquals(101.0, (result as MarkerStabilizer.Result.Stable).detection.widthPixels, 0.001)
    }

    @Test fun `rejects outlier`() {
        val stabilizer = MarkerStabilizer()
        stabilizer.update(detection(100.0, 0), 0)
        stabilizer.update(detection(101.0, 100), 100)
        assertTrue(stabilizer.update(detection(200.0, 200), 200) is MarkerStabilizer.Result.Unstable)
    }

    @Test fun `retains temporary loss then returns searching`() {
        val stabilizer = MarkerStabilizer(lossTimeoutMillis = 900)
        stabilizer.update(detection(100.0, 100), 100)
        assertTrue(stabilizer.update(null, 800) is MarkerStabilizer.Result.Unstable)
        assertTrue(stabilizer.update(null, 1100) is MarkerStabilizer.Result.Searching)
    }
}
