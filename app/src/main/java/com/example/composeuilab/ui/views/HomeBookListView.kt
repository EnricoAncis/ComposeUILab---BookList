package com.example.composeuilab.ui.views

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.composeuilab.data.Book
import com.example.composeuilab.ui.navigation.Routes
import com.example.composeuilab.ui.theme.ComposeUILabTheme
import com.example.composeuilab.viewmodel.BookListIUiState
import com.example.composeuilab.viewmodel.BooksViewModel

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalSharedTransitionApi::class
)// Even though Google released Material 3 Api and Shared Transition API it still marked then aa Experimental
@Composable
fun HomeBookListScreen(
    // All these are the parameter retrieved from the NavHost
    navcontroller: NavHostController,
    viewModel: BooksViewModel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    // The State-Flow from the ViewModel
    val uiState by viewModel.bookListUiState.collectAsStateWithLifecycle()

    // searchText is rememberSaveable to be persistent through the navigation from HomeBookList to BookList and reverse
    var searchText by rememberSaveable() { mutableStateOf("") }
    // keyboardController it retrieved to manage the soft-keyboard behavior
    val keyboardController = LocalSoftwareKeyboardController.current
    // focusManager it retrieved to manage the soft-keyboard behavior
    val focusManager = LocalFocusManager.current

    Scaffold() { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus() // Clear the focus to hide the soft-keyboard behavior
                    })
                }

        ) {
            TextField(
                value = searchText,
                onValueChange = {
                    // The book filtering is done on onValueChange to filter the book live during the user writing
                    searchText = it
                    if (searchText.isEmpty()) viewModel.getBooks() else viewModel.searchBook(
                        searchText
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                // The label strings are directly into the UI element for the sake of simplicity
                // the best practice is to separate them in string.xml file into the "res" directory
                placeholder = { Text("Search for books...") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                colors = TextFieldDefaults.colors(
                    // Remove the bottom border when the filed has no focus
                    unfocusedIndicatorColor = Color.Transparent,
                    // Remove the bottom border when the filed has focus
                    focusedIndicatorColor = Color.Transparent,
                    // Opt: Remove the bottom border when the filed has error or is unable
                    disabledIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        keyboardController?.hide() // hiding the soft-keyboard
                    }
                )
            )

            //----------

            when (val state = uiState) {
                // UI for the Loading State-flow
                is BookListIUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        if (searchText.isEmpty()) CircularProgressIndicator()
                    }
                }

                is BookListIUiState.Error -> {
                    // UI for the Error State-flow
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.message,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is BookListIUiState.Success -> {
                    // UI for the Success State-flow
                    if (state.books.isEmpty()) {
                        keyboardController?.hide()
                        Box(
                            modifier = Modifier
                                .fillMaxSize()           // Occupa tutto lo schermo
                                .padding(innerPadding),  // Rispetta lo spazio della TopBar
                            contentAlignment = Alignment.Center // Allinea il contenuto al centro
                        ) {
                            Text(
                                text = "No book found",
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Efficiently rendering the list using LazyColumn to optimize memory usage.
                        // Unlike a standard Column, LazyColumn only composes and recycles items currently
                        // visible in the viewport, ensuring smooth scrolling and high UI performance
                        // even with large datasets.
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(
                                state.books,
                                key = { book -> book.id }
                            ) { book ->

                                BookItem(
                                    book = book,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(durationMillis = 500),
                                        fadeOutSpec = tween(durationMillis = 500),
                                        placementSpec = spring(stiffness = Spring.StiffnessLow)
                                    ),
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    onClick = { navcontroller.navigate(route = Routes.BookDetail(id = book.id)) },
                                )
                            }
                        }
                    }
                }
            }
        }

    }
}

// UI for the single each item of the list (LazyColumn element)
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun BookItem(
    book: Book,
    modifier: Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .height(120.dp)
                .padding(8.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(book.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Book cover image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
          //          .padding(4.dp)
                    .aspectRatio(ratio = 0.75f)
                    .clip(MaterialTheme.shapes.small)
                    .then(
                        with(sharedTransitionScope) {
                            Modifier.sharedElement(
                                rememberSharedContentState(key = "image-${book.id}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                        }
                    )
            )
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .weight(1f)
                    .align(Alignment.CenterVertically),
            ) {
                Text(
                    text = book.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Left,
                    maxLines = 1, // Forza il testo su una sola riga
                    overflow = TextOverflow.Ellipsis, // Aggiunge i tre puntini (...) automaticamente
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .fillMaxWidth()
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Left,
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                )
                Text(
                    text = "${book.rating} (${book.reviewCount})",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Left,
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                )
            }
            Button(
                modifier = Modifier
                    .padding(vertical = 4.dp, horizontal = 8.dp)
                    .align(Alignment.CenterVertically),
                shape = MaterialTheme.shapes.extraLarge,
                enabled = true,
                onClick = onClick
            ){
                Text(
                    text = "Detail",
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

// Implementing State Hoisting to ensure @Preview compatibility. By decoupling
// the 'Screen' (Stateful, handles ViewModel) from the 'Content' (Stateless,
// accepts pure data and callbacks), immediate UI rendering is enabled with
// mock data, simplifying visual testing for various states (Loading, Error, Success).
@OptIn(ExperimentalSharedTransitionApi::class)
@Preview(showBackground = true)
@Composable
private fun HomeBookListScreenPreview() {
    ComposeUILabTheme {
        // Serve il layout per fornire lo Scope
        androidx.compose.animation.SharedTransitionLayout {
            // Serve un AnimatedVisibility per fornire lo Scope di visibilità
            androidx.compose.animation.AnimatedVisibility(visible = true) {
                HomeBookListScreen(
                    navcontroller = rememberNavController(),
                    viewModel = viewModel(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedVisibility
                )
            }
        }
    }
}
