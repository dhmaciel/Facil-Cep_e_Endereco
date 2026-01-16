# App Modernization Guide - CEP MVP

## Overview

This document outlines the modernization of the CEP MVP app from legacy Android patterns to modern
Jetpack libraries and Kotlin.

## What Was Changed

### 1. Migration to Kotlin

- **Added Kotlin support** to the project
- Created new Kotlin files for modern architecture components
- Kotlin version: 1.9.22

### 2. Replaced AsyncTask with Coroutines

#### Old Approach (Deprecated)

```java
// PesquisaCepTask.java - AsyncTask (Deprecated since API 30)
public class PesquisaCepTask extends AsyncTask<String, Void, ResultadoPesquisa> {
    private ProgressDialog mProgressDialog; // Also deprecated
    
    @Override
    protected void onPreExecute() {
        mProgressDialog.show(); // Shows blocking dialog
    }
    
    @Override
    protected ResultadoPesquisa doInBackground(String... strings) {
        // Background work
    }
    
    @Override
    protected void onPostExecute(ResultadoPesquisa result) {
        mProgressDialog.dismiss();
        delegate.taskSuccessPesquisaCep(result);
    }
}
```

#### New Approach (Modern)

```kotlin
// CepRepository.kt - Using Coroutines
class CepRepository(private val apiService: ApiInterface) {
    
    suspend fun searchByCep(cep: String): Result<ResultadoPesquisa> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.realizarPesquisaPorCep(cep).execute()
            if (response.isSuccessful) {
                val result = response.body()
                if (result != null && result.isResultadoPesquisaValido) {
                    Result.success(result)
                } else {
                    Result.failure(Exception("Invalid search result"))
                }
            } else {
                Result.failure(Exception("HTTP error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

**Benefits:**

- ✅ Non-blocking UI
- ✅ Better error handling
- ✅ Lifecycle-aware
- ✅ No memory leaks
- ✅ Modern loading indicators instead of deprecated ProgressDialog

### 3. Jetpack Compose UI

#### Old Approach (XML + Fragments)

```java
// MainActivity.java - Fragment-based
public class MainActivity extends AppCompatActivity {
    @BindView(R.id.toolbar) Toolbar toolbar;
    @BindView(R.id.tabs) TabLayout tabLayout;
    @BindView(R.id.viewpager) ViewPager viewPager;
    
    // ButterKnife for view binding (deprecated)
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ButterKnife.bind(this);
        setupViewPager(viewPager);
        tabLayout.setupWithViewPager(viewPager);
    }
}
```

#### New Approach (Jetpack Compose)

```kotlin
// MainComposeActivity.kt - Compose-based
class MainComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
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

@Composable
fun CepSearchScreen(
    viewModel: CepViewModel,
    onNavigateToResults: (List<ResultadoPesquisa>) -> Unit
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Busca CEP") })
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                Tab(selected = selectedTabIndex == 0, 
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Por CEP") })
                Tab(selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Por Endereço") })
            }
            
            when (selectedTabIndex) {
                0 -> CepSearchTab(viewModel, uiState)
                1 -> AddressSearchTab(viewModel, uiState)
            }
        }
    }
}
```

**Benefits:**

- ✅ Declarative UI (easier to understand and maintain)
- ✅ Less boilerplate code
- ✅ Better performance
- ✅ Built-in Material 3 design
- ✅ No more XML layouts
- ✅ No need for ButterKnife view binding

### 4. ViewModel + StateFlow Architecture

#### Old Approach (MVP Pattern)

```java
// CepPresenter.java
public class CepPresenter implements CepMVP.PresenterOps {
    private WeakReference<CepMVP.RequiredViewOps> cepView;
    private CepMVP.ModelOps cepModel;
    
    public void realizarPesquisaCep(String cep) {
        cepModel.iniciarPesquisaPorCep(cep);
    }
}

// CepModel.java
public class CepModel implements CepMVP.ModelOps {
    @Override
    public void iniciarPesquisaPorCep(String cep) {
        new PesquisaCepTask(apiService, context, this).execute(cep);
    }
}
```

#### New Approach (MVVM + Repository)

```kotlin
// CepViewModel.kt
class CepViewModel(private val repository: CepRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow<CepUiState>(CepUiState.Idle)
    val uiState: StateFlow<CepUiState> = _uiState.asStateFlow()
    
    fun searchByCep(cep: String) {
        val cleanCep = cep.replace("-", "").trim()
        if (cleanCep.length != 8) {
            _uiState.value = CepUiState.Error("CEP deve conter 8 dígitos")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = CepUiState.Loading
            val result = repository.searchByCep(cleanCep)
            _uiState.value = result.fold(
                onSuccess = { CepUiState.Success(listOf(it)) },
                onFailure = { CepUiState.Error(it.message ?: "Erro ao buscar CEP") }
            )
        }
    }
}

