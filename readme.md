# Book Explorer - Android Tech Assessment

A modern Android application demonstrating best practices in Jetpack Compose, 
Clean Architecture, and Reactive Programming.
In this project there are no REST Api to retrieve data, they are store in a json file

## 🛠 Tech Stack & Architecture
- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Architecture:** MVVM with Sealed UI States
- **Dependency Injection:** Hilt
- **Navigation:** Type-Safe Jetpack Navigation (2.8.0+)
- **Concurrency:** Kotlin Coroutines & Flow
- **Image Loading:** Coil
- **Animation:** Shared Element Transitions

## 🚀 Key Features
- **Type-Safe Navigation:** Using `@Serializable` routes for robust screen transitions.
- **Reactive Search:** Live book filtering with state management in the ViewModel.
- **Thread-Safe UI Updates:** Using `StateFlow.update` to handle concurrent state changes.
- **Shared Transitions:** Seamless visual continuity between list and detail views.

## 📦 Data Layer
To ensure a reliable and predictable environment for this assessment:
- **Local Source of Truth:** Data is retrieved from a bundled `JSON` file instead of a live REST API.
- **Repository Pattern:** The architecture is decoupled; switching from the JSON provider to a Retrofit/Ktor implementation would require zero changes to the ViewModel or UI layers.
- **Asset Management:** Efficient parsing of local assets using Kotlin Serialization.
