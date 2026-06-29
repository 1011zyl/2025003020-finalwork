package com.example.focustimer.data.network

import com.example.focustimer.data.network.dto.FallbackQuote
import com.example.focustimer.data.network.dto.QuoteDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 网络数据源 - 单例管理Retrofit实例
 */
object NetworkDataSource {

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(QuoteApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    val quoteApiService: QuoteApiService by lazy {
        retrofit.create(QuoteApiService::class.java)
    }

    /**
     * 本地fallback名言 - 网络失败时使用
     */
    val fallbackQuotes: List<FallbackQuote> = listOf(
        FallbackQuote("专注是成功的第一要素。", "佚名"),
        FallbackQuote("把每一件简单的事做好就是不简单,把每一件平凡的事做好就是不平凡。", "张瑞敏"),
        FallbackQuote("专注和简单一直是我的秘诀之一。简单可能比复杂更难做到:你必须努力理清思路,从而使其简化。", "史蒂夫·乔布斯"),
        FallbackQuote("不积跬步,无以至千里;不积小流,无以成江海。", "荀子"),
        FallbackQuote("千里之行,始于足下。", "老子"),
        FallbackQuote("当你全神贯注时,时间会为你让路。", "佚名"),
        FallbackQuote("自律即自由。", "康德"),
        FallbackQuote("Deep work is the superpower of the 21st century.", "Cal Newport")
    )

    fun toFallbackQuote(dto: QuoteDto): FallbackQuote {
        return FallbackQuote(
            content = dto.content ?: fallbackQuotes.random().content,
            author = dto.author ?: "佚名"
        )
    }
}
