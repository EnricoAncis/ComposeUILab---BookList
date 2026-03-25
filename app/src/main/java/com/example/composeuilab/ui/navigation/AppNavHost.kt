package com.example.composeuilab.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.composeuilab.ui.views.BookDetailScreen
import com.example.composeuilab.ui.views.HomeBookListScreen
import com.example.composeuilab.viewmodel.BooksViewModel

//SharedTransitionApi is still marked as Experimental
//SharedTransitionApi will managed the animation of the images between the losr nd the opened details:
// The image with ID 'X' in the List is the SAME image with ID 'X' in the Detail. Gently compare their positions and sizes.
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavHost(navController: NavHostController) {
    SharedTransitionLayout {
        // Using a navigation graph (Routes.Graph) as the startDestination promotes
        // logical encapsulation and modularity. This hierarchical approach separates
        // sub-flow definitions from the main NavHost, enhancing scalability and
        // simplifying the management of complex navigation structures.
        NavHost(
            navController = navController,
            startDestination = Routes.Graph
        ) {
            navigation<Routes.Graph>(
                startDestination = Routes.Home,
            ) {
                composable<Routes.Home> { backStackEntry ->
                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry<Routes.Graph>()
                    }
                    // Scoping the ViewModel to the NavBackStackEntry using hiltViewModel() ensures
                    // proper lifecycle management for each destination. This approach enables
                    // seamless injection of navigation arguments into the ViewModel via
                    // SavedStateHandle, promoting modularity and separation of concerns.
                    val viewModel: BooksViewModel = hiltViewModel(parentEntry)
                    HomeBookListScreen(
                        navcontroller = navController,
                        viewModel = viewModel,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable
                    )
                }

                composable<Routes.BookDetail> { backStackEntry ->
                    //As expalined above about the Type-safe here it's shown the
                    // extraction of navigation arguments using the toRoute extension.
                    // This approach ensures data integrity at compile-time by eliminating manual
                    // Bundle parsing and the reliance on hardcoded string keys.
                    val args = backStackEntry.toRoute<Routes.BookDetail>()
                    val bookId = args.id

                    val parentEntry = remember(backStackEntry) {
                        navController.getBackStackEntry<Routes.Graph>()
                    }
                    val viewModel: BooksViewModel = hiltViewModel(parentEntry)

                    BookDetailScreen(
                        navController = navController,
                        viewModel = viewModel,
                        id = bookId,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable
                    )
                }
            }
        }
    }
}