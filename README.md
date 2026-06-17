# Ledgerly Android — Personal Expense Tracker with Firebase Sync

![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat-square&logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-2026.02-4285F4?style=flat-square&logo=jetpackcompose)
![Firebase](https://img.shields.io/badge/Firebase-Auth_%2B_Firestore-FFCA28?style=flat-square&logo=firebase)
![Hilt](https://img.shields.io/badge/Hilt-2.55-34A853?style=flat-square&logo=dagger)

A native Android app built entirely with Jetpack Compose for tracking personal expenses. Each user signs in with Firebase Auth and their expenses are synced in real time to Firestore — accessible from any device, with no backend of my own to maintain.

---

## Demo

📱 [Download APK for Android](https://github.com/AdrianMalmierca/LedgerlyAndroid/releases/latest)

> Enable **Install unknown apps** in Settings → Apps → Special access before installing.

---

## Screenshots
### Login screen
Email/password authentication backed by Firebase Auth.

<img src="assets/login.png" alt="Login" width="300"/>

### SignUp screen
Email and double password authentication backed by Firebase Auth.

<img src="assets/signup.png" alt="Login" width="300"/>

### Expense list screen
Search, filter by category, swipe to delete, and add new expenses from the floating action button.

<img src="assets/list.png" alt="Expense list" width="300"/>

### Expense detail screen
Full detail view of a single expense with date, category, and amount.

<img src="assets/detail.png" alt="Detail" width="300"/>

### Add screen
Screen to add a category putting the expense, the amount and the category.

<img src="assets/add.png" alt="Expense list" width="300"/>

### Chart screen
Visual breakdown of spending by category, drawn with a custom Canvas bar chart — no charting library needed.

<img src="assets/chart.png" alt="Chart" width="300"/>

### Settings screen
Dark mode toggle, daily reminder notification with configurable time, CSV export, and account deletion.

<img src="assets/settings.png" alt="Settings" width="300"/>

---

## Problem Statement
Most personal finance apps either lock expense data to a single device or require a custom backend just to sync across phones. Ledgerly solves this with Firebase as a Backend-as-a-Service: no server to deploy, no API to maintain, and the user's expenses are available the moment they log in from a new device.

Ledgerly Android is the second native client of the Ledgerly project — built after the iOS/SwiftUI version — adapting the same product to Kotlin, Jetpack Compose, and Material 3, while swapping the API-based sync model used on iOS for a fully Firebase-backed one.

---

## Features
### Authentication
- Sign up and sign in with email and password via Firebase Auth
- Re-authentication required before deleting an account, to prevent accidental data loss
- Session persisted automatically across app restarts

### Expense list
- Real-time list of expenses synced from Firestore via a `Flow`-based listener
- Full-text search by title
- Filter chips by category (Food, Transport, Bills, Other)
- Swipe-to-delete on any expense
- Floating action button opens an `AlertDialog` to add a new expense

### Expense detail
- Full-screen breakdown of a single expense: title, amount, category, and formatted date

### Chart
- Total spent and per-category breakdown
- Custom bar chart drawn with Compose `Canvas` — added after dropping a third-party charting library that forced `minSdk 26`
- An `AndroidView`-wrapped `TextView` demonstrates classic View interoperability inside Compose

### Settings
- Dark mode toggle, persisted with Preferences DataStore and applied instantly via `MaterialTheme`
- Daily reminder notification at a user-configurable hour, scheduled with WorkManager
- A one-off "on launch" reminder fires a few seconds after opening the app, mirroring the iOS launch notification
- CSV export using `ActivityResultContracts.CreateDocument` — the user picks where to save the file
- Account deletion: re-authenticates, deletes all Firestore documents for the user, then deletes the Firebase Auth account

---

## Tech Stack

| Layer           | Technology                   | Reason                                                                               |
| --------------- | ---------------------------- | ------------------------------------------------------------------------------------ |
| Language        | Kotlin                       | 100% Kotlin, no Java                                                                 |
| UI              | Jetpack Compose + Material 3 | Declarative UI, reactive by default, current Google standard                         |
| Architecture    | MVVM + Clean Architecture    | Domain/Data/Presentation layers, testable in isolation                               |
| DI              | Hilt                         | Official DI framework, native `@HiltViewModel` support, compile-time codegen via KSP |
| Auth            | Firebase Authentication      | Email/password auth with no custom backend                                           |
| Database        | Firebase Firestore           | Real-time sync via `addSnapshotListener` mapped to Kotlin `Flow`                     |
| Local prefs     | Preferences DataStore        | Coroutine/Flow-native, replaces SharedPreferences                                    |
| Background work | WorkManager                  | Respects Doze/battery restrictions, survives app kill                                |
| Navigation      | Navigation Compose           | Type-safe `NavHost` graph between auth, list, detail, and settings                   |
| Build           | Gradle 8.11 + AGP 8.10 + KSP | Stable combination after AGP 9's Hilt/BaseExtension incompatibility                  |

---

## Project Structure

```
LedgerlyAndroid/
├── app/
│   ├── build.gradle.kts              # Build types (debug/release) with isolated BuildConfig fields
│   └── google-services.json          # Firebase project config
│
└── app/src/main/
    ├── java/adrian/malmierca/ledgerlyandroid/
    │   ├── LedgerlyApp.kt             # @HiltAndroidApp entry point, notification channel setup
    │   ├── MainActivity.kt            # Runtime notification permission, dark mode theme wiring
    │   │
    │   ├── domain/
    │   │   ├── model/                 # Expense, Category
    │   │   └── repository/            # AuthRepository, ExpenseRepository interfaces
    │   │
    │   ├── data/
    │   │   ├── repository/            # AuthRepositoryImpl, ExpenseRepositoryImpl (Firebase)
    │   │   ├── preferences/           # UserPreferences (DataStore)
    │   │   └── notifications/         # NotificationService, ReminderWorker (WorkManager)
    │   │
    │   ├── presentation/
    │   │   ├── viewmodel/             # AuthViewModel, ExpenseViewModel, SettingsViewModel
    │   │   └── ui/
    │   │       ├── auth/              # LoginScreen, SignUpScreen
    │   │       ├── main/              # MainScreen (bottom nav: list + chart)
    │   │       ├── expenses/          # ExpenseListScreen, ExpenseDetailScreen, ExpenseChartScreen, AddExpenseDialog
    │   │       ├── settings/          # SettingsScreen
    │   │       ├── components/        # ExpenseItem, CategoryChip, CategoryFilterRow, LedgerlyModifiers
    │   │       └── navigation/        # NavGraph (NavHost)
    │   │
    │   └── di/
    │       └── AppModule.kt           # Hilt providers — Firebase, DataStore, NotificationService
    │
    └── res/
        ├── values/ values-es/ values-fr/  # strings.xml localized in English, Spanish, French
        ├── values/dimens.xml          # Centralized spacing, corner radius, icon sizes
        └── xml/locales_config.xml     # Per-app language switching (Android 13+)
```

---

## Data Source
All expense data is stored in **Firebase Firestore**, scoped per authenticated user.

**Collection structure:**

```
users/
└── {userId}/
    └── expenses/
        └── {expenseId}/
            ├── title: string
            ├── amount: number
            ├── date: timestamp
            ├── category: string
            └── userId: string
```

**Security rules** restrict every read/write to the owning user:

```
match /users/{userId}/expenses/{expenseId} {
  allow read, write: if request.auth != null && request.auth.uid == userId;
}
```

Firestore was chosen over a local-only solution (Room) specifically because expense data needs to follow the user across devices, and over Firebase Realtime Database because Firestore's query model and document structure scale better as the schema grows.

---

## Running Locally

```bash
#Clone the repository
git clone https://github.com/AdrianMalmierca/LedgerlyAndroid.git
cd LedgerlyAndroid

#Add your own Firebase project config
#Place google-services.json in app/

#Open in Android Studio and let Gradle sync
```

> You need your own Firebase project with **Authentication (Email/Password)** and **Firestore** enabled, plus the debug keystore's SHA-1 registered in the Firebase console — otherwise sign-up/sign-in will fail with a reCAPTCHA `CONFIGURATION_NOT_FOUND` error.

### Building the APK

```bash
# From the project root, with JAVA_HOME pointed at Android Studio's bundled JBR
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew assembleDebug
```

Or from Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**. The output APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Architecture Decisions
### Firebase over Room
Room would be the right call for a strictly offline app. Ledgerly is meant to be used across devices, so Firestore's real-time sync and built-in offline cache were chosen over a local-only database.

### Canvas Bar Chart Instead of a Charting Library
`co.yml:ycharts` was added first but forced `minSdk 26`. It was removed in favor of a hand-built bar chart using Compose `Canvas`, which has zero extra dependencies and full control over styling.

### Delete-Then-Clean-Up Order for Account Deletion
`FirebaseUser.delete()` requires a recent sign-in. The original implementation re-authenticated, then deleted Firestore documents, then deleted the Auth account — and intermittently failed with "no user logged in" because Firestore calls between `reauthenticate()` and `delete()` invalidated the session token. The fix was re-authenticating and calling `delete()` immediately afterward, with no operations in between, then cleaning up Firestore documents using the previously captured `userId`.

### Single FAB Owned by the Tab Container
Nesting a screen-level `Scaffold` (with its own FAB) inside a `MainScreen` `Scaffold` (with a bottom `NavigationBar`) caused the floating action button to render behind the navigation bar. The FAB was moved up to `MainScreen`'s `Scaffold` and the dialog state is passed down to `ExpenseListScreen` as parameters instead of being owned locally.

---

## Future Improvements
### Short Term
- Edit existing expenses instead of only create/delete
- Spending limits per category with threshold alerts

### Medium Term
- Receipt photo attachments stored in Firebase Storage
- Monthly trend line chart alongside the category bar chart

### Long Term
- Multi-currency support with live exchange rate conversion
- Home screen widget showing the current month's total
- Unit and integration tests against the repository layer

---

## What I Learned Building This
### AGP 9 and Hilt Don't Mix Yet
Android Gradle Plugin 9.x removes `BaseExtension` and folds Kotlin support directly into AGP, which breaks Hilt's Gradle plugin and makes `kapt` incompatible. Diagnosing this meant stepping back from the newest tooling to the AGP 8.10 / Gradle 8.11 / KSP combination that the whole ecosystem (Hilt included) currently supports.

### Firebase Token Lifetimes Are Stricter Than They Look
Account deletion taught me that a successful re-authentication doesn't keep the session valid indefinitely through arbitrary intermediate network calls — the order of operations around `reauthenticate()` and `delete()` matters more than it appears to from the Firebase docs alone.

### Compose's Scaffold Doesn't Nest Cleanly
Two `Scaffold`s stacked inside each other silently break floating elements like FABs. The fix reinforced a broader lesson: shared chrome (bottom nav, FAB, top bar) belongs to the screen that owns the navigation, not to every child screen individually.

### dimensionResource Needs a Composable Context
Trying to call `dimensionResource` inside a `Canvas` draw scope or an `ActivityResultContracts` callback fails because neither is `@Composable`. The values have to be read into local variables in composable scope first, then captured by the non-composable lambda.

---

## License

MIT — free to use, modify, and deploy.

---

## Author

**Adrián Martín Malmierca**
Computer Engineer & Mobile Applications Master's Student
[GitHub](https://github.com/AdrianMalmierca) · [LinkedIn](https://www.linkedin.com/in/adri%C3%A1n-mart%C3%ADn-malmierca-4aa6b0293/)

_Built as the Android counterpart to the Ledgerly iOS app._