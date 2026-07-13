package br.com.wallmeter.feature.camerameasurement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WallMaskGeometryTest {
    @Test fun `suggests quad from largest wall component`() {
        val width = 20
        val height = 20
        val labels = ByteArray(width * height) { 127.toByte() }
        for (y in 3..17) for (x in 2..18) labels[y * width + x] = SceneClass.WALL.ade20kId.toByte()
        val quad = WallMaskGeometry.suggestQuad(labels, width, height, 200, 100)
        assertNotNull(quad)
        assertEquals(20f, quad!!.topLeft.x, 0.01f)
        assertEquals(15f, quad.topLeft.y, 0.01f)
        assertEquals(190f, quad.bottomRight.x, 0.01f)
        assertEquals(90f, quad.bottomRight.y, 0.01f)
    }

    @Test fun `ignores small false positive`() {
        val labels = ByteArray(100) { 127.toByte() }
        labels[11] = SceneClass.WALL.ade20kId.toByte()
        assertNull(WallMaskGeometry.suggestQuad(labels, 10, 10, 100, 100))
    }

    @Test fun `calculates wall coverage`() {
        assertEquals(0.5, WallMaskGeometry.coverage(byteArrayOf(0, 0, 3, 5)), 0.001)
    }
}
