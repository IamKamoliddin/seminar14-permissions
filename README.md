# Permissions Lab

Beginner-friendly Kotlin and Jetpack Compose project for Seminar 14. The assignment handout has two deliverables: 19 theory questions and six practical tasks. This repository includes the practical app and space for the written answers.

## Open and run

Open this folder in Android Studio and wait for Gradle sync. The package name is `uz.ttpu.permissionslab`. Run on an emulator or Android device. The project uses the Activity Result API for runtime requests and the lifecycle resume event to refresh permissions after returning from Settings.

## Practical tasks

1. **Kotlin denial model:** `PermissionModel.kt` models initial state, one denial, two denials, and the request that no longer shows a dialog. Its `main()` prints all three values at each step.
2. **Normal permissions:** the manifest declares `INTERNET` and `ACCESS_NETWORK_STATE`; the home screen reads the network state. Normal permissions are granted at install, so Android does not show a runtime dialog.
3. **Camera:** shows granted, rationale, request, and Settings states. After the system stops showing rationale following a denial, it offers Settings. Returning from Settings refreshes the grant.
4. **Overlay:** the switch opens the app's overlay Settings page and refreshes its value on resume.
5. **Location:** requests precise and approximate location together and shows `precise`, `approximate`, or `none`. It checks again on resume so a temporary grant does not stay displayed after it is revoked.
6. **Notifications:** requests `POST_NOTIFICATIONS` only on API 33 and above; when granted, a button sends a test notification.

## Checks to do in Android Studio

- Toggle airplane mode and use **Refresh** to see Online/Offline.
- On API 30 or newer, deny camera twice, try again, and confirm **Open Settings** appears. Grant it in Settings and return.
- Enable and disable overlay access in Settings and confirm the switch refreshes on return.
- On API 30 or newer, choose **Only this time** for location, leave the app, and return. The location label should update to `none` after Android revokes the grant.
- Compare notification behavior on API 32 and API 34. API 32 skips the runtime prompt; API 34 requests it.

Tested API levels: fill in after running the checks above. Screenshots: save the required camera states, Settings, overlay, and one-time location screenshots in `screenshots/` after testing on an emulator.

## Theory answers

Add the 19 answers from Part A here in your own words, using the lecture slides. The theory prompts are in `Seminar-14-Permissions.docx`.
