package com.example.composeuilab.ui.views

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.composeuilab.data.Book
import com.example.composeuilab.viewmodel.BookDetailUiState
import com.example.composeuilab.viewmodel.BooksViewModel

@OptIn(ExperimentalMaterial3Api::class,
    ExperimentalSharedTransitionApi::class)
// Even though Google released Material 3 Api and Shared Transition API it still marked then aa Experimental
@Composable
fun BookDetailScreen(
    // All these are the parameter retrieved from the NavHost
    navController: NavHostController,
    viewModel: BooksViewModel,
    id: String,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {

    // this reset the State-Flow when the view is closed
    DisposableEffect(Unit) {
        onDispose {
            viewModel.resetBookDetail()
        }
    }

    // The calling to the ViewModel is moved inside the BookDetailView
    // LaunchedEffect executes the block only when it's first launched.
    // If the ID changes, the block will be reexecuted.
    LaunchedEffect(id) {
        viewModel.getBook(id)
    }

    // The State-Flow from the ViewModel
    val uiState by viewModel.bookDetailUiState.collectAsStateWithLifecycle()

    Scaffold() { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                // UI for the Idle and Loading State-flow
                // Including 'Idle' state specifically for the Detail screen as the business
                // logic trigger is delegated to a LaunchedEffect(id) within the Composable.
                // This ensures that fetching starts only after the navigation argument is
                // successfully received, preventing race conditions or calls with invalid IDs.
                is BookDetailUiState.Idle, is BookDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                // UI for the Error State-flow
                is BookDetailUiState.Error -> {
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
                // UI for the Success State-flow
                is BookDetailUiState.Success -> {
                    state.book?.let {
                        val scrollState = rememberScrollState()
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                                .verticalScroll(scrollState)
                        ) {
                            BookInfo(
                                book = it,
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                        }
                    }

                }
            }
        }
    }
}

// BookInfo composable method is to separate the structure of the view from the content
@OptIn(ExperimentalMaterial3Api::class,
    ExperimentalSharedTransitionApi::class)
@Composable
fun BookInfo(
    book: Book,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val formattedDescription = remember(book.description) { book.description.cleanHtml() }

    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(book.imageUrl)
            .crossfade(true)
            .build(),
        // The label strings are directly into the UI element for the sake of simplicity
        // the best practice is to separate them in string.xml file into the "res" direct
        contentDescription = "Book cover image",
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f) // REQUISITO: Rapporto 1:1
            .clip(MaterialTheme.shapes.small)
            .padding(vertical = 8.dp)
            .then(
                with(sharedTransitionScope) {
                    Modifier.sharedElement(
                        rememberSharedContentState(key = "image-${book.id}"),
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            )
    )

    Text(
        text = book.name,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical =  8.dp),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,

        )

        Text(
            text = book.author,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical =  8.dp),
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
        )

    Text(
        text = formattedDescription,
        modifier = Modifier
            .padding(vertical = 4.dp),
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
    )
}

// It's defined an extension of the String object to parse the book text description
// that sometime include HTML tags
fun String.cleanHtml(): String {
    return HtmlCompat.fromHtml(this, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
}

// Implementing State Hoisting to ensure @Preview compatibility. By decoupling
// the 'Screen' (Stateful, handles ViewModel) from the 'Content' (Stateless,
// accepts pure data and callbacks), immediate UI rendering is enabled with
// mock data, simplifying visual testing for various states (Loading, Error, Success).
@OptIn(ExperimentalSharedTransitionApi::class)
@Preview(showBackground = true)
@Composable
fun BookDetailScreenPreview() {
    // Serve il layout per fornire lo Scope
    androidx.compose.animation.SharedTransitionLayout {
        // Serve un AnimatedVisibility per fornire lo Scope di visibilità
        androidx.compose.animation.AnimatedVisibility(visible = true) {
            BookDetailScreen(
                navController = rememberNavController(),
                viewModel = viewModel(),
                id = "1",
                sharedTransitionScope = this@SharedTransitionLayout,
                animatedVisibilityScope = this@AnimatedVisibility
            )
        }
    }
}