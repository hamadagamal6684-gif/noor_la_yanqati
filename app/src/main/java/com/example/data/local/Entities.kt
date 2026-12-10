package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quran_bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val ayahText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_presets")
data class TasbihPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phrase: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val totalCount: Long = 0,
    val isDefault: Boolean = false
)

@Entity(tableName = "deceased_loved_ones")
data class DeceasedPersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val createdAt: Long = System.currentTimeMillis()
)
