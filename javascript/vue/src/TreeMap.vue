<!-- A Vue component around the treemap of TreeMap: it renders the treemap of its model into its element -->
<script setup>
import {onMounted, useId} from 'vue';
import * as treemap from '@macrofocus/treemap';

const props = defineProps({
  // A DefaultTreeMapModel, whose settings the treemap follows
  model: {type: Object, required: true},
});

// JsTreeMap renders into the element of an id
const id = 'treemap-' + useId();

onMounted(() => {
  new treemap.JsTreeMap(id, props.model);
});
</script>

<template>
  <div :id="id" class="treemap"></div>
</template>

<style scoped>
/* The treemap fills the element it is rendered into */
.treemap {
  width: 100%;
  height: 100%;
  position: relative;
  user-select: none;
}
</style>
