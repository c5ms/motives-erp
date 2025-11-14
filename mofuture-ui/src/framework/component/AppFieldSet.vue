<script setup lang="ts">
const slots = defineSlots<{
  default?: () => any,
}>()

const props = defineProps<{
  title: string;
}>()

</script>

<template>
  <fieldset class="border border-gray-200 p-3 rounded ">
    <legend class=" font-medium">{{ props.title }}</legend>
    <div>
      <slot name="default"/>
    </div>
  </fieldset>
</template>

<style>
@import "tailwindcss";
</style>
