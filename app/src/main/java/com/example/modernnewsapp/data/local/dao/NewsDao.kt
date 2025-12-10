package com.example.modernnewsapp.data.local.dao

import androidx.room.*
import com.example.modernnewsapp.data.local.entity.NewsEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO (Data Access Object) - 新闻数据访问对象
 * 
 * 架构要点:
 * 1. 定义数据库操作的接口
 * 2. Room 自动生成实现代码
 * 3. 使用 Flow 实现响应式数据库查询
 * 
 * Flow 的优势:
 * - 自动观察数据库变化
 * - 数据更新时自动发射新值
 * - 配合协程,线程安全且高效
 * 
 * suspend 函数:
 * - 用于写操作(insert, update, delete)
 * - 自动在后台线程执行
 * - 不会阻塞主线程
 */
@Dao
interface NewsDao {
    
    /**
     * 获取所有新闻
     * 
     * 返回 Flow<List<NewsEntity>>:
     * - 数据库变化时自动发射新值
     * - UI 层可以用 collectAsStateWithLifecycle 收集
     */
    @Query("SELECT * FROM news ORDER BY publishedAt DESC")
    fun getAllNews(): Flow<List<NewsEntity>>
    
    /**
     * 根据ID获取新闻
     */
    @Query("SELECT * FROM news WHERE id = :newsId")
    fun getNewsById(newsId: String): Flow<NewsEntity?>
    
    /**
     * 获取收藏的新闻
     */
    @Query("SELECT * FROM news WHERE isFavorite = 1 ORDER BY publishedAt DESC")
    fun getFavoriteNews(): Flow<List<NewsEntity>>
    
    /**
     * 插入新闻列表
     * 
     * OnConflictStrategy.REPLACE:
     * - 如果ID已存在,替换旧数据
     * - 实现缓存更新逻辑
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: List<NewsEntity>)
    
    /**
     * 插入单条新闻
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: NewsEntity)
    
    /**
     * 更新新闻
     */
    @Update
    suspend fun updateNews(news: NewsEntity)
    
    /**
     * 更新收藏状态
     * 
     * 使用自定义 SQL 提高效率:
     * - 只更新需要的字段
     * - 避免查询整个对象
     */
    @Query("UPDATE news SET isFavorite = :isFavorite WHERE id = :newsId")
    suspend fun updateFavoriteStatus(newsId: String, isFavorite: Boolean)
    
    /**
     * 删除所有新闻
     * 用于清除缓存
     */
    @Query("DELETE FROM news")
    suspend fun deleteAllNews()
    
    /**
     * 删除过期的缓存
     * @param expirationTime 过期时间戳
     */
    @Query("DELETE FROM news WHERE cachedAt < :expirationTime AND isFavorite = 0")
    suspend fun deleteExpiredNews(expirationTime: Long)
}
