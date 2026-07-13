package br.com.wallmeter.core.model

/** Agregado completo de um projeto: tudo o que é salvo e reaberto. */
data class FullProjectData(
    val project: Project,
    val wall: WallMeasurement,
    val openings: List<Opening>,
    val material: PaintMaterial,
    val coats: Int,
    val wastePercentage: Double,
)
