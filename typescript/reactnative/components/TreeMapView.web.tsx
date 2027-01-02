// TreeMapView on the web (react-native-web): the element <macrofocus-treemap> itself, its module served from public/
import { createElement, useEffect, useRef } from 'react';
import { View } from 'react-native';
import { attributesOf, type TreeMapViewProps } from './TreeMapView.types';

// The element, with the library and React bundled in, loaded once
function loadElement() {
  if (!document.querySelector('script[data-macrofocus-treemap]')) {
    const script = document.createElement('script');
    script.type = 'module';
    script.src = '/macrofocus-treemap-element.mjs';
    script.dataset.macrofocusTreemap = '';
    document.head.append(script);
  }
}

export default function TreeMapView(props: TreeMapViewProps) {
  const ref = useRef<HTMLElement & { data?: unknown }>(null);
  useEffect(loadElement, []);

  // The rows, as a property of the element (customElements.whenDefined: once the module is loaded)
  useEffect(() => {
    customElements.whenDefined('macrofocus-treemap').then(() => {
      if (ref.current) ref.current.data = props.data;
    });
  }, [props.data]);

  const { onSelectionChange } = props;
  useEffect(() => {
    const element = ref.current;
    if (!element || !onSelectionChange) return;
    const listener = (event: Event) => {
      const detail = (event as CustomEvent<{ nodes: { name: string | null }[] }>).detail;
      onSelectionChange(detail.nodes.map(node => node.name ?? ''));
    };
    element.addEventListener('treemap-selection-change', listener);
    return () => element.removeEventListener('treemap-selection-change', listener);
  }, [onSelectionChange]);

  const attributes = Object.fromEntries(Object.entries(attributesOf(props)).filter(([, value]) => value != null));
  return (
    <View style={{ flex: 1 }}>
      {createElement('macrofocus-treemap', { ref, ...attributes, style: { display: 'block', height: '100%' } })}
    </View>
  );
}
