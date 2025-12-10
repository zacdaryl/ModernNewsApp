package com.example.modernnewsapp.data.remote.api

import com.example.modernnewsapp.data.remote.dto.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit API 服务接口
 * 
 * 架构要点:
 * 1. 定义网络请求接口
 * 2. 使用 suspend 函数支持协程
 * 3. Retrofit 自动生成实现
 * 
 * suspend 函数的优势:
 * - 自动在后台线程执行
 * - 支持协程的结构化并发
 * - 可以使用 try-catch 处理异常
 * 
 * 注意: 这里使用 NewsAPI.org 作为示例
 * 实际使用时需要:
 * 1. 注册账号获取 API Key
 * 2. 将 API Key 配置在 BuildConfig 或 local.properties
 */
interface NewsApiService {
    
    /**
     * 获取头条新闻
     * 
     * @param apiKey API 密钥
     * @return NewsResponse 新闻响应
     * 
     * 示例 URL: https://newsapi.org/v2/top-headlines?country=us&apiKey=YOUR_KEY
     */
    @GET("1/latest")
    suspend fun getTopHeadlines(
        @Query("apikey") apiKey: String,
        @Query("language") language: String = "en"
    ): NewsResponse
    
    /**
     * 搜索新闻
     * 
     * @param query 搜索关键词
     * @param apiKey API 密钥
     * @return NewsResponse 新闻响应
     */
    @GET("v2/everything")
    suspend fun searchNews(
        @Query("q") query: String,
        @Query("apiKey") apiKey: String,
        @Query("sortBy") sortBy: String = "publishedAt"
    ): NewsResponse
}
