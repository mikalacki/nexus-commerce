package dev.nexuscommerce.android.data.remote

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import dev.nexuscommerce.android.data.local.TokenManager
import dev.nexuscommerce.android.data.model.OrderResponse
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // For physical devices over USB, run `adb reverse tcp:8080 tcp:8080` and use 127.0.0.1
    // For Wi-Fi connection, replace 127.0.0.1 with your computer's local Wi-Fi IP (e.g. 192.168.1.X)
    // For Android Emulator without adb reverse, use 10.0.2.2
    var BASE_URL = "http://127.0.0.1:8080/api/v1/"

    fun create(tokenManager: TokenManager, url: String = BASE_URL): NexusApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = runBlocking { tokenManager.getToken() }
                val requestBuilder = chain.request().newBuilder()
                if (!token.isNullOrBlank()) {
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(logging)
            .build()

        val orderListType = object : TypeToken<List<OrderResponse>>() {}.type
        val gson = GsonBuilder()
            .registerTypeAdapter(orderListType, OrderListDeserializer())
            .create()

        return Retrofit.Builder()
            .baseUrl(url)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(NexusApiService::class.java)
    }
}
