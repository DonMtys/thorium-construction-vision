package br.com.wallmeter.feature.camerameasurement

import org.junit.Assert.assertEquals
import org.junit.Test

class WallQuadGeometryTest {
    @Test
    fun `calcula altura pela proporcao media do quadrilatero`() {
        val quad = WallQuad(
            topLeft = QuadPoint(0f, 0f),
            topRight = QuadPoint(400f, 0f),
            bottomRight = QuadPoint(400f, 300f),
            bottomLeft = QuadPoint(0f, 300f),
        )

        assertEquals(3.0, quad.estimatedHeightMeters(4.0), 0.0001)
    }

    @Test
    fun `largura invalida nao produz medida`() {
        val quad = WallQuad(QuadPoint(0f, 0f), QuadPoint(1f, 0f), QuadPoint(1f, 1f), QuadPoint(0f, 1f))
        assertEquals(0.0, quad.estimatedHeightMeters(0.0), 0.0)
    }
}
