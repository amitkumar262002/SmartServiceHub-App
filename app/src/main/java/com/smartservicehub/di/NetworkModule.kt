package com.smartservicehub.di

import com.smartservicehub.data.api.UnsplashApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideUnsplashApi(okHttpClient: OkHttpClient): UnsplashApi {
        return Retrofit.Builder()
            .baseUrl(UnsplashApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UnsplashApi::class.java)
    }

    @Provides
    @Singleton
    fun provideInstagramApi(okHttpClient: OkHttpClient): com.smartservicehub.data.remote.instagram.InstagramApiService {
        return Retrofit.Builder()
            .baseUrl("https://graph.instagram.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(com.smartservicehub.data.remote.instagram.InstagramApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideOpenAiApi(okHttpClient: OkHttpClient): com.smartservicehub.data.remote.ai.OpenAiApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.openai.com/")
            // Specialized client with longer timeout for AI
            .client(okHttpClient.newBuilder().readTimeout(60, java.util.concurrent.TimeUnit.SECONDS).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(com.smartservicehub.data.remote.ai.OpenAiApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideGeminiApi(okHttpClient: OkHttpClient): com.smartservicehub.data.remote.ai.GeminiApiService {
        return Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
             // Specialized client with longer timeout for AI
            .client(okHttpClient.newBuilder().readTimeout(60, java.util.concurrent.TimeUnit.SECONDS).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(com.smartservicehub.data.remote.ai.GeminiApiService::class.java)
    }
}
