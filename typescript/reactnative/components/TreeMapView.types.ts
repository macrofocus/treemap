/** The properties of TreeMapView: the attributes of the element, the rows, and the selection. */
export interface TreeMapViewProps {
  /** The rows, as records. */
  data: Record<string, unknown>[];
  groupBy: string[];
  size: string;
  color: string;
  palette?: string;
  colorRange?: [number, number];
  labels?: string;
  /** squarified, voronoi, circle-packing, ... */
  algorithm?: string;
  /** cushion (by default), flat or flat-no-border. */
  rendering?: 'cushion' | 'flat' | 'flat-no-border';
  /** The licence: an app key from the App keys section of the account on treemap.com. */
  license?: string;
  /** The names of the nodes selected. */
  onSelectionChange?: (names: string[]) => void;
}

/** The attributes of the element for the properties. */
export function attributesOf(props: TreeMapViewProps): Record<string, string | null> {
  return {
    'group-by': props.groupBy.join(','),
    size: props.size,
    color: props.color,
    palette: props.palette ?? null,
    'color-range': props.colorRange?.join(',') ?? null,
    labels: props.labels ?? null,
    algorithm: props.algorithm ?? null,
    rendering: props.rendering ?? null,
    license: props.license ?? null,
  };
}
