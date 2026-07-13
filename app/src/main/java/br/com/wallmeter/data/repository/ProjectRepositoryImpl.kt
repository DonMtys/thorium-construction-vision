package br.com.wallmeter.data.repository

import br.com.wallmeter.core.model.FullProjectData
import br.com.wallmeter.core.model.Project
import br.com.wallmeter.data.local.ProjectDao
import br.com.wallmeter.domain.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProjectRepositoryImpl(private val projectDao: ProjectDao) : ProjectRepository {

    override fun observeProjects(): Flow<List<Project>> =
        projectDao.observeProjects().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getFullProject(projectId: Long): FullProjectData? =
        projectDao.getFullProject(projectId)?.toDomain()

    override suspend fun saveFullProject(data: FullProjectData): Long {
        val entities = data.toEntities()
        return projectDao.saveFullProject(
            project = entities.project,
            wall = entities.wall,
            openings = entities.openings,
            material = entities.material,
        )
    }

    override suspend fun duplicateProject(projectId: Long): Long? {
        val original = getFullProject(projectId) ?: return null
        val now = System.currentTimeMillis()
        val copy = original.copy(
            project = original.project.copy(
                id = 0L,
                projectName = "Cópia de ${original.project.projectName}",
                createdAt = now,
            ),
            wall = original.wall.copy(id = 0L, projectId = 0L, createdAt = now),
            openings = original.openings.map { it.copy(id = 0L, wallMeasurementId = 0L) },
            material = original.material.copy(id = 0L),
        )
        return saveFullProject(copy)
    }

    override suspend fun deleteProject(projectId: Long) {
        projectDao.deleteProject(projectId)
    }
}
