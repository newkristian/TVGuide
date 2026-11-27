package me.kristianconk.tvguide.data.middleware

import okhttp3.Interceptor
import okhttp3.Response

class TmdbAuthInterceptor(
    private val bearerToken: String,
    private val lang: String = "es-MX"
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val url = originalRequest.url.newBuilder()
            .addQueryParameter("language", lang)
            .build()
        val newRequest = originalRequest.newBuilder()
            .url(url)
            .header("Accept", "application/json")
            .header("Authorization", "Bearer $bearerToken")
            .build()
        return chain.proceed(newRequest)
    }
}