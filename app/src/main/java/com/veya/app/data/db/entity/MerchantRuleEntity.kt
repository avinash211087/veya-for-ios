package com.veya.app.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(
    tableName = "merchant_rules",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("categoryId"), Index(value = ["matchPattern"], unique = true)],
)
data class MerchantRuleEntity(
    @PrimaryKey val id: String,
    val matchPattern: String,
    val categoryId: String,
    val createdAt: Instant,
)
