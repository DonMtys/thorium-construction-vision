package br.com.wallmeter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.wallmeter.core.math.AreaCalculator
import br.com.wallmeter.core.math.DecimalInput
import br.com.wallmeter.core.math.PackageSuggester
import br.com.wallmeter.core.model.FullProjectData
import br.com.wallmeter.core.model.Opening
import br.com.wallmeter.core.model.OpeningType
import br.com.wallmeter.core.model.PaintMaterial
import br.com.wallmeter.core.model.Project
import br.com.wallmeter.core.model.WallMeasurement
import br.com.wallmeter.core.ui.Formatters
import br.com.wallmeter.domain.EstimateCalculator
import br.com.wallmeter.domain.EstimateResult
import br.com.wallmeter.domain.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Abertura em edição no assistente (ainda sem id de banco). */
data class OpeningDraft(
    val localId: Long,
    val type: OpeningType,
    val widthMeters: Double,
    val heightMeters: Double,
) {
    val areaSquareMeters: Double get() = widthMeters * heightMeters
}

/**
 * Estado do assistente de criação/edição de projeto.
 * Os campos guardam o texto bruto digitado; os valores numéricos e a
 * estimativa são derivados (recalculados a cada mudança).
 */
data class EditorUiState(
    val projectId: Long = 0L,
    val createdAt: Long = 0L,
    val clientName: String = "",
    val projectName: String = "",
    val roomName: String = "",
    val wallWidthText: String = "",
    val wallHeightText: String = "",
    val openings: List<OpeningDraft> = emptyList(),
    val brand: String = "",
    val productName: String = "",
    val coverageText: String = "",
    val coatsText: String = "2",
    val wasteText: String = "10",
    val priceText: String = "",
    val packageSizesLiters: List<Double> = PackageSuggester.DEFAULT_SIZES_LITERS,
    val userMessage: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
) {
    val wallWidthMeters: Double? get() = DecimalInput.parse(wallWidthText)

    val wallHeightMeters: Double? get() = DecimalInput.parse(wallHeightText)

    val grossAreaSquareMeters: Double?
        get() {
            val width = wallWidthMeters ?: return null
            val height = wallHeightMeters ?: return null
            if (width <= 0.0 || height <= 0.0) return null
            return AreaCalculator.grossArea(width, height)
        }

    val openingsAreaSquareMeters: Double get() = openings.sumOf { it.areaSquareMeters }

    val netAreaSquareMeters: Double?
        get() = grossAreaSquareMeters?.let { AreaCalculator.netArea(it, openingsAreaSquareMeters) }

    val coverage: Double? get() = DecimalInput.parse(coverageText)

    val coats: Int? get() = coatsText.trim().toIntOrNull()

    val wastePercentage: Double? get() = DecimalInput.parse(wasteText)

    val pricePerLiter: Double? get() = DecimalInput.parse(priceText)

    /** Estimativa completa; null enquanto houver campo inválido ou vazio. */
    val estimate: EstimateResult?
        get() {
            val netArea = netAreaSquareMeters ?: return null
            val coverageValue = coverage?.takeIf { it > 0.0 } ?: return null
            val coatsValue = coats?.takeIf { it > 0 } ?: return null
            val wasteValue = wastePercentage?.takeIf { it in 0.0..100.0 } ?: return null
            return EstimateCalculator.calculate(
                netAreaSquareMeters = netArea,
                coats = coatsValue,
                wastePercentage = wasteValue,
                coverageSquareMetersPerLiter = coverageValue,
                packageSizesLiters = packageSizesLiters,
                pricePerLiter = pricePerLiter?.takeIf { it > 0.0 },
            )
        }
}

/** ViewModel compartilhado entre as telas do assistente (decisão D6). */
class EditorViewModel(private val repository: ProjectRepository) : ViewModel() {

    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()

    private var nextOpeningLocalId = 1L

    fun startNewProject() {
        nextOpeningLocalId = 1L
        _state.value = EditorUiState()
    }

    fun onClientNameChange(value: String) = _state.update { it.copy(clientName = value) }

    fun onProjectNameChange(value: String) = _state.update { it.copy(projectName = value) }

    fun onRoomNameChange(value: String) = _state.update { it.copy(roomName = value) }

    fun onWallWidthChange(value: String) = _state.update { it.copy(wallWidthText = value) }

    fun onWallHeightChange(value: String) = _state.update { it.copy(wallHeightText = value) }

    fun applyCameraMeasurement(widthMeters: Double, heightMeters: Double) {
        _state.update {
            it.copy(
                wallWidthText = Formatters.editable(widthMeters),
                wallHeightText = Formatters.editable(heightMeters),
                userMessage = "Medidas da câmera aplicadas. Revise antes de continuar.",
            )
        }
    }

    fun onBrandChange(value: String) = _state.update { it.copy(brand = value) }

    fun onProductNameChange(value: String) = _state.update { it.copy(productName = value) }

    fun onCoverageChange(value: String) = _state.update { it.copy(coverageText = value) }

    fun onCoatsChange(value: String) = _state.update { it.copy(coatsText = value) }

    fun onWasteChange(value: String) = _state.update { it.copy(wasteText = value) }

