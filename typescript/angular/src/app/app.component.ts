import {Component, signal} from '@angular/core';
import * as treemap from '@macrofocus/treemap';
import {TreeMapComponent} from './treemap.component';

// The type of the models created from a JSON data frame: rows numbered, columns named
type Model = treemap.DefaultTreeMapModel<number, string>;

const groupings: Record<string, string[]> = {
    'Sector / Industry': ['Sector', 'Industry'],
    'Continent / Country': ['Continent', 'Country'],
    'Sector': ['Sector'],
    'Country': ['Country'],
};
const algorithms: Record<string, () => treemap.Algorithm> = {
    'Squarified': () => treemap.AlgorithmFactory.SQUARIFIED,
    'Strip': () => treemap.AlgorithmFactory.STRIP,
    'Slice and dice': () => treemap.AlgorithmFactory.SLICE,
    'Circle packing': () => treemap.AlgorithmFactory.CIRCLEPACKING,
    'Voronoi': () => treemap.AlgorithmFactory.VORONOI,
};

/** Creates the model of the treemap from JSON rows and sets how it groups, sizes, colors and labels them */
function createModel(json: string): Model {
    // The licence of the library (an app key from the App keys section of the account on treemap.com); without one, the views are marked
    // treemap.setTreeMapLicense("MFL1.eyJ...")
    const dataFrame = treemap.JsonDataFrame.fromString(json);
    const model: Model = new treemap.DefaultTreeMapModel<number, string>(dataFrame);
    const settings = model.settings;

    // General: how the cells are drawn and laid out
    settings.rendering = new treemap.CushionRendering();
    settings.defaultColumnSettings.algorithm = treemap.AlgorithmFactory.SQUARIFIED;

    // Group by: the hierarchy of the treemap
    settings.groupByColumns = treemap.KtList.fromJsArray(['Sector', 'Industry']);

    // Size: the area of each cell
    settings.sizeColumn = 'Market Value';

    // Color: a diverging palette from red (losses) to green (profits)
    settings.colorColumn = 'Profits';
    const colorMap = model.getColorMap('Profits')!;
    colorMap.palette = new treemap.PaletteFactory().getPalette('negpos');
    colorMap.interval!.setValue(-63.93, 127.86);

    // Labels: the company names, shrunk to fit their cells
    const companySettings = settings.getColumnSettings('Company');
    companySettings.labelingMinimumCharactersToDisplay = 5;
    companySettings.labelingResizeTextToFitShape = true;
    companySettings.labelingVerticalAlignment = treemap.VerticalAlignment.Center;
    companySettings.labelingHorizontalAlignment = treemap.HorizontalAlignment.Center;

    return model;
}

@Component({
    selector: 'app-root',
    imports: [TreeMapComponent],
    template: `
      @if (model(); as model) {
        <div class="demo">
          <header>
            <label>Group by
              <select (change)="setGroupBy(model, $any($event.target).value)">
                @for (option of groupings; track option) {
                  <option>{{ option }}</option>
                }
              </select>
            </label>
            <label>Size
              <select (change)="model.settings.sizeColumn = $any($event.target).value">
                @for (option of sizes; track option) {
                  <option>{{ option }}</option>
                }
              </select>
            </label>
            <label>Color
              <select (change)="model.settings.colorColumn = $any($event.target).value">
                @for (option of colors; track option) {
                  <option>{{ option }}</option>
                }
              </select>
            </label>
            <label>Algorithm
              <select (change)="setAlgorithm(model, $any($event.target).value)">
                @for (option of algorithms; track option) {
                  <option>{{ option }}</option>
                }
              </select>
            </label>
          </header>
          <main>
            <app-treemap [model]="model"/>
          </main>
        </div>
      } @else {
        <p>Loading…</p>
      }
    `,
    styles: `
      .demo {
        height: 100vh;
        display: flex;
        flex-direction: column;
      }

      header {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;
        padding: 8px 12px;
        border-bottom: 1px solid #ddd;
        font-size: 14px;
      }

      main {
        flex: 1;
        position: relative;
      }
    `,
})
export class AppComponent {
    protected readonly model = signal<Model | null>(null);
    protected readonly groupings = Object.keys(groupings);
    protected readonly sizes = ['Market Value', 'Revenue', 'Profits', 'Assets'];
    protected readonly colors = ['Profits', 'Market Value', 'Revenue', 'Assets', 'Sector', 'Continent'];
    protected readonly algorithms = Object.keys(algorithms);

    constructor() {
        // The data: one row per company of the Forbes Global 2000 (2021), served next to the page
        fetch('Forbes Global 2000 - 2021.json')
            .then(response => response.text())
            .then(json => this.model.set(createModel(json)));
    }

    // The menus change the settings of the model, which the treemap follows
    protected setGroupBy(model: Model, value: string) {
        model.settings.groupByColumns = treemap.KtList.fromJsArray(groupings[value]);
    }

    protected setAlgorithm(model: Model, value: string) {
        model.settings.defaultColumnSettings.algorithm = algorithms[value]();
    }
}
