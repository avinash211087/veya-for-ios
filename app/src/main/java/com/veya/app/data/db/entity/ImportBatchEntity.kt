package com.veya.app.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

@Entity(
    tableName = "import_batches",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("accountId")],
)
data class ImportBatchEntity(
    @PrimaryKey val id: String,
    val fileName: String,
    val bank: String,
    val accountId: String,
    val periodStart: LocalDate?,
    val periodEnd: LocalDate?,
    val importedAt: Instant,
    val transactionCount: Int,
    val duplicatesSkipped: Int,
    val status: ImportBatchStatus,
)
