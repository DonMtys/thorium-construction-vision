package br.com.wallmeter.feature.camerameasurement

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CameraMeasurementViewModel : ViewModel() {
    private val stabilizer = MarkerStabilizer()
    private val _state = MutableStateFlow<CameraMeasurementState>(CameraMeasurementState.Searching)
    val state: StateFlow<CameraMeasurementState> = _state.asStateFlow()
    private val _segmentation = MutableStateFlow<SceneSegmentationResult?>(null)
    val segmentation: StateFlow<SceneSegmentationResult?> = _segmentation.asStateFlow()

    fun onDetection(detection: MarkerDetectionResult?, nowMillis: Long) {
        _state.value = when (val stabilized = stabilizer.update(detection, nowMillis)) {
            MarkerStabilizer.Result.Searching -> CameraMeasurementState.Searching
            is MarkerStabilizer.Result.Unstable -> CameraMeasurementState.Unstable(
                reason = if (detection == null) "Marcador perdido. Mantenha a câmera firme." else "Estabilizando marcador...",
                lastResult = stabilized.lastDetection,
            )
            is MarkerStabilizer.Result.Stable -> {
                val markerPixels = (stabilized.detection.widthPixels + stabilized.detection.heightPixels) / 2.0
                val scale = MeasurementScaleCalculator.fromMarker(markerPixels, ArucoMarkerConfig.PHYSICAL_SIZE_METERS)
                if (scale == null) CameraMeasurementState.Unstable("Aproxime o marcador da câmera.", stabilized.detection)
                else if (PerspectiveCalculator.isHeavilyDeformed(stabilized.detection.corners)) {
                    CameraMeasurementState.Unstable("Fotografe mais de frente para a parede.", stabilized.detection)
                } else CameraMeasurementState.Detected(stabilized.detection, scale)
            }
        }
    }

    fun onAnalyzerError(error: Throwable) {
        _state.value = CameraMeasurementState.Error("Falha ao analisar a imagem: ${error.message ?: "erro desconhecido"}.")
    }

    fun onSegmentation(result: SceneSegmentationResult) {
        _segmentation.value = result
    }
}
