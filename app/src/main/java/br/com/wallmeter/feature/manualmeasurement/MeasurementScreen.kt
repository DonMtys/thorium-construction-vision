package br.com.wallmeter.feature.manualmeasurement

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.wallmeter.EditorViewModel
import br.com.wallmeter.core.math.Validators
import br.com.wallmeter.core.ui.Formatters
import br.com.wallmeter.core.ui.components.NumberField

/** Tela de medição manual: largura e altura da parede, área bruta em tempo real. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeasurementScreen(
    viewModel: EditorViewModel,
    onOpenCamera: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var showErrors by remember { mutableStateOf(false) }

    val widthError = if (showErrors) Validators.positiveNumber(state.wallWidthText, "a largura da parede") else null
    val heightError = if (showErrors) Validators.positiveNumber(state.wallHeightText, "a altura da parede") else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medição da parede") },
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
                text = "Informe as medidas da parede em metros. Use vírgula ou ponto para decimais (ex.: 2,70).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onOpenCamera,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Medir com a câmera")
            }
            NumberField(
                value = state.wallWidthText,
                onValueChange = viewModel::onWallWidthChange,
                label = "Largura da parede",
                suffix = "m",
                errorText = widthError,
            )
            NumberField(
                value = state.wallHeightText,
                onValueChange = viewModel::onWallHeightChange,
                label = "Altura da parede",
                suffix = "m",
                errorText = heightError,
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Área bruta",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = state.grossAreaSquareMeters?.let { Formatters.area(it) } ?: "—",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Voltar") }
                Button(
                    onClick = {
                        showErrors = true
                        val valid =
                            Validators.positiveNumber(state.wallWidthText, "a largura da parede") == null &&
                                Validators.positiveNumber(state.wallHeightText, "a altura da parede") == null
                        if (valid) onContinue()
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Continuar") }
            }
        }
    }
}
