package com.veya.app.data.seed

import com.veya.app.data.db.dao.CategoryDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategorySeeder @Inject constructor(
    private val categoryDao: CategoryDao,
) {
    suspend fun seedIfEmpty() {
        if (categoryDao.count() == 0) {
            categoryDao.upsertAll(DefaultCategories.all)
        }
    }
}
