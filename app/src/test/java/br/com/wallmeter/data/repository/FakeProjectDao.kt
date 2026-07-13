package br.com.wallmeter.data.repository

import br.com.wallmeter.data.local.FullProjectRelation
import br.com.wallmeter.data.local.MaterialEntity
import br.com.wallmeter.data.local.OpeningEntity
import br.com.wallmeter.data.local.ProjectDao
import br.com.wallmeter.data.local.ProjectEntity
import br.com.wallmeter.data.local.WallEntity
import br.com.wallmeter.data.local.WallWithOpenings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Implementação em memória do ProjectDao para testes de Repository na JVM.
 * Reproduz o comportamento do Room usado pelo app: ids autogerados,
 * ORDER BY createdAt DESC e exclusão em cascata (walls -> openings; project -> tudo).
 * O método transacional saveFullProject É o de produção (default do próprio DAO).
 */
class FakeProjectDao : ProjectDao {

    private val projectRows = linkedMapOf<Long, ProjectEntity>()
    private val wallRows = linkedMapOf<Long, WallEntity>()
    private val openingRows = linkedMapOf<Long, OpeningEntity>()
    private val materialRows = linkedMapOf<Long, MaterialEntity>()
    private var nextId = 1L

    private val projectsFlow = MutableStateFlow<List<ProjectEntity>>(emptyList())

    private fun emitProjects() {
        projectsFlow.value = projectRows.values.sortedByDescending { it.createdAt }
    }

    override fun observeProjects(): Flow<List<ProjectEntity>> = projectsFlow

    override suspend fun getFullProject(projectId: Long): FullProjectRelation? {
        val project = projectRows[projectId] ?: return null
        val walls = wallRows.values
            .filter { it.projectId == projectId }
            .map { wall ->
                WallWithOpenings(
                    wall = wall,
                    openings = openingRows.values.filter { it.wallMeasurementId == wall.id },
                )
            }
        val materials = materialRows.values.filter { it.projectId == projectId }
        return FullProjectRelation(project = project, walls = walls, materials = materials)
    }

    override suspend fun insertProject(project: ProjectEntity): Long {
        val id = nextId++
        projectRows[id] = project.copy(id = id)
        emitProjects()
        return id
    }

    override suspend fun insertWall(wall: WallEntity): Long {
        val id = nextId++
        wallRows[id] = wall.copy(id = id)
        return id
    }

    override suspend fun insertOpenings(openings: List<OpeningEntity>) {
        openings.forEach { opening ->
            val id = nextId++
            openingRows[id] = opening.copy(id = id)
        }
    }

    override suspend fun insertMaterial(material: MaterialEntity): Long {
        val id = nextId++
        materialRows[id] = material.copy(id = id)
        return id
    }

    override suspend fun updateProject(
        projectId: Long,
        clientName: String,
        projectName: String,
        roomName: String,
    ) {
        val existing = projectRows[projectId] ?: return
        projectRows[projectId] = existing.copy(
            clientName = clientName,
            projectName = projectName,
            roomName = roomName,
        )
        emitProjects()
    }

    override suspend fun deleteProject(projectId: Long) {
        projectRows.remove(projectId)
        deleteWallsOfProject(projectId)
        deleteMaterialsOfProject(projectId)
        emitProjects()
    }

    override suspend fun deleteWallsOfProject(projectId: Long) {
        val wallIds = wallRows.values.filter { it.projectId == projectId }.map { it.id }.toSet()
        wallRows.keys.removeAll(wallIds)
        openingRows.values.removeAll { it.wallMeasurementId in wallIds }
    }

    override suspend fun deleteMaterialsOfProject(projectId: Long) {
        materialRows.values.removeAll { it.projectId == projectId }
    }

    /* Auxiliares de inspeção para os testes. */
    fun countWalls(): Int = wallRows.size
    fun countOpenings(): Int = openingRows.size
    fun countMaterials(): Int = materialRows.size
}
