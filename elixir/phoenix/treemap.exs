# TreeMap in Phoenix LiveView: the Web Component <macrofocus-treemap> in a live view, in one file. The server holds the
# state (the algorithm, the selection); a hook sends the events of the element to it. Run with `elixir treemap.exs`,
# then open http://localhost:4000 (see the README).

Application.put_env(:treemap_sample, TreeMapSample.Endpoint,
  http: [ip: {127, 0, 0, 1}, port: String.to_integer(System.get_env("PORT", "4000"))],
  server: true,
  adapter: Bandit.PhoenixAdapter,
  render_errors: [formats: [html: TreeMapSample.ErrorHTML], layout: false],
  live_view: [signing_salt: "treemap-sample"],
  secret_key_base: String.duplicate("treemap-sample-only-", 4)
)

Mix.install([
  {:bandit, "~> 1.6"},
  {:jason, "~> 1.4"},
  {:phoenix, "~> 1.8"},
  {:phoenix_live_view, "~> 1.1"}
])

defmodule TreeMapSample.ErrorHTML do
  def render(template, _assigns), do: Phoenix.Controller.status_message_from_template(template)
end

defmodule TreeMapSample.Layout do
  use Phoenix.Component

  def render("root.html", assigns) do
    ~H"""
    <!DOCTYPE html>
    <html lang="en">
      <head>
        <meta charset="utf-8" />
        <meta name="csrf-token" content={Phoenix.Controller.get_csrf_token()} />
        <title>TreeMap in Phoenix LiveView</title>
        <style>
          html, body { height: 100%; margin: 0; font-family: system-ui, sans-serif; }
          [data-phx-main] { display: flex; flex-direction: column; height: 100%; }
          header, footer { padding: 8px 12px; font-size: 14px; }
          macrofocus-treemap { flex: 1; height: auto; }
        </style>
        <script src="/assets/phoenix/phoenix.min.js"></script>
        <script src="/assets/phoenix_live_view/phoenix_live_view.min.js"></script>
        <%!-- The element, with the library and React bundled in, from npm through jsDelivr --%>
        <script type="module" src="https://cdn.jsdelivr.net/npm/@macrofocus/treemap@2027.1.0/element/macrofocus-treemap-element.mjs"></script>
        <script>
          // The hook of the element: its events pushed to the live view, which handles them on the server
          const TreeMap = {
            mounted() {
              this.el.addEventListener("treemap-selection-change", event =>
                this.pushEvent("selected", {names: event.detail.nodes.map(node => node.name)}));
            }
          };
          const csrfToken = document.querySelector("meta[name='csrf-token']").getAttribute("content");
          const liveSocket = new window.LiveView.LiveSocket("/live", window.Phoenix.Socket, {
            hooks: {TreeMap},
            params: {_csrf_token: csrfToken}
          });
          liveSocket.connect();
        </script>
      </head>
      <body>
        {@inner_content}
      </body>
    </html>
    """
  end
end

defmodule TreeMapSample.TreeMapLive do
  use Phoenix.LiveView

  def mount(_params, _session, socket) do
    {:ok, assign(socket, algorithm: "squarified", selected: [])}
  end

  # The element's attributes follow the assigns: changing the algorithm on the server changes the treemap. LiveView
  # patches the attributes only: the treemap draws in the element's shadow DOM, which the patches do not reach, so the
  # element needs no phx-update="ignore" (which would stop the attributes from following)
  def render(assigns) do
    ~H"""
    <header>
      <form phx-change="algorithm">
        <label>
          Algorithm
          <select name="algorithm">
            {Phoenix.HTML.Form.options_for_select(
              [Squarified: "squarified", Voronoi: "voronoi", "Circle packing": "circle-packing"],
              @algorithm
            )}
          </select>
        </label>
      </form>
    </header>
    <%!-- The licence: an app key from the App keys section of the account on treemap.com, in license="MFL1.eyJ..." --%>
    <macrofocus-treemap
      id="treemap"
      phx-hook="TreeMap"
      src="/Forbes Global 2000 - 2021.json"
      group-by="Sector,Industry"
      size="Market Value"
      color="Profits"
      palette="negpos"
      color-range="-63.93,63.93"
      labels="Company"
      algorithm={@algorithm}
    >
    </macrofocus-treemap>
    <footer>
      {if @selected == [], do: "Click a company to select it", else: "Selected: " <> Enum.join(@selected, ", ")}
    </footer>
    """
  end

  def handle_event("algorithm", %{"algorithm" => algorithm}, socket) do
    {:noreply, assign(socket, algorithm: algorithm)}
  end

  def handle_event("selected", %{"names" => names}, socket) do
    {:noreply, assign(socket, selected: names)}
  end
end

defmodule TreeMapSample.Router do
  use Phoenix.Router
  import Phoenix.LiveView.Router

  pipeline :browser do
    plug :accepts, ["html"]
    plug :fetch_session
    plug :protect_from_forgery
    plug :put_root_layout, html: {TreeMapSample.Layout, :root}
  end

  scope "/" do
    pipe_through :browser
    live "/", TreeMapSample.TreeMapLive
  end
end

defmodule TreeMapSample.Endpoint do
  use Phoenix.Endpoint, otp_app: :treemap_sample

  @session [store: :cookie, key: "_treemap_sample", signing_salt: "treemap-sample"]

  socket "/live", Phoenix.LiveView.Socket, websocket: [connect_info: [session: @session]]

  # The scripts of Phoenix and LiveView from their packages, the data from static/
  plug Plug.Static, at: "/assets/phoenix", from: {:phoenix, "priv/static"}
  plug Plug.Static, at: "/assets/phoenix_live_view", from: {:phoenix_live_view, "priv/static"}
  plug Plug.Static, at: "/", from: Path.expand("static", __DIR__)

  plug Plug.Session, @session
  plug TreeMapSample.Router
end

{:ok, _} = Supervisor.start_link([TreeMapSample.Endpoint], strategy: :one_for_one)
IO.puts("TreeMap in Phoenix LiveView: http://localhost:#{System.get_env("PORT", "4000")}")
Process.sleep(:infinity)
