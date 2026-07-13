package br.com.wallmeter.feature.openings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.wallmeter.EditorViewModel
import br.com.wallmeter.OpeningDraft
import br.com.wallmeter.core.math.DecimalInput
import br.com.wallmeter.core.math.Validators
import br.com.wallmeter.core.model.OpeningType
import br.com.wallmeter.core.ui.Formatters
import br.com.wallmeter.core.ui.components.InfoRow
import br.com.wallmeter.core.ui.components.NumberField

/** Estado do diálogo de adicionar/editar abertura. */
private data class OpeningDialogState(
    val editingLocalId: Long? = null,
    val type: OpeningType,
    val widthText: String,
    val heightText: String,
)

/** Tela de portas e janelas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpeningsScreen(
    viewModel: EditorViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var dialogState by remember { mutableStateOf<OpeningDialogState?>(null) }

    val grossArea = state.grossAreaSquareMeters
    val openingsArea = state.openingsAreaSquareMeters
    val fitError = grossArea?.let { Validators.openingsFitWall(it, openingsArea) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Portas e janelas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Adicione as aberturas da parede. A área delas é descontada da área pintável.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = {
                        dialogState = OpeningDialogState(type = OpeningType.DOOR, widthText = "0,80", heightText = "2,10")
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("+ Porta") }
                FilledTonalButton(
                    onClick = {
                        dialogState = OpeningDialogState(type = OpeningType.WINDOW, widthText = "1,20", heightText = "1,00")
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("+ Janela") }
                FilledTonalButton(
                    onClick = {
                        dialogState = OpeningDialogState(type = OpeningType.OTHER, widthText = "", heightText = "")
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("+ Outra") }
            }

            if (state.openings.isEmpty()) {
                Text(
                    text = "Nenhuma abertura adicionada. Se a parede não tiver portas ou janelas, toque em Continuar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                state.openings.forEach { opening ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Formatters.openingTypeName(opening.type),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "${Formatters.meters(opening.widthMeters)} × ${Formatters.meters(opening.heightMeters)} = ${Formatters.area(opening.areaSquareMeters)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = {
                                    dialogState = OpeningDialogState(
                                        editingLocalId = opening.localId,
                                        type = opening.type,
                                        widthText = Formatters.editable(opening.widthMeters),
                                        heightText = Formatters.editable(opening.heightMeters),
                                    )
                                },
                            ) { Icon(Icons.Filled.Edit, contentDescription = "Editar abertura") }
                            IconButton(onClick = { viewModel.removeOpening(opening.localId) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Excluir abertura",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow("Área bruta da parede", grossArea?.let { Formatters.area(it) } ?: "—")
                    InfoRow("Área total das aberturas", Formatters.area(openingsArea))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    InfoRow(
                        "Área líquida restante",
                        state.netAreaSquareMeters?.let { Formatters.area(it) } ?: "—",
                    )
                }
            }

            if (fitError != null) {
                Text(
                    text = fitError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Voltar") }
                Button(
                    onClick = onContinue,
                    enabled = fitError == null,
                    modifier = Modifier.weight(1f),
                ) { Text("Continuar") }
            }
        }
    }

    val dialog = dialogState
    if (dialog != null) {
        OpeningDialog(
            initial = dialog,
            onDismiss = { dialogState = null },
            onConfirm = { type, width, height ->
                val editingId = dialog.editingLocalId
                if (editingId == null) {
                    viewModel.addOpening(type, width, height)
                } else {
                    viewModel.updateOpening(editingId, type, width, height)
                }
                dialogState = null
            },
        )
    }
}

@Composable
private fun OpeningDialog(
    initial: OpeningDialogState,
    onDismiss: () -> Unit,
    onConfirm: (OpeningType, Double, Double) -> Unit,
) {
    var type by remember { mutableStateOf(initial.type) }
    var widthText by remember { mutableStateOf(initial.widthText) }
    var heightText by remember { mutableStateOf(initial.heightText) }
    var showErrors by remember { mutableStateOf(false) }

    val widthError = if (showErrors) Validators.positiveNumber(widthText, "a largura da abertura") else null
    val heightError = if (showErrors) Validators.positiveNumber(heightText, "a altura da abertura") else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial.editingLocalId == null) "Adicionar abertura" else "Editar abertura")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == OpeningType.DOOR,
                        onClick = { type = OpeningType.DOOR },
                        label = { Text("Porta") },
                    )
                    FilterChip(
                        selected = type == OpeningType.WINDOW,
                        onClick = { type = OpeningType.WINDOW },
                        label = { Text("Janela") },
                    )
                    FilterChip(
                        selected = type == OpeningType.OTHER,
                        onClick = { type = OpeningType.OTHER },
                        label = { Text("Outra") },
                    )
                }
                NumberField(
                    value = widthText,
                    onValueChange = { widthText = it },
                    label = "Largura",
                    suffix = "m",
                    errorText = widthError,
                )
                NumberField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = "Altura",
                    suffix = "m",
                    errorText = heightError,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    showErrors = true
                    val width = DecimalInput.parse(widthText)
                    val height = DecimalInput.parse(heightText)
                    val valid =
                        Validators.positiveNumber(widthText, "a largura da abertura") == null &&
                            Validators.positiveNumber(heightText, "a altura da abertura") == null
                    if (valid && width != null && height != null) {
                        onConfirm(type, width, height)
                    }
                },
            ) { Text("Confirmar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}
