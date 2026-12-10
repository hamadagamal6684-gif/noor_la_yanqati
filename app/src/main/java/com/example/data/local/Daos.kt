package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_presets ORDER BY id ASC")
    fun observePresets(): Flow<List<TasbihPresetEntity>>

    @Query("SELECT COUNT(*) FROM tasbih_presets")
    suspend fun getPresetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: TasbihPresetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(presets: List<TasbihPresetEntity>)

    @Update
    suspend fun updatePreset(preset: TasbihPresetEntity)

    @Query("DELETE FROM tasbih_presets WHERE id = :id AND isDefault = 0")
    suspend fun deleteCustomPreset(id: Long)
}

@Dao
interface DeceasedPersonDao {
    @Query("SELECT * FROM deceased_loved_ones ORDER BY createdAt DESC")
    fun observePeople(): Flow<List<DeceasedPersonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: DeceasedPersonEntity)

    @Query("DELETE FROM deceased_loved_ones WHERE id = :id")
    suspend fun deletePersonById(id: Long)
}
