# SunLango Privacy Policy

**Effective Date:** December 30, 2026  
**Application:** SunLango  
**Developer:** Mahedi Hasan Rafsun  
**Organization:** CodeSun  
**Official Website:** https://codesunorg.vercel.app

SunLango is built with a local-first privacy approach. This document explains accurately how data is handled when you use SunLango.

---

## 1. No Account Registration

SunLango does not require account registration, sign-in, passwords, or personal user profiles. You can use the application immediately after completing first-launch setup.

## 2. Local Translation History & Preferences

- **Translation History & Favorites:** Stored locally on your device in an Android Room SQLite database.
- **Preferences & Onboarding Status:** Stored locally on your device using Android Jetpack DataStore.
- **No Cloud History Sync:** SunLango does not intentionally collect or upload your translation history to CodeSun servers.
- **No Content Logging:** SunLango does not log translation text or user input in application logs.

## 3. Offline Translation (Google ML Kit)

- After you explicitly download a language pack in **Languages** or during onboarding, offline translation and offline language identification execute on-device using **Google ML Kit**.
- Nothing is downloaded automatically without your explicit action.
- Downloading models requires an internet connection and fetches model files from Google's ML Kit infrastructure.
- Deleting an offline model removes the model files through ML Kit's API without deleting your local translation history or favorites.

## 4. Online Translation Disclosure

When using **Online** mode (or **Automatic** mode when an internet connection is available), text submitted for translation is transmitted over HTTPS to Google's translation services using a **Googletrans-compatible unofficial HTTP interface** (`translate.googleapis.com`).

Because online requests leave your device and communicate with an external third-party service, SunLango cannot guarantee how third-party services handle, store, or process submitted text. For sensitive text, switch to **Offline** mode using downloaded ML Kit language models.

## 5. User Controls & Deletion

You remain in full control of your local data inside SunLango:

- Turn off **Auto-save translation history** in *Settings → Translation Settings*.
- Delete individual history entries or bulk-delete multiple selected entries in *History*.
- Clear non-favorite history or clear all history with confirmation in *History* or *Settings → History & Storage*.
- Clear temporary application cache and reset application preferences anytime.
- Download, refresh, or delete offline ML Kit language models individually in *Languages*.

## 6. Third-Party SDKs & Libraries

- **Google ML Kit Translation & Language Identification:** On-device translation, language detection, and model management.
- **AndroidX Jetpack Compose, Navigation, Room & DataStore:** User interface, navigation, local SQLite database, and preferences storage.
- **OkHttp:** HTTPS networking for online translations.
- **Android System TextToSpeech & RecognizerIntent:** On-demand speech synthesis and optional voice input delegated to the device's system recognizer.
- **Bundled Google Fonts (Poppins, Kalam, Caveat, Plus Jakarta Sans):** Bundled locally as static `.ttf` resources inside the APK; no runtime font downloads occur.

## 7. Android Permissions

SunLango follows strict least-privilege permissions:

- `android.permission.INTERNET`: Required for online translation and downloading requested ML Kit offline language models.
- `android.permission.ACCESS_NETWORK_STATE`: Used in Automatic mode to check connectivity and select between online and offline engines.
- No broad storage (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`), contacts, location, or camera permissions are requested. Voice input delegates to the system speech recognizer via `RecognizerIntent`.

## 8. Contact & Policy Updates

SunLango is developed by **Mahedi Hasan Rafsun** at **CodeSun** (*"Excellence in Every Line."*).

For updates, project information, and policy changes alongside new releases, visit:  
**https://codesunorg.vercel.app**

*Crafted with precision by CodeSun.*
