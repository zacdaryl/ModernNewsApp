package com.example.modernnewsapp.di

import com.example.modernnewsapp.data.remote.api.NewsApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.Dns
import java.net.Inet4Address
import java.net.InetAddress

/**
 * Hilt 模块: 网络依赖
 * 
 * 架构要点:
 * 1. 提供 Retrofit、OkHttp、Moshi 等网络相关依赖
 * 2. 配置网络请求的通用设置(超时、日志等)
 * 3. 使用单例模式避免重复创建
 * 
 * 依赖链:
 * Moshi -> OkHttpClient -> Retrofit -> NewsApiService
 * Hilt 自动按顺序创建和注入
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    private const val BASE_URL = "https://newsdata.io/api/"
    
    /**
     * 提供 Moshi 实例
     * 
     * Moshi: 高效的 JSON 解析库
     * - KotlinJsonAdapterFactory: 支持 Kotlin 特性
     * - 比 Gson 更快,更适合 Kotlin
     */
    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }
    
    /**
     * 提供 OkHttpClient 实例
     * 
     * OkHttp: HTTP 客户端
     * - 连接池管理
     * - 请求/响应拦截
     * - 超时配置
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        // 日志拦截器 - 用于调试
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        // request header interceptor
        val headerInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .build()
            chain.proceed(request)
        }

        return OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    /**
     * 提供 Retrofit 实例
     * 
     * Retrofit: 类型安全的 HTTP 客户端
     * - 自动将 HTTP API 转换为 Kotlin 接口
     * - 支持协程(suspend 函数)
     * - 自动序列化/反序列化
     */
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }
    
    /**
     * 提供 NewsApiService 实例
     * 
     * Retrofit 自动生成接口实现
     */
    @Provides
    @Singleton
    fun provideNewsApiService(retrofit: Retrofit): NewsApiService {
        return retrofit.create(NewsApiService::class.java)
    }
}
