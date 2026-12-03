````markdown
# Student Records

Team motto: Live your life to the fullest

An Android app to Create, Read, Update and Delete student records (name, course, year level).
Records are stored in a Room database, so they survive closing the app. Screens are written in
Jetpack Compose and share one `StudentViewModel`.

## Setup
1. Clone the repository at GitHub acount.
2. In Android Studio, choose **File > Open** and select the `StudentRecords` folder.
3. Let Gradle sync finish, then press Run on an emulator or device.

Versions used: AGP 8.13.2, Gradle 8.13, Kotlin 2.3.0, KSP 2.3.14, Room 2.8.5, Compose BOM 2025.06.00.
If Android Studio offers to upgrade AGP or Gradle, accepting is fine.

## Who owns what
| File | Owner |
|---|---|
| README, Gradle files, MainActivity, StudentViewModel, data/* | Bautista, Lawrence Jr. C. |
| util/Validation.kt, ui/AddStudentScreen.kt | Bandong, Josiah S. |
| ui/StudentListScreen.kt | Baniago, Angel B. |
| ui/EditStudentScreen.kt | Batacan, Elaime Grace S. |
| ui/DeleteConfirmDialog.kt, ui/theme/*, strings.xml | Beato, Jerome Ivan P. |

## Team rules
- Pull before you start, commit only your own files.
- Do not rename functions or change parameters; screens talk through the function contract only.
- Only Member 1 edits `MainActivity.kt`.
- Do not write `import ...Screen.*` (it shadows Kotlin's `List`).

## Known limitations
- Rotating the device returns to the list screen (screen state is not saved).
- Searching for `%` or `_` acts as a wildcard.
````

If your team doesn't use Git yet, tell me and I'll reword step 1 for however you share the project.