package com.example.hiltquoteapp.presentation.home

import com.example.hiltquoteapp.domain.model.Quote

data class HomeState(
    val quotes: List<Quote> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)