# TreeMap for React (Kotlin/JS)

The TreeMap API in a React application written in Kotlin with the Kotlin wrappers of React: a treemap of the 2000 largest public companies, grouped by sector and industry, sized by market value, colored by profits on a diverging palette, with the company names shrunk to fit their cells, and menus that change the grouping, size, color and layout algorithm while the treemap follows. The treemap is
the React component `TreeMapComponent`, given a `DefaultTreeMapModel`.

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

Requires a JDK 17 or later.

```
./gradlew jsBrowserDevelopmentRun
```

opens the application in the browser. `./gradlew jsBrowserDistribution` writes it to
`build/dist/js/productionExecutable`.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
