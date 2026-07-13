package br.com.wallmeter.core.math

import java.math.BigDecimal
import java.math.RoundingMode

/** Cálculos de consumo de tinta. Funções puras, testáveis na JVM. */
object PaintCalculator {

    /** requiredLiters = áreaLíquida × demãos ÷ rendimento */
    fun requiredLiters(
        netAreaSquareMeters: Double,
        coats: Int,
        coverageSquareMetersPerLiter: Double,
    ): Double {
        require(netAreaSquareMeters >= 0.0) { "A área líquida não pode ser negativa." }
        require(coats > 0) { "O número de demãos deve ser maior que zero." }
        require(coverageSquareMetersPerLiter > 0.0) { "O rendimento da tinta deve ser maior que zero." }
        return netAreaSquareMeters * coats / coverageSquareMetersPerLiter
    }

    /** requiredLitersWithWaste = litros × (1 + desperdício ÷ 100) */
    fun applyWaste(liters: Double, wastePercentage: Double): Double {
        require(liters >= 0.0) { "A quantidade de litros não pode ser negativa." }
        require(wastePercentage in 0.0..100.0) { "A margem de desperdício deve estar entre 0 e 100." }
        return liters * (1.0 + wastePercentage / 100.0)
    }

    /** Arredonda para 2 casas decimais (HALF_UP), para exibição e custo. */
    fun roundToTwoDecimals(value: Double): Double =
        BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()

    /** Custo = litros comprados × preço por litro. Null quando não há preço. */
    fun estimatedCost(purchasedLiters: Double, pricePerLiter: Double?): Double? {
        if (pricePerLiter == null) return null
        require(pricePerLiter >= 0.0) { "O preço por litro não pode ser negativo." }
        return roundToTwoDecimals(purchasedLiters * pricePerLiter)
    }
}
