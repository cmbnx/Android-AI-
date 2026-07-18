package com.example.xuexiapp.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KnowledgeItemDao {
    @Query("""
        SELECT * FROM knowledge_items
        WHERE subject = :subject AND grade = :grade AND textbookVersion = :version
        ORDER BY unitOrder ASC
    """)
    fun getBySubjectGradeVersion(subject: String, grade: Int, version: String): Flow<List<KnowledgeItemEntity>>

    @Query("""
        SELECT DISTINCT unitName FROM knowledge_items
        WHERE subject = :subject AND grade = :grade AND textbookVersion = :version
        ORDER BY unitOrder ASC
    """)
    fun getUnits(subject: String, grade: Int, version: String): Flow<List<String>>

    @Query("""
        SELECT * FROM knowledge_items
        WHERE subject = :subject AND grade = :grade
          AND textbookVersion = :version AND unitName = :unitName
        ORDER BY unitOrder ASC
    """)
    fun getByUnit(subject: String, grade: Int, version: String, unitName: String): Flow<List<KnowledgeItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<KnowledgeItemEntity>)

    @Query("SELECT COUNT(*) FROM knowledge_items")
    suspend fun count(): Int
}
