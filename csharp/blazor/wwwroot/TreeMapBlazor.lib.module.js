// A JavaScript initializer of the application (<assembly>.lib.module.js), which Blazor loads at start: the events of the
// element registered as Blazor events (TreeMapEvents.cs), their arguments read from the event's detail. Blazor listens
// at the root of the page: the events of the element bubble
export function afterStarted(blazor) {
    blazor.registerCustomEventType('treemapselectionchange', {
        browserEventName: 'treemap-selection-change',
        createEventArgs: event => ({
            names: event.detail.nodes.map(node => node.name),
            rows: event.detail.rows,
        }),
    });
    blazor.registerCustomEventType('treemapprobe', {
        browserEventName: 'treemap-probe',
        createEventArgs: event => ({
            name: event.detail.node?.name ?? null,
            path: event.detail.node?.path ?? [],
        }),
    });
}
