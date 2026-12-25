# Loan App (Jetpack Compose)

[![Android CI](https://github.com/fannyrocks07/loan-app-compose/actions/workflows/android.yml/badge.svg)](https://github.com/fannyrocks07/loan-app-compose/actions/workflows/android.yml)

Android demo of a personal loan app: identity onboarding, loan simulator, amortization schedule and payments. Built with Kotlin and Jetpack Compose. The interface is in Spanish.

> This is a demo. There is no backend, every response is simulated, and all personal data is made up. The camera is never opened and no real money or documents are involved.

![Face check, home, loan simulator and amortization schedule screens](docs/screenshots.png)

## Features

- **Onboarding in five steps:** phone number, SMS code, ID capture, face check and personal data
- **Loan simulator:** amount and term with a live monthly payment
- **Loan detail:** full amortization schedule and progress
- **Payments:** pay the next installment and see the history
- **Profile:** verified data and sign out

The SMS code for the demo is `123456`.

## Tech stack

- Kotlin and Coroutines
- Jetpack Compose and Material 3
- Navigation Compose
- MVVM with `StateFlow` and a repository layer
- JUnit 4
- GitHub Actions

## Project structure

```
app/src/main/java/com/example/loanapp/
├── data/
│   ├── model/         Loan, amortization logic, personal data
│   └── repository/    Simulated data source
├── viewmodel/         Loan and onboarding state
└── ui/
    ├── components/    Reusable composables
    ├── navigation/    Nav graph and bottom bar
    ├── screens/       One package per feature
    └── theme/         Colors and typography
```

## Tests

The loan calculations are plain Kotlin, so they are tested without a device:

```bash
./gradlew testDebugUnitTest
```

The suite covers monthly payments, zero interest, invalid terms, partial payments and the amortization schedule.

Two of the tests are regressions for bugs found while reviewing the app:

- **Rounding error in paid installments.** Subtracting `Double` values one payment at a time left a paid installment marked as pending, so a loan could never be fully paid off. The test checks every payment across 400 combinations of amount and term.
- **Different due dates.** Home and Payments calculated the next due date separately. Both now use the same source.

## Run it

1. Clone the repository and open it in Android Studio.
2. Let Gradle sync.
3. Run the `app` configuration on a device or emulator with Android 8.0 (API 26) or later.

## Known limitations

- The app handles one active loan, so a newly approved loan does not appear on Home yet.
- State is kept in memory and is lost when the app closes.

## Roadmap

- [ ] Support several active loans
- [ ] ViewModel tests with `kotlinx-coroutines-test`
- [ ] Compose UI tests for the onboarding flow
- [ ] Dependency injection with Hilt
- [ ] Local persistence with Room

## Fonts

Manrope and Space Grotesk are used under the SIL Open Font License. See [`licenses/`](licenses).
