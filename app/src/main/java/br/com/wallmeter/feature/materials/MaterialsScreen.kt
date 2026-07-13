package br.com.wallmeter.feature.materials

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.wallmeter.EditorViewModel
import br.com.wallmeter.core.math.Validators
import br.com.wallmeter.core.ui.Formatters
import br.com.wallmeter.core.ui.components.NumberField
import br.com.wallmeter.core.ui.components.SimpleTextField

/** Tela de material: tinta, rendimento, demãos, desperdício e preço. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialsScreen(
    viewModel: EditorViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var showErrors by remember { mutableStateOf(false) }

    val coverageError = if (showErrors) Validators.positiveNumber(state.coverageText, "o rendimento da tinta") else null
    val coatsError = if (showErrors) Validators.positiveInt(state.coatsText, "o número de demãos") else null
    val wasteError = if (showErrors) Validators.wastePercentage(state.wasteText) else null
    val priceError = if (showErrors) Validators.optionalNonNegativeNumber(state.priceText, "o preço por litro") else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Material") },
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
            SimpleTextField(
                value = state.brand,
                onValueChange = viewModel::onBrandChange,
                label = "Marca (opcional)",
            )
            SimpleTextField(
                value = state.productName,
                onValueChange = viewModel::onProductNameChange,
                label = "Nome do produto (opcional)",
            )
            NumberField(
                value = state.coverageText,
                onValueChange = viewModel::onCoverageChange,
                label = "Rendimento da tinta",
                suffix = "m²/L",
                errorText = coverageError,
            )
            NumberField(
                value = state.coatsText,
                onValueChange = viewModel::onCoatsChange,
                label = "Número de demãos",
                keyboardType = KeyboardType.Number,
                errorText = coatsError,
            )
            NumberField(
                value = state.wasteText,
                onValueChange = viewModel::onWasteChange,
                label = "Margem de desperdício",
                suffix = "%",
                errorText = wasteError,
            )
            NumberField(
                value = state.priceText,
                onValueChange = viewModel::onPriceChange,
                label = "Preço por litro (opcional)",
                suffix = "R$/L",
                errorText = priceError,
            )
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Embalagens consideradas",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = state.packageSizesLiters.joinToString(", ") { Formatters.packageSize(it) },
                        style = MaterialTheme.typography.bodyLarge,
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
                            Validators.positiveNumber(state.coverageText, "o rendimento da tinta") == null &&
                                Validators.positiveInt(state.coatsText, "o número de demãos") == null &&
                                Validators.wastePercentage(state.wasteText) == null &&
                                Validators.optionalNonNegativeNumber(state.priceText, "o preço por litro") == null
                        if (valid) onContinue()
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Ver resultado") }
            }
        }
    }
}
