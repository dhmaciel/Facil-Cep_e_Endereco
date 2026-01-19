package com.example.worlo.cep_mvp.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.worlo.cep_mvp.R
import com.example.worlo.cep_mvp.data.db.SearchHistory
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.example.worlo.cep_mvp.ui.viewmodel.CepUiState
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModel

/**
 * New CEP Search Screen with switch-style tabs
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewCepSearchScreen(
    viewModel: CepViewModel,
    cepHistory: List<SearchHistory>,
    addressHistory: List<SearchHistory>,
    onNavigateToResults: (List<ResultadoPesquisa>) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val uiState by viewModel.uiState.collectAsState()

    // Handle navigation to results
    LaunchedEffect(uiState) {
        if (uiState is CepUiState.Success) {
            val results = (uiState as CepUiState.Success).results
            onNavigateToResults(results)
            viewModel.resetState()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header with status bar padding
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding() // Add status bar padding
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.titulo_app),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Switch-style tabs
        SwitchTabs(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )

        // Content based on selected tab
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> CepTabContent(
                    viewModel = viewModel,
                    uiState = uiState,
                    history = cepHistory,
                    onHistoryClick = { viewModel.replaySearch(it) },
                    onDeleteHistory = { viewModel.deleteHistoryItem(it) }
                )

                1 -> AddressTabContent(
                    viewModel = viewModel,
                    uiState = uiState,
                    history = addressHistory,
                    onHistoryClick = { viewModel.replaySearch(it) },
                    onDeleteHistory = { viewModel.deleteHistoryItem(it) }
                )
            }
        }
    }
}

/**
 * Switch-style tabs
 */
@Composable
fun SwitchTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        // CEP Tab
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (selectedTab == 0) MaterialTheme.colorScheme.primary
                    else Color.Transparent
                )
                .clickable { onTabSelected(0) }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.tab_cep),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (selectedTab == 0) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Address Tab
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (selectedTab == 1) MaterialTheme.colorScheme.primary
                    else Color.Transparent
                )
                .clickable { onTabSelected(1) }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.tab_endereco),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (selectedTab == 1) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * CEP tab content
 */
@Composable
fun CepTabContent(
    viewModel: CepViewModel,
    uiState: CepUiState,
    history: List<SearchHistory>,
    onHistoryClick: (SearchHistory) -> Unit,
    onDeleteHistory: (Long) -> Unit
) {
    var cepTextFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Fixed search form at top (not scrollable)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = cepTextFieldValue,
                onValueChange = { newValue ->
                    val input = newValue.text
                    val cleaned = input.filter { it.isDigit() }

                    if (cleaned.length <= 8) {
                        val formatted = when {
                            cleaned.length <= 5 -> cleaned
                            else -> "${cleaned.substring(0, 5)}-${cleaned.substring(5)}"
                        }

                        val newCursorPos = formatted.length
                        cepTextFieldValue = TextFieldValue(
                            text = formatted,
                            selection = androidx.compose.ui.text.TextRange(newCursorPos)
                        )
                    }
                },
                label = { Text(stringResource(R.string.placeholder_cep)) },
                placeholder = { Text(stringResource(R.string.hint_cep)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.searchByCep(cepTextFieldValue.text)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = uiState !is CepUiState.Loading,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(stringResource(R.string.buscar), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            // Loading indicator
            if (uiState is CepUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Error message
            if (uiState is CepUiState.Error) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = uiState.message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scrollable recent searches section
        RecentSearchesScrollableSection(
            searches = history,
            onSearchClick = onHistoryClick,
            onDeleteClick = onDeleteHistory,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Address tab content
 */
@Composable
fun AddressTabContent(
    viewModel: CepViewModel,
    uiState: CepUiState,
    history: List<SearchHistory>,
    onHistoryClick: (SearchHistory) -> Unit,
    onDeleteHistory: (Long) -> Unit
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
        modifier = Modifier.fillMaxSize()
    ) {
        // Fixed search form at top (not scrollable)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // State dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = ufText,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.label_estado)) },
                    placeholder = { Text(stringResource(R.string.hint_estado)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(8.dp)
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

            // City
            OutlinedTextField(
                value = cidadeText,
                onValueChange = { cidadeText = it },
                label = { Text(stringResource(R.string.label_cidade)) },
                placeholder = { Text(stringResource(R.string.hint_cidade)) },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            // Street
            OutlinedTextField(
                value = logradouroText,
                onValueChange = { logradouroText = it },
                label = { Text(stringResource(R.string.label_logradouro)) },
                placeholder = { Text(stringResource(R.string.hint_logradouro)) },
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
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.searchByAddress(ufText, cidadeText, logradouroText)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = uiState !is CepUiState.Loading,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(stringResource(R.string.buscar), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            // Loading indicator
            if (uiState is CepUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Error message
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

        Spacer(modifier = Modifier.height(16.dp))

        // Scrollable recent searches section
        RecentSearchesScrollableSection(
            searches = history,
            onSearchClick = onHistoryClick,
            onDeleteClick = onDeleteHistory,
            modifier = Modifier.weight(1f)
        )
    }
}
