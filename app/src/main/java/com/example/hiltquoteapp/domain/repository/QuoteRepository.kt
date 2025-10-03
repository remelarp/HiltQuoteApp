package com.example.hiltquoteapp.domain.repository

import com.example.hiltquoteapp.data.model.QuotesResponse

interface QuoteRepository {
    suspend fun getQuotes(limit: Int, skip: Int): QuotesResponse
}