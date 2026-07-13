package br.com.wallmeter.feature.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.wallmeter.AppGraph
import br.com.wallmeter.core.model.Project
import br.com.wallmeter.domain.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado da tela inicial: carregamento, conteúdo, vazio e erro. */
data class ProjectsUiState(
    val isLoading: Boolean = true,
    val projects: List<Project> = emptyList(),
    val errorMessage: String? = null,
) {
    val isEmpty: Boolean get() = !isLoading && projects.isEmpty()
}

class ProjectsViewModel(private val repository: ProjectRepository) : ViewModel() {

    private val _state = MutableStateFlow(ProjectsUiState())
    val state: StateFlow<ProjectsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeProjects()
                .catch { exception ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Erro ao carregar os projetos: ${exception.message ?: "erro desconhecido"}.",
                        )
                    }
                }
                .collect { projects ->
                    _state.update { it.copy(isLoading = false, projects = projects) }
                }
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            try {
                repository.deleteProject(projectId)
            } catch (exception: Exception) {
                _state.update {
                    it.copy(errorMessage = "Erro ao excluir o projeto: ${exception.message ?: "erro desconhecido"}.")
                }
            }
        }
    }

    fun duplicateProject(projectId: Long) {
        viewModelScope.launch {
            try {
                val newId = repository.duplicateProject(projectId)
                if (newId == null) {
                    _state.update { it.copy(errorMessage = "Projeto não encontrado para duplicar.") }
                }
            } catch (exception: Exception) {
                _state.update {
                    it.copy(errorMessage = "Erro ao duplicar o projeto: ${exception.message ?: "erro desconhecido"}.")
                }
            }
        }
    }

    fun consumeError() = _state.update { it.copy(errorMessage = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ProjectsViewModel(AppGraph.repository) }
        }
    }
}
