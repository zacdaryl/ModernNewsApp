package com.example.modernnewsapp.ui.screens.newsdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modernnewsapp.domain.repository.NewsRepository
import com.example.modernnewsapp.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel - 新闻详情屏幕
 * 
 * SavedStateHandle:
 * - 保存和恢复 ViewModel 状态
 * - 从导航参数获取数据
 * - 进程重建后恢复状态
 */
@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    private val repository: NewsRepository,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val newsId: String = checkNotNull(savedStateHandle["newsId"])
    
    private val _uiState = MutableStateFlow(NewsDetailUiState())
    val uiState: StateFlow<NewsDetailUiState> = _uiState.asStateFlow()
    
    init {
        loadNewsDetail()
    }
    
    fun onEvent(event: NewsDetailEvent) {
        when (event) {
            is NewsDetailEvent.OnFavoriteClick -> {
                toggleFavorite(event.newsId)
            }
            is NewsDetailEvent.OnBackClick -> {
                // 导航由 UI 层处理
            }
        }
    }
    
    private fun loadNewsDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            repository.getNewsById(newsId).collect { result ->
                result.fold(
                    onSuccess = { news ->
                        _uiState.update {
                            it.copy(
                                news = news,
                                isLoading = false,
                                error = null
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = exception.message
                            )
                        }
                    }
                )
            }
        }
    }
    
    private fun toggleFavorite(newsId: String) {
        viewModelScope.launch {
            toggleFavoriteUseCase(newsId)
        }
    }
}
