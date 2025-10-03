package com.example.hiltquoteapp.data.repository

import com.example.hiltquoteapp.data.model.QuoteDto
import com.example.hiltquoteapp.data.model.QuotesResponse
import com.example.hiltquoteapp.data.remote.QuoteApi
import com.example.hiltquoteapp.domain.model.Quote
import com.example.hiltquoteapp.domain.repository.QuoteRepository
import javax.inject.Inject

class QuoteRepositoryImpl @Inject constructor(
    private val quoteApi: QuoteApi
) : QuoteRepository {

    override suspend fun getQuotes(limit: Int, skip: Int): QuotesResponse {
        val response = quoteApi.getQuotes(limit, skip)
        return QuotesResponse(
            quotes = response.quotes.map { it.toDomain() },
            total = response.total,
            skip = response.skip,
            limit = response.limit
        )
    }

    private fun QuoteDto.toDomain(): Quote {
        return Quote(
            id = id,
            quote = quote,
            author = author
        )
    }
}