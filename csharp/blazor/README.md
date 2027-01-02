# TreeMap in Blazor (C#)

The Web Component `<macrofocus-treemap>` (see its [guide](https://www.treemap.com/documentation/library-webcomponent/))
in a Blazor WebAssembly application on .NET 11: a treemap of the 2000 largest public companies, grouped by sector and
industry, sized by market value, colored by profits, with a menu of layout algorithms, and the companies selected and
the one under the pointer shown in C#.

- `TreeMapView.razor`: a Razor component around the element, whose parameters set its attributes and whose
  `EventCallback`s give its events;
- `TreeMapEvents.cs` and `wwwroot/TreeMapBlazor.lib.module.js`: the events of the element as Blazor events,
  `@ontreemapselectionchange` and `@ontreemapprobe`, with typed arguments read from the event's detail;
- `App.razor`: the page,

```razor
<TreeMapView Src="Forbes Global 2000 - 2021.json" GroupBy="@(["Sector", "Industry"])" Size="Market Value"
             Color="Profits" Palette="negpos" ColorRange="-63.93,63.93" Labels="Company" Algorithm="@algorithm"
             SelectionChanged="e => selected = e.Names" />
```

`wwwroot/index.html` loads the element from the npm package `@macrofocus/treemap` through jsDelivr.

No JavaScript interop is called from C#: the element follows its attributes, and its events reach Blazor as DOM events.
`TreeMapView.razor` works as it is in Blazor Server and in the interactive render modes of a Blazor Web App, with the
element module loaded by the page (`App.razor` of the server project) and the initializer of the events in `wwwroot`.

The data is the Forbes Global 2000 of 2021 (`wwwroot/Forbes Global 2000 - 2021.json`): one row per company, with its
sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires the .NET 11 SDK.

```
dotnet run
```

and open the address it prints. `dotnet publish -c Release` writes the static site to `bin/Release/net11.0/publish/wwwroot`.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
