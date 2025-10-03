package com.example.hiltquoteapp.data.model

data class QuotesResponse(
    val quotes: List<QuoteDto>,
    val total: Int,
    val skip: Int,
    val limit: Int
)