// TreeMap in Flutter: the Web Component <macrofocus-treemap> in a Flutter web application, as a platform view
// (HtmlElementView). Its attributes follow the state of the widget; its events come back through package:web.
import 'dart:js_interop';

import 'package:material_ui/material_ui.dart';
import 'package:web/web.dart' as web;

void main() {
  runApp(const TreeMapApp());
}

class TreeMapApp extends StatelessWidget {
  const TreeMapApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'TreeMap in Flutter',
      theme: ThemeData(colorSchemeSeed: Colors.green),
      home: const TreeMapPage(),
    );
  }
}

/// The detail of the event treemap-selection-change: the nodes selected.
extension type SelectionDetail._(JSObject _) implements JSObject {
  external JSArray<TreeMapNode> get nodes;
}

/// A node of the treemap, as the events give it.
extension type TreeMapNode._(JSObject _) implements JSObject {
  external String? get name;
}

class TreeMapPage extends StatefulWidget {
  const TreeMapPage({super.key});

  @override
  State<TreeMapPage> createState() => _TreeMapPageState();
}

class _TreeMapPageState extends State<TreeMapPage> {
  static const algorithms = {'squarified': 'Squarified', 'voronoi': 'Voronoi', 'circle-packing': 'Circle packing'};

  String algorithm = 'squarified';
  List<String> selected = [];
  web.HTMLElement? treeMap;

  /// Configures the element once Flutter has created it: its attributes, and the listener of its selection.
  void configure(Object element) {
    final treeMap = element as web.HTMLElement;
    // The licence: an app key from the App keys section of the account on treemap.com, as the attribute license
    treeMap
      ..setAttribute('src', 'Forbes Global 2000 - 2021.json')
      ..setAttribute('group-by', 'Sector,Industry')
      ..setAttribute('size', 'Market Value')
      ..setAttribute('color', 'Profits')
      ..setAttribute('palette', 'negpos')
      ..setAttribute('color-range', '-63.93,63.93')
      ..setAttribute('labels', 'Company')
      ..setAttribute('algorithm', algorithm);
    treeMap.addEventListener(
      'treemap-selection-change',
      (web.CustomEvent event) {
        final detail = event.detail as SelectionDetail;
        setState(() => selected = detail.nodes.toDart.map((node) => node.name ?? '').toList());
      }.toJS,
    );
    this.treeMap = treeMap;
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
            child: Row(
              children: [
                const Text('Algorithm  '),
                DropdownButton<String>(
                  value: algorithm,
                  items: [for (final entry in algorithms.entries) DropdownMenuItem(value: entry.key, child: Text(entry.value))],
                  onChanged: (value) {
                    if (value == null) return;
                    setState(() => algorithm = value);
                    treeMap?.setAttribute('algorithm', value);
                  },
                ),
              ],
            ),
          ),
          // The element fills the platform view, which the column gives the rest of the page
          Expanded(child: HtmlElementView.fromTagName(tagName: 'macrofocus-treemap', onElementCreated: configure)),
          Padding(
            padding: const EdgeInsets.all(12),
            child: Text(
              selected.isEmpty ? 'Click a company to select it' : 'Selected: ${selected.join(', ')}',
              key: const Key('status'),
            ),
          ),
        ],
      ),
    );
  }
}
