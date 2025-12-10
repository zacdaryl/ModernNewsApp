package com.example.modernnewsapp.data.repository

import com.example.modernnewsapp.data.local.dao.NewsDao
import com.example.modernnewsapp.data.local.entity.NewsEntity
import com.example.modernnewsapp.data.remote.api.NewsApiService
import com.example.modernnewsapp.data.remote.dto.NewsDto
import com.example.modernnewsapp.data.remote.dto.NewsResponse
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

class NewsRepositoryImplTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var newsDao: NewsDao
    private lateinit var newsApiService: NewsApiService
    private lateinit var repository: NewsRepositoryImpl

    @Before
    fun setup() {
        newsDao = mockk(relaxed = true)
        newsApiService = mockk(relaxed = true)
        repository = NewsRepositoryImpl(newsDao, newsApiService)
    }

    private val testEntity = NewsEntity(
        id = "1",
        title = "Title",
        description = "Desc",
        content = "Content",
        imageUrl = "url",
        author = "Author",
        publishedAt = 1000L,
        source = "Source",
        url = "http://url.com",
        isFavorite = false,
        cachedAt = System.currentTimeMillis()
    )

    private val testDto = NewsDto(
        id = "1",
        source = "Source",
        author = "Author",
        title = "Title",
        description = "Desc",
        url = "http://url.com",
        urlToImage = "url",
        publishedAt = "2023-01-01T10:00:00Z",
        content = "Content"
    )

    @Test
    fun `getNews returns data from local dao`() = runTest {
        // Given
        val entities = listOf(testEntity)
        coEvery { newsDao.getAllNews() } returns flowOf(entities)

        // When
        val result = repository.getNews(forceRefresh = false).first()

        // Then
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
        assertEquals("Title", result.getOrNull()?.first()?.title)
    }

    @Test
    fun `getNews fetches from network when empty`() = runTest {
        // Given
        val emptyEntities = emptyList<NewsEntity>()
        // Mock getAllNews to emit empty first (triggering logic), 
        // Note: In real app, after insert, Room would emit again. 
        // Here we just want to verify logic execution, so flowOf(empty) is enough 
        // as long as we don't cancel it too early or we mock the re-emission if needed.
        coEvery { newsDao.getAllNews() } returns flowOf(emptyEntities)
        coEvery { newsApiService.getTopHeadlines(any()) } returns NewsResponse("ok", 1, listOf(testDto))
        
        // When
        // execute the flow. We collect to List to let it run through.
        // It will emit the local result (empty), then try network refresh.
        // It won't emit again unless newsDao emits again (which it won't in this mock setup unless we use a MutableSharedFlow).
        // But we just want to verify the side effects (network call + DB insert).
        val results = repository.getNews(forceRefresh = false).toList()

        // Then
        // Should have at least one emission (the initial empty one)
        assertTrue(results.isNotEmpty())
        assertTrue(results[0].isSuccess)
        
        coVerify { newsApiService.getTopHeadlines(any()) }
        coVerify { newsDao.deleteAllNews() }
        coVerify { newsDao.insertNews(any<List<NewsEntity>>()) }
    }

    @Test
    fun `getNews handles network error gracefully`() = runTest {
        // Given
        coEvery { newsDao.getAllNews() } returns flowOf(emptyList())
        coEvery { newsApiService.getTopHeadlines(any()) } throws IOException("Network error")

        // When
        val results = repository.getNews(forceRefresh = true).toList()

        // Then
        // 1. Emits local data (empty)
        // 2. Tries to refresh -> fails -> emits Result.failure
        assertEquals(2, results.size)
        assertTrue(results[0].isSuccess) // Local data
        assertTrue(results[1].isFailure) // Network error
    }

    @Test
    fun `toggleFavorite updates status`() = runTest {
        // Given
        coEvery { newsDao.getNewsById("1") } returns flowOf(testEntity)
        
        // When
        repository.toggleFavorite("1")
        
        // Then
        coVerify { newsDao.updateFavoriteStatus("1", true) }
    }
}
