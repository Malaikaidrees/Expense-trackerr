# Expense Tracker (Android)

A simple Android app to record daily expenses, built as a Mini App assignment.
Written in **Kotlin** with **Jetpack Compose**, **Room (SQLite)** and **Navigation Compose**.

## What the app does
- Add, edit, delete and list expenses (full CRUD)
- Each expense has a title, amount, category, date and optional note
- Data is saved in a local Room/SQLite database, so it is still there after closing the app
- Input validation: empty title, empty / non-numeric / zero / too-large amount show error messages
- Delete asks for confirmation first
- **Bonus:** search by title, filter by category, automatic dark mode

## Screens
1. **Home** – list, search, category filter chips, total, edit/delete
2. **Add / Edit** – form with validation, category dropdown, date picker
3. **Summary** – total spending and per-category breakdown

## Screenshots
| Home | Add / Edit | Summary |
|------|-----------|---------|
| ![home](screenshots/home.png) | ![add](screenshots/add.png) | ![summary](screenshots/summary.png) |

## How to run
1. Install [Android Studio](https://developer.android.com/studio) (Koala or newer)
2. Clone: `git clone <YOUR_REPO_URL>` and open the folder in Android Studio
3. Wait for Gradle sync to finish
4. Press **Run ▶** on an emulator or a USB-connected phone (Android 7.0+)

To build the APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
(output: `app/build/outputs/apk/debug/app-debug.apk`)

## Project structure
```
app/src/main/java/com/student/expensetracker/
├── MainActivity.kt          # entry point + navigation between 3 screens
├── data/
│   ├── Expense.kt           # table definition (Entity) + category list
│   ├── ExpenseDao.kt        # insert / update / delete / query
│   └── AppDatabase.kt       # Room database
└── ui/
    ├── ExpenseViewModel.kt  # state, search/filter logic
    ├── HomeScreen.kt
    ├── AddEditScreen.kt     # form + validation
    ├── SummaryScreen.kt
    └── Theme.kt             # light / dark theme
```

## Author
<Your Name> – <Roll No>
