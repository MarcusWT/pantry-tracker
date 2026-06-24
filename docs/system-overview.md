# Pantry Tracker — System Overview

## Table of Contents

1. [Purpose](#1-purpose)
2. [Architecture: Hexagonal (Ports & Adapters)](#2-architecture-hexagonal-ports--adapters)
3. [Gradle Module Structure](#3-gradle-module-structure)
4. [Module Dependency Graph](#4-module-dependency-graph)
5. [Domain Layer](#5-domain-layer)
6. [Infrastructure Layer](#6-infrastructure-layer)
7. [Feature Layer](#7-feature-layer)
8. [Application Layer](#8-application-layer)
9. [Data Flow Walkthroughs](#9-data-flow-walkthroughs)
10. [External Services](#10-external-services)
11. [Notification System](#11-notification-system)
12. [Technology Stack Reference](#12-technology-stack-reference)

---

## 1. Purpose

Pantry Tracker is a native Android application for tracking food inventory across three storage locations: Fridge, Freezer, and Pantry. Its core features are:

- **Inventory management** — add items by barcode scan or manual entry, with quantity and location tracking
- **Expiry alerting** — daily background notifications for items that have expired or are approaching their best-before date
- **Recipe suggestions** — recipes surfaced from current pantry contents, using a live API with offline fallback
- **Shopping summary** — an auto-generated list of items that need replacing, derived entirely from pantry state

---

## 2. Architecture: Hexagonal (Ports & Adapters)

The application is structured around **Hexagonal Architecture** (also known as Ports and Adapters, coined by Alistair Cockburn). The core principle is that the domain — business rules, entities, and use cases — sits at the centre and has zero knowledge of any framework, database, or external API.

```
┌─────────────────────────────────────────────────────────────────┐
│                        PRIMARY ADAPTERS                         │
│             (Compose UI  →  ViewModel  →  Use Case)             │
└──────────────────────────┬──────────────────────────────────────┘
                           │ calls
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                        DOMAIN CORE                              │
│  Entities · Use Cases · Port interfaces (pure Kotlin, no Android)│
└──────────────────────────┬──────────────────────────────────────┘
                           │ implemented by
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                      SECONDARY ADAPTERS                         │
│   Room DB  ·  Retrofit  ·  DataStore  ·  WorkManager  ·  CameraX│
└─────────────────────────────────────────────────────────────────┘
```

**The key invariant:** dependency arrows always point inward. The domain defines interfaces (ports); adapters implement them. This means:

- The domain can be compiled and fully tested as a plain JVM library with no Android SDK on the classpath — enforced by Gradle via the `kotlin("jvm")` plugin on `:core:domain`.
- Swapping an adapter (e.g. changing recipe provider from TheMealDB to a different API) requires changing exactly one Hilt `@Provides` binding and the adapter class itself. The domain, use cases, ViewModels, and UI are untouched.

### Port Taxonomy

| Direction | Term | Definition | Location |
|---|---|---|---|
| Inbound | Driving Port | An operation the UI/ViewModel can invoke on the domain | Use case class |
| Outbound | Driven Port | A dependency the domain requires from infrastructure | Interface in `:core:domain:port` |

---

## 3. Gradle Module Structure

The project uses 13 Gradle modules plus a `build-logic` composite build for shared convention plugins.

```
pantry-tracker/
│
├── build-logic/                    # Composite build: Gradle convention plugins
│   └── convention/
│       ├── AndroidApplicationConventionPlugin.kt
│       ├── AndroidLibraryConventionPlugin.kt
│       ├── AndroidFeatureConventionPlugin.kt
│       └── KotlinLibraryConventionPlugin.kt
│
├── app/                            # Application module — wiring only
│
├── core/
│   ├── domain/                     # kotlin("jvm") — ZERO Android imports
│   ├── common/                     # AppDispatchers, Outcome wrapper
│   ├── database/                   # Room entities, DAOs, PantryDatabase
│   ├── network/                    # Retrofit API interfaces and DTOs
│   ├── data/                       # Adapters + Hilt DI modules
│   ├── notifications/              # WorkManager worker + ExpiryNotifier
│   └── designsystem/               # Material 3 theme + shared Compose components
│
└── feature/
    ├── pantrylist/                 # Tabbed pantry list screen
    ├── additem/                    # Barcode scanner + add/edit form
    ├── expiry/                     # Expiry dashboard + notification settings
    ├── recipes/                    # Recipe suggestions screen
    └── shoppinglist/               # Auto-generated shopping summary
```

### Convention Plugin Assignments

| Plugin ID | Applied To | What It Does |
|---|---|---|
| `pantry.kotlin.library` | `:core:domain`, `:core:common` | `kotlin("jvm")`, JVM 17, no Android SDK |
| `pantry.android.library` | `:core:database`, `:core:network`, `:core:data`, `:core:notifications`, `:core:designsystem` | `com.android.library`, Kotlin Android, minSdk 26, compileSdk 35 |
| `pantry.android.feature` | All `feature:*` modules | Library + Compose + Hilt + KSP, custom test runner |
| `pantry.android.application` | `:app` | `com.android.application`, Compose, release minification |

All dependency versions are centralised in `gradle/libs.versions.toml`.

---

## 4. Module Dependency Graph

```
app
 ├── feature:pantrylist
 ├── feature:additem
 ├── feature:expiry
 ├── feature:recipes
 ├── feature:shoppinglist
 ├── core:data
 ├── core:database
 ├── core:network
 ├── core:notifications
 └── core:designsystem

feature:* (all features)
 ├── core:domain
 ├── core:designsystem
 └── core:common

core:data
 ├── core:domain
 ├── core:database
 ├── core:network
 └── core:common

core:database
 ├── core:domain
 └── core:common

core:network
 └── core:common

core:notifications
 ├── core:domain
 └── core:common

core:domain
 └── (nothing — stdlib + kotlinx-coroutines-core + kotlinx-datetime only)
```

The critical rule: **no module may add `:core:domain` as a dependency and then expose Android types back to it.** The domain compiles independently of the Android SDK.

---

## 5. Domain Layer

**Location:** `core/domain/src/main/kotlin/com/example/pantry/core/domain/`

The domain layer is the sole source of business truth. It contains no Hilt annotations, no Room annotations, no Android imports. It is a plain Kotlin library.

### Entities

| Entity | Key Fields | Purpose |
|---|---|---|
| `PantryItem` | `id`, `barcode?`, `name`, `quantity`, `storageLocation`, `bestBeforeDate?`, `addedAt` | The core tracked item |
| `Product` | `barcode`, `name`, `brand?`, `imageUrl?`, `ingredients`, `category?` | Result of a barcode lookup |
| `RecipeSuggestion` | `id`, `title`, `matchedIngredients`, `missingIngredients`, `instructions?`, `matchScore` | A suggested recipe |
| `ShoppingItem` | `name`, `storageLocation`, `reason`, `currentQuantity?`, `bestBeforeDate?` | An item flagged for purchase |

**Value classes** (`@JvmInline value class`) are used for `PantryItemId` and `Barcode` to prevent accidental confusion of raw `Long` and `String` values.

### Driven Ports (Outbound Interfaces)

Defined in `core/domain/src/main/kotlin/com/example/pantry/core/domain/port/`:

| Interface | Contract | Adapter |
|---|---|---|
| `PantryItemRepository` | CRUD + reactive `Flow` queries for `PantryItem` | `RoomPantryItemRepository` |
| `ProductLookupGateway` | `suspend fun lookupByBarcode(barcode): Product?` | `OpenFoodFactsGateway` |
| `RecipeSuggestionGateway` | `suspend fun suggestRecipes(ingredients): List<RecipeSuggestion>` | `SmartRecipeSuggestionGateway` |
| `NotificationScheduler` | Schedule/cancel the daily expiry check | `WorkManagerNotificationScheduler` |
| `UserPreferencesRepository` | `Flow`-based read + `suspend` write for user settings | `DataStoreUserPreferencesRepository` |

### Use Cases

Each use case is a single-responsibility class with an `operator fun invoke()` entry point. They are the only code permitted to orchestrate multiple ports.

| Use Case | Behaviour |
|---|---|
| `AddPantryItemUseCase` | Validates name (non-blank) and quantity (> 0), builds `PantryItem`, calls `repository.save()` |
| `UpdatePantryItemUseCase` | Same validation, fetches existing to preserve `addedAt`, calls `repository.update()` |
| `DeletePantryItemUseCase` | Delegates to `repository.delete(id)` |
| `ObserveAllItemsUseCase` | Returns `repository.observeAll()` as a `Flow` |
| `ObserveItemsByLocationUseCase` | Returns `repository.observeByLocation(location)` |
| `GetExpiringItemsUseCase` | `flatMapLatest` over `observeExpiryWarningDays()` preference flow, queries `observeExpiringSoon(days)` |
| `LookupProductUseCase` | Calls `ProductLookupGateway`, wraps result in a sealed `Found/NotFound/Error` type |
| `SuggestRecipesUseCase` | Collects all pantry items sorted by expiry proximity, delegates ingredient list to `RecipeSuggestionGateway` |
| `GenerateShoppingListUseCase` | Collects all items, classifies each as `EXPIRED`, `EXPIRING_SOON`, or `LOW_QUANTITY`, deduplicates by `name|location` key keeping highest-priority reason |

### Testing the Domain

Because the domain has no Android dependency, all use cases are tested with hand-written in-memory fakes on the JVM:

- `FakePantryItemRepository` — backed by `MutableStateFlow<Map<Long, PantryItem>>`
- `FakeUserPreferencesRepository` — backed by individual `MutableStateFlow`s with defaults

Test files are in `core/domain/src/test/` and run with `./gradlew :core:domain:test`.

---

## 6. Infrastructure Layer

### `:core:database` — Room

**Schema:**

| Column | Type | Notes |
|---|---|---|
| `id` | `INTEGER` PK autoincrement | Maps to `PantryItemId` |
| `barcode` | `TEXT` nullable | Raw barcode string |
| `name` | `TEXT` | Item name |
| `quantity_amount` | `INTEGER` | |
| `quantity_unit` | `TEXT` | `QuantityUnit.name` (enum name stored as string) |
| `storage_location` | `TEXT` | `StorageLocation.name` |
| `best_before_date` | `INTEGER` nullable | `LocalDate.toEpochDays()` |
| `added_at` | `INTEGER` | `Instant.toEpochMilliseconds()` |
| `image_url` | `TEXT` nullable | |
| `notes` | `TEXT` nullable | |

`DateConverters` handles `LocalDate ↔ Long` (epoch days) and `Instant ↔ Long` (epoch millis).

`EntityMappers` (object) contains the `toDomain()` and `toEntity()` mapping functions. The adapter in `:core:data` (`RoomPantryItemRepository`) references these functions — the database module does not know about the data module.

The `PantryItemDao` `observeExpiringSoon` query uses an epoch day cutoff:
```sql
SELECT * FROM pantry_items
WHERE best_before_date IS NOT NULL
AND best_before_date <= :cutoffEpochDay
ORDER BY best_before_date ASC
```
This covers both already-expired items (where the date is in the past) and items expiring within the threshold window.

### `:core:network` — Retrofit

Two independent Retrofit instances, both configured with `kotlinx.serialization` converter and `Json { ignoreUnknownKeys = true }`:

**Open Food Facts** (`https://world.openfoodfacts.org/`)
- Endpoint: `GET api/v2/product/{barcode}.json`
- Required header: `User-Agent: PantryTracker/1.0` (API terms of service)
- Response field `status: 1` = found, `status: 0` = not found
- Key fields used: `product_name`, `brands`, `image_front_url`, `ingredients_text`, `categories`

**TheMealDB** (`https://www.themealdb.com/api/json/v1/1/`)
- `GET filter.php?i={ingredient}` — returns `List<MealSummary>` (id + name + thumbnail)
- `GET lookup.php?i={mealId}` — returns full `MealDetail` (instructions + 20 ingredient fields)

### `:core:data` — Adapters and DI

This module is the glue layer. It contains no business logic — only the adapter classes and the three Hilt DI modules that wire everything together.

**Hilt modules in `:core:data:di`:**

| Module | Provides |
|---|---|
| `InfrastructureModule` | `PantryDatabase`, `OpenFoodFactsApi`, `TheMealDbApi` |
| `DataModule` | Binds the four domain ports to their concrete adapter implementations |
| `UseCaseModule` | Provides all nine use cases as `@Singleton` instances |

**`SmartRecipeSuggestionGateway`** implements a two-tier strategy:
1. Fans out concurrent `filterByIngredient` calls for the top 5 pantry ingredients using `async`/`awaitAll`
2. Deduplicates meal IDs by query hit count (higher count = more ingredients matched)
3. Fetches full meal detail for the top 10 meal IDs in parallel
4. On any network failure, catches the exception and falls back to `fetchFromLocalFallback()`, which reads `recipes.json` from the assets folder and performs string-containment matching

**`DataStoreUserPreferencesRepository`** uses the Preferences DataStore (not Proto DataStore). Defaults: expiry warning = 3 days, notification hour = 9, notifications enabled = true.

### `:core:notifications` — WorkManager

`ExpiryCheckWorker` is a `CoroutineWorker` injected with `@HiltWorker`/`@AssistedInject`. It:
1. Reads `expiryWarningDays` from `UserPreferencesRepository`
2. Fetches the expiring items window from `PantryItemRepository`
3. Splits into `expired` (date < today) and `expiringSoon` (date in today..today+threshold)
4. Fires separate notifications per category via `ExpiryNotifier`
5. Retries up to 3 times on failure before marking the work as failed

`WorkManagerNotificationScheduler` schedules a `PeriodicWorkRequest` with a 1-day repeat interval. The initial delay is calculated to the next occurrence of the user-configured hour. It uses `ExistingPeriodicWorkPolicy.UPDATE` so changing the notification time immediately reschedules.

`PantryApplication` implements `Configuration.Provider` to supply a `HiltWorkerFactory` — this is required for `@HiltWorker` injection to function. It also calls `notificationScheduler.scheduleExpiryCheck()` on app start (idempotent due to `UPDATE` policy).

### `:core:designsystem` — Material 3 Theme

`PantryTrackerTheme` uses Material You dynamic colour on Android 12+ (`Build.VERSION.SDK_INT >= S`), falling back to a hand-crafted green/amber/clay palette on older devices.

Semantic colour constants for expiry status are defined in `Color.kt`:
- `ExpiryExpiredRed` / `ExpiryExpiredRedContainer`
- `ExpiryWarnAmber` / `ExpiryWarnAmberContainer`
- `ExpiryOkGreen` / `ExpiryOkGreenContainer`

Shared components:
- `ExpiryStatusChip` — a colour-coded `SuggestionChip` with `ExpiryStatus.EXPIRED / EXPIRING_SOON / OK`
- `LoadingScreen` — centred `CircularProgressIndicator`
- `ErrorScreen` — centred error message in `MaterialTheme.colorScheme.error`
- `EmptyScreen` — centred placeholder message in `onSurfaceVariant`

---

## 7. Feature Layer

Each feature module follows the same internal structure: `UiState.kt`, `ViewModel.kt`, `Screen.kt`, `Route.kt`. The `Route` composable is the public entry point — it creates the ViewModel via `hiltViewModel()` and bridges state to the screen. The `Screen` composable is stateless and takes pure data/callback parameters, making it independently previewable.

### `feature:pantrylist`

**`PantryListViewModel`** combines two flows — `observeAllItems()` and `getExpiringItems()` — using `combine`. Items are mapped to `PantryItemUiModel` (with formatted quantity text and human-readable expiry label) and grouped by `StorageLocation`. The ViewModel stores the last deleted item for undo support: before deleting, it snapshots the item via `observeAllItems().first()`, then exposes an `undoDelete()` function that re-saves via `AddPantryItemUseCase`.

**`PantryListScreen`** renders a `TabRow` for FRIDGE / FREEZER / PANTRY. Each tab contains a `LazyColumn` with `SwipeToDismissBox` on each item. A `SnackbarHost` shows an "Undo" action after deletion. Items display an `ExpiryStatusChip` for at-a-glance date status.

**`PantryItemUiModelMapper`** (`PantryItem.toUiModel(today: LocalDate)`) contains the presentation logic for human-readable expiry labels and `ExpiryUiStatus` classification, keeping this logic out of both the domain and the ViewModel.

### `feature:additem`

The primary flow is barcode-first: the screen opens with a live camera scanner powered by ML Kit and CameraX.

**`BarcodeAnalyzer`** implements `ImageAnalysis.Analyzer`. It is configured for EAN-13, EAN-8, UPC-A, UPC-E, and CODE-128 formats. A 2-second debounce (`lastDetectedBarcode` + `lastDetectionTimeMillis`) prevents repeated firing on the same label. `imageProxy.close()` is always called in `addOnCompleteListener` to prevent camera stalling.

**`BarcodeScannerScreen`** requests `CAMERA` permission before showing the viewfinder. If denied, it shows a rationale card. The camera preview is a `PreviewView` wrapped in `AndroidView`. A Canvas-drawn overlay creates a dimmed scrim with a transparent scan window.

On barcode detection, `AddItemViewModel.onBarcodeDetected()` calls `LookupProductUseCase` and pre-fills the form fields (`name`, `imageUrl`, `barcode`) on success.

**`AddItemScreen`** is a scrollable form with:
- Barcode section card (shows scanner state inline)
- Name field (with validation error display)
- Quantity amount + unit dropdown
- Storage location `FilterChip` row
- Best-before `DatePickerDialog` (Material 3)
- Notes field
- Full-width save button (disabled while saving)

### `feature:expiry`

**`ExpiryViewModel`** combines four flows: the expiring items stream, and the three preference flows (warning days, notification hour, notification enabled). Items are split with `partition` into `expired` and `expiringSoon` lists for the UI.

**`ExpiryDashboardScreen`** uses a `LazyColumn` with `stickyHeader` separators for the two item categories, colour-coded card backgrounds, and a "Notifications" settings card at the bottom with:
- A `Switch` for enabling/disabling notifications
- A `FilterChip` row as a segmented selector for warning threshold (1 / 3 / 5 / 7 days)
- A time picker row (using `AlertDialog` wrapping Material 3 `TimePicker`)

When the user changes the notification hour, `ExpiryViewModel.setNotificationHour()` persists the value to DataStore and immediately calls `notificationScheduler.scheduleExpiryCheck()` with the new hour, replacing the existing WorkManager job.

### `feature:recipes`

**`RecipesViewModel`** calls `SuggestRecipesUseCase` on init and exposes a `refresh()` function. The use case internally sorts pantry ingredients by days-until-expiry so items at risk are prioritised in the TheMealDB queries.

**`RecipesScreen`** uses `PullToRefreshBox`. Each `RecipeCard` is expandable on tap — collapsed shows thumbnail (`AsyncImage`), title, and match count chip; expanded adds matched ingredients (green chips), missing ingredients (amber chips), full instructions, and an optional source URL link.

### `feature:shoppinglist`

**`GenerateShoppingListUseCase`** is the sole source of shopping list data. It performs a single pass over all pantry items, classifying each with `EXPIRED` (date < today), `EXPIRING_SOON` (date <= today + threshold), or `LOW_QUANTITY` (amount <= 1). Deduplication by `name|location` key ensures the same item is not listed twice, with `EXPIRED` taking priority.

**`ShoppingListScreen`** groups items by `StorageLocation` with sticky headers. The share button builds a plain-text representation and fires `Intent.ACTION_SEND` via a chooser.

---

## 8. Application Layer

### `PantryApplication`

The root `Application` class, annotated `@HiltAndroidApp`. It:
1. Implements `Configuration.Provider` to supply `HiltWorkerFactory` — required for `@HiltWorker` injection
2. Creates notification channels via `ExpiryNotifier.createNotificationChannels()` (idempotent)
3. Reads the user's saved notification hour from DataStore and calls `scheduleExpiryCheck()` on every app start (WorkManager deduplicates via `ExistingPeriodicWorkPolicy.UPDATE`)

### `MainActivity`

Single-Activity architecture. Calls `enableEdgeToEdge()` and sets the content to `PantryTrackerTheme { PantryApp() }`.

### Navigation

`PantryNavHost` defines the `NavHost` with five destinations. `PantryApp` composes the `Scaffold` with a `NavigationBar` that hides itself on the Add Item and Item Detail routes (detected by checking `currentDestination?.route`).

Bottom navigation items and their routes:

| Tab | Route | Icon |
|---|---|---|
| Pantry | `pantry_list` | `Home` |
| Expiry | `expiry` | `DateRange` |
| Recipes | `recipes` | `Restaurant` |
| Shopping | `shopping_list` | `List` |

### `HiltTestRunner`

`AndroidJUnitRunner` subclass in `src/androidTest/` that substitutes `HiltTestApplication` for the real `Application` class during instrumented tests, enabling Hilt DI in the test environment.

---

## 9. Data Flow Walkthroughs

### Adding an Item via Barcode Scan

```
User opens Add Item
  → BarcodeScannerScreen starts CameraX + BarcodeAnalyzer
  → ML Kit detects EAN-13 barcode (e.g. "5000112548167")
  → BarcodeAnalyzer.onBarcodeDetected("5000112548167")
  → AddItemViewModel.onBarcodeDetected("5000112548167")
      → barcodeScanState = Loading
      → LookupProductUseCase(Barcode("5000112548167"))
          → ProductLookupGateway.lookupByBarcode(barcode)
              → OpenFoodFactsGateway calls Retrofit
              → GET https://world.openfoodfacts.org/api/v2/product/5000112548167.json
              → status=1, product found
              → maps NetworkProduct → Product domain entity
          → returns Product
      → LookupProductUseCase.Result.Found(product)
      → barcodeScanState = Found(product)
      → formState updated with product.name, product.imageUrl, barcode
  → User confirms/edits form, taps Save
  → AddItemViewModel.saveItem()
      → AddPantryItemUseCase(name, quantity, location, barcode, bestBeforeDate)
          → validates: name non-blank, quantity > 0
          → builds PantryItem(id=PantryItemId(0), ...)
          → PantryItemRepository.save(item)
              → RoomPantryItemRepository.save()
              → dao.insert(entity) → returns generated Long id
          → returns PantryItemId(generatedId)
      → AddPantryItemUseCase.Result.Success(id)
  → saveResult = Saved
  → LaunchedEffect triggers onNavigateBack()
```

### Daily Expiry Notification

```
WorkManager fires ExpiryCheckWorker at configured hour (default 09:00)
  → reads expiryWarningDays from UserPreferencesRepository (DataStore)
  → calls PantryItemRepository.observeExpiringSoon(withinDays=N).first()
      → Room query: best_before_date <= (today.toEpochDays() + N)
  → splits results into expired (date < today) and expiringSoon (date in range)
  → ExpiryNotifier.showExpiredNotification(expiredList)
      → posts to CHANNEL_EXPIRED (IMPORTANCE_HIGH)
  → ExpiryNotifier.showExpiringSoonNotification(expiringSoonList)
      → posts to CHANNEL_EXPIRING_SOON (IMPORTANCE_DEFAULT)
  → returns Result.success()

If an exception occurs:
  → runAttemptCount < 3 → Result.retry() (WorkManager backs off and retries)
  → runAttemptCount >= 3 → Result.failure()
```

### Recipe Suggestions

```
User navigates to Recipes tab
  → RecipesViewModel.init() → loadRecipes()
  → SuggestRecipesUseCase()
      → pantryRepository.observeAll().first()
      → sorts items by daysUntilExpiry ascending (expiring items first)
      → maps to lowercased distinct ingredient name list
      → RecipeSuggestionGateway.suggestRecipes(ingredients)
          → SmartRecipeSuggestionGateway.fetchFromApi(ingredients)
              → takes first 5 ingredients
              → fans out 5 concurrent TheMealDB /filter.php calls
              → scores meal IDs by query-hit count
              → takes top 10 meal IDs
              → fans out 10 concurrent /lookup.php calls for full detail
              → for each MealDetail: compares allIngredients() against pantry list
              → returns List<RecipeSuggestion> sorted by matchScore desc
          → on any exception: fetchFromLocalFallback(ingredients)
              → reads assets/recipes.json
              → string-containment match against ingredient list
              → returns top 10 by matchScore, filtered to >= 0.3 match
  → RecipesViewModel.uiState = Success(recipes)
  → RecipesScreen renders recipe cards
```

### Shopping List Generation

```
User navigates to Shopping tab
  → ShoppingListViewModel.init() → loadShoppingList()
  → GenerateShoppingListUseCase()
      → reads today's date (Clock.System)
      → reads expiryWarningDays from UserPreferencesRepository
      → pantryRepository.observeAll().first()
      → for each item:
          key = "${name.lowercase()}|${storageLocation.name}"
          if bestBeforeDate < today         → reason = EXPIRED   (priority 3)
          elif bestBeforeDate <= today+days → reason = EXPIRING_SOON (priority 2)
          elif quantity.amount <= 1         → reason = LOW_QUANTITY  (priority 1)
          else skip
          if key already in map: keep only if new reason.priority > existing.priority
      → sort by priority desc, then location ordinal, then name
      → returns List<ShoppingItem>
  → ShoppingListViewModel.uiState = Success(groupBy storageLocation)
  → ShoppingListScreen renders grouped list with sticky headers
```

---

## 10. External Services

### Open Food Facts

- **URL:** `https://world.openfoodfacts.org/api/v2/product/{barcode}.json`
- **Authentication:** None required
- **Required header:** `User-Agent: PantryTracker/1.0 (https://github.com/MarcusWT/pantry-tracker)`
- **Key response fields:** `status` (1=found, 0=not found), `product.product_name`, `product.brands`, `product.image_front_url`, `product.ingredients_text`, `product.categories`
- **Failure handling:** `runCatching { ... }.getOrNull()` — any network error or parse error returns `null`, triggering the manual entry fallback in the UI
- **Coverage:** Excellent for UK/EU grocery items, good for US/AU

### TheMealDB

- **URL:** `https://www.themealdb.com/api/json/v1/1/`
- **Authentication:** None required (free tier, no key)
- **Endpoints used:**
  - `GET filter.php?i={ingredient}` — filter meals by ingredient
  - `GET lookup.php?i={mealId}` — fetch full meal detail
- **Ingredient fields:** `strIngredient1` through `strIngredient20` (TheMealDB's fixed-width schema). `MealDetail.allIngredients()` collects all non-blank values.
- **Failure handling:** Any exception in `fetchFromApi()` is caught by `runCatching`, triggering `fetchFromLocalFallback()` transparently

### Bundled Recipe Fallback

`core/data/src/main/assets/recipes.json` contains 15 common recipes in the format:
```json
{ "id": "local_001", "title": "...", "ingredients": ["eggs", "..."], "instructions": "..." }
```
This is loaded and parsed on the IO dispatcher. No network required.

---

## 11. Notification System

### Channels

| Channel ID | Name | Importance | Used For |
|---|---|---|---|
| `expiry_soon` | Expiring Soon | DEFAULT | Items within the warning threshold |
| `expiry_expired` | Expired Items | HIGH | Items past best-before date |

Channels are created in `ExpiryNotifier.createNotificationChannels()`, called from `PantryApplication.onCreate()`. Channel creation is idempotent — safe to call on every app start.

### Scheduling

- `WorkManagerNotificationScheduler.scheduleExpiryCheck(hourOfDay, minuteOfHour)` creates a `PeriodicWorkRequestBuilder<ExpiryCheckWorker>` with a 1-day repeat interval.
- Initial delay is calculated as milliseconds until the next occurrence of the given hour on the current or next day.
- Tagged with `"expiry_check_periodic"` and registered with `ExistingPeriodicWorkPolicy.UPDATE`.
- WorkManager guarantees execution across reboots and app updates without a `BOOT_COMPLETED` receiver.

### Permissions

`POST_NOTIFICATIONS` permission is declared in `AndroidManifest.xml`. Feature modules request it at runtime (required on API 33+). The `ExpiryDashboardScreen` provides the notification settings toggle to guide users.

---

## 12. Technology Stack Reference

| Category | Library | Version |
|---|---|---|
| Language | Kotlin | 2.1.0 |
| Build system | Android Gradle Plugin | 8.7.0 |
| Symbol processing | KSP | 2.1.0-1.0.29 |
| UI toolkit | Jetpack Compose BOM | 2025.06.00 |
| Material design | Material 3 | (via BOM) |
| Dependency injection | Hilt | 2.52 |
| Local database | Room | 2.7.0 |
| Background work | WorkManager | 2.10.0 |
| Camera | CameraX | 1.4.2 |
| Barcode scanning | ML Kit Barcode Scanning (bundled) | 17.3.0 |
| HTTP client | Retrofit + OkHttp | 2.11.0 / 4.12.0 |
| JSON serialization | kotlinx.serialization | 1.7.3 |
| Image loading | Coil 3 | 3.1.0 |
| Navigation | Compose Navigation | 2.8.5 |
| User preferences | Jetpack DataStore (Preferences) | 1.1.1 |
| Date/time | kotlinx-datetime | 0.6.1 |
| Async | Kotlin Coroutines + Flow | 1.9.0 |
| Testing (unit) | JUnit 4, MockK, Turbine | 4.13.2 / 1.13.13 / 1.2.0 |
| Testing (UI) | Espresso, Compose Test | 3.6.1 / (via BOM) |
| Min SDK | API 26 (Android 8.0) | — |
| Target SDK | API 35 | — |
