package com.example.hiltquoteapp.di

import com.example.hiltquoteapp.data.remote.QuoteApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.example.hiltquoteapp.data.repository.QuoteRepositoryImpl
import com.example.hiltquoteapp.domain.repository.QuoteRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideQuoteRepository(quoteApi: QuoteApi): QuoteRepository {
        return QuoteRepositoryImpl(quoteApi)
    }
}
