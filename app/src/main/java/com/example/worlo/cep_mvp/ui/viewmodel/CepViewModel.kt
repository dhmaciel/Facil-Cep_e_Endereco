package com.example.worlo.cep_mvp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.worlo.cep_mvp.data.CepRepository
import com.example.worlo.cep_mvp.data.db.SearchHistory
import com.example.worlo.cep_mvp.data.db.SearchHistoryRepository
import com.example.worlo.cep_mvp.data.db.SearchType
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for CEP search operations
 * Uses Kotlin Coroutines and StateFlow for modern reactive UI
 */
class CepViewModel(
    private val repository: CepRepository,
    private val historyRepository: SearchHistoryRepository
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<CepUiState>(CepUiState.Idle)
    val uiState: StateFlow<CepUiState> = _uiState.asStateFlow()
    
    // History flows
    fun getCepHistory() = historyRepository.getRecentSearchesByType(SearchType.CEP, 5)
    fun getAddressHistory() = historyRepository.getRecentSearchesByType(SearchType.ADDRESS, 5)
    fun getFavorites() = historyRepository.getFavorites()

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
            historyRepository.addSearch(searchHistory)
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
     * Toggle favorite status
     */
    fun toggleFavorite(id: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            historyRepository.toggleFavorite(id, isFavorite)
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
                    searchHistory.logradouro != null) {
                    searchByAddress(searchHistory.uf, searchHistory.cidade, searchHistory.logradouro)
                }
            }
        }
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
