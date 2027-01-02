# TreeMap for React (TypeScript)

The JavaScript library of TreeMap in a React application written in TypeScript and built with Vite: a treemap of the 2000 largest public companies, grouped by sector and industry, sized by market value, colored by profits on a diverging palette, with the company names shrunk to fit their cells, and menus that change the grouping, size, color and layout algorithm while the treemap follows. The
library is the npm package `@macrofocus/treemap`, which has its TypeScript declarations, against which `npm run build`
type-checks the application. `treemap.getTreeMapComponent()` is the React component of the treemap, given a model.

The API calls are in `createModel`:

```ts
const dataFrame = treemap.JsonDataFrame.fromString(json);
const model = new treemap.DefaultTreeMapModel(dataFrame);
const settings = model.settings;
settings.groupByColumns = treemap.KtList.fromJsArray(["Sector", "Industry"]);
settings.sizeColumn = "Market Value";
settings.colorColumn = "Profits";
model.getColorMap("Profits")!.palette = new treemap.PaletteFactory().getPalette("negpos");
settings.defaultColumnSettings.algorithm = treemap.AlgorithmFactory.SQUARIFIED;
```

Kotlin lists are made from arrays with `KtList.fromJsArray`; the algorithms, renderings and the other choices of the
factories are static members of their factory (`treemap.AlgorithmFactory.VORONOI`), and the alignments of the labels
are enums (`treemap.HorizontalAlignment.Center`).

The data is the Forbes Global 2000 of 2021 (`Forbes Global 2000 - 2021.json`): one row per company, with its sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires Node.js 22.12 or later.

```
npm install
npm run dev
```

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
