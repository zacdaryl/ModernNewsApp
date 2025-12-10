package com.example.modernnewsapp.di

import com.example.modernnewsapp.data.repository.NewsRepositoryImpl
import com.example.modernnewsapp.domain.repository.NewsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt 模块: Repository 依赖
 * 
 * 架构要点:
 * 1. 使用 @Binds 绑定接口和实现
 * 2. 实现依赖倒置原则
 * 3. 高层模块依赖抽象,不依赖具体实现
 * 
 * @Binds vs @Provides:
 * - @Binds: 用于绑定接口和实现,更高效
 * - @Provides: 用于需要自定义创建逻辑的情况
 * 
 * 为什么使用接口?
 * - 解耦: ViewModel 不依赖具体实现
 * - 可测试: 可以轻松提供 Mock 实现
 * - 灵活: 可以在不修改 ViewModel 的情况下更换实现
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    /**
     * 绑定 NewsRepository 接口到 NewsRepositoryImpl 实现
     * 
     * @Binds 的工作原理:
     * - Hilt 知道当需要 NewsRepository 时,提供 NewsRepositoryImpl
     * - NewsRepositoryImpl 的依赖(NewsDao, NewsApiService)自动注入
     * 
     * 依赖注入流程:
     * 1. ViewModel 请求 NewsRepository
     * 2. Hilt 提供 NewsRepositoryImpl 实例
     * 3. NewsRepositoryImpl 需要 NewsDao 和 NewsApiService
     * 4. Hilt 从 DatabaseModule 和 NetworkModule 获取这些依赖
     * 5. 完整的依赖图自动构建
     */
    @Binds
    @Singleton
    abstract fun bindNewsRepository(
        newsRepositoryImpl: NewsRepositoryImpl
    ): NewsRepository
}
