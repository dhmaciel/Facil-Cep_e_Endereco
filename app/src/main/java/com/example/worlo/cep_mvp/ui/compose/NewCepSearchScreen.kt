package com.example.worlo.cep_mvp.ui.compose

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.worlo.cep_mvp.R
import com.example.worlo.cep_mvp.data.db.SearchHistory
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.example.worlo.cep_mvp.ui.viewmodel.CepUiState
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * Modernized CEP Search Screen with switch-style tabs and card container
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewCepSearchScreen(
    viewModel: CepViewModel,
    favorites: List<SearchHistory>,
    recentSearches: List<SearchHistory>,
    selectedListMode: SearchListMode,
    onNavigateToResults: (List<ResultadoPesquisa>) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val uiState by viewModel.uiState.collectAsState()

    ReviewPromptDialog(viewModel = viewModel)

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
        // Modern Header with title and subtitle
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = stringResource(R.string.titulo_app),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Rápido, preciso e integrado ao mapa",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Switch-style tabs
        SwitchTabs(
            selectedTab = selectedTab,
            onTabSelected = {
                viewModel.resetState()
                selectedTab = it
            }
        )

        // Content based on selected tab
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> CepTabContent(
                    viewModel = viewModel,
                    uiState = uiState,
                    favorites = favorites,
                    recentSearches = recentSearches,
                    selectedListMode = selectedListMode,
                    onHistoryClick = { viewModel.replaySearch(it) },
                    onDeleteHistory = { viewModel.deleteHistoryItem(it) }
                )

                1 -> AddressTabContent(
                    viewModel = viewModel,
                    uiState = uiState,
                    favorites = favorites,
                    recentSearches = recentSearches,
                    selectedListMode = selectedListMode,
                    onHistoryClick = { viewModel.replaySearch(it) },
                    onDeleteHistory = { viewModel.deleteHistoryItem(it) }
                )
            }
        }
    }
}

/**
 * Switch-style tabs matching the mockup [ CEP ] [ ENDEREÇO ]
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
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFEAECEE))
            .padding(4.dp)
    ) {
        // CEP Tab
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (selectedTab == 0) Color(0xFF00B16A)
                    else Color.Transparent
                )
                .clickable { onTabSelected(0) }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.tab_cep),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (selectedTab == 0) Color.White else Color(0xFF555E68)
            )
        }

        // Address Tab
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (selectedTab == 1) Color(0xFF00B16A)
                    else Color.Transparent
                )
                .clickable { onTabSelected(1) }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.tab_endereco),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (selectedTab == 1) Color.White else Color(0xFF555E68)
            )
        }
    }
}

/**
 * CEP tab content inside modern card container
 */