sealed class CepUiState {
    object Idle : CepUiState()
    object Loading : CepUiState()
    data class Success(val results: List<ResultadoPesquisa>) : CepUiState()
    data class Error(val message: String) : CepUiState()
}
```

**Benefits:**

- ✅ Lifecycle-aware (survives configuration changes)
- ✅ Testable architecture
- ✅ Reactive state management with StateFlow
- ✅ Cleaner separation of concerns
- ✅ No memory leaks from WeakReference patterns

### 5. Updated Dependencies

#### Removed (Deprecated/Legacy)

- ❌ **ButterKnife** (replaced by Compose)
- ❌ **AsyncTask** (replaced by Coroutines)
- ❌ **ProgressDialog** (replaced by modern loading indicators)
- ❌ **Fragment ViewPager** (replaced by Compose navigation)

#### Added (Modern)

- ✅ **Kotlin** (1.9.22)
- ✅ **Kotlin Coroutines** (1.7.3)
- ✅ **Jetpack Compose** (BOM 2024.02.00)
    - Material3
    - Navigation Compose
    - Activity Compose
    - UI Tooling
- ✅ **Lifecycle Components**
    - ViewModel KTX
    - Runtime KTX
    - LiveData KTX
- ✅ **AndroidX Core KTX** (1.12.0)

## New Project Structure

```
app/src/main/java/com/example/worlo/cep_mvp/
├── data/
│   └── CepRepository.kt              # Data layer with coroutines
├── ui/
│   ├── compose/
│   │   ├── MainComposeActivity.kt    # Main Compose activity
│   │   ├── CepSearchScreen.kt        # Search UI
│   │   └── ResultsScreen.kt          # Results UI
│   ├── viewmodel/
│   │   ├── CepViewModel.kt           # ViewModel with StateFlow
│   │   └── CepViewModelFactory.kt    # Factory for DI
│   └── theme/
│       └── Theme.kt                  # Material 3 theme
└── main/                             # Legacy code (kept for reference)
    ├── background_task/              # Old AsyncTask classes
    ├── cep_mvp/                      # Old MVP pattern
    └── ...
```

## Migration Path

### Phase 1: ✅ Complete

- Add Kotlin and Compose dependencies
- Create modern architecture components
- Build new Compose UI
- Set new activity as launcher

### Phase 2: (Optional - Future)

- Gradually remove legacy code
- Convert remaining Java files to Kotlin
- Replace Dagger with Hilt
- Add unit tests for ViewModel
- Add UI tests for Compose screens

## How to Use the New Code

### 1. Search by CEP

```kotlin
// In ViewModel
viewModel.searchByCep("12345-678")

// UI automatically updates via StateFlow
val uiState by viewModel.uiState.collectAsState()
when (uiState) {
    is CepUiState.Loading -> CircularProgressIndicator()
    is CepUiState.Success -> ShowResults(uiState.results)
    is CepUiState.Error -> ShowError(uiState.message)
    is CepUiState.Idle -> ShowIdleState()
}
```

### 2. Search by Address

```kotlin
viewModel.searchByAddress(uf = "SP", cidade = "São Paulo", logradouro = "Paulista")
```

### 3. Navigation

```kotlin
// Compose Navigation
val navController = rememberNavController()
NavHost(navController, startDestination = "search") {
    composable("search") { CepSearchScreen(...) }
    composable("results") { ResultsScreen(...) }
}
```

## Testing

### Unit Tests (ViewModel)

```kotlin
class CepViewModelTest {
    @Test
    fun `searchByCep with valid cep should return success`() = runTest {
        // Arrange
        val repository = mockk<CepRepository>()
        val viewModel = CepViewModel(repository)
        
        coEvery { repository.searchByCep(any()) } returns Result.success(mockResult)
        
        // Act
        viewModel.searchByCep("12345678")
        
        // Assert
        assert(viewModel.uiState.value is CepUiState.Success)
    }
}
```

### UI Tests (Compose)

```kotlin
class CepSearchScreenTest {
    @Test
    fun searchButton_click_triggersSearch() {
        composeTestRule.setContent {
            CepSearchScreen(viewModel, onNavigateToResults = {})
        }
        
        composeTestRule.onNodeWithText("Pesquisar").performClick()
        // Assert ViewModel was called
    }
}
```

## Performance Improvements

1. **Coroutines vs AsyncTask**
    - Non-blocking operations
    - Better memory management
    - Automatic cancellation on lifecycle events

2. **Compose vs XML**
    - Faster rendering
    - Less memory overhead
    - Incremental recomposition

3. **StateFlow vs Callbacks**
    - Reduced callback hell
    - Built-in backpressure handling
    - Lifecycle-aware

## AdMob Integration

AdMob continues to work with Compose using `AndroidView`:

```kotlin
@Composable
fun BannerAdView() {
    AndroidView(
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = BuildConfig.BANNER_AD_UNIT_ID
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
```

## Backward Compatibility

- Old activities are kept but not set as launcher
- Can be accessed if needed for reference
- Gradual migration approach allows testing new features while keeping old code

## Next Steps

1. **Build the project**: `./gradlew assembleDebug`
2. **Run on device/emulator**: The app will launch with the new Compose UI
3. **Test both search methods**: CEP and Address search
4. **Monitor logs**: Check for any API errors or issues
5. **Consider Phase 2**: Plan for complete migration if satisfied

## Resources

- [Kotlin Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [Jetpack Compose Tutorial](https://developer.android.com/jetpack/compose/tutorial)
- [Modern Android Architecture](https://developer.android.com/topic/architecture)
- [StateFlow Documentation](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)

## Troubleshooting

### Build Issues

- Run `./gradlew clean` and rebuild
- Invalidate caches in Android Studio
- Sync Gradle files

### Runtime Issues

- Check logs for Compose errors
- Verify AdMob IDs in `local.properties`
- Ensure internet permission is granted

### Migration Issues

- Old code still exists - reference it if needed
- New code is in separate packages - no conflicts
- Can switch launcher activity in manifest if needed
