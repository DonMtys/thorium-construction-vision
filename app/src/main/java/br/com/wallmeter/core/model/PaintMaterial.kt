package br.com.wallmeter.core.model

/**
 * Tinta escolhida pelo usuário.
 * Decisão D3 (PLAN.md): o preço é tratado como preço por litro,
 * pois as embalagens sugeridas variam de tamanho.
 */
data class PaintMaterial(
    val id: Long = 0L,
    val brand: String? = null,
    val productName: String? = null,
    val coverageSquareMetersPerLiter: Double,
    val packageSizesLiters: List<Double>,
    val pricePerLiter: Double? = null,
)
