# ✍️ UniSign - University Attendance & Digital Signature Management App

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-purple.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Android Gradle Plugin](https://img.shields.io/badge/AGP-9.5.3-blue.svg?style=flat&logo=android)](https://developer.android.com/studio/releases/gradle-plugin)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg?style=flat&logo=android)](https://developer.android.com/jetpack/compose)
[![Dagger Hilt](https://img.shields.io/badge/Dagger%20Hilt-2.56.2-green.svg?style=flat&logo=dagger)](https://dagger.dev/hilt/)
[![Paging 3](https://img.shields.io/badge/Paging3-3.3.6-blue.svg?style=flat)](https://developer.android.com/topic/libraries/architecture/paging/v3-overview)
[![API](https://img.shields.io/badge/API-24%2B%20(Android%207.0%2B)-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=24)

> **UniSign** یک اپلیکیشن مدرن اندروید برای مدیریت حضور و غیاب و اخذ امضای دیجیتال دانشجویان در جلسات امتحانات دانشگاه است که با استفاده از جدیدترین ابزارها و استاندارهای توسعه اندروید (Jetpack Compose, Hilt, Paging 3, DataStore) توسعه یافته است.

---

## 🌟 ویژگی‌های کلیدی (Key Features)

- **🔐 احراز هویت و مدیریت نشست (Authentication & Session)**: سیستم ورود با توکن JWT به همراه اینترسپتور شبکه OkHttp و کش سریع توکن در حافظه با `DataStore Preferences` و کلیدواژه `@Volatile`.
- **✍️ بوم امضای دیجیتال اختصاصی (Digital Signature Canvas)**: کامپوننت رسم امضا با استفاده از Compose `Canvas` و منحنی‌های نرم Bezier (`quadTo`) با قابلیت خروجی‌گرفتن تصویر PNG در حافظه جانبی.
- **📄 صفحه‌بندی هوشمند دروس و دانشجویان (Paging 3)**: پیاده‌سازی کامل **Jetpack Paging 3** با `PagingSource` سفارشی برای بارگذاری بهینه لیست دروس و دانشجویان از سرور.
- **📅 تقویم شمسی و فیلتر تاریخ (Persian Date Filter)**: فیلتر کامل جلسات امتحانی بر اساس تاریخ شمسی با استفاده از Persian Date Picker.
- **🔍 جستجوی زنده (Debounced Real-Time Search)**: جستجوی بهینه دروس با کنترل سرعت درخواست‌ها (Debounce) و تبدیل خودکار کاراکترها به عربی/فارسی.
- **📊 آمار و گزارش‌گیری جلسه امتحان (Exam Analytics)**: نمایش خلاصه‌ای از آمار کلی آمار دانشجویان، حاضرین، و امضاهای اخذ شده.
- **🌐 پشتیبانی کامل از راست‌به‌چپ (Native RTL)**: طراحی بومی برای محیط فارسی با `CompositionLocalProvider`.

---

## 🛠️ تک‌استک و معماری (Tech Stack & Architecture)

این پروژه از معماری **MVVM** و اصول **Unidirectional Data Flow (UDF)** پیروی می‌کند:

```
[ UI (Jetpack Compose) ] ◄--- StateFlow (UiState) --- [ ViewModel ] ◄--- Repository ◄--- [ Retrofit / DataStore ]
```

| لایه / بخش | تکنولوژی / کتابخانه |
| :--- | :--- |
| **زبان توسعه** | Kotlin 2.2.10 |
| **رابط کاربری (UI)** | Jetpack Compose (Material 3, Animations, Canvas) |
| **تزریق وابستگی (DI)** | Dagger Hilt 2.56.2 |
| **ارتباطات شبکه** | Retrofit 2 + OkHttp 3 + Gson |
| **صفحه‌بندی (Paging)** | Jetpack Paging 3 (`PagingSource`, `collectAsLazyPagingItems`) |
| **ذخیره‌سازی داده** | Jetpack DataStore Preferences |
| **بارگذاری تصویر** | Coil 3 |
| **هم‌زمانی و کوروتین** | Kotlin Coroutines + Flow (`StateFlow`, `SharedFlow`) |

---

## 📂 ساختار پروژه (Project Structure)

```text
com.mrh.unisign.app/
├── domain/            # Data Transfer Objects (DTOs) & API Request/Response Models
├── model/             # Core Domain Models (Course, Student, User, Overall)
├── network/           # ApiService, AuthInterceptor & Network Result Wrappers
├── home/              # HomeScreen, HomeViewModel, HomeRepository & CoursePagingSource
├── courseDetail/      # CourseDetailScreen, DetailViewModel, DetailRepository & StudentPagingSource
├── login/             # LoginScreen, LoginViewModel & LoginRepository
├── ui/
│   ├── component/     # Reusable Composables (AppTopBar, AppTextFields, LogoutBottomSheet)
│   ├── theme/         # Material 3 Theme, Typography & Color definitions
│   └── utils/         # UI Utilities & Persian text converters
├── SignaturePad.kt    # Custom Canvas Signature Drawing Composable
├── AppPreferences.kt  # DataStore Storage & In-Memory Token Caching
└── AppModule.kt       # Dagger Hilt Modules
```

---

## 🚀 راهنمای نصب و اجرای پروژه (Getting Started)

1. **کلون کردن پروژه**:
   ```bash
   git clone https://github.com/your-username/UniSign.git
   ```
2. **باز کردن در Android Studio**:
   - پیشنهاد می‌شود از Android Studio Ladybug یا جدیدتر به همراه **Java 17/21** استفاده کنید.

3. **تنظیم آدرس سرور (BASE_URL)**:
   - آدرس سرور در فایل `app/build.gradle.kts` به صورت BuildConfig تنظیم شده است. برای تغییر آدرس لوکال یا سرور تست می‌توانید مقدار زیر را ویرایش کنید:
   ```kotlin
   buildTypes {
       debug {
           buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8000/\"")
       }
   }
   ```