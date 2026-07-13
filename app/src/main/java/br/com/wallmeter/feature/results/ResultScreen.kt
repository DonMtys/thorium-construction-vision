package br.com.wallmeter.feature.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.wallmeter.EditorUiState
import br.com.wallmeter.EditorViewModel
import br.com.wallmeter.core.ui.Formatters
import br.com.wallmeter.core.ui.components.InfoRow
import br.com.wallmeter.core.ui.components.SectionTitle
import br.com.wallmeter.domain.EstimateResult
import br.com.wallmeter.feature.report.PdfReportGenerator
import br.com.wallmeter.feature.report.ReportData
import br.com.wallmeter.feature.report.ReportOpening
import br.com.wallmeter.feature.report.ReportSharer
import java.io.File

/** Tela de resultado: resumo completo, salvar, PDF e compartilhamento. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    viewModel: EditorViewModel,
    onEditData: () -> Unit,
    onBackToHome: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var lastPdfFile by remember { mutableStateOf<File?>(null) }

    val estimate = state.estimate

    LaunchedEffect(state.userMessage) {
        val message = state.userMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeUserMessage()
        }
    }

    fun generatePdf(showConfirmation: Boolean): File? {
        val report = buildReportData(state, estimate) ?: run {
            viewModel.showMessage("Complete todas as etapas antes de gerar o PDF.")
            return null
        }
        return try {
            val file = PdfReportGenerator(context).generate(report)
            lastPdfFile = file
            if (showConfirmation) viewModel.showMessage("PDF gerado com sucesso.")
            file
        } catch (exception: Exception) {
            viewModel.showMessage("Erro ao gerar o PDF: ${exception.message ?: "erro desconhecido"}.")
            null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resultado") },
                navigationIcon = {
                    IconButton(onClick = onBackToHome) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar ao início")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            SectionTitle("Projeto")
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow("Cliente", state.clientName.ifBlank { "—" })
                    InfoRow("Obra", state.projectName.ifBlank { "—" })
                    InfoRow("Ambiente", state.roomName.ifBlank { "—" })
                }
            }

            SectionTitle("Medidas")
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow("Largura", state.wallWidthMeters?.let { Formatters.meters(it) } ?: "—")
                    InfoRow("Altura", state.wallHeightMeters?.let { Formatters.meters(it) } ?: "—")
                    InfoRow("Área bruta", state.grossAreaSquareMeters?.let { Formatters.area(it) } ?: "—")
                    InfoRow("Área das aberturas", Formatters.area(state.openingsAreaSquareMeters))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    InfoRow("Área líquida pintável", state.netAreaSquareMeters?.let { Formatters.area(it) } ?: "—")
                }
            }

            if (state.openings.isNotEmpty()) {
                SectionTitle("Portas e janelas")
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        state.openings.forEach { opening ->
                            InfoRow(
                                Formatters.openingTypeName(opening.type),
                                "${Formatters.meters(opening.widthMeters)} × ${Formatters.meters(opening.heightMeters)} = ${Formatters.area(opening.areaSquareMeters)}",
                            )
                        }
                    }
                }
            }

            SectionTitle("Tinta")
            if (estimate != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val materialName = listOfNotNull(
                            state.brand.trim().ifBlank { null },
                            state.productName.trim().ifBlank { null },
                        ).joinToString(" — ")
                        if (materialName.isNotBlank()) InfoRow("Produto", materialName)
                        InfoRow("Rendimento", state.coverage?.let { Formatters.coverage(it) } ?: "—")
                        InfoRow("Demãos", state.coats?.toString() ?: "—")
                        InfoRow("Margem de desperdício", state.wastePercentage?.let { Formatters.percent(it) } ?: "—")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        InfoRow("Litros (sem margem)", Formatters.liters(estimate.requiredLiters))
                        InfoRow("Litros (com margem)", Formatters.liters(estimate.requiredLitersWithWaste))
                        InfoRow("Embalagens sugeridas", Formatters.packages(estimate.suggestedPackages))
                        InfoRow("Total comprado", Formatters.liters(estimate.purchasedLiters))
                        val cost = estimate.estimatedCost
                        if (cost != null) InfoRow("Custo estimado", Formatters.money(cost))
                    }
                }
            } else {
                Text(
                    text = "Preencha as etapas anteriores para ver a estimativa completa.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { viewModel.saveProject() },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(if (state.isSaving) "Salvando..." else "Salvar projeto") }
                Button(
                    onClick = { generatePdf(showConfirmation = true) },
                    enabled = estimate != null,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Gerar PDF") }
                Button(
                    onClick = {
                        val file = lastPdfFile ?: generatePdf(showConfirmation = false)
                        if (file != null) ReportSharer.share(context, file)
                    },
                    enabled = estimate != null,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Compartilhar PDF") }
                OutlinedButton(
                    onClick = onEditData,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Editar dados") }
                TextButton(
                    onClick = onBackToHome,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Voltar ao início") }
            }
        }
    }
}

/** Monta os dados do relatório a partir do estado; null se algo essencial faltar. */
private fun buildReportData(state: EditorUiState, estimate: EstimateResult?): ReportData? {
    if (estimate == null) return null
    val width = state.wallWidthMeters ?: return null
    val height = state.wallHeightMeters ?: return null
    val grossArea = state.grossAreaSquareMeters ?: return null
    val netArea = state.netAreaSquareMeters ?: return null
    val coverage = state.coverage ?: return null
    val coats = state.coats ?: return null
    val waste = state.wastePercentage ?: return null
    return ReportData(
        clientName = state.clientName,
        projectName = state.projectName,
        roomName = state.roomName,
        wallWidthMeters = width,
        wallHeightMeters = height,
        grossAreaSquareMeters = grossArea,
        openings = state.openings.map {
            ReportOpening(
                label = Formatters.openingTypeName(it.type),
                widthMeters = it.widthMeters,
                heightMeters = it.heightMeters,
                areaSquareMeters = it.areaSquareMeters,
            )
        },
        openingsAreaSquareMeters = state.openingsAreaSquareMeters,
        netAreaSquareMeters = netArea,
        coverageSquareMetersPerLiter = coverage,
        coats = coats,
        wastePercentage = waste,
        requiredLiters = estimate.requiredLiters,
        requiredLitersWithWaste = estimate.requiredLitersWithWaste,
        packagesText = Formatters.packages(estimate.suggestedPackages),
        estimatedCost = estimate.estimatedCost,
    )
}
