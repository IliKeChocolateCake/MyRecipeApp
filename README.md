# MyRecipeApp (Android, Kotlin)

A simple Recipe Explorer app built for the Mobile Developer practical test, using Kotlin and Jetpack Compose with an MVVM structure and no third-party libraries.

**Author:** Elly Edward
**Submitted:** 14/12/2026

---

## Features

**Core requirements**

- **Recipe list:** every recipe shows an image, title, cuisine, difficulty, rating and total cooking time.
- **Recipe details:** tapping a recipe opens a details screen with a large image, rating and review count, prep and cook time, servings, calories per serving, numbered instructions, ingredients and tags.
- **Search:** queries the API's `q` parameter. It runs when the user presses the keyboard's search key, not on every keystroke.
- **Filter by difficulty:** client-side, on the recipes already fetched, with no extra API call.
- **Pull-to-refresh:** on the list screen.

**Bonus features**

- **Pagination and infinite scroll:** 10 recipes per page using `limit` and `skip`.
- **Error handling:** a clear message with a Retry button when the first load fails, and a separate inline message with Retry when loading the next page fails (the existing list stays on screen).

**Extras**

- Pink Material 3 theme with light and dark modes.
- Empty state ("No recipes match.") when search or a filter returns nothing.
- Back gesture and back button return from the details to the list.

## Tech Stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM (`ViewModel` with `StateFlow`) |
| Async | Kotlin coroutines |
| Networking | `HttpURLConnection` (built in) |
| JSON | `org.json` (built in) |
| Images | `BitmapFactory` with a small in-memory `LruCache` |

**No third-party libraries are used.** Everything above ships with Android or is part of the standard Jetpack/Compose setup that comes with a new Android Studio project.

## Architecture

```
com.example.myrecipeapp/
  data/
    model/        Recipe, (also inside: RecipePage)
    repository/   RecipeRepository (API calls and JSON parsing)
  viewmodel/      RecipeViewModel, UiState
  ui/
    RecipeListScreen.kt
    RecipeDetailScreen.kt
    RecipeImage.kt
    theme/        colors and Material theme
  MainActivity.kt
```

- **Model:** plain Kotlin data classes. `RecipePage` wraps a page of recipes with the API's `total`, which pagination uses to know when to stop.
- **Repository:** the only place that knows about HTTP and JSON. It runs on `Dispatchers.IO` and throws on non-200 responses or network failures.
- **ViewModel:** holds all screen state and logic: loading, search, difficulty filter, refresh, pagination. The UI only reads state and calls functions.
- **UI:** composables that display state and report events. They contain no networking or filtering logic.

State is exposed as a sealed `UiState` (`Loading`, `Success`, `Error`), so each screen condition is handled explicitly.

## API

Data comes from DummyJSON:

- All recipes: `https://dummyjson.com/recipes`
- First page: `https://dummyjson.com/recipes?limit=10&skip=0`
- Next pages: `...?limit=10&skip=10`, then `skip=20`, and so on
- Search: `https://dummyjson.com/recipes/search?q=<query>`

## Getting Started

**Requirements**

- Android Studio (current stable version)
- An Android device or emulator, minSdk [confirm in `app/build.gradle.kts`]
- An internet connection (the app uses the `INTERNET` permission)

**Run**

1. Open the project folder in Android Studio.
2. Wait for the first Gradle sync to finish. This can take a while on a first run.
3. Select a device or emulator and press **Run**.

I tested on a physical Android phone.

## Assumptions and Design Decisions

- **Search runs on submit,** so the API is not called for every letter typed. Clearing the search reloads the first page.
- **Search is not paginated.** The search endpoint returns every match in one response, so paging only applies to the normal list.
- **The difficulty filter is client-side** (as required), so it only covers the recipes loaded so far. With pagination, more matches may appear as further pages load.
- **Difficulty chips are built from the loaded data,** not hardcoded, so the filter always matches what the API actually returns.
- **Pagination uses `skip` equal to the number of recipes already loaded,** and results are de-duplicated by id. Paging stops when the loaded count reaches the API's `total`. Pull-to-refresh resets to the first page.
- **A failed "load more" keeps the existing list** and shows a Retry button, instead of replacing the screen with an error.
- **Images are loaded by hand** (`BitmapFactory` plus an in-memory cache of 40 images) to respect the no-third-party-libraries rule. A placeholder shows while loading or if a download fails.
- **No navigation library.** With only two screens, the activity swaps between the list and the details using remembered state, and a `BackHandler` makes the back gesture return to the list.
- **Dynamic color is turned off** so the pink theme is the same on every device.

## Known Limitations

- The list scroll position resets when returning from the details screen.
- The selected recipe survives rotation, but not the system killing the app.
- If the first load or a refresh fails, the error state replaces the list.
- The image cache is memory only, with no disk cache, so images are downloaded again after the app restarts.
- The difficulty filter only covers the pages loaded so far.
- This is not an offline-first app. It needs a connection to load recipes.
- There are no automated tests in this submission.

## With More Time

- **Collapsible search bar:** a search icon in the top bar that expands and collapses the field, keeping the typed query.
- **Tag filter:** a filter icon opening a bottom sheet of tags built from the loaded recipes, combined with the difficulty filter client-side.
- **Custom app icon** and further visual polish.
- **Navigation Compose** for a real back stack and restored scroll position.
- **Coil** for image loading with a disk cache, if third-party libraries were allowed.
- **Unit tests** for the view model's filtering and pagination logic, and a fake repository.
- **Local caching** so recently viewed recipes show offline.
- **Sync TimeStamp** for data freshness. Timestamp to show how stale the data is.

## Notes

This is my first Kotlin app. My background is in Flutter, so I mapped the architecture I already knew (a view model holding state, a repository for data, widgets that only display) onto Kotlin and Compose.

I used Claude for planning, learning Kotlin syntax, and debugging errors. I wrote, ran and tested the code myself, and I can explain how each part works.

**Time spent:** about 6 hours, spread over several sessions.
