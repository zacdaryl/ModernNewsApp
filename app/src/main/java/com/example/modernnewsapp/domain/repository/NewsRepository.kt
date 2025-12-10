package com.example.modernnewsapp.domain.repository

import com.example.modernnewsapp.domain.model.News
import kotlinx.coroutines.flow.Flow

/**
 * 新闻仓库接口 - 定义数据操作的契约
 * 
 * 架构要点:
 * 1. 这是领域层的接口,定义了业务需要的数据操作
 * 2. 具体实现在数据层(data/repository)
 * 3. 使用依赖倒置原则: 高层模块(domain)不依赖低层模块(data)
 * 
 * 为什么返回 Flow?
 * - 响应式: 数据变化时自动通知观察者
 * - 生命周期感知: 配合 collectAsStateWithLifecycle 自动管理
 * - 支持多个数据源: 可以组合本地和远程数据
 * 
 * Result 包装的好处:
 * - 显式的错误处理
 * - 类型安全的成功/失败状态
 */
interface NewsRepository {
    
    /**
     * 获取所有新闻
     * @param forceRefresh 是否强制从远程刷新
     * @return Flow<Result<List<News>>> 响应式的新闻列表流
     */
    fun getNews(forceRefresh: Boolean = false): Flow<Result<List<News>>>
    
    /**
     * 根据ID获取新闻详情
     * @param newsId 新闻ID
     * @return Flow<Result<News>> 响应式的新闻详情流
     */
    fun getNewsById(newsId: String): Flow<Result<News>>
    
    /**
     * 切换收藏状态
     * @param newsId 新闻ID
     * @return Result<Unit> 操作结果
     */
    suspend fun toggleFavorite(newsId: String): Result<Unit>
    
    /**
     * 获取收藏的新闻
     * @return Flow<Result<List<News>>> 响应式的收藏新闻列表流
     */
    fun getFavoriteNews(): Flow<Result<List<News>>>
}
