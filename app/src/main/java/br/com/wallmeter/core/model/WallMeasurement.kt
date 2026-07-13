package br.com.wallmeter.core.model

/** Medição manual de uma parede, em metros e metros quadrados. */
data class WallMeasurement(
    val id: Long = 0L,
    val projectId: Long = 0L,
    val widthMeters: Double,
    val heightMeters: Double,
    val grossAreaSquareMeters: Double,
    val openingsAreaSquareMeters: Double,
    val netAreaSquareMeters: Double,
    val createdAt: Long,
)
