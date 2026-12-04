package com.veya.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val name: String,
    val bank: String,
    val type: AccountType,
    val last4: String? = null,
    val colour: String? = null,
    val createdAt: Instant,
    val isSample: Boolean = false,
)
