package br.com.wallmeter.data.repository

import br.com.wallmeter.core.math.AreaCalculator
import br.com.wallmeter.core.model.FullProjectData
import br.com.wallmeter.core.model.Opening
import br.com.wallmeter.core.model.OpeningType
import br.com.wallmeter.core.model.PaintMaterial
import br.com.wallmeter.core.model.Project
import br.com.wallmeter.core.model.WallMeasurement
import br.com.wallmeter.data.local.FullProjectRelation
import br.com.wallmeter.data.local.MaterialEntity
import br.com.wallmeter.data.local.OpeningEntity
import br.com.wallmeter.data.local.ProjectEntity
import br.com.wallmeter.data.local.WallEntity

/* Entidade -> domínio */

fun ProjectEntity.toDomain(): Project =
    Project(id = id, clientName = clientName, projectName = projectName, roomName = roomName, createdAt = createdAt)

fun OpeningEntity.toDomain(): Opening {
    val openingType = runCatching { OpeningType.valueOf(type) }.getOrDefault(OpeningType.OTHER)
    return Opening(
        id = id,
        wallMeasurementId = wallMeasurementId,
        type = openingType,
        widthMeters = widthMeters,
        heightMeters = heightMeters,
        areaSquareMeters = widthMeters * heightMeters,
    )
}

fun MaterialEntity.toDomain(): PaintMaterial =
    PaintMaterial(
        id = id,
        brand = brand,
        productName = productName,
        coverageSquareMetersPerLiter = coverageSquareMetersPerLiter,
        packageSizesLiters = decodePackageSizes(packageSizesCsv),
        pricePerLiter = pricePerLiter,
    )

/**
 * Relação completa -> agregado de domínio.
 * Áreas são recalculadas aqui (decisão D2 do PLAN.md).
 */
fun FullProjectRelation.toDomain(): FullProjectData? {
    val wallRelation = walls.firstOrNull() ?: return null
    val materialEntity = materials.firstOrNull() ?: return null
    val openings = wallRelation.openings.map { it.toDomain() }
    val grossArea = wallRelation.wall.widthMeters * wallRelation.wall.heightMeters
    val openingsArea = AreaCalculator.totalOpeningsArea(openings)
    val wall = WallMeasurement(
        id = wallRelation.wall.id,
        projectId = wallRelation.wall.projectId,
        widthMeters = wallRelation.wall.widthMeters,
        heightMeters = wallRelation.wall.heightMeters,
        grossAreaSquareMeters = grossArea,
        openingsAreaSquareMeters = openingsArea,
        netAreaSquareMeters = AreaCalculator.netArea(grossArea, openingsArea),
        createdAt = wallRelation.wall.createdAt,
    )
    return FullProjectData(
        project = project.toDomain(),
        wall = wall,
        openings = openings,
        material = materialEntity.toDomain(),
        coats = materialEntity.coats,
        wastePercentage = materialEntity.wastePercentage,
    )
}

/* Domínio -> entidade */

fun FullProjectData.toEntities(): FullProjectEntities =
    FullProjectEntities(
        project = ProjectEntity(
            id = project.id,
            clientName = project.clientName,
            projectName = project.projectName,
            roomName = project.roomName,
            createdAt = project.createdAt,
        ),
        wall = WallEntity(
            id = wall.id,
            projectId = project.id,
            widthMeters = wall.widthMeters,
            heightMeters = wall.heightMeters,
            createdAt = wall.createdAt,
        ),
        openings = openings.map {
            OpeningEntity(
                id = it.id,
                wallMeasurementId = it.wallMeasurementId,
                type = it.type.name,
                widthMeters = it.widthMeters,
                heightMeters = it.heightMeters,
            )
        },
        material = MaterialEntity(
            id = material.id,
            projectId = project.id,
            brand = material.brand,
            productName = material.productName,
            coverageSquareMetersPerLiter = material.coverageSquareMetersPerLiter,
            packageSizesCsv = encodePackageSizes(material.packageSizesLiters),
            pricePerLiter = material.pricePerLiter,
            coats = coats,
            wastePercentage = wastePercentage,
        ),
    )

data class FullProjectEntities(
    val project: ProjectEntity,
    val wall: WallEntity,
    val openings: List<OpeningEntity>,
    val material: MaterialEntity,
)

/* Codificação simples dos tamanhos de embalagem ("0.9;3.6;18.0"). */

fun encodePackageSizes(sizesLiters: List<Double>): String =
    sizesLiters.joinToString(";") { it.toString() }

fun decodePackageSizes(csv: String): List<Double> =
    csv.split(";").mapNotNull { it.trim().toDoubleOrNull() }.filter { it > 0.0 }
