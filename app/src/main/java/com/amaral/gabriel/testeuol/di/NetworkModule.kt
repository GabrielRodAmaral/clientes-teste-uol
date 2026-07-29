package com.amaral.gabriel.testeuol.di

import com.amaral.gabriel.testeuol.core.config.API_BASE_URL
import com.amaral.gabriel.testeuol.data.remote.UserApi
import okhttp3.OkHttpClient
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    fun provideUserApi(client: OkHttpClient): UserApi = Retrofit.Builder()
        .baseUrl(API_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(UserApi::class.java)
}

val networkModule = module {
    single { NetworkModule.provideOkHttpClient() }
    single { NetworkModule.provideUserApi(get()) }
}
