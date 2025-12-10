package com.example.modernnewsapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.modernnewsapp.data.local.dao.NewsDao
import com.example.modernnewsapp.data.local.entity.NewsEntity

/**
 * Room 数据库配置
 * 
 * 架构要点:
 * 1. 使用 @Database 注解配置数据库
 * 2. 定义实体列表和版本号
 * 3. 提供 DAO 访问接口
 * 
 * 版本管理:
 * - version: 数据库版本号
 * - 修改 schema 时需要增加版本号并提供迁移策略
 * - exportSchema: 是否导出 schema 文件(生产环境建议 true)
 * 
 * 单例模式:
 * - 数据库实例通过 Hilt 提供,确保全局唯一
 * - 避免多次创建数据库连接
 */
@Database(
    entities = [NewsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NewsDatabase : RoomDatabase() {
    
    /**
     * 提供 NewsDao 实例
     * Room 会自动生成实现
     */
    abstract fun newsDao(): NewsDao
}
