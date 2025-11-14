<template>
  <template v-for="term in props.terms">
    <span v-if="term.highlight" class="app-grid-highlight">{{ term.content }}</span>
    <span v-if="!term.highlight">{{ term.content }}</span>
  </template>

</template>

<script setup lang="ts">

import type {HighlightTerm} from "@/framework/util/useDataGrid.ts";

declare type  Props = {
  terms: HighlightTerm[],
}

const props = withDefaults(defineProps<Props>(), {})


</script>

<style>
@import "tailwindcss";

.app-grid-highlight {
  background-color: #aed22a;
  border-radius: 3px;
  padding: 0 0;
}
</style>
