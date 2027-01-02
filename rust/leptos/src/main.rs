// TreeMap in Leptos: the Web Component <macrofocus-treemap> in a Leptos application, compiled to WebAssembly and served
// by Trunk. Its attributes follow signals; its events update others.
use js_sys::{Array, Reflect};
use leptos::prelude::*;
use wasm_bindgen::{JsCast, JsValue};

/// The names of the nodes of a selection event (`event.detail.nodes[].name`).
fn selected_names(event: &web_sys::CustomEvent) -> Vec<String> {
    let nodes = Reflect::get(&event.detail(), &JsValue::from_str("nodes")).unwrap_or(JsValue::UNDEFINED);
    nodes
        .dyn_into::<Array>()
        .map(|nodes| {
            nodes
                .iter()
                .filter_map(|node| Reflect::get(&node, &JsValue::from_str("name")).ok()?.as_string())
                .collect()
        })
        .unwrap_or_default()
}

#[component]
fn App() -> impl IntoView {
    let (algorithm, set_algorithm) = signal("squarified".to_string());
    let (selected, set_selected) = signal(Vec::<String>::new());

    view! {
        <header>
            <label>
                "Algorithm "
                <select on:change=move |event| set_algorithm.set(event_target_value(&event))>
                    <option value="squarified">"Squarified"</option>
                    <option value="voronoi">"Voronoi"</option>
                    <option value="circle-packing">"Circle packing"</option>
                </select>
            </label>
        </header>
        // The licence: an app key from the App keys section of the account on treemap.com, in license="MFL1.eyJ..."
        <macrofocus-treemap
            src="public/Forbes Global 2000 - 2021.json"
            group-by="Sector,Industry"
            size="Market Value"
            color="Profits"
            palette="negpos"
            color-range="-63.93,63.93"
            labels="Company"
            algorithm=move || algorithm.get()
            on:treemap-selection-change=move |event: web_sys::Event| {
                if let Some(event) = event.dyn_ref::<web_sys::CustomEvent>() {
                    set_selected.set(selected_names(event));
                }
            }
        ></macrofocus-treemap>
        <footer>
            {move || {
                let names = selected.get();
                if names.is_empty() { "Click a company to select it".to_string() } else { format!("Selected: {}", names.join(", ")) }
            }}
        </footer>
    }
}

fn main() {
    console_error_panic_hook::set_once();
    leptos::mount::mount_to_body(App);
}
