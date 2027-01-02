# TreeMap in Phoenix LiveView (Elixir)

The Web Component `<macrofocus-treemap>` (see its [guide](https://www.treemap.com/documentation/library-webcomponent/))
in a Phoenix LiveView, in one file, `treemap.exs`: a treemap of the 2000 largest public companies, grouped by sector and
industry, sized by market value, colored by profits. The server holds the state:

- the attributes of the element follow the assigns (`algorithm={@algorithm}`): the menu changes the assign on the
  server, and LiveView patches the attribute, which the treemap follows;
- a hook (`phx-hook="TreeMap"`) pushes the selection events of the element to the live view,

```js
const TreeMap = {
  mounted() {
    this.el.addEventListener("treemap-selection-change", event =>
      this.pushEvent("selected", {names: event.detail.nodes.map(node => node.name)}));
  }
};
```

which handles them in `handle_event("selected", ...)` and shows the companies selected.

The page loads the element from the npm package `@macrofocus/treemap` through jsDelivr.

The element needs no `phx-update="ignore"`: it draws in its shadow DOM, which the patches of LiveView do not reach,
and `ignore` would stop its attributes from following the assigns.

The data is the Forbes Global 2000 of 2021 (`static/Forbes Global 2000 - 2021.json`): one row per company, with its
sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires Elixir 1.18 or later (with Erlang/OTP 27 or later). `Mix.install` fetches Phoenix, LiveView and Bandit on the
first run.

```
elixir treemap.exs
```

and open http://localhost:4000 (`PORT=4001 elixir treemap.exs` for another port). In an application made with
`mix phx.new`, the script of the element goes to the root layout, the hook to `assets/js/app.js`, and the live view is the same.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
