# QuizApp

An Android MCQ quiz app built with Jetpack Compose, following Clean Architecture and MVVM.

## Features

- **Interactive Quiz** — Answer multiple-choice questions with instant correct/incorrect feedback
- **Swipe to Skip** — Swipe right on the question card to skip
- **Streak Badge** — Cheer at 3/6/9… correct answers in a row
- **Animated Results** — Score ring and counter count up from 0 on the result screen
- **Accessibility** — `contentDescription` on all interactive elements, 48dp minimum touch targets
- **Material 3** — Consistent theming with `MaterialTheme.colorScheme`

## Architecture

```
com.example.quizapp
├── data/
│   ├── di/                  # Hilt modules (incl. NetworkModule)
│   ├── remote/              # Retrofit API service
│   └── QuizRepositoryImpl.kt
├── domain/
│   ├── model/               # Question data class
│   └── repository/          # QuizRepository interface
├── navigation/
│   └── Navigation.kt        # NavHost with 3 routes
├── ui/
│   ├── QuizScreen.kt        # Main quiz UI (question card, options, streak badge)
│   ├── ResultScreen.kt      # Score ring, stat cards, restart
│   ├── LoadingScreen.kt     # Splash / loading spinner
│   ├── QuizViewModel.kt     # All quiz state and logic
│   └── QuizUIState.kt       # Single state holder
├── MainActivity.kt
└── QuizApplication.kt
```

- **Domain layer**: `Question` model, `QuizRepository` interface
- **Data layer**: `QuizRepositoryImpl` fetches questions via Retrofit + `QuizApiService`, serialized with `kotlinx.serialization`
- **UI layer**: Compose screens + `QuizViewModel` (MVVM)
- **DI**: Hilt (`@HiltViewModel`, `@Module`, `@Provides`)

## Tech Stack

| Library | Purpose |
|---|---|
| Jetpack Compose (Material 3) | UI toolkit |
| Navigation Compose | Screen routing |
| Hilt | Dependency injection |
| kotlinx.serialization | JSON parsing |
| Retrofit + OkHttp | Network requests |
| Coroutines & StateFlow | Async logic & state |
| Animatable / animateXAsState | Transitions & micro-interactions |

## Build

```bash
./gradlew assembleDebug
```

APK at `app/build/outputs/apk/debug/app-debug.apk`.

## Screens

1. **Loading** — Brief splash with a circular spinner
2. **Quiz** — Question card with 4 options, progress bar, skip button, swipe-to-skip
3. **Results** — Animated score ring, correct/skipped/streak stats, restart button

## Notes

- Questions are fetched from a remote GitHub Gist via Retrofit
- Minimum SDK: 24
