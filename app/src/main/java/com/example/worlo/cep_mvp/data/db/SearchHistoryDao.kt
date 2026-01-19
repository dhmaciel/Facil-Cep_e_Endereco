package com.example.worlo.cep_mvp.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing search history
 */
@Dao
interface SearchHistoryDao {
    
    @Query("SELECT * FROM search_history WHERE searchType = :type ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSearchesByType(type: SearchType, limit: Int = 10): Flow<List<SearchHistory>>
    
    @Query("SELECT * FROM search_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavorites(): Flow<List<SearchHistory>>
    
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    fun getAllRecentSearches(limit: Int = 10): Flow<List<SearchHistory>>
    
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
    
    @Query("DELETE FROM search_history")
    suspend fun clearAllHistory()
}
