package com.example.hiltquoteapp.domain.repository

import com.example.hiltquoteapp.domain.model.Quote

interface QuoteRepository {
    suspend fun getQuotes(): List<Quote>
}