package com.example.worlo.cep_mvp.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing search history
 */
@Dao
interface SearchHistoryDao {
    
    /**
     * Get recent searches (not favorites), limited to 7, ordered by newest first
     */
    @Query("SELECT * FROM search_history WHERE isFavorite = 0 ORDER BY timestamp DESC LIMIT 7")
    fun getRecentSearches(): Flow<List<SearchHistory>>
    
    /**
     * Get favorites ordered by newest first, limited to 3
     */
    @Query("SELECT * FROM search_history WHERE isFavorite = 1 ORDER BY timestamp DESC LIMIT 3")
    fun getFavorites(): Flow<List<SearchHistory>>
    
    /**
     * Mark a search as favorite
     */
    @Query("UPDATE search_history SET isFavorite = 1 WHERE id = :id")
    suspend fun markAsFavorite(id: Long)
    
    /**
     * Get recent searches by type (for backward compatibility)
     */
    @Query("SELECT * FROM search_history WHERE searchType = :type ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSearchesByType(type: SearchType, limit: Int = 10): Flow<List<SearchHistory>>
    
    /**
     * Get all favorites (unlimited - for backward compatibility)
     */
    @Query("SELECT * FROM search_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<SearchHistory>>
    
    @Query("SELECT * FROM search_history WHERE searchType = 'CEP' AND cep = :cep LIMIT 1")
    suspend fun findByCep(cep: String): SearchHistory?
    
    @Query("SELECT * FROM search_history WHERE searchType = 'ADDRESS' AND uf = :uf AND cidade = :cidade AND logradouro = :logradouro LIMIT 1")
    suspend fun findByAddress(uf: String, cidade: String, logradouro: String): SearchHistory?
    
    @Query("UPDATE search_history SET timestamp = :timestamp WHERE id = :id")
    suspend fun updateTimestamp(id: Long, timestamp: Long)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(searchHistory: SearchHistory): Long
    
    @Delete
    suspend fun delete(searchHistory: SearchHistory)
    
    @Query("DELETE FROM search_history WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    @Query("UPDATE search_history SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean)
    
    @Query("DELETE FROM search_history WHERE searchType = :type")
    suspend fun clearHistoryByType(type: SearchType)
    
    @Query("DELETE FROM search_history WHERE isFavorite = 1 AND id NOT IN (SELECT id FROM search_history WHERE isFavorite = 1 ORDER BY timestamp DESC LIMIT 3)")
    suspend fun cleanupOldFavorites()
    
    @Query("DELETE FROM search_history WHERE isFavorite = 0 AND id NOT IN (SELECT id FROM search_history WHERE isFavorite = 0 ORDER BY timestamp DESC LIMIT 7)")
    suspend fun cleanupOldRecentSearches()
    
    @Query("DELETE FROM search_history WHERE isFavorite = 1 AND id = :id")
    suspend fun deleteFavoriteById(id: Long)
    
    @Query("DELETE FROM search_history")
    suspend fun clearAllHistory()
}
