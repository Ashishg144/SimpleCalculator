# SimpleCalculator

A simple native Android calculator built with Kotlin and Android Views (programmatic UI).

## Features
- Addition, subtraction, multiplication and division
- Decimal and negative number input
- Empty-input validation
- Division-by-zero protection
- Clear button

## Build an APK with GitHub Actions
1. Push this project to the `main` branch of a GitHub repository.
2. Open the repository's **Actions** tab.
3. Select **Build Android APK**.
4. Choose **Run workflow** if it has not started automatically.
5. Open the completed workflow run.
6. Under **Artifacts**, download `SimpleCalculator-debug-apk`.
7. Extract the downloaded ZIP to get `app-debug.apk`.

The workflow uses JDK 17, Gradle 8.9, Android SDK 35 and Android Gradle Plugin 8.7.3.

## Package
`com.ashish.calculator`
