# Pantry Tracker — Implementation Plan

## Overview

A Kotlin-native Android application for tracking food items across Fridge, Freezer, and Pantry storage locations. Core features include best-before/use-by date tracking with expiry alerts, recipe suggestions based on pantry contents, and an auto-generated shopping summary.

The application uses **Hexagonal Architecture (Ports and Adapters)** with compiler-enforced boundaries via Gradle modules. The `:core:domain` module is declared with `kotlin("jvm")` (not `com.android.library`), making it physically impossible to import any Android class into the domain layer.

---

## Architecture

```
Compose UI → ViewModel (Primary Adapter)
                   ↓ calls use cases
             DOMAIN CORE (pure Kotlin)
                   ↓ domain-defined ports (interfaces)
    Room ┤  Retrofit ┤  WorkManager ┤  CameraX/MLKit ┤  DataStore
 (adapters implemented in :core:data, :core:database, :core:network, :core:notifications)
```

**Dependency rule:** Arrows always point inward. The domain knows nothing about Room, Retrofit, Hilt, Compose, or any Android framework class. Only adapters know about those.

---

## Module Structure (11 modules)

```
pantry-tracker/
├── app/                        # Wiring only — navigation graph, Hilt root, Application class
│
├── core/
│   ├── domain/                 # kotlin("jvm") — entities, ports (interfaces), use cases
│   ├── data/                   # Adapters: binds domain ports to Room/Retrofit/DataStore impls
│   ├── database/               # Room DB, entities, DAOs, type converters, migrations
│   ├── network/                # Retrofit API interfaces, DTOs (Open Food Facts, TheMealDB)
│   ├── notifications/          # WorkManager worker, ExpiryNotifier, notification channels
│   ├── designsystem/           # Material 3 theme, colour palette, typography, shared Compose components
│   └── common/                 # Coroutine dispatchers, Result wrappers, extension functions
│
└── feature/
    ├── pantrylist/             # Main list screen, tabbed by storage location
    ├── additem/                # Barcode scan (primary) + manual entry fallback
    ├── expiry/                 # Expiry dashboard + notification settings
    ├── recipes/                # Recipe suggestions (TheMealDB + offline fallback)
    └── shoppinglist/           # Auto-generated from expiry + low quantity
```

### Module Dependency Graph

```
app              → feature:*,      core:*
feature:X        → core:domain,    core:designsystem,  core:common
core:data        → core:domain,    core:database,      core:network,  core:common
core:database    → core:domain,    core:common
core:network     → core:common
core:notifications → core:domain,  core:common
core:designsystem  → (none — Compose only)
core:common        → (none — pure Kotlin stdlib + coroutines)
core:domain        → (none — pure Kotlin stdlib + kotlinx-datetime + coroutines-core)
```

---

## Technology Stack

| Concern | Technology | Version |
|---|---|---|
| Language | Kotlin | 2.1.0 |
| UI | Jetpack Compose + Material 3 | BOM 2025.06.00 |
| Dependency Injection | Hilt (+ HiltWorker) | 2.52 |
| Local Database | Room | 2.7.0 |
| Async | Kotlin Coroutines + Flow | 1.9.0 |
| Background Work | WorkManager | 2.10.0 |
| Barcode Scanning | ML Kit Barcode Scanning (bundled) | 17.3.0 |
| Camera | CameraX | 1.4.2 |
| Networking | Retrofit + OkHttp | 2.11.0 |
| JSON Serialization | Kotlin Serialization | 1.7.3 |
| Image Loading | Coil 3 | 3.1.0 |
| Navigation | Compose Navigation | 2.8.0 |
| Preferences | Jetpack DataStore | 1.1.1 |
| Date/Time | kotlinx-datetime | 0.6.1 |
| Static Analysis | Detekt | 1.23.7 |
| Min SDK | API 26 (Android 8.0) | — |
| Target SDK | API 35 | — |
| Build System | Gradle (Kotlin DSL) + Version Catalog | AGP 8.7.0 |

---

## Domain Layer

### Entities

```
PantryItem
  id: PantryItemId       (inline value class wrapping Long)
  barcode: Barcode?      (inline value class wrapping String)
  name: String
  quantity: Quantity     (amount: Int, unit: QuantityUnit)
  storageLocation: StorageLocation   (FRIDGE | FREEZER | PANTRY)
  bestBeforeDate: LocalDate?
  addedAt: Instant

Product  (result of barcode lookup)
  barcode: Barcode
  name: String
  brand: String?
  imageUrl: String?
  ingredients: List<String>
  category: String?

RecipeSuggestion
  title: String
  matchedIngredients: List<String>
  missingIngredients: List<String>
  instructions: String?
  sourceUrl: String?
  thumbnailUrl: String?

ShoppingItem
  name: String
  storageLocation: StorageLocation
  reason: ShoppingReason   (EXPIRED | EXPIRING_SOON | LOW_QUANTITY)
  currentQuantity: Int?
  bestBeforeDate: LocalDate?
```

