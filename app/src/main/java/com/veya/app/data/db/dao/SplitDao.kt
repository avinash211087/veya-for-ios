package com.veya.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.veya.app.data.db.entity.SplitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SplitDao {
    @Query("SELECT * FROM splits ORDER BY date DESC")
    fun observeAll(): Flow<List<SplitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(split: SplitEntity)

    @Update
    suspend fun update(split: SplitEntity)

    @Query("DELETE FROM splits WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM splits WHERE isSample = 1")
    suspend fun deleteSample()

    @Query("DELETE FROM splits")
    suspend fun deleteAll()
}
