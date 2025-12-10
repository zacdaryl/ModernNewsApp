package com.example.modernnewsapp.ui.screens.newslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modernnewsapp.domain.usecase.GetNewsUseCase
import com.example.modernnewsapp.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel - 新闻列表屏幕
 * 
 * 架构要点:
 * 1. 使用 @HiltViewModel 启用依赖注入
 * 2. StateFlow 管理 UI 状态
 * 3. 实现单向数据流(UDF)
 * 4. viewModelScope 管理协程生命周期
 * 
 * UDF 实现:
 * ┌─────────────────────────────────────┐
 * │  UI (Compose)                       │
 * │  - 显示 uiState                     │
 * │  - 发送 Event                       │
 * └──────────┬──────────────────────────┘
 *            │ Event
 *            ▼
 * ┌─────────────────────────────────────┐
 * │  ViewModel                          │
 * │  - 处理 Event                       │
 * │  - 调用 UseCase                     │
 * │  - 更新 State                       │
 * └──────────┬──────────────────────────┘
 *            │ State
 *            ▼
 * ┌─────────────────────────────────────┐
 * │  UI (Compose)                       │
 * │  - 观察 State 变化                  │
 * │  - 自动重组                         │
 * └─────────────────────────────────────┘
 * 
 * StateFlow vs LiveData:
 * - StateFlow: 基于协程,更现代
 * - 初始值必须提供
 * - 与 Compose 集成更好
 * - 支持更多操作符
 */
@HiltViewModel
class NewsListViewModel @Inject constructor(
    private val getNewsUseCase: GetNewsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {
    
    /**
     * 私有可变状态
     * 
     * MutableStateFlow:
     * - 可以被 ViewModel 修改
     * - 保持在 ViewModel 内部
     */
    private val _uiState = MutableStateFlow(NewsListUiState())
    
    /**
     * 公开只读状态
     * 
     * StateFlow (不可变):
     * - UI 只能读取,不能修改
     * - 确保单向数据流
     * - asStateFlow() 转换为只读
     */
    val uiState: StateFlow<NewsListUiState> = _uiState.asStateFlow()
    
    init {
        // 初始化时加载新闻
        loadNews()
    }
    
    /**
     * 处理 UI 事件
     * 
     * 单一入口点:
     * - 所有 UI 事件通过这个函数处理
     * - 清晰的事件处理逻辑
     * - 易于测试和维护
     */
    fun onEvent(event: NewsListEvent) {
        when (event) {
            is NewsListEvent.Refresh -> {
                loadNews(forceRefresh = true)
            }
            is NewsListEvent.OnNewsClick -> {
                // 导航逻辑在 UI 层处理
                // ViewModel 不处理导航
            }
            is NewsListEvent.OnFavoriteClick -> {
                toggleFavorite(event.newsId)
            }
            is NewsListEvent.Retry -> {
                loadNews()
            }
        }
    }
    
    /**
     * 加载新闻列表
     * 
     * 协程使用:
     * - viewModelScope: ViewModel 生命周期内的协程作用域
     * - ViewModel 销毁时自动取消协程
     * - 避免内存泄漏
     * 
     * Flow 收集:
     * - collect: 收集 Flow 发射的值
     * - 自动在后台线程执行
     * - 数据变化时自动更新
     */
    private fun loadNews(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            // 设置加载状态
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = !forceRefresh, // 首次加载显示 loading
                    isRefreshing = forceRefresh, // 刷新显示 refreshing
                    error = null
                )
            }
            
            // 调用 Use Case 获取数据
            getNewsUseCase(forceRefresh).collect { result ->
                result.fold(
                    onSuccess = { newsList ->
                        // 成功: 更新新闻列表
                        _uiState.update { currentState ->
                            currentState.copy(
                                news = newsList,
                                isLoading = false,
                                isRefreshing = false,
                                error = null
                            )
                        }
                    },
                    onFailure = { exception ->
                        // 失败: 显示错误信息
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                isRefreshing = false,
                                error = exception.message ?: "Unknown error"
                            )
                        }
                    }
                )
            }
        }
    }
    
    /**
     * 切换收藏状态
     * 
     * 乐观更新:
     * 1. 立即更新 UI (乐观假设成功)
     * 2. 执行后台操作
     * 3. 失败时回滚
     * 
     * 这里为简化演示,直接重新加载数据
     * 生产环境可以实现更复杂的乐观更新逻辑
     */
    private fun toggleFavorite(newsId: String) {
        viewModelScope.launch {
            val result = toggleFavoriteUseCase(newsId)
            
            result.fold(
                onSuccess = {
                    // 成功: 数据库更新会通过 Flow 自动反映到 UI
                    // 无需手动更新状态
                },
                onFailure = { exception ->
                    // 失败: 显示错误提示
                    _uiState.update { currentState ->
                        currentState.copy(
                            error = "Failed to update favorite: ${exception.message}"
                        )
                    }
                }
            )
        }
    }
}
