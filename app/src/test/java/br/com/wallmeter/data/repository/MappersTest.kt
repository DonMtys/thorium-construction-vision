package br.com.wallmeter.data.repository

import br.com.wallmeter.core.model.FullProjectData
import br.com.wallmeter.core.model.Opening
import br.com.wallmeter.core.model.OpeningType
import br.com.wallmeter.core.model.PaintMaterial
import br.com.wallmeter.core.model.Project
import br.com.wallmeter.core.model.WallMeasurement
import br.com.wallmeter.data.local.FullProjectRelation
import br.com.wallmeter.data.local.OpeningEntity
import br.com.wallmeter.data.local.WallWithOpenings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    private val delta = 1e-9

    @Test
    fun `codificacao dos tamanhos de embalagem e reversivel`() {
        val sizes = listOf(0.9, 3.6, 18.0)
        assertEquals(sizes, decodePackageSizes(encodePackageSizes(sizes)))
    }

    @Test
    fun `decodificacao ignora valores invalidos ou nao positivos`() {
        assertEquals(listOf(3.6), decodePackageSizes("abc;3.6;-1;0"))
        assertTrue(decodePackageSizes("").isEmpty())
    }

    @Test
    fun `tipo de abertura desconhecido no banco vira OTHER`() {
        val entity = OpeningEntity(
            wallMeasurementId = 1L,
            type = "PORTAO_ANTIGO",
            widthMeters = 1.0,
            heightMeters = 1.0,
        )
        assertEquals(OpeningType.OTHER, entity.toDomain().type)
    }

    @Test
    fun `ida e volta dominio-entidade-dominio preserva dados e recalcula areas`() {
        val data = FullProjectData(
            project = Project(id = 7L, clientName = "João", projectName = "Obra", roomName = "Cozinha", createdAt = 123L),
            wall = WallMeasurement(
                projectId = 7L,
                widthMeters = 3.0,
                heightMeters = 2.5,
                grossAreaSquareMeters = 0.0, // valores derivados propositalmente errados:
                openingsAreaSquareMeters = 0.0, // devem ser recalculados na volta (decisão D2)
                netAreaSquareMeters = 0.0,
                createdAt = 123L,
            ),
            openings = listOf(Opening(type = OpeningType.DOOR, widthMeters = 0.8, heightMeters = 2.1)),
            material = PaintMaterial(
                brand = null,
                productName = null,
                coverageSquareMetersPerLiter = 12.0,
                packageSizesLiters = listOf(0.9, 3.6, 18.0),
                pricePerLiter = null,
            ),
            coats = 2,
            wastePercentage = 5.0,
        )

        val entities = data.toEntities()
        val relation = FullProjectRelation(
            project = entities.project,
            walls = listOf(
                WallWithOpenings(
                    wall = entities.wall.copy(id = 20L),
                    openings = entities.openings.map { it.copy(wallMeasurementId = 20L) },
                ),
            ),
            materials = listOf(entities.material),
        )
        val roundTrip = relation.toDomain()

        checkNotNull(roundTrip)
        assertEquals("João", roundTrip.project.clientName)
        assertEquals(7.5, roundTrip.wall.grossAreaSquareMeters, delta)
        assertEquals(1.68, roundTrip.wall.openingsAreaSquareMeters, delta)
        assertEquals(5.82, roundTrip.wall.netAreaSquareMeters, delta)
        assertEquals(OpeningType.DOOR, roundTrip.openings.single().type)
        assertEquals(listOf(0.9, 3.6, 18.0), roundTrip.material.packageSizesLiters)
        assertEquals(2, roundTrip.coats)
        assertEquals(5.0, roundTrip.wastePercentage, delta)
    }
}
