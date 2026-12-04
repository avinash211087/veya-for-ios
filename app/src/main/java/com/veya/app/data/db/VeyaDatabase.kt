package com.veya.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.BillDao
import com.veya.app.data.db.dao.BudgetDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.GoalDao
import com.veya.app.data.db.dao.ImportBatchDao
import com.veya.app.data.db.dao.MerchantRuleDao
import com.veya.app.data.db.dao.SplitDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.BillEntity
import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.GoalEntity
import com.veya.app.data.db.entity.ImportBatchEntity
import com.veya.app.data.db.entity.MerchantRuleEntity
import com.veya.app.data.db.entity.SplitEntity
import com.veya.app.data.db.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        ImportBatchEntity::class,
        TransactionEntity::class,
        MerchantRuleEntity::class,
        BudgetEntity::class,
        BillEntity::class,
        GoalEntity::class,
        SplitEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class VeyaDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun importBatchDao(): ImportBatchDao
    abstract fun merchantRuleDao(): MerchantRuleDao
    abstract fun budgetDao(): BudgetDao
    abstract fun billDao(): BillDao
    abstract fun goalDao(): GoalDao
    abstract fun splitDao(): SplitDao

    companion object {
        const val NAME = "veya.db"
    }
}
