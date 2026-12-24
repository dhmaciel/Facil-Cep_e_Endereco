package com.example.worlo.cep_mvp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a search history item
 */
@Entity(tableName = "search_history")
data class SearchHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val searchType: SearchType,
    
    // For CEP searches
    val cep: String? = null,
    
    // For Address searches
    val uf: String? = null,
    val cidade: String? = null,
    val logradouro: String? = null,
    
    // Result display (for showing in history)
    val primaryText: String,  // e.g., "Av. João César de Oliveira"
    val secondaryText: String, // e.g., "Contagem"
    
    val timestamp: Long = System.currentTimeMillis(),
    
    val isFavorite: Boolean = false
)

enum class SearchType {
    CEP,
    ADDRESS
}
