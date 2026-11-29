# Star Keyboard — Material You English Keyboard

A real Android system keyboard (`InputMethodService`) built with Jetpack Compose and Material You dynamic colors, featuring an English QWERTY layout and a fixed top number row.

## Simple Structure

- **Single Kotlin file**: All app, keyboard service, and Compose UI code is in `app/src/main/java/com/example/MainActivity.kt`.
- **Automated GitHub APK Build**: Includes `.github/workflows/build-apk.yml`.

## How to Build the APK on GitHub

1. Upload this project folder to a GitHub repository (keep hidden folders like `.github`).
2. Open the **Actions** tab on your GitHub repository.
3. Select **Build Android APK** (or click **Run workflow**).
4. Once completed, download **StarKeyboard-Debug-APK** under **Artifacts** and unzip to install the `.apk` on your phone.