### Domain Ports (Driven / Outbound Interfaces)

```kotlin
interface PantryItemRepository {
    fun observeAll(): Flow<List<PantryItem>>
    fun observeByLocation(location: StorageLocation): Flow<List<PantryItem>>
    fun observeExpiringSoon(withinDays: Int): Flow<List<PantryItem>>
    suspend fun getById(id: PantryItemId): PantryItem?
    suspend fun save(item: PantryItem): PantryItemId
    suspend fun update(item: PantryItem)
    suspend fun delete(id: PantryItemId)
}

interface ProductLookupGateway {
    suspend fun lookupByBarcode(barcode: Barcode): Product?
}

interface RecipeSuggestionGateway {
    suspend fun suggestRecipes(availableIngredients: List<String>): List<RecipeSuggestion>
}

interface NotificationScheduler {
    fun scheduleExpiryCheck(hourOfDay: Int, minuteOfHour: Int)
    fun cancelAll()
}

interface UserPreferencesRepository {
    fun observeExpiryWarningDays(): Flow<Int>           // default: 3
    fun observeNotificationHour(): Flow<Int>            // default: 9
    fun observeNotificationEnabled(): Flow<Boolean>     // default: true
    suspend fun setExpiryWarningDays(days: Int)
    suspend fun setNotificationHour(hour: Int)
    suspend fun setNotificationEnabled(enabled: Boolean)
}
```

### Use Cases

```kotlin
AddPantryItemUseCase        // validates quantity > 0, creates PantryItem, saves via repository
UpdatePantryItemUseCase     // validates, updates existing item
DeletePantryItemUseCase     // deletes by PantryItemId
ObserveAllItemsUseCase      // returns Flow<List<PantryItem>> sorted by bestBeforeDate asc
ObserveItemsByLocationUseCase  // returns Flow<List<PantryItem>> filtered by StorageLocation
GetExpiringItemsUseCase     // returns Flow<List<PantryItem>> expiring within threshold days
SuggestRecipesUseCase       // collects distinct ingredient names from pantry, delegates to gateway
GenerateShoppingListUseCase // collects expired items + items with quantity <= 1, returns List<ShoppingItem>
LookupProductUseCase        // delegates to ProductLookupGateway, wraps result in sealed class
```

---

## Infrastructure Adapters

### :core:database

- `PantryItemEntity` — Room entity mirroring `PantryItem` fields with type-safe conversions
- `PantryItemDao` — `@Query` methods returning `Flow<>` and `suspend` functions
- `PantryDatabase` — `@Database` class with migration support
- `DateConverters` — `LocalDate` ↔ epoch day `Long`, `Instant` ↔ epoch millis `Long`

### :core:network

**Open Food Facts** (`https://world.openfoodfacts.org/api/v2/product/{barcode}.json`)
- Free, no API key required
- User-Agent header required (app identification)
- Returns: `product_name`, `brands`, `image_front_url`, `ingredients_text`, `categories`
- `status: 1` = found, `status: 0` = not found

**TheMealDB** (`https://www.themealdb.com/api/json/v1/1/`)
- Free tier, no API key required
- `/filter.php?i={ingredient}` — search meals by ingredient
- `/lookup.php?i={mealId}` — full meal detail (instructions, all ingredients)

### :core:data

| Domain Port | Adapter Class | Backing Technology |
|---|---|---|
| `PantryItemRepository` | `RoomPantryItemRepository` | Room + Flow |
| `ProductLookupGateway` | `OpenFoodFactsGateway` | Retrofit |
| `RecipeSuggestionGateway` | `SmartRecipeSuggestionGateway` | Composite: TheMealDB primary, local JSON fallback |
| `NotificationScheduler` | `WorkManagerNotificationScheduler` | WorkManager PeriodicWork |
| `UserPreferencesRepository` | `DataStoreUserPreferencesRepository` | Jetpack DataStore (Preferences) |

The `SmartRecipeSuggestionGateway` composite:
1. Checks network availability
2. If online: queries TheMealDB for each distinct pantry ingredient, deduplicates and ranks results
3. If offline (or network failure): falls back to bundled local recipe JSON in assets

### :core:notifications

