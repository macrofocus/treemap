# TreeMap for Compose Multiplatform (Kotlin)

One application for the desktop, the browser and Android, written once with Compose Multiplatform: a treemap of the
2000 largest public companies, grouped by sector and industry, sized by market value, colored by profits on a diverging
palette, with the company names shrunk to fit their cells, and menus that change the grouping, size, color and layout
algorithm while the treemap follows.

The project has the layout of the Kotlin Multiplatform wizard:

- `composeApp`: the application, shared by the three platforms. `src/commonMain/kotlin/App.kt` holds nearly all of
  it: the data loaded from the Compose resources (`Res.readBytes`, `DataFrame.readJson`), the treemap configured in
  `createTreeMap`, and the menus. Only the view of the treemap is shown per platform (`TreeMapView`, an `expect`
  composable whose `actual` in `desktopMain`, `wasmJsMain` and `androidMain` is `treeMap.view!!.component.nativeComponent()`),
  next to the entry points of the desktop (`main.kt`, a window) and of the browser (`main.kt`, `ComposeViewport`).
- `androidApp`: the Android application, an activity showing `App()` (since the Android Gradle plugin 9, an Android
  application is a module of its own beside the multiplatform one).

The API calls are in `createTreeMap`:

```kotlin
val treeMap = DefaultTreeMap(dataFrame)
val settings = treeMap.model!!.settings
settings.groupByColumns = listOf("Sector", "Industry")
settings.sizeColumn = "Market Value"
settings.colorColumn = "Profits"
treeMap.model!!.getColorMap("Profits")!!.palette = PaletteFactory.instance["negpos"]!!.getPalette()
settings.defaultColumnSettings.algorithm = AlgorithmFactory.SQUARIFIED
```

The data is the Forbes Global 2000 of 2021 (`composeApp/src/commonMain/composeResources/files`): one row per company,
with its sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires a JDK 17 or later; for Android, the Android SDK (set `sdk.dir` in `local.properties`, or `ANDROID_HOME`).

```
./gradlew :composeApp:run                          the desktop
./gradlew :composeApp:wasmJsBrowserDevelopmentRun  the browser
./gradlew :androidApp:installDebug                 Android (a device or emulator with Android 12L or later)
```

`./gradlew :composeApp:wasmJsBrowserDistribution` writes the web application to
`composeApp/build/dist/wasmJs/productionExecutable`. Safari 27.2 passes wrong floating-point arguments to WebAssembly
functions called as proper tail calls: the build rewrites the calls of Skia's glue code and `index.html` wraps
`requestAnimationFrame`, without which the page stays blank in that version of Safari.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
