# Student Records

An Android app to Create, Read, Update and Delete student records (name, course, year level).
Records are stored in a Room database, so they survive closing the app. Screens are written in
Jetpack Compose and share one `StudentViewModel`.

## Setup
1. Unzip the project, then in Android Studio choose **File > Open** and select the `StudentRecords` folder.
2. Let Gradle sync finish (first sync downloads dependencies; accept any SDK download prompts).
3. Press Run on an emulator or device.

Versions used: AGP 8.13.2, Gradle 8.13, Kotlin 2.3.0, KSP 2.3.14, Room 2.8.5, Compose BOM 2025.06.00.
If Android Studio offers to upgrade AGP or Gradle, accepting is fine.

## Who owns what
| File | Owner |
|---|---|
| README, Gradle files, MainActivity, StudentViewModel, data/* | Member 1 |
| util/Validation.kt, ui/AddStudentScreen.kt | Member 2 |
| ui/StudentListScreen.kt | Member 3 |
| ui/EditStudentScreen.kt | Member 4 |
| ui/DeleteConfirmDialog.kt, ui/theme/*, strings.xml | Member 5 |

## Team rules
- Pull before you start, commit only your own files.
- Do not rename functions or change parameters; screens talk through the function contract only.
- Only Member 1 edits `MainActivity.kt`.
- Do not write `import ...Screen.*` (it shadows Kotlin's `List`).

## Known limitations
- Rotating the device returns to the list screen (screen state is not saved).
- Searching for `%` or `_` acts as a wildcard.
