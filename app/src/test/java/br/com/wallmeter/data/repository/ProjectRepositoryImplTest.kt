package br.com.wallmeter.data.repository

import br.com.wallmeter.core.model.FullProjectData
import br.com.wallmeter.core.model.Opening
import br.com.wallmeter.core.model.OpeningType
import br.com.wallmeter.core.model.PaintMaterial
import br.com.wallmeter.core.model.Project
import br.com.wallmeter.core.model.WallMeasurement
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Testes dos fluxos de persistência: criar, salvar, atualizar, excluir, listar e abrir. */
class ProjectRepositoryImplTest {

    private val delta = 1e-9

    private fun sampleData(projectId: Long = 0L, createdAt: Long = 1_000L): FullProjectData {
        val openings = listOf(
            Opening(type = OpeningType.DOOR, widthMeters = 0.8, heightMeters = 2.1),
            Opening(type = OpeningType.WINDOW, widthMeters = 1.2, heightMeters = 1.0),
        )
        val grossArea = 3.0 * 2.5
        val openingsArea = openings.sumOf { it.areaSquareMeters }
        return FullProjectData(
            project = Project(
                id = projectId,
                clientName = "Maria Silva",
                projectName = "Casa Nova",
                roomName = "Sala",
                createdAt = createdAt,
            ),
            wall = WallMeasurement(
                projectId = projectId,
                widthMeters = 3.0,
                heightMeters = 2.5,
                grossAreaSquareMeters = grossArea,
                openingsAreaSquareMeters = openingsArea,
                netAreaSquareMeters = grossArea - openingsArea,
                createdAt = createdAt,
            ),
            openings = openings,
            material = PaintMaterial(
                brand = "Marca X",
                productName = "Tinta Premium",
                coverageSquareMetersPerLiter = 10.0,
                packageSizesLiters = listOf(0.9, 3.6, 18.0),
                pricePerLiter = 50.0,
            ),
            coats = 2,
            wastePercentage = 10.0,
        )
    }

    // Fluxos: criar + salvar + abrir
    @Test
    fun `salvar projeto novo gera id e permite reabrir com todos os dados`() = runTest {
        val repository = ProjectRepositoryImpl(FakeProjectDao())

        val id = repository.saveFullProject(sampleData())
        assertTrue(id > 0L)

        val loaded = repository.getFullProject(id)
        checkNotNull(loaded)
        assertEquals("Maria Silva", loaded.project.clientName)
        assertEquals("Casa Nova", loaded.project.projectName)
        assertEquals("Sala", loaded.project.roomName)
        assertEquals(3.0, loaded.wall.widthMeters, delta)
        assertEquals(2.5, loaded.wall.heightMeters, delta)
        // Áreas recalculadas ao abrir (decisão D2)
        assertEquals(7.5, loaded.wall.grossAreaSquareMeters, delta)
        assertEquals(2.88, loaded.wall.openingsAreaSquareMeters, delta)
        assertEquals(4.62, loaded.wall.netAreaSquareMeters, delta)
        assertEquals(2, loaded.openings.size)
        assertEquals(OpeningType.DOOR, loaded.openings[0].type)
        assertEquals(OpeningType.WINDOW, loaded.openings[1].type)
        assertEquals("Marca X", loaded.material.brand)
        assertEquals(10.0, loaded.material.coverageSquareMetersPerLiter, delta)
        assertEquals(listOf(0.9, 3.6, 18.0), loaded.material.packageSizesLiters)
        assertEquals(50.0, loaded.material.pricePerLiter!!, delta)
        assertEquals(2, loaded.coats)
        assertEquals(10.0, loaded.wastePercentage, delta)
    }

    // Fluxo: atualizar
    @Test
    fun `atualizar projeto mantem o id e substitui parede aberturas e material`() = runTest {
        val dao = FakeProjectDao()
        val repository = ProjectRepositoryImpl(dao)
        val id = repository.saveFullProject(sampleData())

        val original = sampleData(projectId = id)
        val updated = original.copy(
            project = original.project.copy(roomName = "Quarto"),
            wall = original.wall.copy(widthMeters = 4.0, grossAreaSquareMeters = 10.0),
            openings = listOf(Opening(type = OpeningType.DOOR, widthMeters = 0.9, heightMeters = 2.1)),
            coats = 3,
        )
        val newId = repository.saveFullProject(updated)

        assertEquals(id, newId)
        val loaded = repository.getFullProject(id)
        checkNotNull(loaded)
        assertEquals("Quarto", loaded.project.roomName)
        assertEquals(4.0, loaded.wall.widthMeters, delta)
        assertEquals(10.0, loaded.wall.grossAreaSquareMeters, delta)
        assertEquals(1, loaded.openings.size)
        assertEquals(3, loaded.coats)
        // Sem lixo órfão: exatamente 1 parede, 1 abertura e 1 material no banco
        assertEquals(1, dao.countWalls())
        assertEquals(1, dao.countOpenings())
        assertEquals(1, dao.countMaterials())
    }

    // Fluxo: excluir (com cascata)
    @Test
    fun `excluir projeto remove parede aberturas e material em cascata`() = runTest {
        val dao = FakeProjectDao()
        val repository = ProjectRepositoryImpl(dao)
        val id = repository.saveFullProject(sampleData())

        repository.deleteProject(id)

        assertNull(repository.getFullProject(id))
        assertTrue(repository.observeProjects().first().isEmpty())
        assertEquals(0, dao.countWalls())
        assertEquals(0, dao.countOpenings())
        assertEquals(0, dao.countMaterials())
    }

    // Fluxo: listar
    @Test
    fun `listar projetos ordena do mais recente para o mais antigo`() = runTest {
        val repository = ProjectRepositoryImpl(FakeProjectDao())
        repository.saveFullProject(
            sampleData(createdAt = 1_000L).let {
                it.copy(project = it.project.copy(projectName = "Antigo"))
            },
        )
        repository.saveFullProject(
            sampleData(createdAt = 2_000L).let {
                it.copy(project = it.project.copy(projectName = "Recente"))
            },
        )

        val names = repository.observeProjects().first().map { it.projectName }
        assertEquals(listOf("Recente", "Antigo"), names)
    }

    // Fluxo: abrir inexistente
    @Test
    fun `abrir projeto inexistente retorna null`() = runTest {
        val repository = ProjectRepositoryImpl(FakeProjectDao())
        assertNull(repository.getFullProject(999L))
    }

    // Fluxo: duplicar
    @Test
    fun `duplicar projeto cria copia independente com novo id`() = runTest {
        val dao = FakeProjectDao()
        val repository = ProjectRepositoryImpl(dao)
        val originalId = repository.saveFullProject(sampleData())

        val copyId = repository.duplicateProject(originalId)

        checkNotNull(copyId)
        assertTrue(copyId != originalId)
        val copy = repository.getFullProject(copyId)
        checkNotNull(copy)
        assertEquals("Cópia de Casa Nova", copy.project.projectName)
        assertEquals("Maria Silva", copy.project.clientName)
        assertEquals(2, copy.openings.size)
        assertEquals(4.62, copy.wall.netAreaSquareMeters, delta)
        assertEquals(2, repository.observeProjects().first().size)

        // Independência: excluir a cópia não afeta o original
        repository.deleteProject(copyId)
        checkNotNull(repository.getFullProject(originalId))
        assertEquals(1, dao.countWalls())
        assertEquals(2, dao.countOpenings())
    }

    @Test
    fun `duplicar projeto inexistente retorna null`() = runTest {
        val repository = ProjectRepositoryImpl(FakeProjectDao())
        assertNull(repository.duplicateProject(42L))
    }
}
