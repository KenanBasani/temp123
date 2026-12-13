# Conversation Recap: Translating OnlineStore (Kotlin CLI) to Android

## 1. Overview & Goal
The goal of this project is to translate an existing Kotlin console application (`package com.uni.projekat`, originally located in `Downloads/Projekti_i_pare_KENAN_BASANI_paisje_mobile/tosend/`) into a beginner-friendly Android XML/ViewBinding application under the package `com.example.onlinestore` and project name `OnlineStore`.

Rather than generating the entire app at once, we took an incremental, review-first approach—planning each layer (project setup, XML elements, layouts, adapters, ViewBinding, and Activity skeletons) before writing code.

---

## 2. Phase 1 — Project Rename & Domain Model Migration
We started from an empty Android Studio template project named `Restaurant` (`com.program.restaurant`).

- **Configuration, manifest, and resources updated:**
  - Updated `settings.gradle.kts` (`rootProject.name = "OnlineStore"`).
  - Updated `app/build.gradle.kts` (`namespace` and `applicationId` changed to `"com.example.onlinestore"`).
  - Updated `app/src/main/res/values/strings.xml` (`app_name` = `OnlineStore`), `themes.xml` and `values-night/themes.xml` (`Base.Theme.OnlineStore`, `Theme.OnlineStore`), and `AndroidManifest.xml`.
  - Moved `MainActivity.kt`, `ExampleUnitTest.kt`, and `ExampleInstrumentedTest.kt` from `com.program.restaurant` to `com.example.onlinestore` and deleted the old `com/program/restaurant` directories.
- **Domain models copied:**
  - Copied the 7 domain files (`Cart.kt`, `CartItem.kt`, `Customer.kt`, `OnlineStore.kt`, `Order.kt`, `OrderStatus.kt`, and `Product.kt`) into `app/src/main/java/com/example/onlinestore/` and changed their package declarations from `package com.uni.projekat` to `package com.example.onlinestore`.
  - Kept Android's existing `MainActivity.kt` (`AppCompatActivity`) instead of overwriting it with the CLI `fun main()` loop from `tosend/MainActivity.kt`, leaving the CLI file in Downloads as a reference.
- **Outer folder rename note:**
  - Windows locked the root directory `C:\Users\CoreTech\AndroidStudioProjects\Restaurant` (`Rename-Item` failed because another process held it open). All internal files, packages, and Gradle builds are updated to `OnlineStore` / `com.example.onlinestore`, and the outer folder only needs to be renamed on disk when Android Studio / IDE locks are closed.
- **Verification:** Confirmed zero stale `restaurant` / `com.program` / `com.uni.projekat` references and verified compilation with Gradle (`compileDebugKotlin`, `compileDebugUnitTestKotlin`, `compileDebugAndroidTestKotlin`).

---

## 3. Phase 2 — Screen Architecture & Beginner-Friendly XML Review
Before creating UI files, we mapped the 12 console menu options in the CLI `main()` function into Android screens:

- Initially proposed 3 screens (`Catalog`, `Cart & Checkout`, `Orders & Report`) using `Fragment`s and a `BottomNavigationView`.
- **XML Element Review:** You asked to stop and list all planned XML views and containers first, keeping everything beginner-friendly (avoiding `ConstraintLayout` and complex Material components). We agreed on basic views: `LinearLayout`, `RecyclerView`, `TextView`, `EditText`, `Button`, `RadioGroup`, `RadioButton`, and `View` (dividers).
- **Fragments vs. Separate Activities:** You decided **not** to use `Fragment`s and instead use separate `Activity` screens, asking whether screens register in the top-level Gradle file.
  - Clarified that Android `Activity` screens are registered in `app/src/main/AndroidManifest.xml` (`<activity ... />`), not in `build.gradle.kts`, and that shared in-memory state across Activities will live in a singleton (e.g., `StoreRepository`) rather than a single Activity-scoped `ViewModel`.
- **RecyclerView vs. Manual ScrollView:** You chose **Option A (`RecyclerView`)** and asked why 3 adapters were needed instead of 1.
  - Explained that each `RecyclerView` displays a different data type and row layout (`Product` with `-`/`+` quantity and Add to Cart, `CartItem` with Remove, and `Order` with Ship/Deliver/Cancel). Writing 3 small single-purpose adapters is simpler and cleaner for beginners than managing a single adapter with `getItemViewType()` and a `sealed class` wrapper.

---

## 4. Phase 3 — Initial XML Layouts (6 Files)
Without touching Kotlin logic yet, we created the first 6 XML layouts using basic `LinearLayout`s and kept `android:id="@+id/main"` on each screen's root container for edge-to-edge window insets:

- **Screen layouts:** `activity_main.xml` (Catalog), `activity_cart.xml` (Cart & Checkout), and `activity_orders.xml` (Orders & Report).
- **Row layouts:** `item_product.xml`, `item_cart.xml`, and `item_order.xml`.
- Verified resource merging and `R` generation via `:app:compileDebugKotlin`.

---

