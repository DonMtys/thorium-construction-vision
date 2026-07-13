package br.com.wallmeter.domain

import br.com.wallmeter.core.model.PackageSuggestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EstimateCalculatorTest {

    private val delta = 1e-9

    @Test
    fun `fluxo completo com porta calcula litros embalagens e custo`() {
        // Parede 3,00 × 2,50 = 7,50 m²; porta 0,80 × 2,10 = 1,68 m²; líquida 5,82 m²
        val result = EstimateCalculator.calculate(
            netAreaSquareMeters = 5.82,
            coats = 2,
            wastePercentage = 10.0,
            coverageSquareMetersPerLiter = 10.0,
            pricePerLiter = 50.0,
        )
        assertEquals(1.16, result.requiredLiters, delta)          // 1,164 arredondado
        assertEquals(1.28, result.requiredLitersWithWaste, delta) // 1,2804 arredondado
        assertEquals(listOf(PackageSuggestion(0.9, 2)), result.suggestedPackages)
        assertEquals(1.8, result.purchasedLiters, delta)
        assertEquals(90.0, result.estimatedCost!!, delta)         // 1,8 L × R$ 50,00
    }

    @Test
    fun `sem preco o custo estimado e nulo`() {
        val result = EstimateCalculator.calculate(
            netAreaSquareMeters = 10.0,
            coats = 2,
            wastePercentage = 10.0,
            coverageSquareMetersPerLiter = 10.0,
        )
        assertNull(result.estimatedCost)
    }

    // Cenário 13: área líquida zero nunca gera valores negativos
    @Test
    fun `area liquida zero resulta em zero litros e nenhuma embalagem`() {
        val result = EstimateCalculator.calculate(
            netAreaSquareMeters = 0.0,
            coats = 2,
            wastePercentage = 10.0,
            coverageSquareMetersPerLiter = 10.0,
        )
        assertEquals(0.0, result.requiredLiters, delta)
        assertEquals(0.0, result.requiredLitersWithWaste, delta)
        assertTrue(result.suggestedPackages.isEmpty())
    }

    @Test
    fun `entradas invalidas geram erro`() {
        assertThrows(IllegalArgumentException::class.java) {
            EstimateCalculator.calculate(10.0, 0, 10.0, 10.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            EstimateCalculator.calculate(10.0, 2, 10.0, 0.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            EstimateCalculator.calculate(10.0, 2, 101.0, 10.0)
        }
    }
}
