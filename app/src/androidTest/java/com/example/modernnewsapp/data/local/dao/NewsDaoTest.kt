package com.example.modernnewsapp.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SmallTest
import com.example.modernnewsapp.data.local.NewsDatabase
import com.example.modernnewsapp.data.local.entity.NewsEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
@SmallTest
class NewsDaoTest {
    private lateinit var database: NewsDatabase
    private lateinit var newsDao: NewsDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context, NewsDatabase::class.java
        ).allowMainThreadQueries().build()
        newsDao = database.newsDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    private val testNews1 = NewsEntity(
        id = "1",
        title = "Title 1",
        description = "Description 1",
        content = "Content 1",
        imageUrl = "http://test.com/1.jpg",
        author = "Author 1",
        publishedAt = 2000L,
        source = "Source 1",
        url = "http://test.com/1",
        isFavorite = false,
        cachedAt = 3000L
    )

    private val testNews2 = NewsEntity(
        id = "2",
        title = "Title 2",
        description = "Description 2",
        content = "Content 2",
        imageUrl = "http://test.com/2.jpg",
        author = "Author 2",
        publishedAt = 1000L,
        source = "Source 2",
        url = "http://test.com/2",
        isFavorite = true, // Favorite
        cachedAt = 3000L
    )

    @Test
    fun insertAndGetAllNews() = runBlocking {
        newsDao.insertNews(listOf(testNews1, testNews2))
        
        val allNews = newsDao.getAllNews().first()
        assertEquals(2, allNews.size)
        // Check order by publishedAt DESC (2000 > 1000)
        assertEquals(testNews1.id, allNews[0].id)
        assertEquals(testNews2.id, allNews[1].id)
    }

    @Test
    fun insertAndGetNewsById() = runBlocking {
        newsDao.insertNews(testNews1)
        
        val loaded = newsDao.getNewsById("1").first()
        assertNotNull(loaded)
        assertEquals(testNews1.title, loaded?.title)
        
        val notFound = newsDao.getNewsById("999").first()
        assertNull(notFound)
    }

    @Test
    fun getFavoriteNews() = runBlocking {
        newsDao.insertNews(listOf(testNews1, testNews2))
        
        val favorites = newsDao.getFavoriteNews().first()
        assertEquals(1, favorites.size)
        assertEquals(testNews2.id, favorites[0].id)
    }

    @Test
    fun updateNews() = runBlocking {
        newsDao.insertNews(testNews1)
        
        val updatedNews = testNews1.copy(title = "Updated Title")
        newsDao.updateNews(updatedNews)
        
        val loaded = newsDao.getNewsById("1").first()
        assertEquals("Updated Title", loaded?.title)
    }

    @Test
    fun updateFavoriteStatus() = runBlocking {
        newsDao.insertNews(testNews1) // Initially false
        
        newsDao.updateFavoriteStatus("1", true)
        
        val loaded = newsDao.getNewsById("1").first()
        assertTrue(loaded!!.isFavorite)
    }

    @Test
    fun deleteAllNews() = runBlocking {
        newsDao.insertNews(listOf(testNews1, testNews2))
        
        newsDao.deleteAllNews()
        
        val allNews = newsDao.getAllNews().first()
        assertTrue(allNews.isEmpty())
    }

    @Test
    fun deleteExpiredNews() = runBlocking {
        // News1: cachedAt = 3000, isFavorite = false
        // News2: cachedAt = 3000, isFavorite = true
        newsDao.insertNews(listOf(testNews1, testNews2))
        
        // Expiration time 4000 > 3000. Should delete expired non-favorites.
        // News1 should be deleted (not favorite, expired).
        // News2 should be kept (favorite, even if expired).
        newsDao.deleteExpiredNews(4000L)
        
        val allNews = newsDao.getAllNews().first()
        assertEquals(1, allNews.size)
        assertEquals(testNews2.id, allNews[0].id)
    }
}
