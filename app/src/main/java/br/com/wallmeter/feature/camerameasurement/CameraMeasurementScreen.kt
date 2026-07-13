package br.com.wallmeter.feature.camerameasurement

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.wallmeter.core.math.DecimalInput
import org.opencv.android.OpenCVLoader
import java.util.concurrent.Executors
import kotlin.math.max

private const val DISCLAIMER = "A medição por câmera é uma estimativa. Para maior precisão, mantenha o marcador no mesmo plano da parede, fotografe de frente e confirme as medidas antes de gerar o orçamento."

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraMeasurementScreen(
    onApplyMeasurement: (Double, Double) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val measurementViewModel: CameraMeasurementViewModel = viewModel()
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }
    LaunchedEffect(Unit) { if (!hasPermission) launcher.launch(Manifest.permission.CAMERA) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medição pela câmera") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") } },
            )
        },
    ) { padding ->
        if (hasPermission) {
            CameraMeasurementContent(
                viewModel = measurementViewModel,
                modifier = Modifier.padding(padding),
                onApplyMeasurement = onApplyMeasurement,
            )
        } else PermissionRequired(Modifier.padding(padding)) { launcher.launch(Manifest.permission.CAMERA) }
    }
}

@Composable
private fun CameraMeasurementContent(
    viewModel: CameraMeasurementViewModel,
    modifier: Modifier,
    onApplyMeasurement: (Double, Double) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val segmentation by viewModel.segmentation.collectAsState()
    var quad by remember { mutableStateOf<WallQuad?>(null) }
    var aiSuggestionApplied by remember { mutableStateOf(false) }
    var widthText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var cameraError by remember { mutableStateOf<String?>(null) }
    val scale = (state as? CameraMeasurementState.Detected)?.scale
    val automatic = if (quad != null && scale != null) MeasurementScaleCalculator.wallMeasurements(quad!!, scale) else null

    LaunchedEffect(automatic) {
        automatic?.let {
            widthText = "%.2f".format(it.first)
            heightText = "%.2f".format(it.second)
        }
    }
    LaunchedEffect(segmentation?.timestampMillis) {
        if (!aiSuggestionApplied) {
            segmentation?.suggestedWallQuad?.let {
                quad = it
                aiSuggestionApplied = true
            }
        }
    }
    val width = DecimalInput.parse(widthText)?.takeIf { it > 0.0 }
    val height = DecimalInput.parse(heightText)?.takeIf { it > 0.0 }
    val marker = when (val current = state) {
        is CameraMeasurementState.Detected -> current.result
        is CameraMeasurementState.Unstable -> current.lastResult
        else -> null
    }

    Box(modifier.fillMaxSize().background(Color.Black)) {
        CameraPreview(
            onDetection = viewModel::onDetection,
            onSegmentation = viewModel::onSegmentation,
            onAnalyzerError = viewModel::onAnalyzerError,
            onError = { cameraError = it },
            modifier = Modifier.fillMaxSize(),
        )
        SceneMaskOverlay(segmentation, Modifier.fillMaxSize())
        MarkerOverlay(marker, Modifier.fillMaxSize())
        AdjustableWallQuad(quad, { quad = it }, Modifier.fillMaxSize())

        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xE8101417)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(statusText(state), color = statusColor(state), style = MaterialTheme.typography.bodyMedium)
            segmentation?.let { result ->
                val classes = result.detectedClasses.joinToString { it.displayName }
                Text(
                    if (result.suggestedWallQuad != null) "IA: parede sugerida (${(result.wallCoverage * 100).toInt()}%). Detectado: $classes."
                    else "IA analisando o ambiente. Detectado: $classes.",
                    color = Color(0xFF93C5FD),
                    style = MaterialTheme.typography.labelMedium,
                )
                if (result.suggestedWallQuad != null) {
                    OutlinedButton(
                        onClick = { quad = result.suggestedWallQuad; aiSuggestionApplied = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Reaplicar sugestão da IA") }
                }
            }
            Text("Ajuste os quatro pontos verdes nos cantos da parede.", color = Color.White)
            cameraError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MeasurementInput("Largura (m)", widthText, { widthText = it }, Modifier.weight(1f))
                MeasurementInput("Altura (m)", heightText, { heightText = it }, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MeasurementValue("Largura", width, Modifier.weight(1f))
                MeasurementValue("Altura", height, Modifier.weight(1f))
                MeasurementValue("Área", if (width != null && height != null) width * height else null, Modifier.weight(1f), "m²")
            }
            Text(DISCLAIMER, color = Color(0xFFE5E7EB), style = MaterialTheme.typography.labelSmall)
            Button(
                onClick = { onApplyMeasurement(width!!, height!!) },
                enabled = width != null && height != null,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Confirmar e usar medidas") }
        }
    }
}

@Composable
private fun CameraPreview(
    onDetection: (MarkerDetectionResult?, Long) -> Unit,
    onSegmentation: (SceneSegmentationResult) -> Unit,
    onAnalyzerError: (Throwable) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE; scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    AndroidView(factory = { previewView }, modifier = modifier)

    DisposableEffect(lifecycleOwner, previewView) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        var sceneSegmenter: SegformerSceneSegmenter? = null
        providerFuture.addListener({
            try {
                check(OpenCVLoader.initLocal()) { "OpenCV não pôde ser inicializado" }
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        sceneSegmenter = SegformerSceneSegmenter(context)
                        it.setAnalyzer(
                            analysisExecutor,
                            CameraAnalyzer(ArucoDetector(), sceneSegmenter!!, onDetection, onSegmentation, onAnalyzerError),
                        )
                    }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            } catch (exception: Exception) {
                onError("Não foi possível abrir a câmera: ${exception.message ?: "erro desconhecido"}.")
            }
        }, mainExecutor)
        onDispose {
            if (providerFuture.isDone) runCatching { providerFuture.get().unbindAll() }
            analysisExecutor.shutdown()
            sceneSegmenter?.close()
        }
    }
}

