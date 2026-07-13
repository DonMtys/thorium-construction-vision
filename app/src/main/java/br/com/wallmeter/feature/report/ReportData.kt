package br.com.wallmeter.feature.report

/** Abertura já formatada para o relatório. */
data class ReportOpening(
    val label: String,
    val widthMeters: Double,
    val heightMeters: Double,
    val areaSquareMeters: Double,
)

/** Dados prontos para o relatório em PDF. */
data class ReportData(
    val clientName: String,
    val projectName: String,
    val roomName: String,
    val wallWidthMeters: Double,
    val wallHeightMeters: Double,
    val grossAreaSquareMeters: Double,
    val openings: List<ReportOpening>,
    val openingsAreaSquareMeters: Double,
    val netAreaSquareMeters: Double,
    val coverageSquareMetersPerLiter: Double,
    val coats: Int,
    val wastePercentage: Double,
    val requiredLiters: Double,
    val requiredLitersWithWaste: Double,
    val packagesText: String,
    val estimatedCost: Double?,
)
