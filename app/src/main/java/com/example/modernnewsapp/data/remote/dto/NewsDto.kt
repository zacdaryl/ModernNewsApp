package com.example.modernnewsapp.data.remote.dto

import android.os.Build
import androidx.annotation.RequiresApi
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * 网络响应 DTO (Data Transfer Object)
 * 
 * 架构要点:
 * 1. 专门用于网络层的数据传输
 * 2. 使用 Moshi 注解进行 JSON 序列化/反序列化
 * 3. 与领域模型分离,通过 Mapper 转换
 * 
 * @JsonClass(generateAdapter = true):
 * - Moshi 自动生成高效的 JSON 适配器
 * - 编译时生成,性能优于反射
 * 
 * @Json(name = "..."):
 * - 映射 JSON 字段名到 Kotlin 属性
 * - 支持不同的命名规范(如 snake_case -> camelCase)
 */

/**
 * API 响应包装类
 */
@JsonClass(generateAdapter = true)
data class NewsResponse(
    @Json(name = "status")
    val status: String,
    
    @Json(name = "totalResults")
    val totalResults: Int,
    
    @Json(name = "results")
    val articles: List<NewsDto>
)

/**
 * 新闻 DTO
 */
@JsonClass(generateAdapter = true)
data class NewsDto(
    @Json(name = "article_id")
    val id: String,

    @Json(name = "source_name")
    val source: String,
    
    @Json(name = "author")
    val author: String?,
    
    @Json(name = "title")
    val title: String,
    
    @Json(name = "description")
    val description: String?,
    
    @Json(name = "source_url")
    val url: String,
    
    @Json(name = "image_url")
    val urlToImage: String?,
    
    @Json(name = "pubDate")
    val publishedAt: String, // ISO 8601 格式
    
    @Json(name = "content")
    val content: String?
)

/**
 * 新闻来源 DTO
 */
//@JsonClass(generateAdapter = true)
//data class SourceDto(
//    @Json(name = "id")
//    val id: String?,
//
//    @Json(name = "name")
//    val name: String
//)

/**
 * 扩展函数: DTO -> Domain Model
 * 
 * 架构模式: Mapper Pattern
 * - 处理数据转换逻辑
 * - 处理可空字段和默认值
 * - 转换日期格式
 */
@RequiresApi(Build.VERSION_CODES.O)
fun NewsDto.toDomainModel(): com.example.modernnewsapp.domain.model.News {
    // 生成唯一ID (使用 URL 的 hash 值)
//    val id = url.hashCode().toString()
    
    // 解析 ISO 8601 时间戳
    val timestamp = try {
        java.time.Instant.parse(publishedAt).toEpochMilli()
    } catch (e: Exception) {
        System.currentTimeMillis()
    }
    
    return com.example.modernnewsapp.domain.model.News(
        id = id,
        title = title,
        description = description ?: "",
        content = content ?: description ?: "",
        imageUrl = urlToImage,
        author = author,
        publishedAt = timestamp,
        source = source,
        url = url,
        isFavorite = false
    )
}
