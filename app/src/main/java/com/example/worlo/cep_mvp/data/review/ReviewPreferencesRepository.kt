package com.example.worlo.cep_mvp.data.review

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ReviewPreferencesRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _reviewStateFlow = MutableStateFlow(readState())
    val reviewStateFlow: Flow<ReviewState> = _reviewStateFlow.asStateFlow()

    suspend fun ensureInstallTimestampInitialized(currentTimeMillis: Long = System.currentTimeMillis()) {
        withContext(ioDispatcher) {
            if (preferences.getLong(KEY_INSTALL_TIMESTAMP, 0L) == 0L) {
                preferences.edit().putLong(KEY_INSTALL_TIMESTAMP, currentTimeMillis).apply()
                emitLatestState()
            }
        }
    }

    suspend fun incrementSearchCount() {
        withContext(ioDispatcher) {
            val current = preferences.getInt(KEY_SEARCH_COUNT, 0)
            preferences.edit().putInt(KEY_SEARCH_COUNT, current + 1).apply()
            emitLatestState()
        }
    }

    suspend fun incrementFavoriteCount() {
        withContext(ioDispatcher) {
            val current = preferences.getInt(KEY_FAVORITE_COUNT, 0)
            preferences.edit().putInt(KEY_FAVORITE_COUNT, current + 1).apply()
            emitLatestState()
        }
    }

    suspend fun markReviewShown() {
        withContext(ioDispatcher) {
            preferences.edit().putBoolean(KEY_REVIEW_SHOWN, true).apply()
            emitLatestState()
        }
    }

    suspend fun saveLastPromptTimestamp(currentTimeMillis: Long = System.currentTimeMillis()) {
        withContext(ioDispatcher) {
            preferences.edit().putLong(KEY_LAST_REVIEW_PROMPT_TIMESTAMP, currentTimeMillis).apply()
            emitLatestState()
        }
    }

    suspend fun getCurrentState(): ReviewState {
        return withContext(ioDispatcher) { readState() }
    }

    private fun emitLatestState() {
        _reviewStateFlow.value = readState()
    }

    private fun readState(): ReviewState {
        return ReviewState(
            reviewShown = preferences.getBoolean(KEY_REVIEW_SHOWN, false),
            lastReviewPromptTimestamp = preferences.getLong(KEY_LAST_REVIEW_PROMPT_TIMESTAMP, 0L),
            searchCount = preferences.getInt(KEY_SEARCH_COUNT, 0),
            favoriteCount = preferences.getInt(KEY_FAVORITE_COUNT, 0),
            installTimestamp = preferences.getLong(KEY_INSTALL_TIMESTAMP, 0L)
        )
    }

    companion object {
        private const val PREFS_NAME = "review_preferences"
        private const val KEY_REVIEW_SHOWN = "review_shown"
        private const val KEY_LAST_REVIEW_PROMPT_TIMESTAMP = "last_review_prompt_timestamp"
        private const val KEY_SEARCH_COUNT = "search_count"
        private const val KEY_FAVORITE_COUNT = "favorite_count"
        private const val KEY_INSTALL_TIMESTAMP = "install_timestamp"
    }
}

data class ReviewState(
    val reviewShown: Boolean,
    val lastReviewPromptTimestamp: Long,
    val searchCount: Int,
    val favoriteCount: Int,
    val installTimestamp: Long
)

enum class ReviewJourneyState {
    NEW_USER,
    ENGAGING,
    ELIGIBLE,
    PROMPT,
    COOLDOWN,
    DONE
}
