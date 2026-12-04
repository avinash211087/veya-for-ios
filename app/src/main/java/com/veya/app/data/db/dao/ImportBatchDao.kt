package com.veya.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.veya.app.data.db.entity.ImportBatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ImportBatchDao {
    @Query("SELECT * FROM import_batches ORDER BY importedAt DESC")
    fun observeAll(): Flow<List<ImportBatchEntity>>

    @Query("SELECT * FROM import_batches WHERE id = :id")
    suspend fun getById(id: String): ImportBatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(batch: ImportBatchEntity)

    @Update
    suspend fun update(batch: ImportBatchEntity)

    @Query("DELETE FROM import_batches WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM import_batches")
    suspend fun deleteAll()
}
