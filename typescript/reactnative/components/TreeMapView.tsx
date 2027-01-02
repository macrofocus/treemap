// TreeMapView on iOS and Android: the element <macrofocus-treemap> in a web view (react-native-webview). Its code, a text
// asset, is inlined into the page of the web view; the rows and the attributes are given to it by injected scripts, and
// its events come back as messages.
import { Asset } from 'expo-asset';
import { File } from 'expo-file-system';
import { type ComponentProps, type ForwardRefExoticComponent, type RefAttributes, useEffect, useRef, useState } from 'react';
import { WebView as DeclaredWebView, type WebViewMessageEvent } from 'react-native-webview';
import { attributesOf, type TreeMapViewProps } from './TreeMapView.types';

// The declarations of react-native-webview (but those of each platform) type WebView as a function component without a
// ref, while it forwards one, with injectJavaScript
interface WebViewHandle {
  injectJavaScript(script: string): void;
}
const WebView = DeclaredWebView as unknown as ForwardRefExoticComponent<ComponentProps<typeof DeclaredWebView> & RefAttributes<WebViewHandle>>;

// The code of the element, read once
let elementCode: Promise<string> | undefined;
function loadElementCode(): Promise<string> {
  elementCode ??= Asset.loadAsync(require('../assets/macrofocus-treemap-element.txt'))
    .then(([asset]) => new File(asset.localUri ?? asset.uri).text());
  return elementCode;
}

/** The page of the web view: the element filling it, and what the app calls (configure) and is told (postMessage). */
function page(code: string): string {
  return `<!DOCTYPE html>
<html>
<head>
  <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
  <style>html, body { height: 100%; margin: 0; } macrofocus-treemap { height: 100%; }</style>
  <script>
    // What fails in the page, told to the app (its console)
    window.addEventListener('error', event =>
      window.ReactNativeWebView.postMessage(JSON.stringify({type: 'error', message: String(event.message)})));
  </script>
  <script type="module">${code.replace(/<\/script/gi, '<\\/script')}</script>
</head>
<body>
  <macrofocus-treemap id="treeMap"></macrofocus-treemap>
  <script type="module">
    const treeMap = document.getElementById('treeMap');
    const post = message => window.ReactNativeWebView.postMessage(JSON.stringify(message));
    treeMap.addEventListener('treemap-selection-change', event =>
      post({type: 'selection', names: event.detail.nodes.map(node => node.name ?? '')}));
    window.configure = (attributes, data) => {
      for (const [name, value] of Object.entries(attributes)) {
        if (value == null) treeMap.removeAttribute(name); else treeMap.setAttribute(name, value);
      }
      if (data) treeMap.data = data;
    };
    post({type: 'ready'});
  </script>
</body>
</html>`;
}

export default function TreeMapView(props: TreeMapViewProps) {
  const webView = useRef<WebViewHandle>(null);
  const [html, setHtml] = useState<string>();
  const [ready, setReady] = useState(false);
  useEffect(() => {
    loadElementCode().then(code => setHtml(page(code)), error => console.warn('TreeMapView:', String(error)));
  }, []);

  // The attributes, and the rows when they change, once the page is ready
  const attributes = JSON.stringify(attributesOf(props));
  useEffect(() => {
    if (ready) webView.current?.injectJavaScript(`configure(${attributes}); true;`);
  }, [ready, attributes]);
  useEffect(() => {
    if (ready) webView.current?.injectJavaScript(`configure({}, ${JSON.stringify(props.data)}); true;`);
  }, [ready, props.data]);

  const onMessage = (event: WebViewMessageEvent) => {
    const message = JSON.parse(event.nativeEvent.data);
    if (message.type === 'ready') setReady(true);
    if (message.type === 'selection') props.onSelectionChange?.(message.names);
    if (message.type === 'error') console.warn('TreeMapView:', message.message);
  };

  if (!html) return null;
  return (
    <WebView ref={webView} source={{ html }} originWhitelist={['*']} onMessage={onMessage}
             style={{ flex: 1 }} scrollEnabled={false} />
  );
}
