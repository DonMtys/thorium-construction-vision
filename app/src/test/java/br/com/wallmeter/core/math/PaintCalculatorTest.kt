package br.com.wallmeter.core.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class PaintCalculatorTest {

    private val delta = 1e-9

    @Test
    fun `litros necessarios seguem a formula area x demaos dividido pelo rendimento`() {
        assertEquals(2.0, PaintCalculator.requiredLiters(10.0, 2, 10.0), delta)
        assertEquals(1.164, PaintCalculator.requiredLiters(5.82, 2, 10.0), delta)
    }

    // Cenário 6: rendimento inválido
    @Test
    fun `rendimento invalido gera erro`() {
        assertThrows(IllegalArgumentException::class.java) {
            PaintCalculator.requiredLiters(10.0, 2, 0.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            PaintCalculator.requiredLiters(10.0, 2, -5.0)
        }
    }

    // Cenário 7: número de demãos igual a zero
    @Test
    fun `numero de demaos igual a zero gera erro`() {
        assertThrows(IllegalArgumentException::class.java) {
            PaintCalculator.requiredLiters(10.0, 0, 10.0)
        }
    }

    // Cenário 8: margem de desperdício
    @Test
    fun `margem de desperdicio aplica o percentual sobre os litros`() {
        assertEquals(11.0, PaintCalculator.applyWaste(10.0, 10.0), delta)
        assertEquals(10.0, PaintCalculator.applyWaste(10.0, 0.0), delta)
        assertEquals(20.0, PaintCalculator.applyWaste(10.0, 100.0), delta)
    }

    @Test
    fun `margem de desperdicio fora de 0 a 100 gera erro`() {
        assertThrows(IllegalArgumentException::class.java) { PaintCalculator.applyWaste(10.0, -1.0) }
        assertThrows(IllegalArgumentException::class.java) { PaintCalculator.applyWaste(10.0, 150.0) }
    }

    // Cenário 10: arredondamento
    @Test
    fun `arredondamento usa duas casas decimais com HALF_UP`() {
        assertEquals(1.23, PaintCalculator.roundToTwoDecimals(1.234), delta)
        assertEquals(1.24, PaintCalculator.roundToTwoDecimals(1.236), delta)
        assertEquals(1.01, PaintCalculator.roundToTwoDecimals(1.005), delta)
        assertEquals(3.33, PaintCalculator.roundToTwoDecimals(10.0 / 3.0), delta)
    }

    // Cenário 12: cálculo de custo
    @Test
    fun `custo estimado multiplica litros comprados pelo preco por litro`() {
        assertEquals(1941.84, PaintCalculator.estimatedCost(21.6, 89.9)!!, delta)
        assertEquals(0.0, PaintCalculator.estimatedCost(0.0, 50.0)!!, delta)
    }

    @Test
    fun `custo estimado e nulo sem preco`() {
        assertNull(PaintCalculator.estimatedCost(21.6, null))
    }
}
