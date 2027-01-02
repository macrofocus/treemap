<!-- A Svelte component around the treemap of TreeMap: it renders the treemap of its model into its element -->
<script>
  import {onMount} from 'svelte';
  import * as treemap from '@macrofocus/treemap';

  /** @type {{model: object}} A DefaultTreeMapModel, whose settings the treemap follows */
  let {model} = $props();

  // JsTreeMap renders into the element of an id
  const id = 'treemap-' + Math.random().toString(36).slice(2);

  onMount(() => {
    new treemap.JsTreeMap(id, model);
  });
</script>

<div {id} class="treemap"></div>

<style>
  /* The treemap fills the element it is rendered into */
  .treemap {
    width: 100%;
    height: 100%;
    position: relative;
    user-select: none;
  }
</style>
