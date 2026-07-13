package br.com.wallmeter.domain

import br.com.wallmeter.core.math.PackageSuggester
import br.com.wallmeter.core.math.PaintCalculator
import br.com.wallmeter.core.model.PackageSuggestion

/** Resultado completo de uma estimativa de tinta. */
data class EstimateResult(
    val requiredLiters: Double,
    val requiredLitersWithWaste: Double,
    val suggestedPackages: List<PackageSuggestion>,
    val purchasedLiters: Double,
    val estimatedCost: Double?,
)

/** Caso de uso: calcula a estimativa completa a partir das entradas validadas. */
object EstimateCalculator {

    fun calculate(
        netAreaSquareMeters: Double,
        coats: Int,
        wastePercentage: Double,
        coverageSquareMetersPerLiter: Double,
        packageSizesLiters: List<Double> = PackageSuggester.DEFAULT_SIZES_LITERS,
        pricePerLiter: Double? = null,
    ): EstimateResult {
        val required = PaintCalculator.requiredLiters(
            netAreaSquareMeters = netAreaSquareMeters,
            coats = coats,
            coverageSquareMetersPerLiter = coverageSquareMetersPerLiter,
        )
        val withWaste = PaintCalculator.applyWaste(required, wastePercentage)
        val packages = PackageSuggester.suggest(withWaste, packageSizesLiters)
        val purchasedLiters = packages.sumOf { it.sizeLiters * it.quantity }
        return EstimateResult(
            requiredLiters = PaintCalculator.roundToTwoDecimals(required),
            requiredLitersWithWaste = PaintCalculator.roundToTwoDecimals(withWaste),
            suggestedPackages = packages,
            purchasedLiters = PaintCalculator.roundToTwoDecimals(purchasedLiters),
            estimatedCost = PaintCalculator.estimatedCost(purchasedLiters, pricePerLiter),
        )
    }
}
