package com.example.worlo.cep_mvp.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.worlo.cep_mvp.R
import com.example.worlo.cep_mvp.data.CepRepository
import com.example.worlo.cep_mvp.data.db.AppDatabase
import com.example.worlo.cep_mvp.data.db.SearchHistoryRepository
import com.example.worlo.cep_mvp.data.review.ReviewPreferencesRepository
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.example.worlo.cep_mvp.main.web_api.ApiClient
import com.example.worlo.cep_mvp.main.web_api.ApiInterface
import com.example.worlo.cep_mvp.ui.theme.CepMvpTheme
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModel
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModelFactory
import com.google.android.gms.ads.MobileAds

/**
 * Modern Compose-based MainActivity matching design mockup
 */
class MainComposeActivity : ComponentActivity() {

    private lateinit var viewModel: CepViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        enableEdgeToEdge()

        // Initialize AdMob
        MobileAds.initialize(this) {}

        // Setup ViewModel with database
        val apiService = ApiClient.getClient(this).create(ApiInterface::class.java)
        val repository = CepRepository(apiService)
        val database = AppDatabase.getInstance(applicationContext)
        val historyRepository = SearchHistoryRepository(database.searchHistoryDao())
        val reviewPreferencesRepository = ReviewPreferencesRepository(applicationContext)
        val viewModelFactory =
            CepViewModelFactory(repository, historyRepository, reviewPreferencesRepository)
        viewModel = ViewModelProvider(this, viewModelFactory)[CepViewModel::class.java]

        setContent {
            CepMvpTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainApp(viewModel)
                }
            }
        }
    }
}

/**
 * Main app composable with navigation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: CepViewModel) {
    val navController = rememberNavController()
    var searchResults by remember { mutableStateOf<List<ResultadoPesquisa>>(emptyList()) }
    var selectedBottomBarItem by remember { mutableStateOf(SearchListMode.Recent) }

    // Collect StateFlows from ViewModel
    val favorites by viewModel.favorites.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
    val searchQuery by viewModel.lastSearchQuery.collectAsState()

    // Observe current back stack entry
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Column(modifier = Modifier.fillMaxSize()) {
        // Main content
        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = "main"
            ) {
                composable("main") {
                    NewCepSearchScreen(
                        viewModel = viewModel,
                        favorites = favorites,
                        recentSearches = recentSearches,
                        selectedListMode = selectedBottomBarItem,
                        onNavigateToResults = { results ->
                            searchResults = results
                            navController.navigate("results")
                        }
                    )
                }
                composable("results") {
                    ResultsScreen(
                        results = searchResults,
                        searchQuery = searchQuery,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        viewModel = viewModel,
                        favorites = favorites
                    )
                }
            }
        }

        // Fixed native ad above bottom bar (only on main screen)
        if (shouldShowAds() && currentRoute == "main") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 4.dp
            ) {
                NativeAdComposable(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        if (currentRoute == "main") {
            if (favorites.isNotEmpty() || recentSearches.isNotEmpty())
                SearchBottomBar(
                    selectedItem = selectedBottomBarItem,
                    onItemSelected = { selectedBottomBarItem = it }
                )
        } else {
            Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

/**
 * Modern Search Bottom Bar matching design
 */
@Composable
fun SearchBottomBar(
    selectedItem: SearchListMode,
    onItemSelected: (SearchListMode) -> Unit
) {
    val indicatorOffset by animateFloatAsState(
        targetValue = when (selectedItem) {
            SearchListMode.Recent -> 0f
            SearchListMode.Favorites -> 1f
        },
        label = "indicatorOffset"
    )

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        Divider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color(0xFFE2E8F0)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            // Animated Top Line Indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(3.dp)
                    .graphicsLayer {
                        translationX = indicatorOffset * size.width
                    }
                    .padding(horizontal = 40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF00B16A))
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Item 1: Recentes
                val isRecentSelected = selectedItem == SearchListMode.Recent
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onItemSelected(SearchListMode.Recent) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isRecentSelected) Icons.Filled.AccessTime else Icons.Outlined.AccessTime,
                        contentDescription = stringResource(R.string.bottom_bar_recent),
                        tint = if (isRecentSelected) Color(0xFF00B16A) else Color(0xFF757F8C),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.bottom_bar_recent),
                        fontSize = 12.sp,
                        fontWeight = if (isRecentSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isRecentSelected) Color(0xFF00B16A) else Color(0xFF757F8C)
                    )
                }

                // Item 2: Favoritos
                val isFavoriteSelected = selectedItem == SearchListMode.Favorites
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onItemSelected(SearchListMode.Favorites) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isFavoriteSelected) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = stringResource(R.string.titulo_favoritos),
                        tint = if (isFavoriteSelected) Color(0xFF00B16A) else Color(0xFF757F8C),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.titulo_favoritos),
                        fontSize = 12.sp,
                        fontWeight = if (isFavoriteSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isFavoriteSelected) Color(0xFF00B16A) else Color(0xFF757F8C)
                    )
                }
            }
        }
    }
}
