package me.kristianconk.tvguide.data.api

import kotlinx.serialization.json.Json
import me.kristianconk.tvguide.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitFactory {

    private val networkJson = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private fun buildLoggingInterceptor(): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
        else HttpLoggingInterceptor.Level.NONE
    }

    fun provideOkHttpClient(buildScope: OkHttpClient.Builder.() -> Unit): OkHttpClient {
        val client = OkHttpClient()
        val interceptor = buildLoggingInterceptor()
        val clientBuilder: OkHttpClient.Builder =
            client.newBuilder().apply {
                connectTimeout(60, TimeUnit.SECONDS)
                readTimeout(60, TimeUnit.SECONDS)
                writeTimeout(60, TimeUnit.SECONDS)
                buildScope(this)
                addInterceptor(interceptor)
            }
        return clientBuilder.build()
    }

    fun provideMainRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.TMDB_BASE_URL)
            .addConverterFactory(networkJson.asConverterFactory("application/json".toMediaType()))
            .client(okHttpClient)
            .build()

    fun getTmdbApiService(retrofit: Retrofit): TmdbApiService =
        retrofit.create(TmdbApiService::class.java)
}
