package com.example.xuexiapp.knowledge

import com.example.xuexiapp.core.database.KnowledgeItemDao
import com.example.xuexiapp.core.database.KnowledgeItemEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KnowledgeRepository @Inject constructor(
    private val knowledgeItemDao: KnowledgeItemDao
) {
    fun getKnowledge(subject: String, grade: Int, version: String): Flow<List<KnowledgeItemEntity>> {
        return knowledgeItemDao.getBySubjectGradeVersion(subject, grade, version)
    }

    fun getUnits(subject: String, grade: Int, version: String): Flow<List<String>> {
        return knowledgeItemDao.getUnits(subject, grade, version)
    }

    fun getByUnit(subject: String, grade: Int, version: String, unitName: String): Flow<List<KnowledgeItemEntity>> {
        return knowledgeItemDao.getByUnit(subject, grade, version, unitName)
    }

    suspend fun isDatabaseEmpty(): Boolean {
        return knowledgeItemDao.count() == 0
    }

    suspend fun insertSeedData(items: List<KnowledgeItemEntity>) {
        knowledgeItemDao.insertAll(items)
    }
}
