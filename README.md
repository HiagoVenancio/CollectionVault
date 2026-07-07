# CollectionVault

![Android CI](https://github.com/HiagoVenancio/CollectionVault/actions/workflows/android-ci.yml/badge.svg?branch=master)

CollectionVault is an Android portfolio app built to demonstrate modern native Android development practices with Kotlin, Jetpack Compose, MVVM, Clean Architecture principles, local persistence, automated tests and CI with GitHub Actions.

## About the project

CollectionVault is a personal collection management app. It allows users to register, list, search, filter, sort, edit and delete collectible items.

The project is being developed as a portfolio app with a focus on clean architecture, testability and professional Android development workflow.

## Current features

- List collectible items
- Add new item
- View item details
- Edit item
- Delete item with confirmation dialog
- Persist data locally with Room
- Search by name, category or description
- Filter items by category
- Sort items by newest, oldest, name and category
- Reusable form component for add/edit screens
- Unit tests for validation, list processing, use cases and ViewModel
- GitHub Actions CI pipeline
- Debug APK generated as a GitHub Actions artifact

## Tech stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- Clean Architecture principles
- Hilt
- Room
- Kotlin Coroutines
- Flow, StateFlow and SharedFlow
- Navigation Compose
- JUnit 4
- kotlinx-coroutines-test
- GitHub Actions(branch ruleset)

## Architecture overview

The project follows a layered architecture:

```text
UI / Compose Screen
↓
ViewModel
↓
UseCase
↓
Repository interface
↓
Repository implementation
↓
Room DAO / Database
```

## Testing Strategy

CollectionVault uses different types of tests depending on the layer being validated.

### Local unit tests

Local unit tests run on the JVM and do not require an emulator or physical device.

They are used to validate:

- domain validation rules
- use cases
- list filtering and sorting logic
- ViewModel state handling
- Flow, StateFlow and debounce behavior

Run local unit tests with:

```bash
./gradlew testDebugUnitTest