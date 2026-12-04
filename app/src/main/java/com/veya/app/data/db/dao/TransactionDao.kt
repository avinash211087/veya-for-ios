package com.veya.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.veya.app.data.db.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, time DESC, createdAt DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC, time DESC, createdAt DESC")
    suspend fun getAllOnce(): List<TransactionEntity>

    /**
     * Date-windowed Home/Insights path — avoids loading a full lifetime of rows
     * when amounts are stored as text (BigDecimal) and cannot be SUM'd in SQL.
     */
    @Query(
        """
        SELECT * FROM transactions
        WHERE date BETWEEN :start AND :end
        ORDER BY date DESC, time DESC, createdAt DESC
        """,
    )
    fun observeBetween(start: LocalDate, end: LocalDate): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        ORDER BY date DESC, time DESC, createdAt DESC
        LIMIT :limit
        """,
    )
    fun observeRecent(limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM transactions)")
    fun observeHasAny(): Flow<Boolean>

    @Query(
        """
        SELECT * FROM transactions
        WHERE date BETWEEN :start AND :end
        ORDER BY date DESC, time DESC, createdAt DESC
        """,
    )
    suspend fun getBetween(start: LocalDate, end: LocalDate): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id")
    fun observeById(id: String): Flow<TransactionEntity?>

    @Query("SELECT * FROM transactions WHERE accountId = :accountId")
    suspend fun getByAccount(accountId: String): List<TransactionEntity>

    @Query(
        """
        UPDATE transactions
        SET categoryId = :categoryId, updatedAt = :updatedAt
        WHERE cleanMerchant = :merchant
        """,
    )
    suspend fun updateCategoryForMerchant(
        merchant: String,
        categoryId: String,
        updatedAt: java.time.Instant,
    )

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM transactions")
    fun observeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query(
        """
        UPDATE transactions
        SET accountId = :toAccountId, updatedAt = :updatedAt
        WHERE accountId = :fromAccountId
        """,
    )
    suspend fun reassignAccount(
        fromAccountId: String,
        toAccountId: String,
        updatedAt: java.time.Instant,
    )

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM transactions WHERE accountId = :accountId")
    suspend fun deleteByAccount(accountId: String)

    @Query("DELETE FROM transactions WHERE importBatchId = :batchId")
    suspend fun deleteByImportBatch(batchId: String)

    @Query("DELETE FROM transactions WHERE isSample = 1")
    suspend fun deleteSample()

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
