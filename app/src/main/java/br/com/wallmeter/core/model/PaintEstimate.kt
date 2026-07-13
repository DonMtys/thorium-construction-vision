package br.com.wallmeter.core.model

/** Quantidade de embalagens de um determinado tamanho. */
data class PackageSuggestion(
    val sizeLiters: Double,
    val quantity: Int,
)

/** Estimativa de tinta para uma parede. */
data class PaintEstimate(
    val wallMeasurementId: Long = 0L,
    val coats: Int,
    val wastePercentage: Double,
    val requiredLiters: Double,
    val requiredLitersWithWaste: Double,
    val suggestedPackages: List<PackageSuggestion>,
    val estimatedCost: Double? = null,
)
