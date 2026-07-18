package com.example.xuexiapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [KnowledgeItemEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun knowledgeItemDao(): KnowledgeItemDao
}
