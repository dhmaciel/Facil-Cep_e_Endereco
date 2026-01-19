package com.example.worlo.cep_mvp.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.worlo.cep_mvp.data.CepRepository
import com.example.worlo.cep_mvp.data.db.AppDatabase
import com.example.worlo.cep_mvp.data.db.SearchHistoryRepository
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.example.worlo.cep_mvp.main.web_api.ApiClient
import com.example.worlo.cep_mvp.main.web_api.ApiInterface
import com.example.worlo.cep_mvp.ui.theme.CepMvpTheme
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModel
import com.example.worlo.cep_mvp.ui.viewmodel.CepViewModelFactory
import com.google.android.gms.ads.MobileAds

/**
 * Modern Compose-based MainActivity
 * Replaces the old Fragment-based approach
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
        val viewModelFactory = CepViewModelFactory(repository, historyRepository)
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
 * Features fixed native ad at bottom instead of navigation bar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: CepViewModel) {
    val navController = rememberNavController()
    var searchResults by remember { mutableStateOf<List<ResultadoPesquisa>>(emptyList()) }
    
    // Collect history flows
    val cepHistory by viewModel.getCepHistory().collectAsState(initial = emptyList())
    val addressHistory by viewModel.getAddressHistory().collectAsState(initial = emptyList())
    
    // Observe current back stack entry to reactively show/hide native ad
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
                        cepHistory = cepHistory,
                        addressHistory = addressHistory,
                        onNavigateToResults = { results ->
                            searchResults = results
                            navController.navigate("results")
                        }
                    )
                }
                composable("results") {
                    ResultsScreen(
                        results = searchResults,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
        
        // Fixed native ad at bottom (only on main screen, not results)
        if (currentRoute == "main") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp
            ) {
                NativeAdComposable(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