- `ExpiryCheckWorker` — `CoroutineWorker` injected via `@HiltWorker`; queries `PantryItemRepository` for expiring/expired items, fires notifications via `ExpiryNotifier`
- `ExpiryNotifier` — builds and posts `NotificationCompat` notifications
- Two notification channels: `expiry_soon` (IMPORTANCE_DEFAULT), `expiry_expired` (IMPORTANCE_HIGH)
- WorkManager `PeriodicWorkRequest` with 1-day interval, `setInitialDelay` calculated to target user-configured time

---

## Screens & Navigation

| Route | Screen | Description |
|---|---|---|
| `/pantry` | **Pantry List** | Tabs: FRIDGE / FREEZER / PANTRY. Items sorted by bestBeforeDate ascending. Colour-coded expiry chips (red = expired, amber = expiring within threshold, green = ok). Expiry badge count in top app bar. FAB opens Add Item. Swipe-to-delete with undo snackbar. |
| `/pantry/{id}` | **Item Detail / Edit** | Full item view. All fields editable in-place. Delete action with confirmation dialog. |
| `/add-item` | **Add Item** | Opens barcode scanner full-screen by default. On scan success → Open Food Facts lookup → pre-fill form. "Enter manually" toggle skips scanner. Date picker for best-before. Quantity stepper. Location chip selector (FRIDGE/FREEZER/PANTRY). |
| `/expiry` | **Expiry Dashboard** | Two sections: Expired (red) and Expiring Soon (amber). Shows item name, location, days until/since expiry. Notification settings inline: enable/disable toggle, warning threshold picker (1/3/5/7 days), notification time picker. |
| `/recipes` | **Recipe Suggestions** | Grid/list of recipe cards with matched ingredient count badge. Pull-to-refresh triggers new lookup. Tap card to expand: full instructions, matched ingredients (green) vs missing (grey). Offline banner shown when using fallback data. |
| `/shopping` | **Shopping Summary** | Auto-generated list grouped by storage location. Two sections: "Needs replacing" (expired) and "Running low" (quantity ≤ 1). Share button exports as plain text via `Intent.ACTION_SEND`. |
| `/settings` | **Settings** | Notification time (time picker), expiry warning days (segmented control: 1/3/5/7), notification on/off. |

### Navigation Graph

Bottom navigation bar with 4 tabs: Pantry, Expiry, Recipes, Shopping. Settings accessible via top bar icon. Add Item opened from FAB. Item Detail opened from item tap.

---

## Barcode Scanning

- **ML Kit Bundled** (`com.google.mlkit:barcode-scanning`) — offline, immediate availability, ~2.4 MB APK overhead
- Formats: `FORMAT_EAN_13`, `FORMAT_EAN_8`, `FORMAT_UPC_A`, `FORMAT_UPC_E`, `FORMAT_CODE_128`
- `ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST` backpressure strategy for performance
- 2-second debounce between scan events to prevent duplicate detections
- Compose `AndroidView` wrapping `PreviewView` for camera feed
- Scanning overlay with centred viewfinder rectangle
- `CAMERA` permission requested before opening scanner

---

## Expiry Notification System

- **WorkManager `PeriodicWorkRequest`** with 1-day repeat interval
- Initial delay calculated to target user-set hour (default: 09:00)
- Worker tagged `"expiry_check"` — `ExistingPeriodicWorkPolicy.KEEP` prevents duplicate scheduling
- `POST_NOTIFICATIONS` permission requested on first app launch (required API 33+)
- Worker injected with `PantryItemRepository` via `@HiltWorker` + `@AssistedInject`
- On configuration change (user changes notification time), old work is cancelled and rescheduled

---

## Recipe Suggestion System

**Phase 1 — TheMealDB + Local Fallback:**
1. Collect distinct item names from `PantryItemRepository`
2. For top 5 ingredients (prioritising expiring items first), query TheMealDB `/filter.php?i={ingredient}`
3. Deduplicate meal results across ingredient queries
4. For each unique meal ID, fetch full detail via `/lookup.php?i={mealId}`
5. Score each meal: matched ingredients / total ingredients (show ≥ 40% matches)
6. Sort by match score descending, return top 10

**Fallback (offline):** Bundled `recipes.json` in `core/data/src/main/assets/` with ~200 common recipes. Matched against pantry ingredients by lowercased string containment.

**Phase 2 (future, no domain/UI changes needed):** Cloud LLM gateway swapped in via a single Hilt `@Binds` change.

---

## Shopping List Generation

