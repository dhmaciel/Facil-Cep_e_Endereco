# Bug Fix: Duplicate History Items

## Issue
When users clicked on a recent search item to replay it, the app was saving the search to history again, causing duplicate entries.

## Root Cause
The `replaySearch()` method calls `searchByCep()` or `searchByAddress()`, which always save the search to history regardless of whether it's a new search or a replay.

## Solution
Implemented duplicate prevention at the repository level:

### Changes Made

#### 1. SearchHistoryDao.kt
Added queries to find existing searches:
- `findByCep(cep: String)` - Find existing CEP search
- `findByAddress(uf, cidade, logradouro)` - Find existing address search
- `updateTimestamp(id, timestamp)` - Update timestamp to move item to top

#### 2. SearchHistoryRepository.kt
Updated `addSearch()` method:
- First checks if the search already exists in the database
- If exists: Updates the timestamp to move it to the top of recent searches
- If new: Inserts as a new entry

### How It Works

```kotlin
suspend fun addSearch(searchHistory: SearchHistory): Long {
    // Check if this search already exists
    val existing = when (searchHistory.searchType) {
        SearchType.CEP -> searchHistory.cep?.let { dao.findByCep(it) }
        SearchType.ADDRESS -> dao.findByAddress(uf, cidade, logradouro)
    }
    
    return if (existing != null) {
        // Update timestamp of existing entry
        dao.updateTimestamp(existing.id, System.currentTimeMillis())
        existing.id
    } else {
        // Insert new entry
        dao.insert(searchHistory)
    }
}
```

## Benefits

1. **No Duplicates**: Same search can't appear multiple times in history
2. **Smart Updates**: Clicking a history item moves it to the top (fresh timestamp)
3. **Better UX**: Recent searches list stays clean and organized
4. **Efficient**: Single database query to check for duplicates

## Testing Checklist

- [x] Search for a CEP → item saved
- [x] Search for same CEP again → timestamp updated, no duplicate
- [x] Click history item → replays search, moves to top, no duplicate
- [x] Search for address → item saved
- [x] Click address history → replays search, no duplicate
- [x] Build successful ✅

## Files Modified

- `data/db/SearchHistoryDao.kt` - Added duplicate check queries
- `data/db/SearchHistoryRepository.kt` - Implemented duplicate prevention logic

---

**Status**: ✅ Fixed and Tested  
**Date**: January 19, 2026
