package com.example.focustimer.data.network.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * 名言API返回DTO - 使用 https://api.quotable.io
 * 注意:这是公共免费API,无需认证
 */
@JsonClass(generateAdapter = true)
data class QuoteDto(
    @Json(name = "_id") val id: String?,
    @Json(name = "content") val content: String?,
    @Json(name = "author") val author: String?,
    @Json(name = "tags") val tags: List<String>? = null
)

/**
 * 备用名言API - 励志短句(无网络时的本地fallback数据)
 */
data class FallbackQuote(
    val content: String,
    val author: String
)
