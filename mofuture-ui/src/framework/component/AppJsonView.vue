<script setup lang="ts">

import {JsonViewer} from "vue3-json-viewer";

const props = defineProps<{
  value: any
}>()

</script>

<template>
  <json-viewer :expand-depth="2" expanded :value="props.value"/>
</template>

<style>
@import "vue3-json-viewer/dist/vue3-json-viewer.css";
</style>
