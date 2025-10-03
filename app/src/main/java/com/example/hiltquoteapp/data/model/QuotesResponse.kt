package com.example.hiltquoteapp.data.model

import com.example.hiltquoteapp.domain.model.Quote

data class QuotesResponse(
    val quotes: List<Quote>,
    val total: Int,
    val skip: Int,
    val limit: Int
)