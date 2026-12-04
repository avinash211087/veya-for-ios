package com.veya.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDate

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val target: BigDecimal,
    val saved: BigDecimal,
    val deadline: LocalDate? = null,
    val icon: String,
    val isSample: Boolean = false,
)
