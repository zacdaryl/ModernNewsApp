package com.example.modernnewsapp.data.repository

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.modernnewsapp.data.local.dao.NewsDao
import com.example.modernnewsapp.data.local.entity.NewsEntity
import com.example.modernnewsapp.data.local.entity.toDomainModel
import com.example.modernnewsapp.data.local.entity.toEntity
import com.example.modernnewsapp.data.remote.api.NewsApiService
import com.example.modernnewsapp.data.remote.dto.toDomainModel
import com.example.modernnewsapp.domain.model.News
import com.example.modernnewsapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 新闻仓库实现 - Repository Pattern
 * 
 * 架构要点:
 * 1. 实现领域层定义的 Repository 接口
 * 2. 协调本地数据源(Room)和远程数据源(Retrofit)
 * 3. 实现离线优先策略(Offline-First)
 * 4. 使用 Flow 提供响应式数据流
 * 
 * 依赖注入:
 * @Inject constructor: Hilt 自动注入依赖
 * @Singleton: 确保全局唯一实例
 * 
 * 数据流策略:
 * 1. 优先返回本地缓存(快速响应)
 * 2. 后台从网络获取最新数据
 * 3. 更新本地缓存
 * 4. Flow 自动发射更新后的数据
 */
@Singleton
class NewsRepositoryImpl @Inject constructor(
    private val newsDao: NewsDao,
    private val newsApiService: NewsApiService
) : NewsRepository {
    
    companion object {
        // 演示用的 API Key (实际项目应该从 BuildConfig 或安全存储获取)
        private const val API_KEY = "pub_c483aa15cd6c4a2f949f7462b63900dc"
        
        // 缓存过期时间 (1小时)
        private const val CACHE_EXPIRATION_TIME = 60 * 60 * 1000L
    }
    
    /**
     * 获取新闻列表
     * 
     * 实现离线优先策略:
     * 1. 立即从本地数据库返回缓存数据
     * 2. 如果需要刷新,从网络获取最新数据
     * 3. 更新本地缓存
     * 4. Flow 自动通知 UI 更新
     */
    @RequiresApi(Build.VERSION_CODES.O)
    override fun getNews(forceRefresh: Boolean): Flow<Result<List<News>>> = flow {
        try {
            // 步骤1: 从本地数据库获取数据
            newsDao.getAllNews().collect { entities ->
                // 转换为领域模型并发射
                val newsList = entities.map { it.toDomainModel() }
                emit(Result.success(newsList))
                
                // 步骤2: 判断是否需要从网络刷新
                val shouldRefresh = forceRefresh || 
                    entities.isEmpty() || 
                    isCacheExpired(entities)
                
                if (shouldRefresh) {
                    // 步骤3: 从网络获取数据
                    try {
                        refreshFromNetwork()
                    } catch (e: Exception) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        // 错误处理: 返回失败结果
                        emit(Result.failure(e))
                    }
                }
            }
        } catch (e: Exception) {
            // 协程取消时不应捕获 CancellationException
            if (e is kotlinx.coroutines.CancellationException) throw e
            // 错误处理: 返回失败结果
            emit(Result.failure(e))
        }
    }
    
    /**
     * 根据ID获取新闻详情
     */
    override fun getNewsById(newsId: String): Flow<Result<News>> = flow {
        try {
            newsDao.getNewsById(newsId).collect { entity ->
                if (entity != null) {
                    emit(Result.success(entity.toDomainModel()))
                } else {
                    emit(Result.failure(Exception("News not found")))
                }
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    /**
     * 切换收藏状态
     * 
     * 使用 suspend 函数:
     * - 在协程中执行
     * - 不会阻塞主线程
     */
    override suspend fun toggleFavorite(newsId: String): Result<Unit> {
        return try {
            // 获取当前新闻
            val currentNews = newsDao.getNewsById(newsId).firstOrNull()
            
            currentNews?.let { news ->
                // 切换收藏状态
                newsDao.updateFavoriteStatus(newsId, !news.isFavorite)
                Result.success(Unit)
            } ?: Result.failure(Exception("News not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 获取收藏的新闻
     */
    override fun getFavoriteNews(): Flow<Result<List<News>>> = flow {
        try {
            newsDao.getFavoriteNews().collect { entities ->
                val newsList = entities.map { it.toDomainModel() }
                emit(Result.success(newsList))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    /**
     * 从网络刷新数据
     * 
     * 私有辅助函数:
     * - 封装网络请求逻辑
     * - 处理数据转换和缓存
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun refreshFromNetwork() {
        // 调用 API 获取数据
        val response = newsApiService.getTopHeadlines(
            apiKey = API_KEY
        )
        
        // 转换为领域模型并去重
        val newsList = response.articles
            .map { it.toDomainModel() }
            .distinctBy { it.title }
        
        // 转换为实体并保存到数据库
        val entities = newsList.map { it.toEntity() }
        
        // 清除旧数据并插入新数据
        newsDao.deleteAllNews()
        newsDao.insertNews(entities)
    }
    
    /**
     * 判断缓存是否过期
     */
    private fun isCacheExpired(entities: List<NewsEntity>): Boolean {
        if (entities.isEmpty()) return true
        
        val oldestCache = entities.minOfOrNull { it.cachedAt } ?: 0
        val currentTime = System.currentTimeMillis()
        
        return (currentTime - oldestCache) > CACHE_EXPIRATION_TIME
    }
}
