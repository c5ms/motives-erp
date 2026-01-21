<script setup lang="ts">

const props = defineProps<{
  label?: string,
  labelWidth?: string
  newLine?: boolean
}>();

</script>

<template>
  <div class="w-80" :class="{'block': props.newLine,'inline-block': !props.newLine}">
    <div class="w-full flex justify-center items-center space-x-1 py-1 pr-4">
      <div class="text-sm text-gray-700 text-right">
        <div>{{ props.label }}</div>
      </div>
      <div class="grow">
        <slot name="default"/>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>
