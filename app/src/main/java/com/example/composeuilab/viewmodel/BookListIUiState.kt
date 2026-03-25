package com.example.composeuilab.viewmodel

import com.example.composeuilab.data.Book

sealed interface BookListIUiState {
    object Loading : BookListIUiState
    data class Success(
        val books: List<Book>,
    ) : BookListIUiState

    data class Error(
        val message: String
    ) : BookListIUiState

}
