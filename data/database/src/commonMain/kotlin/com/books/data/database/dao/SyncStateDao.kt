package com.books.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.books.data.database.entity.SyncStateEntity
import kotlinx.coroutines.flow.Flow

/** DAO dedicated to the singleton sync-state table. */
@Dao
interface SyncStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSyncState(state: SyncStateEntity)

    @Query("SELECT COUNT(*) FROM sync_state")
    suspend fun syncStateCount(): Int

    @Query("SELECT * FROM sync_state WHERE key = 'global'")
    fun observeSyncState(): Flow<SyncStateEntity?>
}
