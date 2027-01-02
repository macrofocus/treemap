// TreeMap in a Tauri application: the page of its web view (frontend/index.html) shows the Web Component
// <macrofocus-treemap>; the rows come from Rust, and Rust describes what the user selects.
#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

use serde_json::Value;
use std::sync::LazyLock;

// The data: one row per company of the Forbes Global 2000 (2021), here compiled into the application. An application
// would read its own: a file, a database, a service
static COMPANIES: LazyLock<Vec<Value>> = LazyLock::new(|| {
    let json: Value = serde_json::from_str(include_str!("../../frontend/Forbes Global 2000 - 2021.json"))
        .expect("the data of the sample");
    json["data"].as_array().cloned().unwrap_or_default()
});

/// The rows shown by the treemap, as records: the page gives them to the element (`treeMap.data = rows`).
#[tauri::command]
fn companies() -> Vec<Value> {
    COMPANIES.clone()
}

/// What the user selected, from the rows of the selection event (`event.detail.rows`, indices of the data).
#[tauri::command]
fn describe(rows: Vec<usize>) -> String {
    let selected: Vec<&Value> = rows.iter().filter_map(|&row| COMPANIES.get(row)).collect();
    if selected.is_empty() {
        return "Click a company to select it, Shift-click to add others".to_string();
    }
    let market_value: f64 = selected.iter().filter_map(|company| company["Market Value"].as_f64()).sum();
    let names: Vec<&str> = selected.iter().filter_map(|company| company["Company"].as_str()).collect();
    format!("{} selected, {:.1} B$ of market value: {}", names.len(), market_value, names.join(", "))
}

fn main() {
    tauri::Builder::default()
        .invoke_handler(tauri::generate_handler![companies, describe])
        .run(tauri::generate_context!())
        .expect("error while running the application");
}
