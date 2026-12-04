package com.veya.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: CategoryKind,
    val colourToken: String,
    val icon: String,
    val isDefault: Boolean,
    val sortOrder: Int,
)
