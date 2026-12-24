package com.example.worlo.cep_mvp.data.db

import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing search history
 */
class SearchHistoryRepository(private val dao: SearchHistoryDao) {
    
    /**
     * Get recent searches (not favorites), limited to 7
     */
    fun getRecentSearches(): Flow<List<SearchHistory>> {
        return dao.getRecentSearches()
    }
    
    /**
     * Get favorites, limited to 3
     */
    fun getFavorites(): Flow<List<SearchHistory>> {
        return dao.getFavorites()
    }
    
    /**
     * Get recent searches by type (for backward compatibility)
     */
    fun getRecentSearchesByType(type: SearchType, limit: Int = 10): Flow<List<SearchHistory>> {
        return dao.getRecentSearchesByType(type, limit)
    }
    
    /**
     * Get all favorites (unlimited - for backward compatibility)
     */
    fun getAllFavorites(): Flow<List<SearchHistory>> {
        return dao.getAllFavorites()
    }
    
    /**
     * Add a search to history (or update timestamp if already exists)
     * Automatically cleans up old entries to maintain limits:
     * - Max 3 favorites
     * - Max 7 recent searches
     */
    suspend fun saveSearch(searchHistory: SearchHistory): Long {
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
            
            // If marking as favorite, cleanup old favorites
            if (searchHistory.isFavorite && !existing.isFavorite) {
                dao.markAsFavorite(existing.id)
                dao.cleanupOldFavorites()
            }
            
            existing.id
        } else {
            // Insert new entry
            val newId = dao.insert(searchHistory)
            
            // Cleanup old entries based on type
            if (searchHistory.isFavorite) {
                dao.cleanupOldFavorites()
            } else {
                dao.cleanupOldRecentSearches()
            }
            
            newId
        }
    }
    
    /**
     * Mark a search as favorite and cleanup old favorites
     */
    suspend fun markAsFavorite(id: Long) {
        dao.markAsFavorite(id)
        dao.cleanupOldFavorites()
    }
    
    /**
     * Delete a favorite by ID
     */
    suspend fun deleteFavoriteById(id: Long) {
        dao.deleteFavoriteById(id)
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
     * Toggle favorite status (for backward compatibility)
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
