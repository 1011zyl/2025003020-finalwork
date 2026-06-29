package com.example.focustimer.data.network

import com.example.focustimer.data.network.dto.QuoteDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 名言API服务 - 使用 quotable.io 公共API获取励志名言
 */
interface QuoteApiService {

    /**
     * 随机获取一条名言
     * @param maxLength 名言最大长度
     */
    @GET("random")
    suspend fun getRandomQuote(
        @Query("maxLength") maxLength: Int = 150
    ): QuoteDto

    /**
     * 根据标签获取名言
     */
    @GET("random")
    suspend fun getQuoteByTag(
        @Query("tags") tags: String,
        @Query("maxLength") maxLength: Int = 150
    ): QuoteDto

    companion object {
        const val BASE_URL = "https://api.quotable.io/"
    }
}
