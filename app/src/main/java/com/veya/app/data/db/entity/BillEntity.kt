package com.veya.app.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDate

@Entity(
    tableName = "bills",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("categoryId")],
)
data class BillEntity(
    @PrimaryKey val id: String,
    val name: String,
    val amount: BigDecimal,
    val dueDay: Int,
    val cadence: BillCadence,
    val categoryId: String? = null,
    val autopay: Boolean = false,
    val lastPaidOn: LocalDate? = null,
    val isSample: Boolean = false,
)
