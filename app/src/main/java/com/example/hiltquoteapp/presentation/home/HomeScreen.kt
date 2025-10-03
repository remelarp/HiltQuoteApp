package com.example.hiltquoteapp.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.hiltquoteapp.presentation.components.QuoteCard
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onAction(HomeAction.LoadQuotes)
    }

    Scaffold(
        topBar = { QuoteTopBar() },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        HomeContent(
            state = state,
            innerPadding = innerPadding,
            onLoadMoreQuotes = { viewModel.onAction(HomeAction.LoadMoreQuotes) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuoteTopBar() {
    TopAppBar(
        title = { Text("The Quotes") },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier.semantics { contentDescription = "Quotes" }
    )
}

@Composable
private fun HomeContent(
    state: HomeState,
    innerPadding: PaddingValues,
    onLoadMoreQuotes: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.isLoading && state.quotes.isEmpty() -> {
                CircularProgressIndicator(
                    modifier = Modifier.semantics { contentDescription = "Loading quotes" }
                )
            }
            state.error != null && state.quotes.isEmpty() -> {
                Text(
                    text = state.error,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { contentDescription = "Error loading quotes" }
                )
            }
            state.quotes.isNotEmpty() -> {
                val listState = rememberLazyListState()

                val shouldPaginate by remember {
                    derivedStateOf {
                        val totalItems = listState.layoutInfo.totalItemsCount
                        val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                        lastVisibleIndex == totalItems - 1 && !state.isLoading && !state.isLoadingMore
                    }
                }

                LaunchedEffect(listState, shouldPaginate) {
                    snapshotFlow { shouldPaginate }
                        .distinctUntilChanged()
                        .filter { it }
                        .collect { onLoadMoreQuotes() }
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = state.quotes,
                        key = { it.id },
                        contentType = { "Quote" }
                    ) { quote ->
                        QuoteCard(quote = quote)
                    }
                    if (state.isLoadingMore) {
                        item(
                            key = "loading_more",
                            contentType = "LoadingIndicator"
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}