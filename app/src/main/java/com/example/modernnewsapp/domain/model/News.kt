package com.example.modernnewsapp.domain.model

/**
 * 领域模型 - News (新闻)
 * 
 * 架构要点:
 * 1. 这是纯粹的领域模型,不依赖任何框架(Room, Retrofit等)
 * 2. 代表业务逻辑中的核心概念
 * 3. UI层和数据层都会转换为这个模型
 * 
 * 为什么需要领域模型?
 * - 解耦: UI和数据层的变化不会影响业务逻辑
 * - 清晰: 明确表达业务概念
 * - 可测试: 不依赖Android框架,易于单元测试
 */
data class News(
    val id: String,
    val title: String,
    val description: String,
    val content: String,
    val imageUrl: String?,
    val author: String?,
    val publishedAt: Long, // 时间戳
    val source: String,
    val url: String,
    val isFavorite: Boolean = false
)
