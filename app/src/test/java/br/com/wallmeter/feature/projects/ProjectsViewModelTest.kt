package br.com.wallmeter.feature.projects

import br.com.wallmeter.core.model.FullProjectData
import br.com.wallmeter.core.model.Opening
import br.com.wallmeter.core.model.OpeningType
import br.com.wallmeter.core.model.PaintMaterial
import br.com.wallmeter.core.model.Project
import br.com.wallmeter.core.model.WallMeasurement
import br.com.wallmeter.data.repository.FakeProjectDao
import br.com.wallmeter.data.repository.ProjectRepositoryImpl
import br.com.wallmeter.domain.ProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Testes dos estados da tela inicial: carregamento, vazio, conteúdo e erro. */
@OptIn(ExperimentalCoroutinesApi::class)
class ProjectsViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun sampleData(): FullProjectData {
        val openings = listOf(Opening(type = OpeningType.DOOR, widthMeters = 0.8, heightMeters = 2.1))
        return FullProjectData(
            project = Project(clientName = "Maria", projectName = "Casa Nova", roomName = "Sala", createdAt = 1_000L),
            wall = WallMeasurement(
                widthMeters = 3.0,
                heightMeters = 2.5,
                grossAreaSquareMeters = 7.5,
                openingsAreaSquareMeters = 1.68,
                netAreaSquareMeters = 5.82,
                createdAt = 1_000L,
            ),
            openings = openings,
            material = PaintMaterial(
                coverageSquareMetersPerLiter = 10.0,
                packageSizesLiters = listOf(0.9, 3.6, 18.0),
            ),
            coats = 2,
            wastePercentage = 10.0,
        )
    }

    @Test
    fun `estado comeca carregando e termina vazio quando nao ha projetos`() = runTest {
        val viewModel = ProjectsViewModel(ProjectRepositoryImpl(FakeProjectDao()))

        assertTrue(viewModel.state.value.isLoading)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.isEmpty)
    }

    @Test
    fun `listar duplicar e excluir atualizam o estado da lista`() = runTest {
        val repository: ProjectRepository = ProjectRepositoryImpl(FakeProjectDao())
        val id = repository.saveFullProject(sampleData())
        val viewModel = ProjectsViewModel(repository)
        advanceUntilIdle()

        assertEquals(1, viewModel.state.value.projects.size)
        assertFalse(viewModel.state.value.isEmpty)

        viewModel.duplicateProject(id)
        advanceUntilIdle()
        assertEquals(2, viewModel.state.value.projects.size)
        assertNotNull(viewModel.state.value.projects.find { it.projectName == "Cópia de Casa Nova" })

        viewModel.deleteProject(id)
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.projects.size)
    }

    @Test
    fun `duplicar projeto inexistente gera mensagem de erro`() = runTest {
        val viewModel = ProjectsViewModel(ProjectRepositoryImpl(FakeProjectDao()))
        advanceUntilIdle()

        viewModel.duplicateProject(999L)
        advanceUntilIdle()

        assertEquals("Projeto não encontrado para duplicar.", viewModel.state.value.errorMessage)
        viewModel.consumeError()
        assertEquals(null, viewModel.state.value.errorMessage)
    }
}
