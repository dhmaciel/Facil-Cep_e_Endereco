package com.example.worlo.cep_mvp.data.db

import androidx.room.TypeConverter

/**
 * Type converters for Room database
 */
class Converters {
    
    @TypeConverter
    fun fromSearchType(value: SearchType): String {
        return value.name
    }
    
    @TypeConverter
    fun toSearchType(value: String): SearchType {
        return SearchType.valueOf(value)
    }
}
