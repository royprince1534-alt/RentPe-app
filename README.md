# RentPe 🏠

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![Build](https://img.shields.io/badge/Gradle-Kotlin%20DSL-02303A?logo=gradle&logoColor=white)

**RentPe** is an Android application built with Java and Firebase designed to connect **Tenants (Kirayedar)** and **Property Owners (Makan Malik)** on a single platform for simplified rental management.

---

## Features

- **Role-Based Account Creation:** Dedicated registration flow supporting both **Tenant (Kirayedar)** and **Owner (Makan Malik)** roles.
- **Form Validation:** Clean signup screen with inputs for Full Name, 10-digit Phone Number, and Password (minimum 6 characters).
- **Strong Password Generator:** One-tap *"Suggest Strong Password"* helper built directly into the registration screen.
- **Firebase Authentication:** Secure user account management backed by Firebase Auth.
- **Google Sign-In Integration:** Quick authentication flow using Google Play Services Auth (`play-services-auth`).

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java |
| **UI / Layouts** | Android XML |
| **Authentication** | Firebase Authentication, Google Play Services Auth |
| **Build System** | Gradle (Kotlin DSL — `.kts`) |
| **IDE** | Android Studio |

---

## Project Structure

```text
RentPe-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/rentpe/   # Activities & app logic (SignupActivity, etc.)
│   │   └── res/layout/                # XML layouts (activity_signup.xml, etc.)
│   ├── build.gradle.kts               # App-level dependencies & Firebase config
│   └── .gitignore                     # Excludes local build files & google-services.json
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Getting Started

> **Note:** `app/google-services.json` is excluded from this repository for security. Connect your own Firebase project before running the app.

### Prerequisites
- Android Studio
- Android SDK (Emulator or physical Android device)
- A Firebase project

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone [https://github.com/royprince1534-alt/RentPe-app.git](https://github.com/royprince1534-alt/RentPe-app.git)
   ```

2. **Open in Android Studio**
   - Open the `RentPe-app` folder in Android Studio and let Gradle sync complete.

3. **Connect Firebase**
   - Create a project in the [Firebase Console](https://console.firebase.google.com/) and register an Android app with package name `com.example.rentpe`.
   - Generate your debug SHA-1 fingerprint (`./gradlew signingReport`) and add it under **Project Settings → General → Your apps → Add fingerprint**.
   - Download `google-services.json` and place it inside the `app/` directory.
   - Enable **Email/Password** and **Google** under **Authentication → Sign-in method**.

4. **Run the App**
   - Select your emulator or device and click **Run (▶️)** in Android Studio.

---

## Planned Features (Roadmap)

- [ ] Dedicated Tenant & Owner dashboards
- [ ] Property listing and room details
- [ ] Monthly rent tracking and payment history
- [ ] Rent reminders and notifications

---

## Author

**Dev**  
GitHub: [@royprince1534-alt](https://github.com/royprince1534-alt)
