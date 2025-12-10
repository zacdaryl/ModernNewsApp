package com.example.modernnewsapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room 数据库实体 - 新闻表
 * 
 * 架构要点:
 * 1. 这是数据层的模型,专门用于本地存储
 * 2. 使用 Room 注解定义数据库结构
 * 3. 与领域模型(News)分离,通过 Mapper 转换
 * 
 * 为什么要分离 Entity 和 Domain Model?
 * - 单一职责: Entity 负责存储,Domain Model 负责业务逻辑
 * - 灵活性: 数据库结构变化不影响业务逻辑
 * - 可测试性: 领域模型不依赖 Room 框架
 */
@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val content: String,
    val imageUrl: String?,
    val author: String?,
    val publishedAt: Long,
    val source: String,
    val url: String,
    val isFavorite: Boolean = false,
    val cachedAt: Long = System.currentTimeMillis() // 缓存时间,用于判断是否需要刷新
)

/**
 * 扩展函数: Entity -> Domain Model
 * 
 * 架构模式: Mapper Pattern
 * - 负责在不同层之间转换数据模型
 * - 保持各层的独立性
 */
fun NewsEntity.toDomainModel(): com.example.modernnewsapp.domain.model.News {
    return com.example.modernnewsapp.domain.model.News(
        id = id,
        title = title,
        description = description,
        content = content,
        imageUrl = imageUrl,
        author = author,
        publishedAt = publishedAt,
        source = source,
        url = url,
        isFavorite = isFavorite
    )
}

/**
 * 扩展函数: Domain Model -> Entity
 */
fun com.example.modernnewsapp.domain.model.News.toEntity(): NewsEntity {
    return NewsEntity(
        id = id,
        title = title,
        description = description,
        content = content,
        imageUrl = imageUrl,
        author = author,
        publishedAt = publishedAt,
        source = source,
        url = url,
        isFavorite = isFavorite
    )
}
