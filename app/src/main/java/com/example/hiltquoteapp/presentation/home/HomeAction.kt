package com.example.hiltquoteapp.presentation.home

sealed class HomeAction {
    object LoadQuotes : HomeAction()
    object LoadMoreQuotes : HomeAction()
}