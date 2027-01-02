import {Component, ElementRef, afterNextRender, inject, input} from '@angular/core';
import * as treemap from '@macrofocus/treemap';

let nextId = 0;

/** An Angular component around the treemap of TreeMap: it renders the treemap of its model into its element */
@Component({
    selector: 'app-treemap',
    template: '',
    styles: `
      /* The treemap fills the element it is rendered into */
      :host {
        display: block;
        width: 100%;
        height: 100%;
        position: relative;
        user-select: none;
      }
    `,
})
export class TreeMapComponent {
    /** A DefaultTreeMapModel, whose settings the treemap follows */
    readonly model = input.required<treemap.DefaultTreeMapModel<number, string>>();

    constructor() {
        const element: HTMLElement = inject(ElementRef).nativeElement;
        // JsTreeMap renders into the element of an id
        element.id = `treemap-${nextId++}`;
        afterNextRender(() => {
            new treemap.JsTreeMap(element.id, this.model());
        });
    }
}
