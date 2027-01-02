package com.treemap.samples.vaadin;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Map;

/** The view: a menu of the algorithms, the treemap of the Forbes Global 2000, and what is selected. */
@Route("")
@PageTitle("TreeMap in Vaadin")
public class TreeMapView extends VerticalLayout {

    public TreeMapView() {
        setSizeFull();

        TreeMap treeMap = new TreeMap();
        // The licence: an app key from the App keys section of the account on treemap.com; without one, the treemap is marked
        // treeMap.setLicense(System.getenv("MACROFOCUS_TREEMAP_LICENSE"));
        treeMap.setSrc("Forbes Global 2000 - 2021.json");
        treeMap.setGroupBy("Sector", "Industry");
        treeMap.setSize("Market Value");
        treeMap.setColor("Profits");
        treeMap.setPalette("negpos", -63.93, 63.93);
        treeMap.setLabels("Company");
        treeMap.setWidthFull();

        Span status = new Span("Click a company to select it");
        treeMap.addSelectionChangeListener(event -> status.setText(
                event.getNames().isEmpty() ? "Nothing selected" : "Selected: " + String.join(", ", event.getNames())));

        Map<String, String> algorithms = Map.of("squarified", "Squarified", "voronoi", "Voronoi", "circle-packing", "Circle packing");
        Select<String> algorithm = new Select<>();
        algorithm.setLabel("Algorithm");
        algorithm.setItems("squarified", "voronoi", "circle-packing");
        algorithm.setItemLabelGenerator(algorithms::get);
        algorithm.setValue("squarified");
        algorithm.addValueChangeListener(event -> treeMap.setAlgorithm(event.getValue()));

        add(algorithm, treeMap, status);
        setFlexGrow(1, treeMap);
    }
}