    fun onPriceChange(value: String) = _state.update { it.copy(priceText = value) }

    fun addOpening(type: OpeningType, widthMeters: Double, heightMeters: Double) {
        val draft = OpeningDraft(nextOpeningLocalId++, type, widthMeters, heightMeters)
        _state.update { it.copy(openings = it.openings + draft) }
    }

    fun updateOpening(localId: Long, type: OpeningType, widthMeters: Double, heightMeters: Double) {
        _state.update { current ->
            current.copy(
                openings = current.openings.map { opening ->
                    if (opening.localId == localId) {
                        opening.copy(type = type, widthMeters = widthMeters, heightMeters = heightMeters)
                    } else {
                        opening
                    }
                },
            )
        }
    }

    fun removeOpening(localId: Long) {
        _state.update { current ->
            current.copy(openings = current.openings.filterNot { it.localId == localId })
        }
    }

    fun saveProject() {
        val data = _state.value.toFullProjectData()
        if (data == null) {
            showMessage("Preencha todos os campos obrigatórios antes de salvar.")
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                val projectId = repository.saveFullProject(data)
                _state.update {
                    it.copy(projectId = projectId, isSaving = false, userMessage = "Projeto salvo com sucesso.")
                }
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        userMessage = "Erro ao salvar o projeto: ${exception.message ?: "erro desconhecido"}.",
                    )
                }
            }
        }
    }

    fun loadProject(projectId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val data = repository.getFullProject(projectId)
                if (data == null) {
                    _state.update { it.copy(isLoading = false, userMessage = "Não foi possível abrir o projeto.") }
                } else {
                    nextOpeningLocalId = 1L
                    _state.value = data.toEditorState { nextOpeningLocalId++ }
                }
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        userMessage = "Erro ao abrir o projeto: ${exception.message ?: "erro desconhecido"}.",
                    )
                }
            }
        }
    }

    fun showMessage(message: String) = _state.update { it.copy(userMessage = message) }

    fun consumeUserMessage() = _state.update { it.copy(userMessage = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { EditorViewModel(AppGraph.repository) }
        }
    }
}

/** Estado -> agregado de domínio. Null quando algum campo obrigatório é inválido. */
internal fun EditorUiState.toFullProjectData(): FullProjectData? {
    if (clientName.isBlank() || projectName.isBlank() || roomName.isBlank()) return null
    val width = wallWidthMeters?.takeIf { it > 0.0 } ?: return null
    val height = wallHeightMeters?.takeIf { it > 0.0 } ?: return null
    val coverageValue = coverage?.takeIf { it > 0.0 } ?: return null
    val coatsValue = coats?.takeIf { it > 0 } ?: return null
    val wasteValue = wastePercentage?.takeIf { it in 0.0..100.0 } ?: return null

    val grossArea = AreaCalculator.grossArea(width, height)
    val openingsArea = openingsAreaSquareMeters
    val now = System.currentTimeMillis()
    return FullProjectData(
        project = Project(
            id = projectId,
            clientName = clientName.trim(),
            projectName = projectName.trim(),
            roomName = roomName.trim(),
            createdAt = if (createdAt > 0L) createdAt else now,
        ),
        wall = WallMeasurement(
            id = 0L,
            projectId = projectId,
            widthMeters = width,
            heightMeters = height,
            grossAreaSquareMeters = grossArea,
            openingsAreaSquareMeters = openingsArea,
            netAreaSquareMeters = AreaCalculator.netArea(grossArea, openingsArea),
            createdAt = now,
        ),
        openings = openings.map {
            Opening(
                type = it.type,
                widthMeters = it.widthMeters,
                heightMeters = it.heightMeters,
            )
        },
        material = PaintMaterial(
            brand = brand.trim().ifBlank { null },
            productName = productName.trim().ifBlank { null },
            coverageSquareMetersPerLiter = coverageValue,
            packageSizesLiters = packageSizesLiters,
            pricePerLiter = pricePerLiter?.takeIf { it > 0.0 },
        ),
        coats = coatsValue,
        wastePercentage = wasteValue,
    )
}

/** Agregado de domínio -> estado do editor (ao reabrir um projeto salvo). */
internal fun FullProjectData.toEditorState(nextLocalId: () -> Long): EditorUiState =
    EditorUiState(
        projectId = project.id,
        createdAt = project.createdAt,
        clientName = project.clientName,
        projectName = project.projectName,
        roomName = project.roomName,
        wallWidthText = Formatters.editable(wall.widthMeters),
        wallHeightText = Formatters.editable(wall.heightMeters),
        openings = openings.map {
            OpeningDraft(nextLocalId(), it.type, it.widthMeters, it.heightMeters)
        },
        brand = material.brand.orEmpty(),
        productName = material.productName.orEmpty(),
        coverageText = Formatters.editable(material.coverageSquareMetersPerLiter),
        coatsText = coats.toString(),
        wasteText = Formatters.editable(wastePercentage),
        priceText = material.pricePerLiter?.let { Formatters.editable(it) }.orEmpty(),
        packageSizesLiters = material.packageSizesLiters.ifEmpty { PackageSuggester.DEFAULT_SIZES_LITERS },
    )
