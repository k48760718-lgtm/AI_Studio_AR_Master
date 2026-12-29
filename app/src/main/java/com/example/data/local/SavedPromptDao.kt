package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedPromptDao {
    @Query("SELECT * FROM saved_prompts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavedPromptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SavedPromptEntity): Long

    @Query("UPDATE saved_prompts SET title = :title, content = :content WHERE id = :id")
    suspend fun update(id: Long, title: String, content: String)

    @Query("DELETE FROM saved_prompts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM saved_prompts")
    suspend fun clearAll()
}
