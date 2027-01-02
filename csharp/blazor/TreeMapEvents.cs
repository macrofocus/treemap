using Microsoft.AspNetCore.Components;

namespace TreeMapBlazor;

/// <summary>
/// The events of the element as Blazor events: @ontreemapselectionchange and @ontreemapprobe, registered under these
/// names in wwwroot/TreeMapBlazor.lib.module.js, which reads their arguments from the event's detail.
/// </summary>
[EventHandler("ontreemapselectionchange", typeof(TreeMapSelectionEventArgs), enableStopPropagation: true, enablePreventDefault: true)]
[EventHandler("ontreemapprobe", typeof(TreeMapProbeEventArgs), enableStopPropagation: true, enablePreventDefault: true)]
public static class EventHandlers
{
}

/// <summary>What is selected: the names of the nodes, and the rows of the items (indices of the data).</summary>
public class TreeMapSelectionEventArgs : EventArgs
{
    public string[] Names { get; set; } = [];
    public int[] Rows { get; set; } = [];
}

/// <summary>The node under the pointer: its name and the path of its groups, null when it leaves the nodes.</summary>
public class TreeMapProbeEventArgs : EventArgs
{
    public string? Name { get; set; }
    public string[] Path { get; set; } = [];
}
