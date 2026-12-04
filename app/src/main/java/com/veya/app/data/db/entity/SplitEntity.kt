package com.veya.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDate

data class SplitPerson(
    val name: String,
    val share: BigDecimal,
    val settled: Boolean,
)

@Entity(tableName = "splits")
data class SplitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val total: BigDecimal,
    val date: LocalDate,
    val people: List<SplitPerson>,
    val isSample: Boolean = false,
)