@Composable
private fun SceneMaskOverlay(segmentation: SceneSegmentationResult?, modifier: Modifier) {
    val overlay = remember(segmentation?.timestampMillis) {
        segmentation?.let { result ->
            val pixels = IntArray(result.labels.size) { index ->
                when (result.labels[index].toInt() and 0xFF) {
                    SceneClass.WALL.ade20kId -> 0x4D3B82F6
                    SceneClass.FLOOR.ade20kId -> 0x4DF59E0B
                    SceneClass.CEILING.ade20kId -> 0x4D8B5CF6
                    SceneClass.WINDOW.ade20kId -> 0x4D06B6D4
                    SceneClass.DOOR.ade20kId -> 0x4DEC4899
                    else -> 0x00000000
                }
            }
            Bitmap.createBitmap(pixels, result.maskWidth, result.maskHeight, Bitmap.Config.ARGB_8888).asImageBitmap()
        }
    }
    Canvas(modifier) {
        val result = segmentation ?: return@Canvas
        val image = overlay ?: return@Canvas
        val scale = max(size.width / result.frameWidth, size.height / result.frameHeight)
        val width = (result.frameWidth * scale).toInt()
        val height = (result.frameHeight * scale).toInt()
        drawImage(
            image = image,
            dstOffset = IntOffset(((size.width - width) / 2f).toInt(), ((size.height - height) / 2f).toInt()),
            dstSize = IntSize(width, height),
        )
    }
}

@Composable
private fun MarkerOverlay(marker: MarkerDetectionResult?, modifier: Modifier) {
    Canvas(modifier) {
        marker ?: return@Canvas
        val scale = max(size.width / marker.frameWidth, size.height / marker.frameHeight)
        val offsetX = (size.width - marker.frameWidth * scale) / 2f
        val offsetY = (size.height - marker.frameHeight * scale) / 2f
        val mapped = marker.corners.map { Offset(offsetX + it.x * scale, offsetY + it.y * scale) }
        val path = Path().apply { moveTo(mapped[0].x, mapped[0].y); mapped.drop(1).forEach { lineTo(it.x, it.y) }; close() }
        drawPath(path, Color(0xFFFFC107), style = Stroke(4.dp.toPx()))
        mapped.forEach { drawCircle(Color(0xFFFFC107), 5.dp.toPx(), it) }
    }
}

