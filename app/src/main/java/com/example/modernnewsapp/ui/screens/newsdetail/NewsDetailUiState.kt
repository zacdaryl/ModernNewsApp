package com.example.modernnewsapp.ui.screens.newsdetail

import com.example.modernnewsapp.domain.model.News

/**
 * UI 状态类 - 新闻详情屏幕
 */
data class NewsDetailUiState(
    val news: News? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * UI 事件 - 新闻详情屏幕
 */
sealed class NewsDetailEvent {
    data class OnFavoriteClick(val newsId: String) : NewsDetailEvent()
    data object OnBackClick : NewsDetailEvent()
}
