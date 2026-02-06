<script setup lang="ts">
const slots = defineSlots<{
  default?: () => any,
}>()

const props = defineProps<{
  title: string;
}>()

</script>

<template>
  <fieldset class="border border-gray-200 p-3 rounded bg-gray-50">
    <legend class=" font-semibold text-blue-500">{{ props.title }}</legend>
    <div>
      <slot name="default"/>
    </div>
  </fieldset>
</template>

<style>
@reference "tailwindcss";
</style>
