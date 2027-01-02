# TreeMap examples

Examples of the [TreeMap](https://www.treemap.com) library of Macrofocus, for each language and user interface toolkit:
interactive treemaps in your own applications, on the desktop, on Android and in the browser.

This repository holds the code of the examples, not that of the library, which is a commercial product. The library
comes from the Maven repository of Macrofocus, `https://maven.macrofocus.com/releases`, and for the web from
npm, as [`@macrofocus/treemap`](https://www.npmjs.com/package/@macrofocus/treemap): the examples already name them. That
package also has the Web Component `<macrofocus-treemap>`, which the examples in Rust, C#, Elixir, Dart and React Native
and the one of Vaadin show.

## The examples

Each folder is a complete project of its own: copy it to start yours.

| Language | Toolkit | Example | Library | Run |
|---|---|---|---|---|
| Java | Swing | [java/swing](java/swing) | `com.treemap:treemap-swing` | `./gradlew run` |
| Java | JavaFX | [java/javafx](java/javafx) | `com.treemap:treemap-javafx` | `./gradlew run` |
| Java | Vaadin | [java/vaadin](java/vaadin) | `@macrofocus/treemap` | `./gradlew bootRun` |
| Kotlin | Swing | [kotlin/swing](kotlin/swing) | `com.treemap:treemap-swing` | `./gradlew run` |
| Kotlin | Compose for Desktop | [kotlin/compose](kotlin/compose) | `com.treemap:treemap` | `./gradlew run` |
| Kotlin | Android (Jetpack Compose) | [kotlin/android](kotlin/android) | `com.treemap:treemap` | `./gradlew installDebug` |
| Kotlin | Compose in the browser (Kotlin/Wasm) | [kotlin/wasm](kotlin/wasm) | `com.treemap:treemap` | `./gradlew wasmJsBrowserDevelopmentRun` |
| Kotlin | Compose Multiplatform: the desktop, Android and the browser | [kotlin/multiplatform](kotlin/multiplatform) | `com.treemap:treemap` | `./gradlew :composeApp:run` |
| Kotlin | React (Kotlin/JS) | [kotlin/react](kotlin/react) | `com.treemap:treemap` | `./gradlew jsBrowserDevelopmentRun` |
| Kotlin | React with Material UI (Kotlin/JS) | [kotlin/mui](kotlin/mui) | `com.treemap:treemap` | `./gradlew jsBrowserDevelopmentRun` |
| Scala | Swing | [scala/swing](scala/swing) | `com.treemap:treemap-swing` | `./gradlew run` |
| JavaScript | A plain HTML page | [javascript/html5](javascript/html5) | `@macrofocus/treemap` | `npx serve .` |
| JavaScript | React | [javascript/react](javascript/react) | `@macrofocus/treemap` | `npm install && npm run dev` |
| JavaScript | Vue | [javascript/vue](javascript/vue) | `@macrofocus/treemap` | `npm install && npm run dev` |
| JavaScript | Svelte | [javascript/svelte](javascript/svelte) | `@macrofocus/treemap` | `npm install && npm run dev` |
| TypeScript | React | [typescript/react](typescript/react) | `@macrofocus/treemap` | `npm install && npm run dev` |
| TypeScript | Angular | [typescript/angular](typescript/angular) | `@macrofocus/treemap` | `npm install && npm start` |
| TypeScript | React Native (Expo) | [typescript/reactnative](typescript/reactnative) | `@macrofocus/treemap` | `npm install && npm start` |
| Rust | Tauri | [rust/tauri](rust/tauri) | `@macrofocus/treemap` | `cd src-tauri && cargo run` |
| Rust | Leptos | [rust/leptos](rust/leptos) | `@macrofocus/treemap` | `trunk serve --open` |
| C# | Blazor | [csharp/blazor](csharp/blazor) | `@macrofocus/treemap` | `dotnet run` |
| Elixir | Phoenix LiveView | [elixir/phoenix](elixir/phoenix) | `@macrofocus/treemap` | `elixir treemap.exs` |
| Dart | Flutter web | [dart/flutterweb](dart/flutterweb) | `@macrofocus/treemap` | `flutter run -d chrome` |

They all show the same treemap: the 2000 largest public companies, grouped by sector and industry, sized by market
value and colored by profits, with a few controls that change its settings. `java/swing` also has `Hello.java`, the
shortest program that shows a treemap.

To run one:

```
git clone https://github.com/macrofocus/treemap.git
cd treemap/java/swing
./gradlew run
```

A JDK 25 runs all those of Gradle (`./gradlew`), and Node.js 24 those of npm; the others take the tools of their
language. The README of each example says what it needs.

## Versions

The examples are updated with each release of TreeMap: those here use TreeMap 2027.1.0. The tag `v<version>` has the
examples of an earlier release.

## Documentation

- [The developer guide of the libraries](https://www.treemap.com/documentation/libraries/)
- For coding agents: [llms.txt](https://www.treemap.com/llms.txt) and [llms-full.txt](https://www.treemap.com/llms-full.txt)

## The licence of the library

Without a licence, the library works for evaluation, that is development and internal testing: its views show the mark
_Unlicensed — evaluation_. To develop an application with it, you need TreeMap Pro. The *App keys* section of
[your account](https://www.treemap.com/account/#app-keys) gives the key to register in your application, on the line that
each example has commented out. For public websites and for software that you sell, ask sales@macrofocus.com.

## The licence of the examples

Copyright 2026 Macrofocus GmbH. The code of the examples is under the [Apache License 2.0](LICENSE): use it in your own
software as you like. This covers neither the TreeMap library nor the data, `Forbes Global 2000 - 2021.json`, taken from
the Global 2000 list of Forbes.

## Questions and changes

Open an issue for a question or a problem, with an example or with the library. Pull requests are welcome: as this
repository is written from ours at each release, we apply them there, and they appear here with the next release.