@Composable
private fun AdjustableWallQuad(quad: WallQuad?, onQuadChange: (WallQuad) -> Unit, modifier: Modifier) {
    var activePoint by remember { mutableStateOf<Int?>(null) }
    Canvas(modifier.onSizeChanged { if (quad == null && it.width > 0) onQuadChange(defaultQuad(Size(it.width.toFloat(), it.height.toFloat()))) }.pointerInput(quad) {
        detectDragGestures(
            onDragStart = { touch -> activePoint = quad?.points()?.indices?.minByOrNull { squaredDistance(touch, Offset(quad.points()[it].x, quad.points()[it].y)) } },
            onDragEnd = { activePoint = null }, onDragCancel = { activePoint = null },
            onDrag = { change, amount ->
                val current = quad ?: return@detectDragGestures
                val index = activePoint ?: return@detectDragGestures
                change.consume()
                val point = current.points()[index]
                onQuadChange(current.withPoint(index, QuadPoint((point.x + amount.x).coerceIn(0f, size.width.toFloat()), (point.y + amount.y).coerceIn(0f, size.height.toFloat()))))
            },
        )
    }) {
        val points = quad?.points() ?: return@Canvas
        val path = Path().apply { moveTo(points[0].x, points[0].y); points.drop(1).forEach { lineTo(it.x, it.y) }; close() }
        drawPath(path, Color(0xFF4ADE80).copy(alpha = .18f)); drawPath(path, Color(0xFF4ADE80), style = Stroke(5.dp.toPx()))
        points.forEach { drawCircle(Color.Black.copy(alpha = .55f), 18.dp.toPx(), Offset(it.x, it.y)); drawCircle(Color.White, 12.dp.toPx(), Offset(it.x, it.y)); drawCircle(Color(0xFF22C55E), 8.dp.toPx(), Offset(it.x, it.y)) }
    }
}

private fun statusText(state: CameraMeasurementState) = when (state) {
    CameraMeasurementState.Searching -> "Procurando marcador ArUco ID 0 (15 × 15 cm)..."
    is CameraMeasurementState.Detected -> "Marcador detectado. Escala estabilizada."
    is CameraMeasurementState.Unstable -> state.reason
    is CameraMeasurementState.Error -> state.message
}

private fun statusColor(state: CameraMeasurementState) = when (state) {
    is CameraMeasurementState.Detected -> Color(0xFF4ADE80)
    is CameraMeasurementState.Error -> Color(0xFFF87171)
    else -> Color(0xFFFFD54F)
}

private fun defaultQuad(size: Size) = WallQuad(QuadPoint(size.width * .12f, size.height * .18f), QuadPoint(size.width * .88f, size.height * .18f), QuadPoint(size.width * .88f, size.height * .64f), QuadPoint(size.width * .12f, size.height * .64f))
private fun squaredDistance(a: Offset, b: Offset) = (a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y)

@Composable
private fun MeasurementInput(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier) = OutlinedTextField(value, onChange, modifier, label = { Text(label) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)

@Composable
private fun MeasurementValue(label: String, value: Double?, modifier: Modifier, suffix: String = "m") { Card(modifier) { Column(Modifier.padding(8.dp)) { Text(label, style = MaterialTheme.typography.labelSmall); Text(value?.let { "%.2f %s".format(it, suffix) } ?: "-", style = MaterialTheme.typography.titleMedium) } } }

@Composable
private fun PermissionRequired(modifier: Modifier, onRequest: () -> Unit) { Column(modifier.fillMaxSize().padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) { Text("A câmera é necessária para enquadrar a parede."); OutlinedButton(onRequest, Modifier.padding(top = 12.dp)) { Text("Permitir câmera") } } }
