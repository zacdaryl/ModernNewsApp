package com.example.modernnewsapp.domain.usecase

import com.example.modernnewsapp.domain.model.News
import com.example.modernnewsapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case: 获取新闻列表
 * 
 * 架构要点:
 * 1. 封装特定的业务逻辑
 * 2. 单一职责: 只负责获取新闻
 * 3. 可复用: 可在多个 ViewModel 中使用
 * 4. 可测试: 独立于 UI 层
 * 
 * Use Case 的优势:
 * - 业务逻辑集中管理
 * - ViewModel 保持简洁
 * - 便于单元测试
 * - 支持业务逻辑复用
 * 
 * 为什么需要 Use Case?
 * - 简单场景: 可以直接在 ViewModel 中调用 Repository
 * - 复杂场景: Use Case 可以组合多个 Repository 操作
 * - 本例为教学演示,展示完整的 Clean Architecture
 */
class GetNewsUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    /**
     * 执行用例
     * 
     * @param forceRefresh 是否强制刷新
     * @return Flow<Result<List<News>>> 响应式新闻流
     * 
     * operator fun invoke:
     * - 使对象可以像函数一样调用
     * - 用法: getNewsUseCase(forceRefresh = true)
     * - 提高代码可读性
     */
    operator fun invoke(forceRefresh: Boolean = false): Flow<Result<List<News>>> {
        return repository.getNews(forceRefresh)
    }
}
