package com.example.worlo.cep_mvp.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.worlo.cep_mvp.BuildConfig
import com.example.worlo.cep_mvp.R
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * Screen to display CEP search results
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    results: List<ResultadoPesquisa>,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_resultados)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.voltar))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results) { result ->
                    ResultCard(result)
                }
            }
            // Banner Ad at the bottom
            BannerAdView()
        }
    }
}

/**
 * Card displaying a single result
 */
@Composable
fun ResultCard(result: ResultadoPesquisa) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // CEP
            if (!result.cep.isNullOrBlank()) {
                ResultField(label = stringResource(R.string.label_cep), value = result.cep)
            }

            // Logradouro
            if (!result.logradouro.isNullOrBlank()) {
                ResultField(label = stringResource(R.string.label_logradouro), value = result.logradouro)
            }

            // Complemento
            if (!result.complemento.isNullOrBlank()) {
                ResultField(label = stringResource(R.string.label_complemento), value = result.complemento)
            }

            // Bairro
            if (!result.bairro.isNullOrBlank()) {
                ResultField(label = stringResource(R.string.label_bairro), value = result.bairro)
            }

            // Localidade
            if (!result.localidade.isNullOrBlank()) {
                ResultField(label = stringResource(R.string.label_cidade), value = result.localidade)
            }

            // UF
            if (!result.uf.isNullOrBlank()) {
                ResultField(label = stringResource(R.string.label_uf), value = result.uf)
            }
        }
    }
}

/**
 * Single field in the result card
 */
@Composable
fun ResultField(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Composable for displaying banner ad
 */
@Composable
fun BannerAdView() {
    val context = LocalContext.current
    AndroidView(
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = BuildConfig.BANNER_AD_UNIT_ID
                loadAd(AdRequest.Builder().build())
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    )
}
