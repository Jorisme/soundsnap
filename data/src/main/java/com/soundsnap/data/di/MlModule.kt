package com.soundsnap.data.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Sprint 5 item 5.2 — HTTP client wiring for the ModelDownloader.
 *
 * Separate from the model-agnostic networking modules because the
 * downloader has specific timeout requirements (long connect +
 * streaming read for a 100+ MB transfer). The downloader itself is
 * `@Singleton` via its constructor annotation — no extra binding
 * needed here.
 */
@Module
@InstallIn(SingletonComponent::class)
object MlModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            // Long read timeout — a large model + a slow mobile connection is fine;
            // the downloader shows progress so the user can decide to abort.
            .readTimeout(10, TimeUnit.MINUTES)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
}
