package com.example.hiltquoteapp.data.repository

import com.example.hiltquoteapp.data.model.QuoteDto
import com.example.hiltquoteapp.data.remote.QuoteApi
import com.example.hiltquoteapp.domain.model.Quote
import com.example.hiltquoteapp.domain.repository.QuoteRepository
import javax.inject.Inject

class QuoteRepositoryImpl @Inject constructor(
    private val quoteApi: QuoteApi
) : QuoteRepository {

    override suspend fun getQuotes(): List<Quote> {
        return quoteApi.getQuotes().quotes.map { it.toDomain() }
    }

    private fun QuoteDto.toDomain(): Quote {
        return Quote(
            id = id,
            quote = quote,
            author = author
        )
    }
}
