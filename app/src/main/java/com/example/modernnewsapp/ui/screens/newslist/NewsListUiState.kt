package com.example.modernnewsapp.ui.screens.newslist

import com.example.modernnewsapp.domain.model.News

/**
 * UI 状态类 - 新闻列表屏幕
 * 
 * 架构要点:
 * 1. 不可变数据类(data class with val)
 * 2. 封装所有 UI 需要的数据
 * 3. 单一数据源(Single Source of Truth)
 * 
 * 为什么使用不可变状态?
 * - 线程安全: 不会被意外修改
 * - 可预测: 状态变化清晰可追踪
 * - 易于调试: 每次状态变化都是新对象
 * - Compose 友好: 自动触发重组
 * 
 * UDF 模式中的角色:
 * - State: UI 的唯一数据来源
 * - ViewModel 负责更新 State
 * - UI 只读取 State,不修改
 */
data class NewsListUiState(
    val news: List<News> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRefreshing: Boolean = false
)

/**
 * UI 事件 - 用户交互
 * 
 * 架构要点:
 * 1. 使用 sealed class 定义所有可能的事件
 * 2. 类型安全: 编译时检查所有事件是否被处理
 * 3. 清晰的意图表达
 * 
 * UDF 模式中的角色:
 * - Event: UI 发送给 ViewModel 的指令
 * - ViewModel 处理 Event 并更新 State
 * - 单向数据流: UI -> Event -> ViewModel -> State -> UI
 */
sealed class NewsListEvent {
    /**
     * 刷新新闻列表
     */
    data object Refresh : NewsListEvent()
    
    /**
     * 点击新闻项
     */
    data class OnNewsClick(val newsId: String) : NewsListEvent()
    
    /**
     * 切换收藏状态
     */
    data class OnFavoriteClick(val newsId: String) : NewsListEvent()
    
    /**
     * 重试加载
     */
    data object Retry : NewsListEvent()
}
