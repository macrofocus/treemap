# TreeMap in Vaadin (Java)

The Web Component `<macrofocus-treemap>` (see its [guide](https://www.treemap.com/documentation/library-webcomponent/))
as a Java component of Vaadin Flow 25, in a Spring Boot 4 application: a treemap of the 2000 largest public companies,
grouped by sector and industry, sized by market value, colored by profits, with a menu of layout algorithms and the
companies selected shown below. The whole user interface is written in Java, on the server.

- `TreeMap.java`: the component, `@Tag("macrofocus-treemap")` with the element as a module of the front end
  (`@JsModule`, which the page loads from the npm package `@macrofocus/treemap` through jsDelivr); its setters set the
  attributes of the element, and its selection event comes to the server with the names selected (`@DomEvent` and
  `@EventData`);
- `TreeMapView.java`: the view,

```java
TreeMap treeMap = new TreeMap();
treeMap.setSrc("Forbes Global 2000 - 2021.json");
treeMap.setGroupBy("Sector", "Industry");
treeMap.setSize("Market Value");
treeMap.setColor("Profits");
treeMap.setPalette("negpos", -63.93, 63.93);
treeMap.setLabels("Company");
treeMap.addSelectionChangeListener(event -> status.setText("Selected: " + String.join(", ", event.getNames())));
```

To bundle the element with the front end instead, `TreeMap.java` has
`@NpmPackage(value = "@macrofocus/treemap", version = "2027.1.0")` and `@JsModule("@macrofocus/treemap/element")`. Vaadin
does not install an npm package published less than a day ago.

The data is the Forbes Global 2000 of 2021 (`src/main/resources/META-INF/resources/Forbes Global 2000 - 2021.json`,
served at the root): one row per company, with its sector, industry, continent, country, market value, revenue,
profits and assets.

## Run

Requires Java 21 or later. Vaadin installs the Node.js it needs to bundle the front end on the first run.

```
./gradlew bootRun
```

and open http://localhost:8080. `./gradlew -Pvaadin.productionMode=true bootJar` makes the application for production,
in `build/libs`.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
