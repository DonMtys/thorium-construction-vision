package br.com.wallmeter.domain

import br.com.wallmeter.core.model.FullProjectData
import br.com.wallmeter.core.model.Project
import kotlinx.coroutines.flow.Flow

/** Contrato de persistência de projetos (implementado em data/repository). */
interface ProjectRepository {

    fun observeProjects(): Flow<List<Project>>

    suspend fun getFullProject(projectId: Long): FullProjectData?

    /** Salva projeto completo (insere ou atualiza). Retorna o id do projeto. */
    suspend fun saveFullProject(data: FullProjectData): Long

    /** Duplica um projeto salvo. Retorna o id da cópia, ou null se o original não existir. */
    suspend fun duplicateProject(projectId: Long): Long?

    suspend fun deleteProject(projectId: Long)
}
