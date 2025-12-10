package com.example.modernnewsapp.di

import android.content.Context
import androidx.room.Room
import com.example.modernnewsapp.data.local.NewsDatabase
import com.example.modernnewsapp.data.local.dao.NewsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt 模块: 数据库依赖
 * 
 * 架构要点:
 * 1. 使用 @Module 标记为 Hilt 模块
 * 2. @InstallIn(SingletonComponent::class) 指定作用域
 * 3. @Provides 提供依赖实例
 * 4. @Singleton 确保全局唯一
 * 
 * Hilt 组件层级:
 * - SingletonComponent: 应用级别,整个应用生命周期
 * - ActivityComponent: Activity 级别
 * - ViewModelComponent: ViewModel 级别
 * 
 * 依赖注入的优势:
 * - 解耦: 使用方不需要知道如何创建依赖
 * - 可测试: 可以轻松替换为测试实现
 * - 生命周期管理: 自动管理对象生命周期
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    /**
     * 提供 Room 数据库实例
     * 
     * @ApplicationContext: 注入应用上下文
     * @Singleton: 确保全局只有一个数据库实例
     * 
     * Room.databaseBuilder:
     * - context: 应用上下文
     * - NewsDatabase::class.java: 数据库类
     * - "news_database": 数据库文件名
     */
    @Provides
    @Singleton
    fun provideNewsDatabase(
        @ApplicationContext context: Context
    ): NewsDatabase {
        return Room.databaseBuilder(
            context,
            NewsDatabase::class.java,
            "news_database"
        )
            .fallbackToDestructiveMigration() // 演示用,生产环境应提供迁移策略
            .build()
    }
    
    /**
     * 提供 NewsDao 实例
     * 
     * 依赖关系:
     * - 需要 NewsDatabase 实例
     * - Hilt 自动解析依赖关系
     */
    @Provides
    @Singleton
    fun provideNewsDao(database: NewsDatabase): NewsDao {
        return database.newsDao()
    }
}
