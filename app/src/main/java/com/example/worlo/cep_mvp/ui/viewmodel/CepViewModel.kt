package com.example.worlo.cep_mvp.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.worlo.cep_mvp.data.CepRepository
import com.example.worlo.cep_mvp.data.db.SearchHistory
import com.example.worlo.cep_mvp.data.db.SearchHistoryRepository
import com.example.worlo.cep_mvp.data.db.SearchType
import com.example.worlo.cep_mvp.data.review.ReviewJourneyState
import com.example.worlo.cep_mvp.data.review.ReviewPreferencesRepository
import com.example.worlo.cep_mvp.data.review.ReviewState
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * ViewModel for CEP search operations
 * Uses Kotlin Coroutines and StateFlow for modern reactive UI
 */
class CepViewModel(
    private val repository: CepRepository,
    private val historyRepository: SearchHistoryRepository,
    private val reviewPreferencesRepository: ReviewPreferencesRepository
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<CepUiState>(CepUiState.Idle)
    val uiState: StateFlow<CepUiState> = _uiState.asStateFlow()

    // Track last search query for results display
    private val _lastSearchQuery = MutableStateFlow("")
    val lastSearchQuery: StateFlow<String> = _lastSearchQuery.asStateFlow()

    // Favorites StateFlow - limited to 2 items
    private val _favorites = MutableStateFlow<List<SearchHistory>>(emptyList())
    val favorites: StateFlow<List<SearchHistory>> = _favorites.asStateFlow()

    // Recent searches StateFlow - limited to 3 items (non-favorites)
    private val _recentSearches = MutableStateFlow<List<SearchHistory>>(emptyList())
    val recentSearches: StateFlow<List<SearchHistory>> = _recentSearches.asStateFlow()

    // Review prompt state
    private val _showReviewPrompt = MutableStateFlow(false)
    val showReviewPrompt: StateFlow<Boolean> = _showReviewPrompt.asStateFlow()

    private val _reviewJourneyState = MutableStateFlow(ReviewJourneyState.NEW_USER)
    val reviewJourneyState: StateFlow<ReviewJourneyState> = _reviewJourneyState.asStateFlow()

    private val _reviewState = MutableStateFlow(
        ReviewState(
            reviewShown = false,
            lastReviewPromptTimestamp = 0L,
            searchCount = 0,
            favoriteCount = 0,
            installTimestamp = 0L
        )
    )

    init {
        viewModelScope.launch {
            reviewPreferencesRepository.ensureInstallTimestampInitialized()
            reviewPreferencesRepository.reviewStateFlow.collectLatest { state ->
                _reviewState.value = state
                _reviewJourneyState.value = determineJourneyState(state)
            }
        }

        // Collect favorites flow
        viewModelScope.launch {
            historyRepository.getFavorites().collectLatest {
                _favorites.value = it
            }
        }

        // Collect recent searches flow
        viewModelScope.launch {
            historyRepository.getRecentSearches().collectLatest {
                _recentSearches.value = it
            }
        }
    }

    // Legacy methods for backward compatibility
    fun getCepHistory() = historyRepository.getRecentSearchesByType(SearchType.CEP, 5)
    fun getAddressHistory() = historyRepository.getRecentSearchesByType(SearchType.ADDRESS, 5)
    fun getAllFavorites() = historyRepository.getAllFavorites()

    /**
     * Search by CEP (postal code)
     */
    fun searchByCep(cep: String) {
        // Validate CEP format (must be 8 digits)
        val cleanCep = cep.replace("-", "").trim()
        if (cleanCep.length != 8) {
            _uiState.value = CepUiState.Error("CEP deve conter 8 dígitos")
            return
        }

        viewModelScope.launch {
            _uiState.value = CepUiState.Loading
            _lastSearchQuery.value = cleanCep
            val result = repository.searchByCep(cleanCep)
            _uiState.value = result.fold(
                onSuccess = {
                    // Save to history
                    saveToHistory(
                        SearchHistory(
                            searchType = SearchType.CEP,
                            cep = cleanCep,
                            primaryText = it.logradouro ?: "CEP: $cleanCep",
                            secondaryText = "${it.bairro ?: ""} - ${it.localidade ?: ""}".trim().trim('-').trim()
                        )
                    )
                    CepUiState.Success(listOf(it))
                },
                onFailure = {
                    CepUiState.Error(
                        it.message ?: "Erro ao buscar CEP. Tente novamente"
                    )
                }
            )
        }
    }

    /**
     * Search by address
     */
    fun searchByAddress(uf: String, cidade: String, logradouro: String) {
        // Validate inputs
        if (uf.isBlank() || cidade.isBlank() || logradouro.length < 3) {
            _uiState.value =
                CepUiState.Error("Preencha todos os campos corretamente. Logradouro deve ter pelo menos 3 caracteres")
            return
        }

        viewModelScope.launch {
            _uiState.value = CepUiState.Loading
            _lastSearchQuery.value = "$logradouro, $cidade, $uf"
            val result = repository.searchByAddress(uf, cidade, logradouro)
            _uiState.value = result.fold(
                onSuccess = { results ->
                    // Save to history (first result)
                    if (results.isNotEmpty()) {
                        val firstResult = results.first()
                        saveToHistory(
                            SearchHistory(
                                searchType = SearchType.ADDRESS,
                                uf = uf,
                                cidade = cidade,
                                logradouro = logradouro,
                                primaryText = firstResult.logradouro ?: logradouro,
                                secondaryText = cidade
                            )
                        )
                    }
                    CepUiState.Success(results)
                },
                onFailure = {
                    CepUiState.Error(
                        it.message ?: "Erro ao buscar endereço. Tente novamente"
                    )
                }
            )
        }
    }

    /**
     * Search by current GPS location
     */
    fun searchByLocation(context: Context, onCepFound: ((String) -> Unit)? = null) {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            _uiState.value = CepUiState.Error("Permissão de localização necessária")
            return
        }

        _uiState.value = CepUiState.Loading

        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            val cancellationTokenSource = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    processLocationGeocoding(context, location.latitude, location.longitude, onCepFound)
                } else {
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            processLocationGeocoding(context, lastLoc.latitude, lastLoc.longitude, onCepFound)
                        } else {
                            _uiState.value = CepUiState.Error("Não foi possível obter a localização. Verifique se o GPS está ativado.")
                        }
                    }.addOnFailureListener {
                        _uiState.value = CepUiState.Error("Falha ao consultar GPS.")
                    }
                }
            }.addOnFailureListener {
                _uiState.value = CepUiState.Error("Falha ao consultar localização.")
            }
        } catch (e: SecurityException) {
            _uiState.value = CepUiState.Error("Permissão de localização negada.")
        } catch (e: Exception) {
            _uiState.value = CepUiState.Error("Erro ao buscar localização: ${e.message}")
        }
    }

    private fun processLocationGeocoding(
        context: Context,
        lat: Double,
        lng: Double,
        onCepFound: ((String) -> Unit)?
    ) {
        viewModelScope.launch {
            try {
                val geocoder = Geocoder(context, Locale("pt", "BR"))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(lat, lng, 1) { addresses ->
                        handleAddresses(addresses, onCepFound)
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    handleAddresses(addresses, onCepFound)
                }
            } catch (e: Exception) {
                _uiState.value = CepUiState.Error("Erro ao identificar CEP da localização: ${e.message}")
            }
        }
    }

    private fun handleAddresses(
        addresses: List<Address>?,
        onCepFound: ((String) -> Unit)?
    ) {
        if (addresses.isNullOrEmpty()) {
            _uiState.value = CepUiState.Error("Nenhum endereço encontrado para sua localização.")
            return
        }

        val address = addresses.first()
        val rawPostalCode = address.postalCode

        if (!rawPostalCode.isNullOrBlank()) {
            val cleanCep = rawPostalCode.filter { it.isDigit() }
            if (cleanCep.length == 8) {
                val formattedCep = "${cleanCep.substring(0, 5)}-${cleanCep.substring(5)}"
                onCepFound?.invoke(formattedCep)
                searchByCep(cleanCep)
                return
            }
        }

        // Fallback: search by address components if postalCode is not directly returned by Geocoder
        val uf = address.adminArea ?: ""
        val cidade = address.locality ?: address.subLocality ?: ""
        val logradouro = address.thoroughfare ?: ""

        if (uf.isNotBlank() && cidade.isNotBlank() && logradouro.length >= 3) {
            searchByAddress(uf, cidade, logradouro)
        } else {
            _uiState.value = CepUiState.Error("Não foi possível identificar o CEP exato da sua localização atual.")
        }
    }

    /**
     * Trigger point used only after successful search display or favorite addition.
     */
    fun onUserActionTriggerReview() {
        viewModelScope.launch {
            delay(REVIEW_PROMPT_DELAY_MS)
            if (_showReviewPrompt.value) return@launch

            val state = reviewPreferencesRepository.getCurrentState()
            _reviewJourneyState.value = determineJourneyState(state)

            if (shouldShowReview(state)) {
                _reviewJourneyState.value = ReviewJourneyState.PROMPT
                _showReviewPrompt.value = true
            }
        }
    }

    fun onSuccessfulSearchResultDisplayed() {
        viewModelScope.launch {
            reviewPreferencesRepository.incrementSearchCount()
            onUserActionTriggerReview()
        }
    }

    fun onFavoriteAdded() {
        viewModelScope.launch {
            reviewPreferencesRepository.incrementFavoriteCount()
            onUserActionTriggerReview()
        }
    }

    fun onReviewAccepted() {
        viewModelScope.launch {
            reviewPreferencesRepository.markReviewShown()
            _showReviewPrompt.value = false
            _reviewJourneyState.value = ReviewJourneyState.DONE
        }
    }

    fun onReviewDismissedOrDeclined() {
        viewModelScope.launch {
            reviewPreferencesRepository.saveLastPromptTimestamp()
            _showReviewPrompt.value = false
            _reviewJourneyState.value = ReviewJourneyState.COOLDOWN
        }
    }

    /**
     * Required API for eligibility check.
     */
    fun shouldShowReview(): Boolean {
        return shouldShowReview(_reviewState.value)
    }

    private fun shouldShowReview(state: ReviewState, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val installTimestamp = state.installTimestamp
        if (installTimestamp <= 0L) return false

        val daysSinceInstall = (nowMillis - installTimestamp) / DAY_IN_MILLIS
        val meetsEngagement = state.searchCount >= 3 || state.favoriteCount >= 1
        val cooldownSatisfied = state.lastReviewPromptTimestamp <= 0L ||
            (nowMillis - state.lastReviewPromptTimestamp) / DAY_IN_MILLIS >= REVIEW_COOLDOWN_DAYS

        return meetsEngagement &&
            daysSinceInstall >= MIN_DAYS_SINCE_INSTALL &&
            !state.reviewShown &&
            cooldownSatisfied
    }

    private fun determineJourneyState(state: ReviewState, nowMillis: Long = System.currentTimeMillis()): ReviewJourneyState {
        if (state.reviewShown) return ReviewJourneyState.DONE

        val daysSinceInstall = if (state.installTimestamp > 0L) {
            (nowMillis - state.installTimestamp) / DAY_IN_MILLIS
        } else {
            0L
        }

        val inCooldown = state.lastReviewPromptTimestamp > 0L &&
            (nowMillis - state.lastReviewPromptTimestamp) / DAY_IN_MILLIS < REVIEW_COOLDOWN_DAYS

        return when {
            inCooldown -> ReviewJourneyState.COOLDOWN
            daysSinceInstall < MIN_DAYS_SINCE_INSTALL -> ReviewJourneyState.NEW_USER
            state.searchCount >= 3 || state.favoriteCount >= 1 -> ReviewJourneyState.ELIGIBLE
            else -> ReviewJourneyState.ENGAGING
        }
    }

    /**
     * Reset UI state to idle
     */
    fun resetState() {
        _uiState.value = CepUiState.Idle
    }

    /**
     * Save search to history
     */
    private fun saveToHistory(searchHistory: SearchHistory) {
        viewModelScope.launch {
            historyRepository.saveSearch(searchHistory)
        }
    }

    /**
     * Add a search to favorites by ID
     */
    fun addToFavorites(searchId: Long) {
        viewModelScope.launch {
            historyRepository.markAsFavorite(searchId)
        }
    }

    /**
     * Delete a search from history
     */
    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteSearchById(id)
        }
    }

    /**
     * Delete a favorite by ID
     */
    fun deleteFavorite(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteFavoriteById(id)
        }
    }

    /**
     * Save a favorite from a search result (internal use).
     * This is a suspend function to be called from other suspend functions.
     */
    private suspend fun saveFavoriteFromResultInternal(result: ResultadoPesquisa): Long {
        // Determine if this is a CEP or Address search based on result
        val searchHistory = if (!result.cep.isNullOrBlank()) {
            SearchHistory(
                searchType = SearchType.CEP,
                cep = result.cep.replace("-", ""),
                primaryText = result.logradouro ?: "CEP: ${result.cep}",
                secondaryText = "${result.bairro ?: ""} - ${result.localidade ?: ""}".trim().trim('-').trim()
            )
        } else {
            SearchHistory(
                searchType = SearchType.ADDRESS,
                uf = result.uf,
                cidade = result.localidade,
                logradouro = result.logradouro,
                primaryText = result.logradouro ?: "Endereço",
                secondaryText = "${result.bairro ?: ""} - ${result.localidade ?: ""}".trim().trim('-').trim()
            )
        }
        // Save the search first with isFavorite = false, then mark as favorite
        val savedId = historyRepository.saveSearch(searchHistory)
        historyRepository.markAsFavorite(savedId)
        return savedId
    }

    /**
     * Toggle favorite status for a result (add if not favorite, remove if favorite)
     * Returns true if the result is now favorited, false if unfavorited
     */
    suspend fun toggleFavoriteForResult(result: ResultadoPesquisa): Boolean {
        // Check if this result is already a favorite
        val existingFavorite = findExistingFavorite(result)

        return if (existingFavorite != null) {
            // Already favorited - remove it
            historyRepository.deleteFavoriteById(existingFavorite.id)
            false
        } else {
            // Not favorited - add it
            saveFavoriteFromResultInternal(result)
            true
        }
    }

    /**
     * Check if a result is currently favorited
     */
    fun isResultFavorited(result: ResultadoPesquisa): Boolean {
        return findExistingFavorite(result) != null
    }

    /**
     * Find existing favorite that matches the result
     */
    private fun findExistingFavorite(result: ResultadoPesquisa): SearchHistory? {
        val cleanCep = result.cep?.replace("-", "")
        return _favorites.value.find { favorite ->
            when (favorite.searchType) {
                SearchType.CEP -> {
                    favorite.cep == cleanCep
                }
                SearchType.ADDRESS -> {
                    favorite.uf == result.uf &&
                        favorite.cidade == result.localidade &&
                        favorite.logradouro == result.logradouro
                }
            }
        }
    }

    /**
     * Save a favorite from a search result.
     * Public method for external use - launches its own coroutine.
     */
    fun saveFavoriteFromResult(result: ResultadoPesquisa) {
        viewModelScope.launch {
            saveFavoriteFromResultInternal(result)
        }
    }

    /**
     * Replay a search from history
     */
    fun replaySearch(searchHistory: SearchHistory) {
        when (searchHistory.searchType) {
            SearchType.CEP -> {
                searchHistory.cep?.let { searchByCep(it) }
            }
            SearchType.ADDRESS -> {
                if (searchHistory.uf != null &&
                    searchHistory.cidade != null &&
                    searchHistory.logradouro != null
                ) {
                    searchByAddress(searchHistory.uf, searchHistory.cidade, searchHistory.logradouro)
                }
            }
        }
    }

    companion object {
        private const val MIN_DAYS_SINCE_INSTALL = 2L
        private const val REVIEW_COOLDOWN_DAYS = 7L
        private const val REVIEW_PROMPT_DELAY_MS = 1500L
        private const val DAY_IN_MILLIS = 24L * 60L * 60L * 1000L
    }
}

/**
 * Sealed class representing different UI states
 */
sealed class CepUiState {
    object Idle : CepUiState()
    object Loading : CepUiState()
    data class Success(val results: List<ResultadoPesquisa>) : CepUiState()
    data class Error(val message: String) : CepUiState()
}
