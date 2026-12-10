# Pocket Library

Android application for managing a personal book library.
Developed as a qualification project at the University of Latvia.

> **Topic:** *Mobilās lietotnes izstrāde personīgās bibliotēkas pārvaldībai*
> (Development of a Mobile Application for Personal Library Management)

## Features

- **Book catalogue** – add, edit and delete books (title, author, language, number of pages, description, notes, cover). Delete by swiping, with confirmation.
- **Tags** – assign any number of tags to a book.
- **Search, filters and sorting** – search by text and tags, filter by tags and by "has attached file", sort by date added, title or author.
- **Open Library import** – search the Open Library catalogue while adding a book and fill in the form automatically.
- **Covers** – choose a cover from the gallery or take it from Open Library.
- **Reading files** – attach a `.txt` or `.pdf` file to a book and read it inside the app.
  Attached files are stored **only on the device** and are not synchronised between devices.
- **Accounts** – registration and sign-in with e-mail and password (Firebase Authentication).
- **Offline-first storage and cloud synchronisation** – books are always stored locally (Room) and synchronised with the cloud (Cloud Firestore) for the signed-in user.

## Planned

- Reading status, progress and rating, with statistics in the profile
- Reliable synchronisation (pending changes, retry when online, status indicator)
- Password reset and account deletion
- Choosing which fields to keep when Open Library data differs from the entered data
- Export of the whole library or a single book
- Cover compression before upload

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Architecture | MVVM, Repository pattern, offline-first |
| Local storage | Room (SQLite) |
| Cloud | Firebase Authentication, Cloud Firestore |
| Networking | Retrofit (Open Library API) |
| Images | Coil |
| Build | Gradle (Kotlin DSL), KSP |

Minimum Android version: 9 (API 28).

## Project structure

```
app/src/main/java/com/example/pocketlibrary/
├── data/
│   ├── local/        Room: entities, DAOs, database, migrations
│   ├── remote/       Firestore data source, Open Library API client
│   └── repository/   BookRepository (local storage + synchronisation)
├── navigation/       Screens, navigation graph, bottom bar
└── ui/
    ├── screen/       Compose screens and reusable elements
    └── viewmodel/    ViewModels and filter state
```

## Getting started

1. Clone the repository and open it in Android Studio.
2. Create a Firebase project and register an Android app with the package name `com.example.pocketlibrary`.
3. In the Firebase console enable **Authentication → Email/Password** and create a **Cloud Firestore** database.
   Configure Firestore security rules so that a signed-in user can access only their own data.
4. Download `google-services.json` and place it in the `app/` folder.
   The file is listed in `.gitignore` and is intentionally not part of the repository.
5. Run **File → Sync Project with Gradle Files**, then run the `app` configuration on a device or emulator.

## Database migrations

Every change of the Room schema must bump the database version in `PocketLibraryDatabase`
and add a `Migration` to `data/local/database/Migrations.kt`.
Schema files are exported to `app/schemas/` and are committed to the repository.
