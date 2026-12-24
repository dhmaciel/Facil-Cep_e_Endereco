package com.example.worlo.cep_mvp.ui.compose

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.example.worlo.cep_mvp.BuildConfig
import com.example.worlo.cep_mvp.R
import com.example.worlo.cep_mvp.data.db.SearchHistory
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModel
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import kotlinx.coroutines.launch

/**
 * Screen to display CEP search results matching design
 */
@Composable
fun ResultsScreen(
    results: List<ResultadoPesquisa>,
    searchQuery: String = "",
    onNavigateBack: () -> Unit,
    viewModel: CepViewModel,
    favorites: List<SearchHistory> = emptyList()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(results) {
        if (results.isNotEmpty()) {
            viewModel.onSuccessfulSearchResultDisplayed()
        }
    }

    ReviewPromptDialog(viewModel = viewModel)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header with status bar padding
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.voltar),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = stringResource(R.string.titulo_resultados),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (searchQuery.isNotBlank()) {
                        Text(
                            text = context.resources.getQuantityString(
                                R.plurals.resultados_encontrados,
                                results.size,
                                results.size,
                                searchQuery
                            ),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Box to hold the results list and snackbar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results) { result ->
                    val isFavorite = favorites.any { favorite ->
                        when {
                            !result.cep.isNullOrBlank() -> {
                                favorite.cep == result.cep.replace("-", "")
                            }
                            else -> {
                                favorite.uf == result.uf &&
                                        favorite.cidade == result.localidade &&
                                        favorite.logradouro == result.logradouro
                            }
                        }
                    }

                    ResultCard(
                        result = result,
                        isFavorite = isFavorite,
                        onToggleFavorite = {
                            scope.launch {
                                val isNowFavorite = viewModel.toggleFavoriteForResult(result)
                                val message = if (isNowFavorite) {
                                    viewModel.onFavoriteAdded()
                                    context.getString(R.string.endereco_salvo_favoritos)
                                } else {
                                    context.getString(R.string.endereco_removido_favoritos)
                                }
                                snackbarHostState.showSnackbar(
                                    message = message,
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    )
                }
            }

            // SnackbarHost
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            )
        }

        // Banner Ad at the bottom
        if (shouldShowAds()) {
            BannerAdView(
                modifier = Modifier
            )
        } else {
            Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.tappableElement))
        }
    }
}

/**
 * Card displaying a single result matching mockup Screen 3
 */
@Composable
fun ResultCard(
    result: ResultadoPesquisa,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top row: Street name and Favorite star button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Street name
                Text(
                    text = result.logradouro ?: "Sem logradouro",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                // Favorite star button
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(24.dp)
                ) {
                    if (isFavorite) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = stringResource(R.string.favoritar),
                            tint = Color(0xFF00B16A),
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.StarBorder,
                            contentDescription = stringResource(R.string.favoritar),
                            tint = Color(0xFF00B16A),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Subtitle: Neighborhood + City, State
            val locationText = buildString {
                if (!result.bairro.isNullOrBlank()) append("${result.bairro} • ")
                append("${result.localidade ?: ""}, ${result.uf ?: ""}")
            }
            Text(
                text = locationText,
                fontSize = 13.sp,
                color = Color(0xFF757F8C)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Green CEP pill badge
            if (!result.cep.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF00B16A))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = result.cep ?: "",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Divider line
            Divider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = Color(0xFFE2E8F0)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom action buttons row: Copiar, Compartilhar, Google Maps, Waze
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Copiar button
                val context = LocalContext.current
                TextButton(
                    onClick = { copyAddressToClipboard(context, result) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.copiar),
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF555E68)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.copiar),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF555E68)
                    )
                }

                // Compartilhar button
                TextButton(
                    onClick = { shareAddress(context, result) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.compartilhar),
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF555E68)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.compartilhar),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF555E68)
                    )
                }

                // Google Maps button
                TextButton(
                    onClick = { openGoogleMaps(context, result) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "G",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4285F4)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Maps",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF4285F4)
                    )
                }

                // Waze button
                TextButton(
                    onClick = { openWaze(context, result) },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.route_24px),
                        contentDescription = "Waze",
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF9335D7)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Waze",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF9335D7)
                    )
                }
            }
        }
    }
}

/**
 * Composable for displaying banner ad
 */
@Composable
fun BannerAdView(
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = BuildConfig.BANNER_AD_UNIT_ID
                loadAd(AdRequest.Builder().build())
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    )
}

/**
 * Formats the address result into a readable string
 */
private fun formatAddress(result: ResultadoPesquisa): String {
    val parts = mutableListOf<String>()

    result.cep?.let { if (it.isNotBlank()) parts.add("CEP: $it") }
    result.logradouro?.let { if (it.isNotBlank()) parts.add(it) }
    result.complemento?.let { if (it.isNotBlank()) parts.add(it) }
    result.bairro?.let { if (it.isNotBlank()) parts.add(it) }
    result.localidade?.let { if (it.isNotBlank()) parts.add(it) }
    result.uf?.let { if (it.isNotBlank()) parts.add(it) }

    return parts.joinToString(", ")
}

/**
 * Copies the address to clipboard
 */
private fun copyAddressToClipboard(context: Context, result: ResultadoPesquisa) {
    val addressText = formatAddress(result)
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Endereço", addressText)
    clipboardManager.setPrimaryClip(clip)

    Toast.makeText(
        context,
        context.getString(R.string.endereco_copiado),
        Toast.LENGTH_SHORT
    ).show()
}

/**
 * Shares the address using Android share sheet
 */
private fun shareAddress(context: Context, result: ResultadoPesquisa) {
    val addressText = formatAddress(result)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, addressText)
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.compartilhar_endereco))
    }

    context.startActivity(
        Intent.createChooser(shareIntent, context.getString(R.string.compartilhar_endereco))
    )
}

/**
 * Opens the address in Google Maps
 */
private fun openGoogleMaps(context: Context, result: ResultadoPesquisa) {
    val address = buildMapsQuery(result)
    val uri = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(address)}".toUri()
    val intent = Intent(Intent.ACTION_VIEW, uri)
    intent.setPackage("com.google.android.apps.maps")

    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        val browserIntent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(browserIntent)
    }
}

/**
 * Opens the address in Waze
 */
private fun openWaze(context: Context, result: ResultadoPesquisa) {
    val address = buildMapsQuery(result)
    val uri = "waze://?q=${Uri.encode(address)}".toUri()
    val intent = Intent(Intent.ACTION_VIEW, uri)

    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        val webUri = "https://waze.com/ul?q=${Uri.encode(address)}".toUri()
        val webIntent = Intent(Intent.ACTION_VIEW, webUri)
        context.startActivity(webIntent)
    }
}

/**
 * Builds a query string for maps navigation
 */
private fun buildMapsQuery(result: ResultadoPesquisa): String {
    val parts = mutableListOf<String>()
    result.logradouro?.let { if (it.isNotBlank()) parts.add(it) }
    result.bairro?.let { if (it.isNotBlank()) parts.add(it) }
    result.localidade?.let { if (it.isNotBlank()) parts.add(it) }
    result.uf?.let { if (it.isNotBlank()) parts.add(it) }
    result.cep?.let { if (it.isNotBlank()) parts.add(it) }

    return parts.joinToString(", ")
}
