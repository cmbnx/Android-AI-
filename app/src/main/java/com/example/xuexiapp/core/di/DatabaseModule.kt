package com.example.xuexiapp.core.di

import android.content.Context
import androidx.room.Room
import com.example.xuexiapp.core.database.AppDatabase
import com.example.xuexiapp.core.database.KnowledgeItemDao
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "xiaoxuesheng_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideKnowledgeItemDao(db: AppDatabase): KnowledgeItemDao {
        return db.knowledgeItemDao()
    }
}
