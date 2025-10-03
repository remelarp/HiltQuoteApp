package com.example.hiltquoteapp.domain.usecase

import com.example.hiltquoteapp.domain.model.Quote
import com.example.hiltquoteapp.domain.repository.QuoteRepository
import javax.inject.Inject

class GetQuotesUseCase @Inject constructor(
    private val repository: QuoteRepository
) {
    suspend operator fun invoke(): List<Quote> {
        return repository.getQuotes()
    }
}
