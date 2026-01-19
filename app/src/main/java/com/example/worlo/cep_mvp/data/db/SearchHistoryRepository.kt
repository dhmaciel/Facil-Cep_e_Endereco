package com.example.worlo.cep_mvp.data.db

import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing search history
 */
class SearchHistoryRepository(private val dao: SearchHistoryDao) {
    
    /**
     * Get recent searches by type
     */
    fun getRecentSearchesByType(type: SearchType, limit: Int = 10): Flow<List<SearchHistory>> {
        return dao.getRecentSearchesByType(type, limit)
    }
    
    /**
     * Get all favorites
     */
    fun getFavorites(): Flow<List<SearchHistory>> {
        return dao.getFavorites()
    }
    
    /**
     * Get all recent searches
     */
    fun getAllRecentSearches(limit: Int = 10): Flow<List<SearchHistory>> {
        return dao.getAllRecentSearches(limit)
    }
    
    /**
     * Add a search to history (or update timestamp if already exists)
     */
    suspend fun addSearch(searchHistory: SearchHistory): Long {
        // Check if this search already exists
        val existing = when (searchHistory.searchType) {
            SearchType.CEP -> {
                searchHistory.cep?.let { dao.findByCep(it) }
            }
            SearchType.ADDRESS -> {
                if (searchHistory.uf != null && 
                    searchHistory.cidade != null && 
                    searchHistory.logradouro != null) {
                    dao.findByAddress(searchHistory.uf, searchHistory.cidade, searchHistory.logradouro)
                } else null
            }
        }
        
        return if (existing != null) {
            // Update timestamp of existing entry to move it to top
            dao.updateTimestamp(existing.id, System.currentTimeMillis())
            existing.id
        } else {
            // Insert new entry
            dao.insert(searchHistory)
        }
    }
    
    /**
     * Delete a search from history
     */
    suspend fun deleteSearch(searchHistory: SearchHistory) {
        dao.delete(searchHistory)
    }
    
    /**
     * Delete a search by ID
     */
    suspend fun deleteSearchById(id: Long) {
        dao.deleteById(id)
    }
    
    /**
     * Toggle favorite status
     */
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        dao.updateFavoriteStatus(id, isFavorite)
    }
    
    /**
     * Clear history by type
     */
    suspend fun clearHistoryByType(type: SearchType) {
        dao.clearHistoryByType(type)
    }
    
    /**
     * Clear all history
     */
    suspend fun clearAllHistory() {
        dao.clearAllHistory()
    }
}
