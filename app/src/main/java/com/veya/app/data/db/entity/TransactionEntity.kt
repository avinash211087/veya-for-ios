package com.veya.app.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = ImportBatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["importBatchId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index("accountId"),
        Index("categoryId"),
        Index("date"),
        Index("importBatchId"),
        Index("dedupeHash"),
        Index("reference"),
        Index("isSample"),
    ],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val date: LocalDate,
    val time: LocalTime? = null,
    /** Always positive. Direction decides debit vs credit. */
    val amount: BigDecimal,
    val direction: TxDirection,
    val rawNarration: String,
    val cleanMerchant: String,
    val categoryId: String? = null,
    val source: TxSource,
    val note: String? = null,
    val isTransfer: Boolean = false,
    val pairedTransactionId: String? = null,
    val isExcludedFromStats: Boolean = false,
    val importBatchId: String? = null,
    val statementKey: String? = null,
    val reference: String? = null,
    val referenceNamespace: String? = null,
    val dedupeHash: String,
    val createdAt: Instant,
    val updatedAt: Instant,
    val isSample: Boolean = false,
)
