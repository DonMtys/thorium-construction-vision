package br.com.wallmeter.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Transaction
    @Query("SELECT * FROM projects WHERE id = :projectId")
    suspend fun getFullProject(projectId: Long): FullProjectRelation?

    @Insert
    suspend fun insertProject(project: ProjectEntity): Long

    @Insert
    suspend fun insertWall(wall: WallEntity): Long

    @Insert
    suspend fun insertOpenings(openings: List<OpeningEntity>)

    @Insert
    suspend fun insertMaterial(material: MaterialEntity): Long

    @Query(
        "UPDATE projects SET clientName = :clientName, projectName = :projectName, " +
            "roomName = :roomName WHERE id = :projectId"
    )
    suspend fun updateProject(projectId: Long, clientName: String, projectName: String, roomName: String)

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: Long)

    @Query("DELETE FROM walls WHERE projectId = :projectId")
    suspend fun deleteWallsOfProject(projectId: Long)

    @Query("DELETE FROM materials WHERE projectId = :projectId")
    suspend fun deleteMaterialsOfProject(projectId: Long)

    /**
     * Salva o projeto completo em uma única transação.
     * Atualização = substituir parede/aberturas/material (CASCADE remove as aberturas).
     */
    @Transaction
    suspend fun saveFullProject(
        project: ProjectEntity,
        wall: WallEntity,
        openings: List<OpeningEntity>,
        material: MaterialEntity,
    ): Long {
        val projectId = if (project.id == 0L) {
            insertProject(project)
        } else {
            updateProject(project.id, project.clientName, project.projectName, project.roomName)
            deleteWallsOfProject(project.id)
            deleteMaterialsOfProject(project.id)
            project.id
        }
        val wallId = insertWall(wall.copy(id = 0L, projectId = projectId))
        if (openings.isNotEmpty()) {
            insertOpenings(openings.map { it.copy(id = 0L, wallMeasurementId = wallId) })
        }
        insertMaterial(material.copy(id = 0L, projectId = projectId))
        return projectId
    }
}