@Composable
fun CepTabContent(
    viewModel: CepViewModel,
    uiState: CepUiState,
    favorites: List<SearchHistory>,
    recentSearches: List<SearchHistory>,
    selectedListMode: SearchListMode,
    onHistoryClick: (SearchHistory) -> Unit,
    onDeleteHistory: (Long) -> Unit
) {
    var cepTextFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    val focusManager = LocalFocusManager.current
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            viewModel.searchByLocation(context) { formattedCep ->
                cepTextFieldValue = TextFieldValue(
                    text = formattedCep,
                    selection = TextRange(formattedCep.length)
                )
            }
        } else {
            Toast.makeText(
                context,
                "Permissão de localização necessária para buscar o CEP via GPS.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Modern Form Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // OutlinedTextField with search icon and Colar button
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
                    placeholder = { Text(stringResource(R.string.hint_cep)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = Color(0xFF757F8C)
                        )
                    },
                    trailingIcon = {
                        if (cepTextFieldValue.text.isNotEmpty()) {
                            IconButton(
                                onClick = { cepTextFieldValue = TextFieldValue("") },
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = stringResource(R.string.limpar_cep),
                                    tint = Color(0xFF757F8C)
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    val text = clipboardManager.getText()?.text
                                    if (!text.isNullOrBlank()) {
                                        val cleaned = text.filter { it.isDigit() }
                                        if (cleaned.length <= 8) {
                                            val formatted = when {
                                                cleaned.length <= 5 -> cleaned
                                                else -> "${cleaned.substring(0, 5)}-${cleaned.substring(5)}"
                                            }
                                            cepTextFieldValue = TextFieldValue(
                                                text = formatted,
                                                selection = TextRange(formatted.length)
                                            )
                                        }
                                    }
                                },
                                contentPadding = PaddingValues(
                                    horizontal = 8.dp,
                                    vertical = 4.dp
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .height(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = Color(0xFF4A5568)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Colar",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF4A5568)
                                )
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
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00B16A),
                        unfocusedBorderColor = Color(0xFFCBD5E0)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // GPS action button with explicit button style and border
                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        val hasFine = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val hasCoarse = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasFine || hasCoarse) {
                            viewModel.searchByLocation(context) { formattedCep ->
                                cepTextFieldValue = TextFieldValue(
                                    text = formattedCep,
                                    selection = TextRange(formattedCep.length)
                                )
                            }
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF00B16A).copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFF00B16A).copy(alpha = 0.08f),
                        contentColor = Color(0xFF00B16A)
                    ),
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF00B16A),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Usar minha localização atual (GPS)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF00B16A)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Consultar Button
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.searchByCep(cepTextFieldValue.text)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = uiState !is CepUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00B16A),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        stringResource(R.string.buscar),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Loading indicator
                if (uiState is CepUiState.Loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF00B16A)
                        )
                    }
                }

                // Error message
                if (uiState is CepUiState.Error) {
                    TimedTextCard(viewModel, uiState.message)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        SearchHistoryListSection(
            selectedListMode = selectedListMode,
            favorites = favorites,
            recentSearches = recentSearches,
            onHistoryClick = onHistoryClick,
            onDeleteHistory = onDeleteHistory,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TimedTextCard(viewModel: CepViewModel, textToShow: String) {
    var isVisible by remember { mutableStateOf(true) }

    LaunchedEffect(key1 = Unit) {
        delay(3000.milliseconds)
        isVisible = false
        viewModel.resetState()
    }

    if (isVisible) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = textToShow,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

/**
 * Address tab content inside modern card container
 */
@Composable
fun AddressTabContent(
    viewModel: CepViewModel,
    uiState: CepUiState,
    favorites: List<SearchHistory>,
    recentSearches: List<SearchHistory>,
    selectedListMode: SearchListMode,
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
        // Modern Form Card for Address
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // State dropdown
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = if (ufText.isEmpty()) "" else ufText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.label_estado)) },
                        placeholder = { Text("Selecione o Estado") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00B16A),
                            unfocusedBorderColor = Color(0xFFCBD5E0)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(10.dp)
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
                    placeholder = { Text("Ex: Betim") },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    trailingIcon = {
                        if (cidadeText.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.limpar_cidade),
                                modifier = Modifier
                                    .clickable {
                                        cidadeText = ""
                                    }
                            )
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00B16A),
                        unfocusedBorderColor = Color(0xFFCBD5E0)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                // Street
                OutlinedTextField(
                    value = logradouroText,
                    onValueChange = { logradouroText = it },
                    label = { Text(stringResource(R.string.label_logradouro)) },
                    placeholder = { Text("Ex: Rua Prímola") },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            viewModel.searchByAddress(ufText, cidadeText, logradouroText)
                        }
                    ),
                    trailingIcon = {
                        if (logradouroText.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.limpar_logradouro),
                                modifier = Modifier
                                    .clickable {
                                        logradouroText = ""
                                    }
                            )
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00B16A),
                        unfocusedBorderColor = Color(0xFFCBD5E0)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.searchByAddress(ufText, cidadeText, logradouroText)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = uiState !is CepUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00B16A),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        stringResource(R.string.buscar),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Loading indicator
                if (uiState is CepUiState.Loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF00B16A)
                        )
                    }
                }

                // Error message
                if (uiState is CepUiState.Error) {
                    TimedTextCard(viewModel, uiState.message)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SearchHistoryListSection(
            selectedListMode = selectedListMode,
            favorites = favorites,
            recentSearches = recentSearches,
            onHistoryClick = onHistoryClick,
            onDeleteHistory = onDeleteHistory,
            modifier = Modifier.weight(1f)
        )
    }
}
