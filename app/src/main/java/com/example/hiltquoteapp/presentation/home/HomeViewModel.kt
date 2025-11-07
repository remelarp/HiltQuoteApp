package com.example.hiltquoteapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hiltquoteapp.domain.repository.QuoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Log

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val quoteRepository: QuoteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private var currentSkip = 0
    private val limit = 8
    private var totalQuotes = 0

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.LoadQuotes -> loadQuotes(initialLoad = true)
            is HomeAction.LoadMoreQuotes -> loadQuotes(initialLoad = false)
        }
    }

    private fun loadQuotes(initialLoad: Boolean) {
        if (_state.value.isLoading || _state.value.isLoadingMore || (!initialLoad && currentSkip >= totalQuotes)) {
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = initialLoad,
                isLoadingMore = !initialLoad,
                error = null
            )
            try {
                val skip = if (initialLoad) 0 else currentSkip
                val response = quoteRepository.getQuotes(limit, skip)
                val newQuotes = response.quotes
                totalQuotes = response.total
                currentSkip = skip + newQuotes.size


                // Stop if no more quotes are returned
                if (newQuotes.isEmpty() && !initialLoad) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoadingMore = false
                    )
                    return@launch
                }

                _state.value = _state.value.copy(
                    quotes = if (initialLoad) newQuotes else _state.value.quotes + newQuotes,
                    isLoading = false,
                    isLoadingMore = false
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    isLoadingMore = false,
                    error = e.message ?: "Failed to load quotes"
                )
            }
        }
    }
}