## 5. Phase 4 — RecyclerView Adapters & ViewBinding Migration
1. **Adapter walkthrough:** Reviewed the 4 building blocks of a `RecyclerView.Adapter` (constructor with data + callback, `ViewHolder`, `onCreateViewHolder`, and `onBindViewHolder` + `getItemCount` + `update...()`).
2. **Created the 3 adapters:** `ProductAdapter.kt`, `CartAdapter.kt`, and `OrderAdapter.kt` (confirming `androidx.recyclerview:recyclerview:1.2.1` was already available on the compile classpath).
   - `ProductAdapter` preserves per-product `-`/`+` quantity selections across scrolls via a `quantities` map.
   - `OrderAdapter` shows/hides `Ship`, `Deliver`, and `Cancel` buttons according to `Order.changeStatus()` rules (`CONFIRMED` -> Ship/Cancel; `SHIPPED` -> Deliver; `DELIVERED`/`CANCELLED` -> none).
3. **Migrated everything to ViewBinding:** Per your request to avoid `findViewById` everywhere:
   - Enabled `buildFeatures { viewBinding = true }` in `app/build.gradle.kts`.
   - Migrated `ProductAdapter.kt`, `CartAdapter.kt`, `OrderAdapter.kt`, and `MainActivity.kt` to `ItemProductBinding`, `ItemCartBinding`, `ItemOrderBinding`, and `ActivityMainBinding`.
   - Verified zero `findViewById` calls remained in `app/src`.
   - Explained where the individual `ViewHolder` view properties went: ViewBinding auto-generates a typed binding class for each XML layout, so the `ViewHolder` only stores `val binding` instead of manually calling `findViewById` for each child view.

---

## 6. Phase 5 — Adding the 4th Screen ("Add Item") & `SearchView`
You requested two layout updates before building Activity skeletons:

- **Catalog search bar upgrade (`activity_main.xml`):** Replaced the plain `EditText` + `Search` button row with a premade `androidx.appcompat.widget.SearchView` (`@+id/searchView`) alongside an `"Add Item"` `Button` (`@+id/btnAddProduct`) to open the new product form.
- **4th screen (`activity_add_product.xml`):** Created a simple form with:
  - Product Name (`EditText` `@+id/etProductName`)
  - Category (`Spinner` `@+id/spCategory`, to be populated from Kotlin later)
  - Price per Piece in EUR (`EditText` `@+id/etProductPrice`)
  - `Cancel` (`@+id/btnCancelAddProduct`) and `Add` (`@+id/btnSaveProduct`) buttons.
- Verified both layouts and generated binding classes with `:app:compileDebugKotlin`.

---

## 7. Phase 6 — Activity Scaffolding (Triggers + Blank Methods)
Before connecting `RecyclerView` data sources or business logic, we created the full Activity skeleton across all 4 screens using ViewBinding:

- **Updated `MainActivity.kt` (`ActivityMainBinding`):** Wired `searchView`, `rgCategory`, `btnAddProduct`, `btnNavCart`, and `btnNavOrders` to blank `// TODO` methods (`onSearchProducts`, `onCategorySelected`, `onAddToCart`, `openAddProductScreen`, `openCartScreen`, `openOrdersScreen`).
- **Created `CartActivity.kt` (`ActivityCartBinding`):** Wired `btnApplyDiscount`, `btnConfirmOrder`, `btnNavCatalog`, and `btnNavOrders` to blank methods (`onRemoveCartItem`, `onApplyDiscount`, `onConfirmOrder`, `updateCartSummary`, `openCatalogScreen`, `openOrdersScreen`).
- **Created `OrdersActivity.kt` (`ActivityOrdersBinding`):** Wired `btnFullReport`, `btnNavCatalog`, and `btnNavCart` to blank methods (`onChangeOrderStatus`, `onShowFullReport`, `updateOrdersSummary`, `openCatalogScreen`, `openCartScreen`).
- **Created `AddProductActivity.kt` (`ActivityAddProductBinding`):** Wired `btnCancelAddProduct` and `btnSaveProduct` plus `setupCategorySpinner()`, `onSaveProduct()`, and `onCancelAddProduct()`.
- **Registered `.CartActivity`, `.OrdersActivity`, and `.AddProductActivity` in `AndroidManifest.xml`** (`android:exported="false"`).
- Verified zero `findViewById` calls and clean `:app:compileDebugKotlin` compilation.

---

## 8. Current Inventory & Next Steps

### Files Currently in `com.example.onlinestore`
- **Domain models (7):** `Cart.kt`, `CartItem.kt`, `Customer.kt`, `OnlineStore.kt`, `Order.kt`, `OrderStatus.kt`, `Product.kt`
- **Adapters (3):** `ProductAdapter.kt`, `CartAdapter.kt`, `OrderAdapter.kt`
- **Activities (4):** `MainActivity.kt`, `CartActivity.kt`, `OrdersActivity.kt`, `AddProductActivity.kt`
- **Layouts (7):** `activity_main.xml`, `activity_cart.xml`, `activity_orders.xml`, `activity_add_product.xml`, `item_product.xml`, `item_cart.xml`, `item_order.xml`

### Remaining Steps to Make the App Interactive
1. Add `getOrders(): List<Order>` (and optionally `getCategories()` / next product ID helper) to `OnlineStore.kt`.
2. Create `StoreRepository.kt` (`object` singleton) holding the seeded `OnlineStore`, `Customer`, `Cart`, and `currentDiscount` across Activities.
3. Connect each `RecyclerView` (`LinearLayoutManager` + adapter) and implement the `// TODO` methods in all 4 Activities (`Intent` navigation, `Spinner` `ArrayAdapter`, input validation with `Toast`/`AlertDialog`, and refreshing lists on `onResume()`).
