package br.com.wallmeter.core.model

/** Tipo de abertura descontada da área da parede. */
enum class OpeningType { DOOR, WINDOW, OTHER }

/** Abertura (porta, janela ou outra) em uma parede. */
data class Opening(
    val id: Long = 0L,
    val wallMeasurementId: Long = 0L,
    val type: OpeningType,
    val widthMeters: Double,
    val heightMeters: Double,
    val areaSquareMeters: Double = widthMeters * heightMeters,
)
