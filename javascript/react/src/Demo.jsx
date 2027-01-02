import {useEffect, useState} from 'react';
import * as treemap from '@macrofocus/treemap';

// The React component of the treemap, which takes a model
const TreeMap = treemap.getTreeMapComponent();

const groupings = {
    'Sector / Industry': ['Sector', 'Industry'],
    'Continent / Country': ['Continent', 'Country'],
    'Sector': ['Sector'],
    'Country': ['Country'],
};
const sizes = ['Market Value', 'Revenue', 'Profits', 'Assets'];
const colors = ['Profits', 'Market Value', 'Revenue', 'Assets', 'Sector', 'Continent'];
const algorithms = {
    'Squarified': 'SQUARIFIED',
    'Strip': 'STRIP',
    'Slice and dice': 'SLICE',
    'Circle packing': 'CIRCLEPACKING',
    'Voronoi': 'VORONOI',
};

/** Creates the model of the treemap from JSON rows and sets how it groups, sizes, colors and labels them */
function createModel(json) {
    // The licence of the library (an app key from the App keys section of the account on treemap.com); without one, the views are marked
    // treemap.setTreeMapLicense("MFL1.eyJ...")
    const dataFrame = treemap.JsonDataFrame.fromString(json);
    const model = new treemap.DefaultTreeMapModel(dataFrame);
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
    const colorMap = model.getColorMap('Profits');
    colorMap.palette = new treemap.PaletteFactory().getPalette('negpos');
    colorMap.interval.setValue(-63.93, 127.86);

    // Labels: the company names, shrunk to fit their cells
    const companySettings = settings.getColumnSettings('Company');
    companySettings.labelingMinimumCharactersToDisplay = 5;
    companySettings.labelingResizeTextToFitShape = true;
    companySettings.labelingVerticalAlignment = treemap.VerticalAlignment.Center;
    companySettings.labelingHorizontalAlignment = treemap.HorizontalAlignment.Center;

    return model;
}

function Menu({label, options, onChange}) {
    return (
        <label>{label}{' '}
            <select onChange={e => onChange(e.target.value)}>
                {options.map(option => <option key={option}>{option}</option>)}
            </select>
        </label>
    );
}

export default function Demo() {
    const [model, setModel] = useState(null);

    // The data: one row per company of the Forbes Global 2000 (2021), served next to the page
    useEffect(() => {
        fetch('Forbes Global 2000 - 2021.json')
            .then(response => response.text())
            .then(json => setModel(createModel(json)));
    }, []);

    if (model == null) return <p>Loading…</p>;

    // The menus change the settings of the model, which the treemap follows
    const settings = model.settings;
    return (
        <div className="demo">
            <header>
                <Menu label="Group by" options={Object.keys(groupings)}
                      onChange={value => settings.groupByColumns = treemap.KtList.fromJsArray(groupings[value])}/>
                <Menu label="Size" options={sizes} onChange={value => settings.sizeColumn = value}/>
                <Menu label="Color" options={colors} onChange={value => settings.colorColumn = value}/>
                <Menu label="Algorithm" options={Object.keys(algorithms)}
                      onChange={value => settings.defaultColumnSettings.algorithm = treemap.AlgorithmFactory[algorithms[value]]}/>
            </header>
            <div className="treemap">
                <TreeMap model={model}/>
            </div>
        </div>
    );
}
