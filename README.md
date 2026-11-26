# ✍️ UniSign – University Attendance & Digital Signature App

**UniSign** is a modern Android application designed to manage university attendance, exam sessions, student information, and digital signatures.

The application is developed using Kotlin and modern Android development tools, with Jetpack Compose for UI, MVVM architecture, and a Django REST API as its backend.

## 🌟 Key Features

- **🔐 Authentication & Session Management:** JWT-based authentication with OkHttp interceptors and token management using Jetpack DataStore Preferences and in-memory caching.
- **✍️ Custom Digital Signature Canvas:** A custom signature drawing component built with Jetpack Compose Canvas, using smooth Bezier curves (`quadTo`) and PNG image export.
- **📄 Efficient Data Pagination:** Jetpack Paging 3 with custom `PagingSource` implementations for loading courses and students from the server.
- **📅 Persian Calendar & Date Filtering:** Filter exam sessions using the Persian calendar and Persian Date Picker.
- **🔍 Real-Time Search:** Optimized course searching with Flow debounce and Persian/Arabic character normalization.
- **📊 Exam Analytics:** Display exam statistics, including total students, attendance, and collected signatures.
- **🌐 Native RTL Support:** Persian language support and right-to-left layouts using Compose layout direction and `CompositionLocalProvider`.
- **🎨 Modern UI:** Material 3 components, custom themes, and Compose animations.

## 📱 Screenshots

<div align="center">

|                               Login                               |                              Home                               |                                   Course Details                                   |                                 Digital Signature                                 |
|:-----------------------------------------------------------------:|:---------------------------------------------------------------:|:----------------------------------------------------------------------------------:|:---------------------------------------------------------------------------------:|
| <img src="screenshots/login.png" width="220" alt="Login Screen"/> | <img src="screenshots/home.png" width="220" alt="Home Screen"/> | <img src="screenshots/course_detail.png" width="220" alt="Course Details Screen"/> | <img src="screenshots/signature.png" width="220" alt="Digital Signature Screen"/> |

</div>

## 🛠️ Tech Stack

This project follows the **MVVM architecture** and **Unidirectional Data Flow (UDF)** principles.

### Core Technologies

| Category                 | Technology                    |
|--------------------------|-------------------------------|
| Programming Language     | Kotlin 2.2.10                 |
| UI Framework             | Jetpack Compose               |
| Design System            | Material 3                    |
| Architecture             | MVVM                          |
| Dependency Injection     | Dagger Hilt 2.56.2            |
| Networking               | Retrofit 2 + OkHttp + Gson    |
| Authentication           | JWT                           |
| Pagination               | Jetpack Paging 3              |
| Local Storage            | Jetpack DataStore Preferences |
| Image Loading            | Coil 3                        |
| Asynchronous Programming | Kotlin Coroutines + Flow      |
| State Management         | StateFlow / SharedFlow        |
| Custom Drawing           | Compose Canvas                |

### Architecture Overview

```text
┌──────────────────────────────┐
│      UI Layer                │
│      Jetpack Compose         │
└──────────────┬───────────────┘
               │
               │ UiState / Events
               ▼
┌──────────────────────────────┐
│      ViewModel               │
│      StateFlow / Coroutines  │
└──────────────┬───────────────┘
               │
               ▼
┌──────────────────────────────┐
│      Repository              │
└──────────────┬───────────────┘
               │
          ┌────┴─────┐
          ▼          ▼
     Retrofit    DataStore
          │
          ▼
     Django REST API
```

## 📂 Project Structure

```text
com.mrh.unisign.app/
│
├── domain/             # API request/response models and DTOs
├── model/              # Core application models
├── network/            # ApiService, AuthInterceptor and network utilities
├── home/               # HomeScreen, HomeViewModel and HomeRepository
├── courseDetail/       # Course details and student pagination
├── login/              # LoginScreen, LoginViewModel and LoginRepository
│
├── ui/
│   ├── component/      # Reusable Compose components
│   ├── theme/          # Material 3 theme, colors and typography
│   └── utils/          # UI utilities and Persian text converters
│
├── SignaturePad.kt     # Custom digital signature component
├── AppPreferences.kt   # DataStore and token caching
└── AppModule.kt        # Hilt dependency injection modules
```

## 🚀 Getting Started

### Prerequisites

Before running the project, make sure you have:

- Android Studio (a version compatible with the project's Gradle configuration)
- JDK version compatible with the Gradle build
- Android SDK
- An active UniSign Backend instance

### 1. Clone the Repository

```bash
git clone https://github.com/USERNAME/UniSign-Android.git
```

### 2. Open the Project

Open the cloned directory using Android Studio and wait for Gradle synchronization to complete.

### 3. Configure the Backend URL

The API base URL is configured through `BuildConfig`.

For example, in `app/build.gradle.kts`:

```kotlin
buildTypes {
    debug {
        buildConfigField(
            "String",
            "BASE_URL",
            "\"http://10.0.2.2:8000/\""
        )
    }
}
```

Choose the appropriate address for your environment:

| Environment             | Base URL                  |
|-------------------------|---------------------------|
| Android Emulator        | `http://10.0.2.2:8000/`   |
| Physical Android Device | `http://YOUR_PC_IP:8000/` |
| Production Server       | Your deployed API URL     |

**Important:**
- `10.0.2.2` refers to the host computer from the Android Emulator.
- For a physical device, use your computer's local network IP address.
- Make sure the Django server is accessible from the device.
- Use HTTPS for production environments.

### 4. Run the Application

After configuring the backend URL:

1. Sync the Gradle project.
2. Start the backend server.
3. Run the Android application on an emulator or physical device.

## 🔗 Backend Integration

UniSign Android communicates with a Django REST API.

**Backend Repository:**

[UniSign-Backend](https://github.com/mr-hajizadeh/UniSign-Backend)

Backend technologies:

- Python
- Django 5.2
- Django REST API
- MySQL
- JWT Authentication

The backend handles authentication, course information, student records, exam statistics, and digital signature operations.

## 🔒 Security Notes

- Do not commit API credentials, passwords, private keys, or sensitive configuration files.
- Avoid storing production secrets directly in source code.
- Do not upload real student information, signatures, or personal data to a public repository.
- Use HTTPS when communicating with production servers.

## 📌 Project Status

UniSign is an academic project developed to manage university exam attendance and digital signatures.

Features and implementation details may evolve over time.
