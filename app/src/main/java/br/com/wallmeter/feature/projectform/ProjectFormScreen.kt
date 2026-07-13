package br.com.wallmeter.feature.projectform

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import br.com.wallmeter.core.ui.components.SimpleTextField

/** Tela de cadastro do projeto: cliente, obra e ambiente. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectFormScreen(
    viewModel: EditorViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var showErrors by remember { mutableStateOf(false) }

    val clientError = if (showErrors) Validators.requiredText(state.clientName, "o nome do cliente") else null
    val projectError = if (showErrors) Validators.requiredText(state.projectName, "o nome da obra") else null
    val roomError = if (showErrors) Validators.requiredText(state.roomName, "o nome do ambiente") else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cadastro do projeto") },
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
                value = state.clientName,
                onValueChange = viewModel::onClientNameChange,
                label = "Nome do cliente",
                errorText = clientError,
            )
            SimpleTextField(
                value = state.projectName,
                onValueChange = viewModel::onProjectNameChange,
                label = "Nome da obra",
                errorText = projectError,
            )
            SimpleTextField(
                value = state.roomName,
                onValueChange = viewModel::onRoomNameChange,
                label = "Nome do ambiente",
                errorText = roomError,
            )
            Button(
                onClick = {
                    showErrors = true
                    val valid = Validators.requiredText(state.clientName, "o nome do cliente") == null &&
                        Validators.requiredText(state.projectName, "o nome da obra") == null &&
                        Validators.requiredText(state.roomName, "o nome do ambiente") == null
                    if (valid) onContinue()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) { Text("Continuar") }
        }
    }
}
