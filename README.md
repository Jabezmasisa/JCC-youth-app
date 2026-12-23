# JCC Youth

**Connect, Belong, Grow Together.**

JCC Youth is a native Android application built with **Kotlin**, **Jetpack Compose**, and **Firebase Firestore** to help youth fellowships stay connected internally, welcome visitors, and manage member and guest records in a cloud **Admin Portal**.

## Features

- **Home Hub**: Personalized welcome screen with live member and visitor counts, quick registration cards, and recent cloud entries.
- **Youth Registration**: Register youth members with required **Full Name**, **Email Address**, and **Phone Number**, plus optional **Age Group** (`18-22`, `23-29`, `30+`, `Leader`), **Ministry Interest** (`Worship`, `Media`, `Hospitality`, `Outreach`, `Fellowship`), and notes.
- **Visitor Check-In**: Welcome guests with required **Full Name**, **Email Address**, and **Phone Number**, a **First-Time Visitor** toggle, **Invited By**, and welcome notes or prayer requests.
- **Admin Portal**: Real-time searchable directory separated into **Youth** and **Visitors** tabs with status filters (`Active` / `Inactive` for youth; `New` / `Contacted` / `Connected` for visitors), one-tap **Call** and **Email** actions, inline editing, and record deletion.
- **Adaptive Layout**: Supports phones, foldables, and tablets with a bottom `NavigationBar` on compact screens and a `NavigationRail` plus side-by-side list-detail view on wide screens.
- **Security & Authentication**: Protected by **Google Sign-In (Jetpack Credential Manager)** and zero-trust **Firestore Security Rules**. Verified administrators can view and manage all records, while regular signed-in members can only access the records they submit.

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material 3
- **Typography**: Plus Jakarta Sans & Inter (bundled locally in `app/src/main/res/font/`)
- **Backend**: Firebase Firestore (named enterprise database) & Firebase Authentication (Google Sign-In)
- **Testing**: Firestore Security Rules test suite (`firestore.test.js`)

## Project Structure

- `app/` — Android application source code, Compose UI screens, theme, fonts, and visual assets
- `firebase-blueprint.json` — Firestore data model blueprint
- `firestore.rules` — Zero-trust Firestore security rules
- `firestore.test.js` — Local security rules unit tests (for Firestore emulator)
- `index.html` & `docs/index.html` — Static overview landing pages for GitHub Pages

## Viewing on GitHub Pages

This repository contains a **native Android app** rather than a browser-based web app. To avoid a 404 error on GitHub Pages and show the JCC Youth overview page:

1. Open your repository on GitHub.
2. Go to **Settings → Pages**.
3. Under **Build and deployment**, select **Deploy from a branch**.
4. Choose branch `main` and folder **`/ (root)`** (or **`/docs`**), then click **Save**.

## Building the Android App

1. Open the project in **Android Studio** (or build via Gradle).
2. Ensure your Firebase configuration files (`app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml`) match your Firebase project and signing certificate SHA-1/SHA-256 fingerprints.
3. Run:
   ```bash
   ./gradlew :app:assembleDebug
   ```
4. For production distribution, build a signed APK or App Bundle and share it via GitHub Releases or Google Play.

## Security Notes

- Never commit passwords, API keys, or keystores into the repository.
- Admin Portal access is controlled through verified Google Sign-In and Firestore security rules—not hardcoded credentials.
- To test Firestore rules locally with the emulator:
  ```bash
  FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
  ```
