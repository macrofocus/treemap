package com.treemap.samples.vaadin;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.DomEvent;
import com.vaadin.flow.component.EventData;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.shared.Registration;

import java.util.Arrays;
import java.util.List;

/**
 * The Web Component {@code <macrofocus-treemap>} as a Vaadin component: its setters set the attributes of the element
 * in the browser, its events come to the server as {@link SelectionChangeEvent}. The element, with the library and
 * React bundled in, is a module that the page loads from npm through jsDelivr.
 */
@Tag("macrofocus-treemap")
@JsModule("https://cdn.jsdelivr.net/npm/@macrofocus/treemap@2027.1.0/element/macrofocus-treemap-element.mjs")
public class TreeMap extends Component implements HasSize {

    /** The URL of a JSON or CSV file of the rows. */
    public void setSrc(String src) {
        getElement().setAttribute("src", src);
    }

    /** The columns that group the rows, from the top. */
    public void setGroupBy(String... columns) {
        getElement().setAttribute("group-by", String.join(",", columns));
    }

    public void setSize(String column) {
        getElement().setAttribute("size", column);
    }

    public void setColor(String column) {
        getElement().setAttribute("color", column);
    }

    /** A palette of the library (negpos, ...) and its range. */
    public void setPalette(String palette, double min, double max) {
        getElement().setAttribute("palette", palette);
        getElement().setAttribute("color-range", min + "," + max);
    }

    public void setLabels(String column) {
        getElement().setAttribute("labels", column);
    }

    /** squarified, strip, slice, circle-packing, voronoi, ... */
    public void setAlgorithm(String algorithm) {
        getElement().setAttribute("algorithm", algorithm);
    }

    /** The licence: an app key from the App keys section of the account on treemap.com; null for none (marked). */
    public void setLicense(String license) {
        if (license == null || license.isBlank()) {
            getElement().removeAttribute("license");
        } else {
            getElement().setAttribute("license", license);
        }
    }

    public Registration addSelectionChangeListener(ComponentEventListener<SelectionChangeEvent> listener) {
        return addListener(SelectionChangeEvent.class, listener);
    }

    /** What the user selected: the names of the nodes, read in the browser from the event's detail. */
    @DomEvent("treemap-selection-change")
    public static class SelectionChangeEvent extends ComponentEvent<TreeMap> {
        private final List<String> names;

        public SelectionChangeEvent(TreeMap source, boolean fromClient,
                                    @EventData("event.detail.nodes.map(node => node.name).join('\\n')") String names) {
            super(source, fromClient);
            this.names = names.isEmpty() ? List.of() : Arrays.asList(names.split("\n"));
        }

        public List<String> getNames() {
            return names;
        }
    }
}
