<script setup lang="ts">

const props = withDefaults(defineProps<{
  stickyTop?: boolean
}>(), {
  stickyTop: false
})

</script>

<template>
  <div class="z-10 sticky top-0" :class="{'sticky top-0 ':props.stickyTop}">
    <div class="p-1 rounded bg-gray-100 border border-gray-300 ">
      <div class="flex justify-between">
        <div class="">
          <slot name="left"/>
        </div>
        <div>
          <slot name="right"/>
          <slot name="default"/>
        </div>
      </div>
    </div>
  </div>
</template>
