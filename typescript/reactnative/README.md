# TreeMap in React Native (TypeScript)

The Web Component `<macrofocus-treemap>` (see its [guide](https://www.treemap.com/documentation/library-webcomponent/))
in a React Native application made with Expo: a treemap of the 2000 largest public companies, grouped by sector and
industry, sized by market value, colored by profits, with chips for the layout algorithms and the companies selected
shown below, in native views.

`TreeMapView` is one component with two implementations, which Metro picks by platform:

- `components/TreeMapView.tsx`, on iOS and Android: the element in a web view (`react-native-webview`). Its code, a
  text asset, is inlined into the page of the web view, which needs no server; the attributes and the rows are given to
  the page by injected scripts, and its selection events come back as messages;
- `components/TreeMapView.web.tsx`, on the web (react-native-web): the element itself, its module served from
  `public/`.

The element comes from the npm package `@macrofocus/treemap`: `npm install` runs `copy-element.js`, which copies it to
`public/` and, as a text asset, to `assets/`. It brings its own React, hence the `overrides` of `package.json`: the
package asks for a later React, for its React component, than the one Expo has.

The application uses it like any React Native component (`App.tsx`):

```tsx
<TreeMapView data={companies} groupBy={['Sector', 'Industry']} size="Market Value" color="Profits"
             palette="negpos" colorRange={[-63.93, 63.93]} labels="Company" algorithm={algorithm}
             onSelectionChange={setSelected} />
```

The rows are records (`data`), here the JSON file bundled with the application; `rendering` chooses `cushion` (the
default), `flat` or `flat-no-border`, and `license` takes the licence (an app key from the App keys section of the
account on treemap.com).

The data is the Forbes Global 2000 of 2021 (`assets/Forbes Global 2000 - 2021.json`): one row per company, with its
sector, industry, continent, country, market value, revenue, profits and assets.

## Run

Requires Node.js 22.13 or later.

```
npm install
npx expo start
```

then `i` for the iOS Simulator, `a` for an Android emulator, `w` for the web, or the QR code with Expo Go on a phone.

In the iOS Simulator, WebGL is emulated: the cushions, which the treemap shades with WebGL, take minutes to appear, in
Safari as in the web view. Use `rendering="flat"` there, or a device.

## The library and its licence

The [developer guide](https://www.treemap.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The TreeMap library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).
