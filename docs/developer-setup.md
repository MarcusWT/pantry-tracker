# Pantry Tracker — Developer Setup

## Table of Contents

1. [Prerequisites](#1-prerequisites)
2. [Cloning the Repository](#2-cloning-the-repository)
3. [Android Studio Setup](#3-android-studio-setup)
4. [Project Configuration](#4-project-configuration)
5. [Building the Project](#5-building-the-project)
6. [Running the Application](#6-running-the-application)
7. [Running Tests](#7-running-tests)
8. [Project Structure Quick Reference](#8-project-structure-quick-reference)
9. [Common Tasks](#9-common-tasks)
10. [Troubleshooting](#10-troubleshooting)

---

## 1. Prerequisites

### Required

| Tool | Minimum Version | Notes |
|---|---|---|
| Android Studio | Ladybug (2024.2.1) or later | Hedgehog (2023.3.1)+ also supported |
| Android SDK | API 26 (Android 8.0) minimum, API 35 for build | Installed via Android Studio SDK Manager |
| JDK | 17 | Bundled with Android Studio — no separate install needed |
| Git | Any recent version | |

### Recommended

| Tool | Notes |
|---|---|
| Android Studio Meerkat (2024.3.1) or later | Best Kotlin 2.x and Compose tooling support |
| Android device or emulator | API 26+ for running the app; API 33+ to test `POST_NOTIFICATIONS` permission flow |

> **Java version note:** The project sets `sourceCompatibility = JavaVersion.VERSION_17` across all modules. Android Studio's bundled JDK 17 satisfies this. If you use a system JDK, ensure it is JDK 17 — JDK 21 is also acceptable.

### What You Do NOT Need

- No API keys — both Open Food Facts and TheMealDB are free and keyless
- No Firebase or Google Services configuration
- No `.env` files or secrets

---

## 2. Cloning the Repository

```bash
git clone git@github.com:MarcusWT/pantry-tracker.git
cd pantry-tracker
```

Or via HTTPS:

```bash
git clone https://github.com/MarcusWT/pantry-tracker.git
cd pantry-tracker
```

After cloning, the root directory contains:

```
pantry-tracker/
├── .gitignore
├── LICENSE
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│       └── gradle-wrapper.properties   ← Gradle 8.11.1
├── build-logic/                        ← Convention plugins
├── app/
├── core/
├── feature/
├── docs/
└── project-implementation-plan.md
```

---

## 3. Android Studio Setup

### Opening the Project

1. Launch Android Studio
2. Select **File → Open** (or **Open** from the Welcome screen)
3. Navigate to the cloned `pantry-tracker/` directory and click **OK**
4. Android Studio will detect the Gradle project and begin syncing

> Select the **root** `pantry-tracker/` directory, not any subdirectory. The root `settings.gradle.kts` is the Gradle entry point.

### First Sync

On first open, Gradle will:
1. Download Gradle 8.11.1 (via the wrapper defined in `gradle/wrapper/gradle-wrapper.properties`)
2. Download all dependencies declared in `gradle/libs.versions.toml`
3. Compile the `build-logic` convention plugins
4. Index all 13 project modules

This takes a few minutes on first run. Subsequent syncs are fast due to build caching.

### SDK Setup

If the Android SDK is not yet configured:

1. Go to **Android Studio → Settings → Languages & Frameworks → Android SDK**
2. Under **SDK Platforms**, install **Android 14.0 (API 35)** (required for `compileSdk`)
3. Under **SDK Tools**, ensure **Android SDK Build-Tools 35** is installed
4. Click **Apply**

The minimum API level is 26 — the app runs on any device API 26+. However, compiling requires the API 35 SDK.

---

## 4. Project Configuration

### `local.properties`

Android Studio creates this file automatically after first sync. It contains the SDK path and is **excluded from version control** (listed in `.gitignore`).

```properties
# auto-generated — do not commit
sdk.dir=/Users/yourname/Library/Android/sdk
```

No other values are needed in `local.properties`. There are no API keys.

### `gradle.properties`

This file is committed and configures build performance:

```properties
org.gradle.jvmargs=-Xmx4g -XX:+UseParallelGC   # 4 GB heap for Gradle daemon
org.gradle.configuration-cache=true              # Cache build configuration
org.gradle.parallel=true                         # Build modules in parallel
org.gradle.caching=true                          # Cache task outputs
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

If your machine has limited memory, reduce `Xmx4g` to `Xmx2g`.

### Version Catalog

All dependency versions are in `gradle/libs.versions.toml`. This is the single source of truth — never hardcode version strings in `build.gradle.kts` files. To update a dependency:

1. Change the version in `[versions]` section of `libs.versions.toml`
2. Run Gradle sync

### Application ID

The application ID is `com.example.pantry`, defined in `app/build.gradle.kts`. To publish or install alongside other builds, change this to a unique identifier (e.g. `com.yourname.pantrytracker`).

---

## 5. Building the Project

### From Android Studio

Use **Build → Make Project** (Ctrl+F9 / Cmd+F9) or click the hammer icon in the toolbar.

### From the Command Line

The project includes a Gradle wrapper — use `./gradlew` (macOS/Linux) or `gradlew.bat` (Windows). Never run `gradle` directly as it bypasses the pinned version.

```bash
# Build a debug APK
./gradlew :app:assembleDebug

# Build a release APK (requires signing config — see below)
./gradlew :app:assembleRelease

# Build all modules without producing an APK
./gradlew assembleDebug

# Clean all build outputs
./gradlew clean
```

The debug APK is written to:
```
app/build/outputs/apk/debug/app-debug.apk
```

### Release Signing

Release builds require a signing keystore. For local development, a debug keystore (auto-generated by Android Studio at `~/.android/debug.keystore`) is used automatically for debug builds.

For release builds, create a `keystore.properties` file (not committed) and reference it from `app/build.gradle.kts`:

```properties
# keystore.properties (do NOT commit this file)
storeFile=/path/to/your.keystore
storePassword=yourpassword
keyAlias=youralias
keyPassword=yourkeypassword
```

---

## 6. Running the Application

### On a Physical Device

1. Enable **Developer Options** on your Android device:
   - Go to **Settings → About Phone** and tap **Build Number** seven times
2. Enable **USB Debugging** in Developer Options
3. Connect the device via USB
4. In Android Studio, select the device from the device dropdown in the toolbar
5. Click **Run** (Shift+F10 / Ctrl+R)

### On an Emulator

1. Open **Device Manager** in Android Studio (the phone icon in the right toolbar, or **View → Tool Windows → Device Manager**)
2. Click **Create Device**
3. Choose a hardware profile (e.g. Pixel 8) and click **Next**
4. Select a system image with **API Level 26 or higher** (API 33+ recommended for full notification permission testing)
5. Click **Finish**, then click the play button next to the new AVD
6. Once the emulator boots, click **Run** in Android Studio

> **Camera on emulators:** Barcode scanning requires a physical camera. On emulators, the camera is simulated but ML Kit still functions — you can use the emulator's virtual scene or point the camera at a barcode on a second screen.

### First Launch Behaviour

On first launch, `PantryApplication.onCreate()`:
1. Creates notification channels (`expiry_soon` and `expiry_expired`)
2. Reads notification settings from DataStore (defaults: enabled, 09:00)
3. Schedules the daily `ExpiryCheckWorker` via WorkManager

On API 33+, the app will request `POST_NOTIFICATIONS` permission. Grant it to receive expiry alerts.

---

## 7. Running Tests

### Domain Unit Tests (JVM — no device needed)

The `:core:domain` module is a pure Kotlin JVM library. Its tests run on the local JVM with no emulator or device required.

```bash
./gradlew :core:domain:test
```

Test classes are in `core/domain/src/test/kotlin/com/example/pantry/core/domain/usecase/`:

| Test Class | Covers |
|---|---|
| `AddPantryItemUseCaseTest` | Validation rules, name trimming, successful save |
| `UpdatePantryItemUseCaseTest` | Not-found, validation, `addedAt` preservation |
| `GenerateShoppingListUseCaseTest` | Expired/expiring/low-quantity classification, deduplication priority |

Fakes used by all tests:
- `FakePantryItemRepository` — in-memory `MutableStateFlow<Map<Long, PantryItem>>`
- `FakeUserPreferencesRepository` — in-memory `MutableStateFlow` per preference

### ViewModel Tests (JVM — no device needed)

```bash
./gradlew :feature:pantrylist:test
```

`PantryListViewModelTest` uses `StandardTestDispatcher` and `Turbine` to assert on `StateFlow` emissions.

### All Unit Tests

```bash
./gradlew test
```

### Instrumented Tests (requires device or emulator)

```bash
./gradlew connectedAndroidTest
```

Instrumented tests use `HiltTestRunner` (defined in `app/src/androidTest/`) to substitute `HiltTestApplication` for the real `Application`, enabling Hilt injection in tests.

### Running Tests in Android Studio

Right-click any test class or test directory in the Project pane and select **Run Tests**. Android Studio shows results in the **Run** panel.

---

## 8. Project Structure Quick Reference

### Where to Find Things

| What | Where |
|---|---|
| Domain entities | `core/domain/src/main/kotlin/.../entity/` |
| Domain port interfaces | `core/domain/src/main/kotlin/.../port/` |
| Use cases | `core/domain/src/main/kotlin/.../usecase/` |
| Room DAO and entities | `core/database/src/main/kotlin/.../database/` |
| API clients (Retrofit) | `core/network/src/main/kotlin/.../network/` |
| Port adapters (implementations) | `core/data/src/main/kotlin/.../data/` |
| Hilt DI modules | `core/data/src/main/kotlin/.../data/di/` |
| Notification worker | `core/notifications/src/main/kotlin/.../notifications/` |
| Material 3 theme | `core/designsystem/src/main/kotlin/.../designsystem/theme/` |
| Shared Compose components | `core/designsystem/src/main/kotlin/.../designsystem/component/` |
| Feature screens | `feature/{featurename}/src/main/kotlin/.../feature/{featurename}/` |
| Navigation | `app/src/main/kotlin/.../app/navigation/` |
| App entry point | `app/src/main/kotlin/.../app/PantryApplication.kt` |
| Dependency versions | `gradle/libs.versions.toml` |
| Convention plugins | `build-logic/convention/src/main/kotlin/.../buildlogic/` |
| Bundled recipe data | `core/data/src/main/assets/recipes.json` |
| Domain unit tests | `core/domain/src/test/` |
| ViewModel tests | `feature/pantrylist/src/test/` |

### Module Responsibilities at a Glance

| Module | Contains | Does NOT contain |
|---|---|---|
| `:core:domain` | Entities, ports, use cases | Android imports, Hilt, Room |
| `:core:database` | Room entities, DAOs, converters, mappers | Business logic, Hilt modules |
| `:core:network` | Retrofit interfaces, DTOs, `NetworkFactory` | Business logic, Hilt modules |
| `:core:data` | Adapters, Hilt DI modules | UI, use case logic |
| `:core:notifications` | WorkManager worker, notifier, scheduler | UI, repositories |
| `:core:designsystem` | Theme, colours, typography, shared components | Feature-specific UI |
| `:core:common` | `AppDispatchers`, `Outcome` | Android-specific code |
| `feature:*` | ViewModel, Screen, Route, UiState | Direct repository access |
| `app` | Navigation, Application class, MainActivity | Business logic, data access |

---

## 9. Common Tasks

### Adding a New Pantry Item Attribute

1. Add the field to `PantryItem` in `core/domain/src/main/kotlin/.../entity/PantryItem.kt`
2. Add the column to `PantryItemEntity` in `core/database/`
3. Increment the Room database version in `PantryDatabase.kt` and write a migration
4. Update `EntityMappers.toDomain()` and `EntityMappers.toEntity()` in `core/database/`
5. Update the form in `feature/additem/` and any display in `feature/pantrylist/`

### Adding a New Storage Location

1. Add the value to `StorageLocation` enum in `core/domain/src/main/kotlin/.../entity/PantryItem.kt`
2. Add a tab to `PantryListScreen` in `feature/pantrylist/`
3. Add a storage icon to `ShoppingListScreen` in `feature/shoppinglist/`
4. The Room query in `PantryItemDao` stores location as `StorageLocation.name` — no query changes needed

### Swapping the Recipe Provider

The `RecipeSuggestionGateway` port makes this a single-file change:

1. Create a new adapter class implementing `RecipeSuggestionGateway` in `core/data/src/main/kotlin/.../data/gateway/`
2. In `core/data/src/main/kotlin/.../data/di/DataModule.kt`, change the `@Provides fun provideRecipeSuggestionGateway()` binding to return the new adapter

No changes to domain, use cases, ViewModel, or UI are required.

### Changing the Expiry Warning Default

In `core/data/src/main/kotlin/.../data/repository/DataStoreUserPreferencesRepository.kt`:

```kotlin
// Change the fallback value in observeExpiryWarningDays()
prefs[Keys.EXPIRY_WARNING_DAYS] ?: 3  // change 3 to your preferred default
```

This only affects users who have never opened the settings screen. Existing DataStore values are not affected.

### Adding a New Feature Screen

1. Create the feature directory: `feature/newfeature/`
2. Create `feature/newfeature/build.gradle.kts` using `alias(libs.plugins.pantry.android.feature)`
3. Register the module in `settings.gradle.kts`: `include(":feature:newfeature")`
4. Add the dependency to `app/build.gradle.kts`: `implementation(project(":feature:newfeature"))`
5. Create the source files: `NewFeatureUiState.kt`, `NewFeatureViewModel.kt`, `NewFeatureScreen.kt`, `NewFeatureRoute.kt`
6. Add the route to `PantryRoute` in `app/src/main/kotlin/.../navigation/PantryRoute.kt`
7. Add the composable destination to `PantryNavHost`
8. Optionally add a `BottomNavItem` entry

### Inspecting the Room Database on a Debug Build

Using `adb`:

```bash
# Pull the database file from a debug build
adb exec-out run-as com.example.pantry cat databases/pantry.db > pantry.db
```

Or use **Android Studio → App Inspection → Database Inspector** (available from Android Studio Chipmunk onwards) for a live queryable view.

### Inspecting WorkManager Jobs

Android Studio's **App Inspection → Background Task Inspector** shows all scheduled WorkManager jobs, their status, constraints, and retry count.

---

## 10. Troubleshooting

### Gradle Sync Fails: "Could not resolve..."

The project requires internet access on first sync to download dependencies. Ensure your network allows connections to `dl.google.com`, `jcenter.bintray.com`, and `repo.maven.apache.org`.

If behind a corporate proxy, configure it in **Android Studio → Settings → Appearance & Behavior → System Settings → HTTP Proxy**.

### Build Fails: "Unsupported class file major version"

This means Gradle or a build tool is running under the wrong JDK. Check:

1. **File → Project Structure → SDK Location → Gradle Settings → Gradle JDK** — set this to the JDK bundled with Android Studio (`ANDROID_STUDIO_JDK` or `jbr-17`)
2. Do not set `JAVA_HOME` to a JDK older than 17

### Build Fails: "Hilt components must be generated"

This typically happens when KSP has not run. Try:

```bash
./gradlew clean
./gradlew :app:assembleDebug
```

If the issue persists, invalidate caches: **File → Invalidate Caches → Invalidate and Restart**.

### Barcode Scanner Shows Black Screen

On a physical device:
- Ensure `CAMERA` permission is granted in **Settings → Apps → Pantry Tracker → Permissions**

On an emulator:
- Ensure the virtual camera is enabled in the AVD configuration (**Edit AVD → Show Advanced Settings → Camera → Front/Back**)
- The emulator camera may show a simulated scene — this is expected behaviour

### Notifications Not Appearing

1. Ensure `POST_NOTIFICATIONS` permission is granted (required on API 33+): **Settings → Apps → Pantry Tracker → Notifications → Allow notifications**
2. Check the WorkManager job is scheduled: **Android Studio → App Inspection → Background Task Inspector**
3. Confirm notification channels exist: **Settings → Apps → Pantry Tracker → Notifications** — you should see "Expiring Soon" and "Expired Items" channels
4. On emulators, battery optimisation is usually off by default; on physical devices, ensure Pantry Tracker is excluded from battery optimisation: **Settings → Battery → Battery Optimisation → All Apps → Pantry Tracker → Don't optimise**

### DataStore / Preferences Not Persisting

DataStore writes are asynchronous. If the app is killed immediately after a preference change, the write may not have completed. This is expected behaviour — DataStore is designed for eventual persistence. In production use, writes complete within milliseconds.

### Room Migration Error on Schema Change

If you modify `PantryItemEntity` without bumping the Room database version:

```
IllegalStateException: Room cannot verify the data integrity.
```

Fix:
1. Increment `version` in `PantryDatabase.kt` (e.g. `version = 2`)
2. Add a migration in the database builder in `core/data/src/main/kotlin/.../data/di/InfrastructureModule.kt`:
   ```kotlin
   Room.databaseBuilder(...)
       .addMigrations(MIGRATION_1_2)
       .build()
   ```
3. During development, you can use `fallbackToDestructiveMigration()` instead to wipe and recreate the database

### "Configuration cache is not compatible with..."

If you encounter a configuration cache incompatibility error after adding a new plugin, disable the cache temporarily:

```bash
./gradlew :app:assembleDebug --no-configuration-cache
```

File a bug with the plugin author — most modern Android/Kotlin plugins support configuration cache.

### Slow First Build

First builds download all dependencies and compile the `build-logic` composite. This is expected and takes 3–8 minutes depending on hardware and network speed. Subsequent incremental builds typically complete in under 30 seconds for a single-module change.

To pre-warm the cache:
```bash
./gradlew assembleDebug --build-cache
```
