package com.example.modernnewsapp.domain.usecase

import com.example.modernnewsapp.domain.repository.NewsRepository
import javax.inject.Inject

/**
 * Use Case: 切换收藏状态
 * 
 * 架构要点:
 * 1. 封装收藏/取消收藏的业务逻辑
 * 2. 可以在此添加额外的业务规则(如收藏数量限制)
 * 3. 保持 ViewModel 简洁
 */
class ToggleFavoriteUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    /**
     * 执行用例
     * 
     * @param newsId 新闻ID
     * @return Result<Unit> 操作结果
     */
    suspend operator fun invoke(newsId: String): Result<Unit> {
        // 可以在这里添加业务规则
        // 例如: 检查收藏数量限制、记录用户行为等
        return repository.toggleFavorite(newsId)
    }
}
