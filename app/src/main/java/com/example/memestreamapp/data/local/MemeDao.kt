package com.example.memestreamapp.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MemeDao {

    @Query("SELECT * FROM memes ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<MemeEntity>>

    @Query("SELECT * FROM memes WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeByUser(userId: String): Flow<List<MemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MemeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MemeEntity)

    @Query("DELETE FROM memes")
    suspend fun clearAll()

    @Query("SELECT * FROM memes WHERE pendingUpload = 1")
    suspend fun getPending(): List<MemeEntity>

    @Query("UPDATE memes SET pendingUpload = 0, id = :newId WHERE id = :tempId")
    suspend fun markSynced(tempId: String, newId: String)
}
