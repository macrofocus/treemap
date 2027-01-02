# TreeMap in Leptos (Rust)

The Web Component `<macrofocus-treemap>` (see its [guide](https://www.treemap.com/documentation/library-webcomponent/))
in a Leptos 0.8 application written in Rust, compiled to WebAssembly and served by Trunk: a treemap of the 2000 largest
public companies, grouped by sector and industry, sized by market value, colored by profits, with a menu of layout
algorithms and the companies selected shown below.

The element is used in `view!` like any HTML element (`src/main.rs`): its attributes follow signals, and its events
are handled with `on:`,

```rust
<macrofocus-treemap
    src="public/Forbes Global 2000 - 2021.json"
    group-by="Sector,Industry" size="Market Value" color="Profits" labels="Company"
    algorithm=move || algorithm.get()
    on:treemap-selection-change=move |event: web_sys::Event| { ... }
></macrofocus-treemap>
```

the names selected read from `event.detail.nodes` with `js_sys::Reflect`. The element is a plain ES module, which
`index.html` loads from the npm package `@macrofocus/treemap` through jsDelivr; it is not part of the WebAssembly. Trunk
copies the data into `dist/public`.

The same element works in the other Rust frameworks of the web that render HTML: Dioxus (web), Yew, Sycamore.

The data is the Forbes Global 2000 of 2021 (`public/Forbes Global 2000 - 2021.json`): one row per company, with its
sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires Rust with the target `wasm32-unknown-unknown` and Trunk:

```
rustup target add wasm32-unknown-unknown
cargo install trunk
trunk serve --open
```

`trunk build --release` writes the site to `dist`.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
