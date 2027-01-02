<script>
  import * as treemap from '@macrofocus/treemap';
  import TreeMap from './TreeMap.svelte';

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

  // The data: one row per company of the Forbes Global 2000 (2021), served next to the page. The model is not made
  // reactive ($state.raw): the treemap follows the changes of its settings by itself
  let model = $state.raw(null);
  fetch('Forbes Global 2000 - 2021.json')
    .then(response => response.text())
    .then(json => model = createModel(json));
</script>

{#if model == null}
  <p>Loading…</p>
{:else}
  {@const settings = model.settings}
  <div class="demo">
    <!-- The menus change the settings of the model, which the treemap follows -->
    <header>
      <label>Group by
        <select onchange={e => settings.groupByColumns = treemap.KtList.fromJsArray(groupings[e.target.value])}>
          {#each Object.keys(groupings) as option}<option>{option}</option>{/each}
        </select>
      </label>
      <label>Size
        <select onchange={e => settings.sizeColumn = e.target.value}>
          {#each sizes as option}<option>{option}</option>{/each}
        </select>
      </label>
      <label>Color
        <select onchange={e => settings.colorColumn = e.target.value}>
          {#each colors as option}<option>{option}</option>{/each}
        </select>
      </label>
      <label>Algorithm
        <select onchange={e => settings.defaultColumnSettings.algorithm = treemap.AlgorithmFactory[algorithms[e.target.value]]}>
          {#each Object.keys(algorithms) as option}<option>{option}</option>{/each}
        </select>
      </label>
    </header>
    <main>
      <TreeMap {model}/>
    </main>
  </div>
{/if}

<style>
  :global(html), :global(body), :global(#app) {
    height: 100%;
    margin: 0;
    font-family: system-ui, sans-serif;
  }

  .demo {
    height: 100%;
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
</style>
