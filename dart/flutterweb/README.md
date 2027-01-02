# TreeMap in Flutter web (Dart)

The Web Component `<macrofocus-treemap>` (see its [guide](https://www.treemap.com/documentation/library-webcomponent/))
in a Flutter web application, as a platform view: a treemap of the 2000 largest public companies, grouped by sector and
industry, sized by market value, colored by profits, with a menu of layout algorithms and the companies selected shown
below, in Flutter widgets.

`lib/main.dart` creates the element with `HtmlElementView.fromTagName`, which fills the space the layout gives it, and
configures it once created:

```dart
Expanded(child: HtmlElementView.fromTagName(tagName: 'macrofocus-treemap', onElementCreated: configure)),
```

`configure` sets its attributes and listens to its selection with `package:web`; extension types of
`dart:js_interop` type the detail of the event (`SelectionDetail`, `TreeMapNode`). The menu sets the attribute
`algorithm`, which the treemap follows. `web/index.html` loads the element, a plain ES module, from the npm package
`@macrofocus/treemap` through jsDelivr.

The element needs the browser: this is Flutter on the web only, compiled to JavaScript or to WebAssembly
(`--wasm`).

The data is the Forbes Global 2000 of 2021 (`web/Forbes Global 2000 - 2021.json`): one row per company, with its
sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires Flutter 3.50 or later (Dart 3.14).

```
flutter pub get
flutter run -d chrome
```

`flutter build web` (or `flutter build web --wasm`) writes the site to `build/web`.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
