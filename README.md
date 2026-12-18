# Student Counter (Firebase Cloud Firestore)

**Course:** Mobile Application Development (CS02310) - Assignment 04
**Author:** <Your Name> | <Student ID> | Section <Your Section>

## Objective
An Android app that saves student records in Firebase Cloud Firestore with
sequential document IDs (`Student-01`, `Student-02`, `Student-03`, ...) and
displays all saved records. The sequence continues correctly after the app is
closed and reopened.

## Features
- Input screen (XML) with **Student Name** and **Section** fields
- Validation: nothing is saved if a field is empty, and a clear message is shown
- Sequential document IDs in the format `Student-01`, `Student-02`, ...
- **Persistent counter** stored in Firestore (`counters/studentCounter`)
- Counter increments **only if the write succeeds** (Firestore transaction)
- Success / failure messages; fields are cleared after a successful save
- **View Students** screen listing document ID, name and section
- Friendly messages for an empty collection and for read failures

## Tools / Technologies
Android Studio, Java, XML layouts, Firebase Cloud Firestore, Git & GitHub

## Firestore data model
```
students/                 (collection)
  Student-01              { name, section, number, createdAt }
  Student-02              { ... }
counters/                 (collection)
  studentCounter          { nextNumber: 3 }
```

## How the counter works
Each save runs one Firestore **transaction** that (1) reads `nextNumber` from
`counters/studentCounter` (defaults to 1 if the document does not exist yet),
(2) writes the student to `students/Student-XX`, and (3) sets `nextNumber` to
`nextNumber + 1`. A transaction is atomic: either both writes happen or
neither does, so a failed save never advances the counter. Because the counter
lives in Firestore (not in memory), it survives app restarts.

## Setup steps
1. Clone the repository and open it in Android Studio.
2. Create a Firebase project at https://console.firebase.google.com and enable
   **Cloud Firestore** (start in *test mode* for development only).
3. In Firebase, add an **Android app** whose package name matches this
   project's `applicationId`.
4. Download **`google-services.json`** and place it in the **`app/`** folder:
   `StudentCounter/app/google-services.json`.
   > This file is intentionally **not** committed (it is listed in `.gitignore`).
   > Every project owner must supply their own.
5. Sync Gradle (see `GRADLE_SETUP.md`) and run the app on an emulator/device with internet.

> **Security note:** Firestore *test mode* rules are open to anyone and expire
> after 30 days. They are for development only and must never be used in production.

## Screenshots
| Input screen | Students list | Firebase Console |
|---|---|---|
| ![input](screenshots/input.png) | ![list](screenshots/list.png) | ![console](screenshots/console.png) |

## Test cases
| Test | Action | Expected |
|---|---|---|
| 1 | Save 3 records | Student-01, 02, 03 appear in Firestore |
| 2 | Close/reopen, save another | Student-04 (no reset) |
| 3 | Open View Students | All records shown |
| 4 | Save with empty field(s) | Save blocked + validation message |
