# TreeMap for Android (Kotlin, Jetpack Compose)

The TreeMap API in an Android application with Jetpack Compose: a treemap of the 2000 largest public companies, grouped by sector and industry, sized by market value, colored by profits on a diverging palette, with the company names shrunk to fit their cells, and menus that change the grouping, size, color and layout algorithm while the treemap follows. It is the application of
[kotlin/compose](../../kotlin/compose) in an activity.

The API calls are in `createTreeMap` / `createModel`:

```kotlin
val model = treeMap.model!!                       // or DefaultTreeMapModel(dataFrame)
val settings = model.settings
settings.groupByColumns = listOf("Sector", "Industry")
settings.sizeColumn = "Market Value"
settings.colorColumn = "Profits"
model.getColorMap("Profits")!!.palette = PaletteFactory.instance["negpos"]!!.getPalette()
settings.getColumnSettings("Company").labelingResizeTextToFitShape = true
settings.defaultColumnSettings.algorithm = AlgorithmFactory.SQUARIFIED
```

The data is the Forbes Global 2000 of 2021 (`Forbes Global 2000 - 2021.json`): one row per company, with its sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires the Android SDK (set `sdk.dir` in `local.properties`, or `ANDROID_HOME`) and a device or emulator with
Android 12L (API 32) or later.

```
./gradlew installDebug
```

then open TreeMap on the device. Android Studio opens the project as is.

On the device, a tap selects a company and shows its tooltip, a finger dragged selects the company under it, two
fingers pinch to zoom, a finger held still opens the context menu (drill down or up, zoom in or out) and a double tap
drills down.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
