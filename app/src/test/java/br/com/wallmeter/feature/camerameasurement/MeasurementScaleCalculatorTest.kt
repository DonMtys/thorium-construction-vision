package br.com.wallmeter.feature.camerameasurement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MeasurementScaleCalculatorTest {
    @Test fun `calculates pixels per meter from 15 cm marker`() {
        assertEquals(1000.0, MeasurementScaleCalculator.fromMarker(150.0, 0.15)!!.pixelsPerMeter, 0.001)
    }

    @Test fun `rejects invalid and tiny marker values`() {
        assertNull(MeasurementScaleCalculator.fromMarker(0.0, 0.15))
        assertNull(MeasurementScaleCalculator.fromMarker(10.0, 0.15))
        assertNull(MeasurementScaleCalculator.fromMarker(Double.NaN, 0.15))
        assertNull(MeasurementScaleCalculator.fromMarker(100.0, Double.POSITIVE_INFINITY))
        assertNull(MeasurementScaleCalculator.fromMarker(100.0, -0.15))
    }

    @Test fun `converts wall edges to meters`() {
        val quad = WallQuad(QuadPoint(0f, 0f), QuadPoint(200f, 0f), QuadPoint(200f, 300f), QuadPoint(0f, 300f))
        val measured = MeasurementScaleCalculator.wallMeasurements(quad, MeasurementScale(100.0, 0.15))!!
        assertEquals(2.0, measured.first, 0.001)
        assertEquals(3.0, measured.second, 0.001)
    }
}
