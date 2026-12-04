package com.veya.app.di

import android.content.Context
import androidx.room.Room
import com.veya.app.data.db.VeyaDatabase
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.BillDao
import com.veya.app.data.db.dao.BudgetDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.GoalDao
import com.veya.app.data.db.dao.ImportBatchDao
import com.veya.app.data.db.dao.MerchantRuleDao
import com.veya.app.data.db.dao.SplitDao
import com.veya.app.data.db.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VeyaDatabase =
        Room.databaseBuilder(context, VeyaDatabase::class.java, VeyaDatabase.NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides fun provideAccountDao(db: VeyaDatabase): AccountDao = db.accountDao()
    @Provides fun provideCategoryDao(db: VeyaDatabase): CategoryDao = db.categoryDao()
    @Provides fun provideTransactionDao(db: VeyaDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideImportBatchDao(db: VeyaDatabase): ImportBatchDao = db.importBatchDao()
    @Provides fun provideMerchantRuleDao(db: VeyaDatabase): MerchantRuleDao = db.merchantRuleDao()
    @Provides fun provideBudgetDao(db: VeyaDatabase): BudgetDao = db.budgetDao()
    @Provides fun provideBillDao(db: VeyaDatabase): BillDao = db.billDao()
    @Provides fun provideGoalDao(db: VeyaDatabase): GoalDao = db.goalDao()
    @Provides fun provideSplitDao(db: VeyaDatabase): SplitDao = db.splitDao()
}
