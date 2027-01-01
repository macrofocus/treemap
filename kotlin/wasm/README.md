# TreeMap for Compose for Web (Kotlin/Wasm)

The TreeMap API in a Compose Multiplatform application running in the browser with WebAssembly: a treemap of the 2000 largest public companies, grouped by sector and industry, sized by market value, colored by profits on a diverging palette, with the company names shrunk to fit their cells, and menus that change the grouping, size, color and layout algorithm while the treemap follows. It is the
application of [kotlin/compose](../../kotlin/compose), with the data fetched next to the page.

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

Requires a JDK 17 or later, and a browser with WebAssembly garbage collection (Chrome or Edge 119, Firefox 120,
Safari 18.2 or later).

```
./gradlew wasmJsBrowserDevelopmentRun
```

opens the application in the browser. `./gradlew wasmJsBrowserDistribution` writes it to
`build/dist/wasmJs/productionExecutable`, to be served by any web server.

Safari 27.2 passes wrong floating-point arguments to WebAssembly functions called as proper tail calls: the build
rewrites the calls of Skia's glue code and `index.html` wraps `requestAnimationFrame`, without which the page stays
blank in that version of Safari.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
