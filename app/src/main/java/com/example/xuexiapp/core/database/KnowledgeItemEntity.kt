package com.example.xuexiapp.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "knowledge_items",
    indices = [
        androidx.room.Index(value = ["subject", "grade", "semester", "textbookVersion", "unitOrder"]),
        androidx.room.Index(value = ["subject", "grade", "textbookVersion", "unitName"])
    ]
)
data class KnowledgeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val grade: Int,
    val semester: Int,
    val textbookVersion: String,
    val unitName: String,
    val unitOrder: Int,
    val topicName: String,
    val topicContent: String,
    val difficulty: String
)
