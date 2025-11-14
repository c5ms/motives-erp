<template>
  <div class="relative w-full h-full">
    <div class="absolute w-full h-full">
      <slot/>
    </div>
  </div>
</template>

<script setup lang="ts">
import {onMounted} from "vue";

withDefaults(defineProps<{
  zIndex?: number,
}>(), {
  zIndex: 1,
})

const emits = defineEmits(['ready'])

onMounted(() => {
  emits('ready')
})

</script>

<style>
@import "tailwindcss";
</style>
