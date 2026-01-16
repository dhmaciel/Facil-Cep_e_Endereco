package com.example.worlo.cep_mvp.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.example.worlo.cep_mvp.ui.viewmodel.CepUiState
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModel

/**
 * Main CEP Search Screen with tabs for CEP and Address search
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CepSearchScreen(
    viewModel: CepViewModel,
    onNavigateToResults: (List<ResultadoPesquisa>) -> Unit
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val uiState by viewModel.uiState.collectAsState()

    // Handle navigation to results
    LaunchedEffect(uiState) {
        if (uiState is CepUiState.Success) {
            val results = (uiState as CepUiState.Success).results
            onNavigateToResults(results)
            viewModel.resetState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Busca CEP") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Por CEP") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Por Endereço") }
                )
            }

            when (selectedTabIndex) {
                0 -> CepSearchTab(viewModel, uiState)
                1 -> AddressSearchTab(viewModel, uiState)
            }
        }
    }
}

/**
 * Tab for searching by CEP
 */
@Composable
fun CepSearchTab(
    viewModel: CepViewModel,
    uiState: CepUiState
) {
    var cepTextFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = cepTextFieldValue,
            onValueChange = { newValue ->
                val input = newValue.text
                val cleaned = input.filter { it.isDigit() }

                // Limit to 8 digits (which becomes 9 characters with dash)
                if (cleaned.length <= 8) {
                    val formatted = when {
                        cleaned.length <= 5 -> cleaned
                        else -> "${cleaned.substring(0, 5)}-${cleaned.substring(5)}"
                    }

                    // Calculate cursor position
                    val oldText = cepTextFieldValue.text
                    val oldCleaned = oldText.filter { it.isDigit() }
                    val oldCursorPos = cepTextFieldValue.selection.start

                    val newCursorPos = if (cleaned.length > oldCleaned.length) {
                        // User added digits - move cursor forward
                        val addedDigits = cleaned.length - oldCleaned.length
                        val digitsBeforeOldCursor =
                            oldText.take(oldCursorPos).count { it.isDigit() }
                        val newDigitPosition = digitsBeforeOldCursor + addedDigits

                        // Account for dash
                        if (newDigitPosition > 5) {
                            newDigitPosition + 1 // +1 for the dash
                        } else {
                            newDigitPosition
                        }
                    } else if (cleaned.length < oldCleaned.length) {
                        // User deleted digits
                        val digitsBeforeOldCursor =
                            oldText.take(oldCursorPos).count { it.isDigit() }
                        val deletedCount = oldCleaned.length - cleaned.length
                        val newDigitPosition =
                            (digitsBeforeOldCursor - deletedCount).coerceAtLeast(0)

                        // Account for dash
                        if (newDigitPosition > 5) {
                            newDigitPosition + 1 // +1 for the dash
                        } else {
                            newDigitPosition
                        }
                    } else {
                        // Text length same, user might have moved cursor or replaced text
                        newValue.selection.start.coerceIn(0, formatted.length)
                    }

                    cepTextFieldValue = TextFieldValue(
                        text = formatted,
                        selection = androidx.compose.ui.text.TextRange(
                            newCursorPos.coerceIn(
                                0,
                                formatted.length
                            )
                        )
                    )
                }
            },
            label = { Text("CEP") },
            placeholder = { Text("00000-000") },
            trailingIcon = {
                if (cepTextFieldValue.text.isNotEmpty()) {
                    IconButton(onClick = { cepTextFieldValue = TextFieldValue("") }) {
                        Icon(Icons.Default.Clear, "Limpar")
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focusManager.clearFocus()
                    viewModel.searchByCep(cepTextFieldValue.text)
                }
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                focusManager.clearFocus()
                viewModel.searchByCep(cepTextFieldValue.text)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState !is CepUiState.Loading
        ) {
            Icon(Icons.Default.Search, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pesquisar")
        }

        // Show loading indicator
        if (uiState is CepUiState.Loading) {
            CircularProgressIndicator()
        }

        // Show error message
        if (uiState is CepUiState.Error) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

/**
 * Tab for searching by Address
 */
@Composable
fun AddressSearchTab(
    viewModel: CepViewModel,
    uiState: CepUiState
) {
    var ufText by remember { mutableStateOf("") }
    var cidadeText by remember { mutableStateOf("") }
    var logradouroText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val estados = listOf(
        "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA",
        "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN",
        "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // State dropdown
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = ufText,
                onValueChange = {},
                readOnly = true,
                label = { Text("Estado") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                estados.forEach { estado ->
                    DropdownMenuItem(
                        text = { Text(estado) },
                        onClick = {
                            ufText = estado
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = cidadeText,
            onValueChange = { cidadeText = it },
            label = { Text("Cidade") },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = logradouroText,
            onValueChange = { logradouroText = it },
            label = { Text("Logradouro") },
            trailingIcon = {
                if (logradouroText.isNotEmpty() || cidadeText.isNotEmpty() || ufText.isNotEmpty()) {
                    IconButton(onClick = {
                        ufText = ""
                        cidadeText = ""
                        logradouroText = ""
                    }) {
                        Icon(Icons.Default.Clear, "Limpar")
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focusManager.clearFocus()
                    viewModel.searchByAddress(ufText, cidadeText, logradouroText)
                }
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                focusManager.clearFocus()
                viewModel.searchByAddress(ufText, cidadeText, logradouroText)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState !is CepUiState.Loading
        ) {
            Icon(Icons.Default.Search, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pesquisar")
        }

        // Show loading indicator
        if (uiState is CepUiState.Loading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // Show error message
        if (uiState is CepUiState.Error) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