`GenerateShoppingListUseCase` produces `List<ShoppingItem>` by:
1. All items where `bestBeforeDate != null && bestBeforeDate < today` → `ShoppingReason.EXPIRED`
2. All items where `bestBeforeDate != null && bestBeforeDate <= today + 1` (expiring today/tomorrow) → `ShoppingReason.EXPIRING_SOON`
3. All items where `quantity.amount <= 1` → `ShoppingReason.LOW_QUANTITY`
4. Deduplicate by name+location (EXPIRED takes priority over LOW_QUANTITY)
5. Sort by `StorageLocation` then `reason` severity

---

## Testing Strategy

### :core:domain — Unit Tests (JVM, no Android)
- Every use case tested with hand-written fakes implementing domain ports
- Test all business rule branches (e.g. `AddPantryItemUseCase` rejects quantity ≤ 0)
- `FakePantryItemRepository`, `FakeProductLookupGateway`, `FakeRecipeSuggestionGateway`
- `kotlinx-coroutines-test` for `TestScope` and `advanceUntilIdle()`

### :feature:* — ViewModel Tests (JVM)
- ViewModels tested with fake use cases
- `StateFlow` values asserted using `turbine` library
- Covers: loading state, success state, error state, user actions

### :feature:* — Compose UI Tests (Android instrumented)
- Key screens: Pantry List (items render, expiry badges, swipe delete), Add Item (form validation), Expiry Dashboard
- `createComposeRule()` with `hiltAndroidRule` for DI
- Mock navigation verified via `TestNavHostController`

---

## Build Configuration

- **Version Catalog** (`gradle/libs.versions.toml`) — single source of truth for all dependency versions
- **Convention Plugins** (`build-logic/`) — shared Gradle configuration to avoid repetition across modules:
  - `pantry.android.library` — base config for all Android library modules
  - `pantry.android.feature` — library config + Compose + Hilt for all feature modules
  - `pantry.kotlin.library` — base config for pure Kotlin modules (`:core:domain`, `:core:common`)
  - `pantry.android.application` — app module config
- **Detekt** — static analysis with custom ruleset, runs in CI
- `local.properties` excluded from version control (SDK path, any future API keys)

---

## Implementation Sequence

| Step | Module | Description |
|---|---|---|
| 1 | Root | Gradle version catalog, settings.gradle, build-logic convention plugins, all module stubs |
| 2 | `:core:domain` | All entities, ports, use cases, unit tests |
| 3 | `:core:common` | Dispatchers provider, Result wrappers, extension functions |
| 4 | `:core:database` | Room schema, DAOs, type converters, PantryDatabase |
| 5 | `:core:network` | Retrofit setup, Open Food Facts client + DTOs, TheMealDB client + DTOs |
| 6 | `:core:data` | All adapters, Hilt DI modules, SmartRecipeSuggestionGateway, bundled recipes.json |
| 7 | `:core:notifications` | ExpiryCheckWorker, ExpiryNotifier, WorkManagerNotificationScheduler |
| 8 | `:core:designsystem` | Material 3 theme, colour tokens, typography, shared Compose components (ExpiryChip, ItemCard, etc.) |
| 9 | `feature:pantrylist` | PantryListViewModel, PantryListScreen, item list with tabs |
| 10 | `feature:additem` | BarcodeScannerScreen, AddItemViewModel, AddItemScreen with form |
| 11 | `feature:expiry` | ExpiryViewModel, ExpiryDashboardScreen, notification settings |
| 12 | `feature:recipes` | RecipesViewModel, RecipeSuggestionsScreen |
| 13 | `feature:shoppinglist` | ShoppingListViewModel, ShoppingListScreen, share action |
| 14 | `app` | NavGraph, bottom navigation, Hilt ApplicationComponent, Application class, AndroidManifest |

---

## Key Design Decisions

| Decision | Choice | Rationale |
|---|---|---|
| Architecture | Hexagonal (Ports & Adapters) | Domain isolation; adapter swapping requires zero domain/UI changes |
| Module boundaries | `:core:domain` as `kotlin("jvm")` | Compiler-enforced: Android classes cannot be imported in domain |
| Recipe suggestions | TheMealDB + local fallback | Free API (no key), offline resilience, swappable gateway |
| Product lookup | Open Food Facts | Free, no key, 2M+ products, excellent UK/EU coverage |
| Notifications | WorkManager PeriodicWork | Survives reboots and app updates; battery-safe |
| Barcode scanning | ML Kit bundled | Offline, immediate availability on first launch |
| Item entry primary flow | Barcode scan → auto-fill | Reduces friction for the common case |
| Expiry threshold | User-configurable (1/3/5/7 days) | Stored in DataStore, observed as Flow throughout |
| Shopping list | Auto-generated | Derived from existing domain data; no separate data store needed |
| Testing | Unit + ViewModel + Compose UI | Domain fully testable on JVM; UI tested at key interaction points |
