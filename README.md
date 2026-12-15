# RentPe

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java%2011-ED8B00?logo=openjdk&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![Build](https://img.shields.io/badge/Gradle-Kotlin%20DSL-02303A?logo=gradle&logoColor=white)

**RentPe** is an Android rental-listing application (`com.example.rentpe`) built with Java, Android XML Views, Firebase (Authentication & Cloud Firestore), and ImgBB image hosting. It connects tenants looking for rooms with landlords who want to post, manage, and share room listings.

---

## Implemented Screens & Navigation

| Screen (`Activity`) | Layout | Purpose |
| :--- | :--- | :--- |
| `MainActivity` *(Launcher)* | `activity_main.xml` | Phone + password login (mapped to `<phone>@rentpe.com` via Firebase Auth), Google Sign-In (`GoogleSignInHelper`), and link to `SignupActivity`. |
| `SignupActivity` | `activity_signup.xml` | Account registration with Full Name, 10-digit Phone Number, Password (min 6 chars), one-tap **Suggest Strong Password** generator, role selection (`Tenant (Kirayedar)` / `Owner (Makan Malik)`), and Google Sign-In. |
| `HomeActivity` | `activity_home.xml` | Main feed loading rooms from Firestore `Rooms` collection, live search filtering by address or description, and navigation to `AddRoomActivity`, `ProfileActivity`, and Logout. |
| `AddRoomActivity` | `activity_add_room.xml` | Gallery image selection, JPEG compression + Base64 upload to ImgBB using `BuildConfig.IMGBB_KEY` (via Volley), and saving room listings to Firestore `Rooms`. |
| `RoomDetailActivity` | `activity_room_detail.xml` | Displays rent, address, facilities/description, and poster email; provides **Call** (`ACTION_DIAL`) and **WhatsApp** contact buttons, plus owner-only **Edit Details** and **Delete Room** actions when `postedBy` matches the signed-in user's email. |
| `EditRoomActivity` | `activity_edit_room.xml` | Allows room owners to update `rent`, `address`, and `description` on an existing Firestore `Rooms` document. |
| `ProfileActivity` | `activity_profile.xml` | Displays the signed-in user's email, lists rooms posted by the current user (`Rooms` filtered by `postedBy`), and links to `SavedRoomsActivity`. |
| `SavedRoomsActivity` | `activity_saved_rooms.xml` | Displays the user's wishlisted rooms queried from Firestore `SavedRooms` (`whereEqualTo("userEmail", ...)`). *(Note: `AndroidManifest.xml` currently declares `.SavedRoomActivity`—verify the manifest entry if launching `SavedRoomsActivity` directly.)* |
| `PhoneAuthActivity` | `activity_phone_auth.xml` | Firebase Phone OTP verification flow (`PhoneAuthProvider.verifyPhoneNumber`, OTP input, and sign-in to `HomeActivity`). *(Implemented activity; not yet linked from login/signup UI.)* |

---

## Features

- **Authentication:**
  - Phone + password sign-up and login backed by Firebase Authentication (`<phone>@rentpe.com`).
  - Google Sign-In across both `MainActivity` and `SignupActivity` via `GoogleSignInHelper` (`ActivityResultLauncher`, `GoogleSignInOptions` with `default_web_client_id`, `GoogleAuthProvider.getCredential`, and detailed `ApiException` / Logcat diagnostics).
  - Strong random password generator in `SignupActivity`.
  - Standalone Phone OTP authentication flow in `PhoneAuthActivity`.
- **Room Marketplace & Search:**
  - Real-time listing feed from Cloud Firestore (`Rooms` collection) rendered with `RoomAdapter` and `item_room.xml` cards.
  - Instant search bar filtering rooms by address or facilities/description.
- **Photo Upload & Listing Management:**
  - Pick room photos from the device gallery, compress to JPEG, upload to ImgBB via Volley using `BuildConfig.IMGBB_KEY` (loaded from `local.properties`), and store the returned `imageUrl` in Firestore.
  - Owner-gated **Edit** (`EditRoomActivity`) and **Delete** controls on `RoomDetailActivity`.
- **Wishlist & Contact:**
  - One-tap **Save** action on each room card (`RoomAdapter`) persisting favorites to the Firestore `SavedRooms` collection, viewable in `SavedRoomsActivity` via `ProfileActivity`.
  - Direct **Call** and **WhatsApp** actions on `RoomDetailActivity`.

---

## Tech Stack

| Layer | Technology / Library |
| :--- | :--- |
| **Language & SDK** | Java 11, Android SDK (`minSdk 24`, `compileSdk 36`, `targetSdk 36`) |
| **UI & Views** | Android XML Layouts, `AppCompat` (`1.6.1`), `Material` (`1.10.0`), `Activity` (`1.8.0`), `ConstraintLayout` (`2.1.4`), `CardView`, `RecyclerView` |
| **Firebase** | Firebase BoM (`33.0.0`) — `firebase-auth`, `firebase-firestore`, Google Services Gradle plugin (`4.4.1`) |
| **Google Auth** | Google Play Services Auth (`com.google.android.gms:play-services-auth:20.7.0`) |
| **Networking & Images** | Volley (`1.2.1`) for ImgBB REST upload, Glide (`4.16.0`) for image loading |
| **Build System** | Gradle Kotlin DSL (`*.kts`), Android Gradle Plugin `9.0.1`, Version Catalog (`gradle/libs.versions.toml`), `buildConfig = true` |
| **Testing** | JUnit (`4.13.2`), AndroidX Ext JUnit (`1.1.5`), Espresso Core (`3.5.1`) |

---

## Project Structure

```text
RentPe/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/example/rentpe/
│   │   │   ├── MainActivity.java           # Login + Google Sign-In (Launcher)
│   │   │   ├── SignupActivity.java         # Registration + Google Sign-In
│   │   │   ├── GoogleSignInHelper.java     # Shared Google Sign-In & error logging
│   │   │   ├── PhoneAuthActivity.java      # Firebase Phone OTP verification
│   │   │   ├── HomeActivity.java           # Room feed & search
│   │   │   ├── AddRoomActivity.java        # Create room + ImgBB photo upload
│   │   │   ├── RoomDetailActivity.java     # Details, Call/WhatsApp, Edit/Delete
│   │   │   ├── EditRoomActivity.java       # Update room details
│   │   │   ├── ProfileActivity.java        # User email, posted rooms & wishlist link
│   │   │   ├── SavedRoomsActivity.java     # Wishlisted rooms
│   │   │   ├── Room.java                   # Firestore Room model
│   │   │   └── RoomAdapter.java            # RecyclerView adapter for room cards
│   │   └── res/layout/
│   │       ├── activity_main.xml
│   │       ├── activity_signup.xml
│   │       ├── activity_phone_auth.xml
│   │       ├── activity_home.xml
│   │       ├── activity_add_room.xml
│   │       ├── activity_room_detail.xml
│   │       ├── activity_edit_room.xml
│   │       ├── activity_profile.xml
│   │       ├── activity_saved_rooms.xml
│   │       └── item_room.xml
│   ├── build.gradle.kts                    # Dependencies, BuildConfig IMGBB_KEY, Firebase
│   └── google-services.json                # Local only (gitignored)
├── gradle/
│   └── libs.versions.toml                  # Version catalog (AGP & AndroidX/test libs)
├── .gitignore                              # Ignores local.properties & app/google-services.json
├── build.gradle.kts                        # Root Gradle plugins
├── local.properties                        # Local SDK path & IMGBB_KEY (gitignored)
├── settings.gradle.kts
└── README.md
```

---

## Setup & Installation

> **Security Note:** Both `local.properties` and `app/google-services.json` are listed in `.gitignore` and excluded from version control. You must provide your own local configuration files before building.

### 1. Clone the Repository

```bash
git clone https://github.com/royprince1534-alt/RentPe-app.git
```

Open the project folder in **Android Studio**.

### 2. Configure `local.properties` (`IMGBB_KEY`)

Create or update `local.properties` in the project root with your Android SDK location and your [ImgBB API key](https://api.imgbb.com/):

```properties
sdk.dir=C\:\\Users\\<your-user>\\AppData\\Local\\Android\\Sdk
IMGBB_KEY=your_imgbb_api_key_here
```

`app/build.gradle.kts` reads `IMGBB_KEY` from `rootProject.file("local.properties")` and exposes it to Java code as `BuildConfig.IMGBB_KEY` (used in `AddRoomActivity.java`).

### 3. Configure Firebase (`app/google-services.json`)

1. Create a project in the [Firebase Console](https://console.firebase.google.com/) and register an Android app with package name `com.example.rentpe`.
2. Generate your debug SHA-1 fingerprint:
   ```bash
   ./gradlew signingReport
   ```
   Add the SHA-1 under **Project Settings → General → Your apps → Add fingerprint**.
3. Set a **Support email** under **Project Settings → General** (required for Google Sign-In; otherwise Google Sign-In fails with `ApiException` code `12500`).
4. Under **Authentication → Sign-in method**, enable:
   - **Email/Password**
   - **Google**
   - **Phone** *(if using `PhoneAuthActivity`)*
5. Enable **Cloud Firestore** (the app reads/writes `Rooms` and `SavedRooms` collections).
6. Download `google-services.json` and place it at `app/google-services.json`.

### 4. Build & Run

Sync Gradle in Android Studio and run the `:app` configuration on an emulator or physical Android device, or build from the terminal:

```bash
./gradlew :app:assembleDebug
```
