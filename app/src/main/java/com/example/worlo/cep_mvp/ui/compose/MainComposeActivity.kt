package com.example.worlo.cep_mvp.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.worlo.cep_mvp.data.CepRepository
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

        // Initialize AdMob
        MobileAds.initialize(this) {}

        // Setup ViewModel
        val apiService = ApiClient.getClient(this).create(ApiInterface::class.java)
        val repository = CepRepository(apiService)
        val viewModelFactory = CepViewModelFactory(repository)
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
@Composable
fun MainApp(viewModel: CepViewModel) {
    val navController = rememberNavController()
    var searchResults by remember { mutableStateOf<List<ResultadoPesquisa>>(emptyList()) }

    NavHost(navController = navController, startDestination = "search") {
        composable("search") {
            Column(modifier = Modifier.fillMaxSize()) {
                // Main content
                Box(modifier = Modifier.weight(1f)) {
                    CepSearchScreen(
                        viewModel = viewModel,
                        onNavigateToResults = { results ->
                            searchResults = results
                            navController.navigate("results")
                        }
                    )
                }
                
                // Native Ad at the bottom (Compose-native implementation)
                NativeAdComposable(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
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
