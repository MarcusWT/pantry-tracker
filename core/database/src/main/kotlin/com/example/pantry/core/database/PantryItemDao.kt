package com.example.pantry.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryItemDao {

    @Query("""
        SELECT * FROM pantry_items 
        ORDER BY 
            CASE WHEN best_before_date IS NULL THEN 1 ELSE 0 END,
            best_before_date ASC
    """)
    fun observeAll(): Flow<List<PantryItemEntity>>

    @Query("""
        SELECT * FROM pantry_items 
        WHERE storage_location = :location
        ORDER BY 
            CASE WHEN best_before_date IS NULL THEN 1 ELSE 0 END,
            best_before_date ASC
    """)
    fun observeByLocation(location: String): Flow<List<PantryItemEntity>>

    /**
     * Observe items where best_before_date is set and within [cutoffEpochDay] days from today.
     * cutoffEpochDay = today.toEpochDays() + withinDays
     * Includes already-expired items (best_before_date < today's epoch day).
     */
    @Query("""
        SELECT * FROM pantry_items 
        WHERE best_before_date IS NOT NULL 
        AND best_before_date <= :cutoffEpochDay
        ORDER BY best_before_date ASC
    """)
    fun observeExpiringSoon(cutoffEpochDay: Long): Flow<List<PantryItemEntity>>

    @Query("SELECT * FROM pantry_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PantryItemEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: PantryItemEntity): Long

    @Update
    suspend fun update(item: PantryItemEntity)

    @Query("DELETE FROM pantry_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}
