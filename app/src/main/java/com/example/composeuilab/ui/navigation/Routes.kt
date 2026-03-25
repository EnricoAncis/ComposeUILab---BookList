package com.example.composeuilab.ui.navigation

import kotlinx.serialization.Serializable


sealed class Routes {

/*
    The usage of serializable object prevents the many risks of errors:
    1. Type Safety
    The use of @Serializable classes ensures compile-time type validation. The possibility of
    runtime crashes resulting from passing incorrect parameters is eliminated, as the compiler checks
    for consistency between the route definition and its call.

    2. Efficient Refactoring
    Code maintenance is simplified thanks to the IDE's native support. Any parameter changes or
    renamings are automatically propagated throughout the project, avoiding the burden of manually
    searching for hard-coded strings and reducing the risk of regressions.

    3. Automated Deep Link Management
    Deep link integration is delegated to the navigation library, which automatically parses URLs
    into class properties. This approach eliminates the need to implement manual parsing logic or
    manage complex Bundle objects.

    4. Boilerplate Reduction
    A cleaner architecture is achieved by eliminating global constants for parameter keys.
    Data retrieval in the ViewModel is done directly and typed via SavedStateHandle,
    making the code more readable and less prone to logic errors.
*/

    @Serializable
    object Home : Routes()

    @Serializable
    data class BookDetail(val id: String) : Routes() // L'ID è parte della classe

    @Serializable
    object Graph : Routes()
}