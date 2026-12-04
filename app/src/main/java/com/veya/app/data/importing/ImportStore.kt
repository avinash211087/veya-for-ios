package com.veya.app.data.importing

import androidx.room.withTransaction
import com.veya.app.data.db.VeyaDatabase
import com.veya.app.data.db.dao.ImportBatchDao
import com.veya.app.data.db.dao.MerchantRuleDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.ImportBatchEntity
import com.veya.app.data.db.entity.ImportBatchStatus
import com.veya.app.data.db.entity.MerchantRuleEntity
import com.veya.app.data.db.entity.TransactionEntity
import javax.inject.Inject
import javax.inject.Singleton

interface ImportStore {
    suspend fun transactionsForAccount(accountId: String): List<TransactionEntity>
    suspend fun transactionsOtherAccounts(accountId: String): List<TransactionEntity>
    suspend fun merchantRules(): List<MerchantRuleEntity>
    suspend fun saveBatch(batch: ImportBatchEntity, transactions: List<TransactionEntity>)
    suspend fun undoBatch(batchId: String)
}

/**
 * In-memory store for unit tests (and forced-failure simulation).
 */
class InMemoryImportStore(
    initial: List<TransactionEntity> = emptyList(),
    rules: List<MerchantRuleEntity> = emptyList(),
) : ImportStore {
    private val txs = initial.toMutableList()
    private val batches = mutableListOf<ImportBatchEntity>()
    private val merchantRules = rules.toMutableList()
    var failNextSave: Boolean = false

    override suspend fun transactionsForAccount(accountId: String): List<TransactionEntity> =
        txs.filter { it.accountId == accountId }

    override suspend fun transactionsOtherAccounts(accountId: String): List<TransactionEntity> =
        txs.filter { it.accountId != accountId }

    override suspend fun merchantRules(): List<MerchantRuleEntity> = merchantRules.toList()

    override suspend fun saveBatch(batch: ImportBatchEntity, transactions: List<TransactionEntity>) {
        if (failNextSave) {
            failNextSave = false
            throw ImportException(ImportErrorKind.CouldNotSave, "could not save")
        }
        batches.removeAll { it.id == batch.id }
        batches += batch
        txs.removeAll { it.importBatchId == batch.id }
        txs += transactions
    }

    override suspend fun undoBatch(batchId: String) {
        txs.removeAll { it.importBatchId == batchId }
        val idx = batches.indexOfFirst { it.id == batchId }
        if (idx >= 0) {
            batches[idx] = batches[idx].copy(status = ImportBatchStatus.Undone)
        }
    }

    fun allTransactions(): List<TransactionEntity> = txs.toList()
    fun batches(): List<ImportBatchEntity> = batches.toList()
}

@Singleton
class RoomImportStore @Inject constructor(
    private val database: VeyaDatabase,
    private val transactionDao: TransactionDao,
    private val importBatchDao: ImportBatchDao,
    private val merchantRuleDao: MerchantRuleDao,
) : ImportStore {
    override suspend fun transactionsForAccount(accountId: String): List<TransactionEntity> =
        transactionDao.getByAccount(accountId)

    override suspend fun transactionsOtherAccounts(accountId: String): List<TransactionEntity> =
        transactionDao.getAllOnce().filter { it.accountId != accountId }

    override suspend fun merchantRules(): List<MerchantRuleEntity> =
        merchantRuleDao.getAllOnce()

    override suspend fun saveBatch(batch: ImportBatchEntity, transactions: List<TransactionEntity>) {
        try {
            database.withTransaction {
                importBatchDao.upsert(batch)
                transactionDao.upsertAll(transactions)
            }
        } catch (e: ImportException) {
            throw e
        } catch (e: Exception) {
            throw ImportException(ImportErrorKind.CouldNotSave, "could not save", e)
        }
    }

    override suspend fun undoBatch(batchId: String) {
        database.withTransaction {
            transactionDao.deleteByImportBatch(batchId)
            val existing = importBatchDao.getById(batchId)
            if (existing != null) {
                importBatchDao.update(existing.copy(status = ImportBatchStatus.Undone))
            }
        }
    }
}
