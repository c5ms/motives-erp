<script setup lang="ts">
const slots = defineSlots<{
  title?: {},
  default?: {},
  buttons?: {},
  footer?: {},
}>()
</script>

<template>
  <div class=" border border-gray-300  duration-150 rounded hover:bg-gray-100 hover:border-gray-400 flex flex-col bg-white overflow-hidden">
    <div class="border-b border-b-gray-200 p-2 bg-gray-100 overflow-hidden" v-if="slots.title || slots.buttons">
      <div class="flex justify-between items-start">
        <div class="text-lg font-semibold text-gray-800 truncate">
          <slot name="title"/>
        </div>
        <div>
          <slot name="buttons"/>
        </div>
      </div>
    </div>
    <div class="p-2 grow">
      <slot name="default"/>
    </div>
    <div class="border-t border-t-gray-200 p-2" v-if="slots.footer">
      <slot name="footer"/>
    </div>
  </div>
</template>

<style scoped>

</style>
