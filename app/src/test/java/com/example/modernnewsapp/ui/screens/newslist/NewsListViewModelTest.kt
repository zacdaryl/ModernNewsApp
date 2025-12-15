package com.example.modernnewsapp.ui.screens.newslist

import com.example.modernnewsapp.domain.model.News
import com.example.modernnewsapp.domain.usecase.GetNewsUseCase
import com.example.modernnewsapp.domain.usecase.ToggleFavoriteUseCase
import com.example.modernnewsapp.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getNewsUseCase: GetNewsUseCase
    private lateinit var toggleFavoriteUseCase: ToggleFavoriteUseCase
    private lateinit var viewModel: NewsListViewModel

    private val testNews = News(
        id = "1",
        title = "Test News",
        description = "Description",
        content = "Content",
        imageUrl = "image_url",
        author = "Author",
        publishedAt = 1000L,
        source = "Source",
        url = "url",
        isFavorite = false
    )

    @Before
    fun setup() {
        getNewsUseCase = mockk()
        toggleFavoriteUseCase = mockk()
    }

    private fun createViewModel() {
        viewModel = NewsListViewModel(getNewsUseCase, toggleFavoriteUseCase)
    }

    @Test
    fun `init loads news successfully`() = runTest {
        // Given
        every { getNewsUseCase(false) } returns flowOf(Result.success(listOf(testNews)))

        // When
        createViewModel()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(listOf(testNews), state.news)
        assertEquals(null, state.error)
    }

    @Test
    fun `init loads news failure`() = runTest {
        // Given
        val errorMessage = "Network Error"
        every { getNewsUseCase(false) } returns flowOf(Result.failure(Exception(errorMessage)))

        // When
        createViewModel()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.news.isEmpty())
        assertEquals(errorMessage, state.error)
    }

    @Test
    fun `onEvent Refresh loads news with forceRefresh true`() = runTest {
        // Given
        every { getNewsUseCase(false) } returns flowOf(Result.success(emptyList()))
        createViewModel()
        
        every { getNewsUseCase(true) } returns flowOf(Result.success(listOf(testNews)))

        // When
        viewModel.onEvent(NewsListEvent.Refresh)

        // Then
        coVerify { getNewsUseCase(true) }
        
        val state = viewModel.uiState.value
        assertFalse(state.isRefreshing)
        assertEquals(listOf(testNews), state.news)
    }

    @Test
    fun `onEvent OnFavoriteClick calls toggleFavorite`() = runTest {
        // Given
        every { getNewsUseCase(false) } returns flowOf(Result.success(listOf(testNews)))
        coEvery { toggleFavoriteUseCase("1") } returns Result.success(Unit)
        createViewModel()

        // When
        viewModel.onEvent(NewsListEvent.OnFavoriteClick("1"))

        // Then
        coVerify { toggleFavoriteUseCase("1") }
    }
    
    @Test
    fun `onEvent OnFavoriteClick failure updates error state`() = runTest {
        // Given
        every { getNewsUseCase(false) } returns flowOf(Result.success(listOf(testNews)))
        val errorMessage = "Update failed"
        coEvery { toggleFavoriteUseCase("1") } returns Result.failure(Exception(errorMessage))
        createViewModel()
        
        // When
        viewModel.onEvent(NewsListEvent.OnFavoriteClick("1"))
        
        // Then
        val state = viewModel.uiState.value
        // Ensure error message contains the exception message
        assertTrue("Error message should contain exception message", state.error?.contains(errorMessage) == true)
    }

    @Test
    fun `onEvent Retry reloads news`() = runTest {
        // Given
        every { getNewsUseCase(false) } returns flowOf(Result.failure(Exception("Initial failure")))
        createViewModel()
        
        // Verify initial failure
        assertEquals("Initial failure", viewModel.uiState.value.error)
        
        // Mock success for subsequent calls
        every { getNewsUseCase(false) } returns flowOf(Result.success(listOf(testNews)))

        // When
        viewModel.onEvent(NewsListEvent.Retry)

        // Then
        val state = viewModel.uiState.value
        assertEquals(null, state.error)
        assertEquals(listOf(testNews), state.news)
    }
}
