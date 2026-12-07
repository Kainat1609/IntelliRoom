# IntelliRoom – Authentication Module (Android, Java, Firebase)

## 1. Run it (one-time setup, ~10 minutes)
1. Firebase Console -> create project **IntelliRoom** (or use your existing one).
2. **Add app -> Android**. Package name: `com.intelliroom.app`. Download **google-services.json**
   and put it in `app/` (next to `app/build.gradle`). The build fails without it.
3. Firebase Console -> **Authentication -> Sign-in method -> Email/Password -> Enable**.
4. Firebase Console -> **Firestore Database -> Create database** (production mode).
5. Firestore -> **Rules** tab -> paste the contents of `firestore.rules` -> **Publish**.
6. Open the folder in **Android Studio** (Giraffe or newer, JDK 17). Let Gradle sync, press Run.
7. Register a user, then check Firebase Console -> Authentication -> Users and Firestore -> `users`.

## 2. Folder structure (add new screens the same way)
```
IntelliRoom/
├── firestore.rules            <- database security
├── backend/server.js          <- OPTIONAL: verifies JWT on a server (Firebase Admin SDK)
└── app/src/main/
    ├── AndroidManifest.xml
    ├── java/com/intelliroom/app/
    │   ├── IntelliRoomApp.java        (offline cache setup)
    │   ├── data/    AuthRepository, UserRepository   (all Firebase calls)
    │   ├── model/   UserProfile
    │   ├── utils/   Validator, AuthErrors, NetworkMonitor, SessionPrefs, UiUtils
    │   └── ui/
    │       ├── base/  BaseActivity, ProtectedActivity
    │       ├── auth/  Splash, Login, Register, ForgotPassword
    │       └── main/  DashboardActivity   (placeholder for your next pages)
    └── res/ layout/, values/ (colors, strings, themes), values-sw600dp/ (tablet), drawable/
```
**New logged-in screen** = new Activity that `extends ProtectedActivity` (add it to the manifest).
**New public screen** = `extends BaseActivity`.

## 3. Requirement mapping
Your list was given in two numberings, so both are mapped.

| Detailed list | Where implemented |
|---|---|
| FR-01 register with first name, last name, email, password | `RegisterActivity` -> `AuthRepository.register` |
| FR-02 reject empty fields | `Validator` (every method checks empty) |
| FR-03 names letters only | `Validator.name` (first name and last name) |
| FR-04 email needs @ and dotted domain | `Validator.email` |
| FR-05 reject duplicate email | `AuthErrors.register` (FirebaseAuthUserCollisionException) |
| FR-06 min 8 chars | `Validator.password` |
| FR-07 uppercase | `Validator.password` |
| FR-08 lowercase | `Validator.password` |
| FR-09 special character | `Validator.password` |
| FR-10 login + "Invalid email or password" | `LoginActivity`, `AuthErrors.login` |
| FR-11 hashed passwords only | Firebase Auth stores them hashed; Firestore never receives a password |
| FR-12 JWT after login, protected features need valid JWT | `AuthRepository.login` (ID token), `ProtectedActivity`, `backend/server.js` |

| SRS list | Where implemented |
|---|---|
| FR-01 register | `RegisterActivity` |
| FR-02 required fields | `Validator` |
| FR-03 format validation | `Validator.name / email / password` |
| FR-04 login | `LoginActivity` |
| FR-05 verify password | Firebase Auth (`signInWithEmailAndPassword`) |
| FR-06 issue JWT | `AuthRepository.login` -> `getIdToken(true)` |
| FR-07 access only with valid JWT | `ProtectedActivity` (app) + `verifyIdToken` (server) |
| FR-08 deny when missing/invalid | `ProtectedActivity` redirects to Login; server returns 401 |

## 4. Test checklist
Register: valid / empty fields / digits in names / bad email / existing email / short password /
no uppercase / no lowercase / no special char / mismatched passwords.
Login: correct / wrong password / unregistered email (both show "Invalid email or password").
Protected: log out, press Back -> cannot return to Dashboard. Server: call `/api/profile` with no token and a fake token -> 401.
Offline: log in, switch on airplane mode -> orange banner, Dashboard still opens and shows cached name;
turn internet back -> banner disappears, text says "synced with cloud".
Screens: small phone, large phone, tablet emulator, portrait + landscape.

## 5. Publish on Play Store (so real users appear in YOUR Firebase)
1. Create a keystore: `keytool -genkey -v -keystore intelliroom.jks -alias intelliroom -keyalg RSA -keysize 2048 -validity 10000`
   (keep it safe, never commit it).
2. Create `keystore.properties` in the project root:
   ```
   storeFile=intelliroom.jks
   storePassword=...
   keyAlias=intelliroom
   keyPassword=...
   ```
3. Build -> Generate Signed App Bundle (.aab) -> release.
4. Firebase Console -> Project settings -> your Android app -> add **SHA-1 and SHA-256** of the release key
   and of the **Play App Signing key** (Play Console -> Setup -> App integrity). Download the new google-services.json if asked.
5. Install the release build on a real phone and test register/login before uploading.
6. Because the app uses your google-services.json, every user who installs it registers into your project.
7. Recommended: Firebase Console -> App Check -> register the app with Play Integrity; enforce after testing.
8. Play Console requires the current target API level and a privacy policy (you collect names and emails).
   If Play asks for a newer `targetSdk`, raise `compileSdk`/`targetSdk` in `app/build.gradle`.

## 6. Notes
- This is a native **Android** app. It does **not** run on iPhone. iOS needs a separate app (Swift or Flutter) using the same Firebase project.
- UI follows the approved screenshots. Colors: `values/colors.xml`. Background illustration: `drawable/bg_illustration.xml`; its opacity is the single line `android:alpha` in `layout/layout_background.xml` (raise/lower it there). Logo: `drawable/ic_logo.xml`.
- Never put the Firebase Admin service-account key in the app; it belongs only on a server (`backend/`).
