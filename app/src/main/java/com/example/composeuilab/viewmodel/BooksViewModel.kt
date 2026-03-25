package com.example.composeuilab.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composeuilab.repository.BooksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class BooksViewModel @Inject constructor(
    private val repository: BooksRepository
) : ViewModel() {

    private val _bookListUiState = MutableStateFlow<BookListIUiState>(BookListIUiState.Loading)
    val bookListUiState: StateFlow<BookListIUiState> = _bookListUiState.asStateFlow()

    private val _bookDetailUiState = MutableStateFlow<BookDetailUiState>(BookDetailUiState.Loading)
    val bookDetailUiState: StateFlow<BookDetailUiState> = _bookDetailUiState.asStateFlow()

    init {
        getBooks()
    }

    fun getBooks() {
        viewModelScope.launch {
            _bookListUiState.value= BookListIUiState.Loading
            try {
                delay(2000)
                val data = repository.getBooks()
                _bookListUiState.value = BookListIUiState.Success(data)
            }catch (e: Exception){
                _bookListUiState.value = BookListIUiState.Error(e.message.toString())
            }
        }
    }

    fun searchBook(query: String) {
        viewModelScope.launch {
            _bookListUiState.value= BookListIUiState.Loading
            try {
                delay(2000)
                val data = repository.searchBook(query)
                _bookListUiState.value = BookListIUiState.Success(data)
            }catch (e: Exception){
                _bookListUiState.value = BookListIUiState.Error(e.message.toString())
            }
        }
    }

    fun getBook(id: String){
        viewModelScope.launch {
            _bookDetailUiState.value= BookDetailUiState.Loading
            try {
                delay(2000)
                val data = repository.getBook(id)
                _bookDetailUiState.value = BookDetailUiState.Success(book = data)
            }catch (e: Exception){
                _bookDetailUiState.value = BookDetailUiState.Error(e.message.toString())
            }
        }
    }

    fun resetBookDetail() {
        _bookDetailUiState.value = BookDetailUiState.Idle
    }
}