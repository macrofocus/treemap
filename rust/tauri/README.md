# TreeMap in Tauri (Rust)

A desktop application in Tauri 2 whose web view shows the Web Component `<macrofocus-treemap>` (see its
[guide](https://www.treemap.com/documentation/library-webcomponent/)): a treemap of the 2000 largest public companies,
grouped by sector and industry, sized by market value, colored by profits, with a menu of layout algorithms. The rows
come from Rust, and Rust describes what the user selects:

- `src-tauri/src/main.rs`: the commands `companies` (the rows, here compiled into the application from the JSON file)
  and `describe` (the companies of the rows selected, with their market value);
- `frontend/index.html`: the page, which calls them with `invoke` and gives the rows to the element,

```js
const {invoke} = window.__TAURI__.core;
treeMap.data = await invoke("companies");
treeMap.addEventListener("treemap-selection-change", async event =>
    status.textContent = await invoke("describe", {rows: event.detail.rows}));
```

The element is a plain ES module, which the page loads from the npm package `@macrofocus/treemap` through jsDelivr: no
bundler and no Node.js are needed. An application that must work
offline has the file of the package next to its pages instead (`element/macrofocus-treemap-element.mjs`). The same page runs in the web views of Tauri on macOS (WKWebView), Windows (WebView2) and Linux
(WebKitGTK).

The data is the Forbes Global 2000 of 2021 (`frontend/Forbes Global 2000 - 2021.json`): one row per company, with its
sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires Rust 1.85 or later and the prerequisites of Tauri for the system (https://tauri.app/start/prerequisites/).

```
cd src-tauri
cargo run
```

`cargo install tauri-cli` then `cargo tauri build` makes the installable application.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
