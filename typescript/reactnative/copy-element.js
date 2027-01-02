// Run by npm install: copies the element <macrofocus-treemap> out of its npm package, to public/ for the web, which
// serves it, and as a text asset for iOS and Android, where components/TreeMapView.tsx inlines it into a web view
const fs = require('node:fs');
const path = require('node:path');

const element = path.join(__dirname, 'node_modules/@macrofocus/treemap/element/macrofocus-treemap-element.mjs');
for (const copy of ['public/macrofocus-treemap-element.mjs', 'assets/macrofocus-treemap-element.txt']) {
  const target = path.join(__dirname, copy);
  fs.mkdirSync(path.dirname(target), { recursive: true });
  fs.copyFileSync(element, target);
}
