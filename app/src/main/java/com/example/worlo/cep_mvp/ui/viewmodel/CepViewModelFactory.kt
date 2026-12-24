package com.example.worlo.cep_mvp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.worlo.cep_mvp.data.CepRepository
import com.example.worlo.cep_mvp.data.db.SearchHistoryRepository
import com.example.worlo.cep_mvp.data.review.ReviewPreferencesRepository

/**
 * Factory for creating CepViewModel with dependencies
 */
class CepViewModelFactory(
    private val repository: CepRepository,
    private val historyRepository: SearchHistoryRepository,
    private val reviewPreferencesRepository: ReviewPreferencesRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CepViewModel::class.java)) {
            return CepViewModel(repository, historyRepository, reviewPreferencesRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
