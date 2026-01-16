package com.example.worlo.cep_mvp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.worlo.cep_mvp.data.CepRepository
import com.example.worlo.cep_mvp.main.model.ResultadoPesquisa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for CEP search operations
 * Uses Kotlin Coroutines and StateFlow for modern reactive UI
 */
class CepViewModel(private val repository: CepRepository) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<CepUiState>(CepUiState.Idle)
    val uiState: StateFlow<CepUiState> = _uiState.asStateFlow()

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
                onSuccess = { CepUiState.Success(listOf(it)) },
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
                onSuccess = { CepUiState.Success(it) },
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
