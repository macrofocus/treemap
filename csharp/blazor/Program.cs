// TreeMap in Blazor WebAssembly: the Web Component <macrofocus-treemap> in a Razor component (TreeMapView.razor)
using Microsoft.AspNetCore.Components.WebAssembly.Hosting;
using TreeMapBlazor;

var builder = WebAssemblyHostBuilder.CreateDefault(args);
builder.RootComponents.Add<App>("#app");

await builder.Build().RunAsync();
