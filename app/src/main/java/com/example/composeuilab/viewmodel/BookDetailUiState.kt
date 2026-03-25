package com.example.composeuilab.viewmodel

import com.example.composeuilab.data.Book

sealed interface BookDetailUiState {// Including 'Idle' state specifically for the Detail screen as the business
    // logic trigger is delegated to a LaunchedEffect(id) within the Composable.
    // This ensures that fetching starts only after the navigation argument is
    // successfully received, preventing race conditions or calls with invalid IDs.
    object Idle : BookDetailUiState
    object Loading : BookDetailUiState
    data class Success(
        val book: Book?
    ) : BookDetailUiState

    data class Error(
        val message: String
    ) : BookDetailUiState

}