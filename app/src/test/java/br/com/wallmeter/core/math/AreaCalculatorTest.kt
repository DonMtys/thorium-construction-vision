package br.com.wallmeter.core.math

import br.com.wallmeter.core.model.Opening
import br.com.wallmeter.core.model.OpeningType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AreaCalculatorTest {

    private val delta = 1e-9

    // Cenário 1: parede sem abertura
    @Test
    fun `parede sem abertura usa a area bruta como area liquida`() {
        val grossArea = AreaCalculator.grossArea(3.0, 2.5)
        assertEquals(7.5, grossArea, delta)
        assertEquals(7.5, AreaCalculator.netArea(grossArea, 0.0), delta)
    }

    // Cenário 2: parede com uma porta
    @Test
    fun `parede com uma porta desconta a area da porta`() {
        val grossArea = AreaCalculator.grossArea(3.0, 2.5)
        val door = Opening(type = OpeningType.DOOR, widthMeters = 0.8, heightMeters = 2.1)
        val openingsArea = AreaCalculator.totalOpeningsArea(listOf(door))
        assertEquals(1.68, openingsArea, delta)
        assertEquals(5.82, AreaCalculator.netArea(grossArea, openingsArea), delta)
    }

    // Cenário 3: parede com uma janela
    @Test
    fun `parede com uma janela desconta a area da janela`() {
        val grossArea = AreaCalculator.grossArea(3.0, 2.5)
        val window = Opening(type = OpeningType.WINDOW, widthMeters = 1.2, heightMeters = 1.0)
        val openingsArea = AreaCalculator.totalOpeningsArea(listOf(window))
        assertEquals(1.2, openingsArea, delta)
        assertEquals(6.3, AreaCalculator.netArea(grossArea, openingsArea), delta)
    }

    // Cenário 4: parede com porta e janela
    @Test
    fun `parede com porta e janela desconta as duas areas`() {
        val grossArea = AreaCalculator.grossArea(3.0, 2.5)
        val openings = listOf(
            Opening(type = OpeningType.DOOR, widthMeters = 0.8, heightMeters = 2.1),
            Opening(type = OpeningType.WINDOW, widthMeters = 1.2, heightMeters = 1.0),
        )
        val openingsArea = AreaCalculator.totalOpeningsArea(openings)
        assertEquals(2.88, openingsArea, delta)
        assertEquals(4.62, AreaCalculator.netArea(grossArea, openingsArea), delta)
    }

    // Cenários 5 e 13: abertura maior que a parede -> área líquida nunca negativa
    @Test
    fun `abertura maior que a parede resulta em area liquida zero e nunca negativa`() {
        val grossArea = AreaCalculator.grossArea(2.0, 2.0)
        val bigOpening = Opening(type = OpeningType.OTHER, widthMeters = 3.0, heightMeters = 3.0)
        val openingsArea = AreaCalculator.totalOpeningsArea(listOf(bigOpening))
        val netArea = AreaCalculator.netArea(grossArea, openingsArea)
        assertEquals(0.0, netArea, delta)
        assert(netArea >= 0.0)
    }

    @Test
    fun `medidas invalidas de parede geram erro`() {
        assertThrows(IllegalArgumentException::class.java) { AreaCalculator.grossArea(0.0, 2.5) }
        assertThrows(IllegalArgumentException::class.java) { AreaCalculator.grossArea(3.0, -1.0) }
        assertThrows(IllegalArgumentException::class.java) { AreaCalculator.openingArea(0.0, 1.0) }
    }
}
