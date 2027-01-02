<script setup>
import {onMounted, shallowRef} from 'vue';
import * as treemap from '@macrofocus/treemap';
import TreeMap from './TreeMap.vue';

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

// The model is not made reactive: the treemap follows the changes of its settings by itself
const model = shallowRef(null);

// The data: one row per company of the Forbes Global 2000 (2021), served next to the page
onMounted(async () => {
  const json = await (await fetch('Forbes Global 2000 - 2021.json')).text();
  model.value = createModel(json);
});

// The menus change the settings of the model
const settings = () => model.value.settings;
const setGroupBy = value => settings().groupByColumns = treemap.KtList.fromJsArray(groupings[value]);
const setSize = value => settings().sizeColumn = value;
const setColor = value => settings().colorColumn = value;
const setAlgorithm = value => settings().defaultColumnSettings.algorithm = treemap.AlgorithmFactory[algorithms[value]];
</script>

<template>
  <p v-if="model == null">Loading…</p>
  <div v-else class="demo">
    <header>
      <label>Group by
        <select @change="setGroupBy($event.target.value)">
          <option v-for="option in Object.keys(groupings)" :key="option">{{ option }}</option>
        </select>
      </label>
      <label>Size
        <select @change="setSize($event.target.value)">
          <option v-for="option in sizes" :key="option">{{ option }}</option>
        </select>
      </label>
      <label>Color
        <select @change="setColor($event.target.value)">
          <option v-for="option in colors" :key="option">{{ option }}</option>
        </select>
      </label>
      <label>Algorithm
        <select @change="setAlgorithm($event.target.value)">
          <option v-for="option in Object.keys(algorithms)" :key="option">{{ option }}</option>
        </select>
      </label>
    </header>
    <main>
      <TreeMap :model="model"/>
    </main>
  </div>
</template>

<style>
html, body, #app {
  height: 100%;
  margin: 0;
  font-family: system-ui, sans-serif;
}

.demo {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.demo header {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  padding: 8px 12px;
  border-bottom: 1px solid #ddd;
  font-size: 14px;
}

.demo main {
  flex: 1;
  position: relative;
}
</style>
