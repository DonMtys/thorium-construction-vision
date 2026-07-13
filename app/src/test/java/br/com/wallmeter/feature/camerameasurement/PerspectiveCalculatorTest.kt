package br.com.wallmeter.feature.camerameasurement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerspectiveCalculatorTest {
    @Test fun `orders corners as top left top right bottom right bottom left`() {
        val ordered = PerspectiveCalculator.orderCorners(listOf(QuadPoint(100f, 100f), QuadPoint(0f, 100f), QuadPoint(100f, 0f), QuadPoint(0f, 0f)))!!
        assertEquals(QuadPoint(0f, 0f), ordered[0])
        assertEquals(QuadPoint(100f, 0f), ordered[1])
        assertEquals(QuadPoint(100f, 100f), ordered[2])
        assertEquals(QuadPoint(0f, 100f), ordered[3])
    }

    @Test fun `rejects duplicate and degenerate corners`() {
        assertNull(PerspectiveCalculator.orderCorners(listOf(QuadPoint(0f, 0f), QuadPoint(0f, 0f), QuadPoint(1f, 1f), QuadPoint(2f, 2f))))
    }

    @Test fun `detects heavy deformation`() {
        assertFalse(PerspectiveCalculator.isHeavilyDeformed(listOf(QuadPoint(0f, 0f), QuadPoint(100f, 0f), QuadPoint(100f, 100f), QuadPoint(0f, 100f))))
        assertTrue(PerspectiveCalculator.isHeavilyDeformed(listOf(QuadPoint(0f, 0f), QuadPoint(400f, 0f), QuadPoint(400f, 20f), QuadPoint(0f, 20f))))
    }
}
