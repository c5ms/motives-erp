<template>
  <div class="app-tag" :class="{
              'is-plain': plain,
              'is-primary': props.type == 'primary',
              'is-warning': props.type == 'warning',
              'is-danger': props.type == 'danger',
              'is-success': props.type == 'success',
              'is-info': props.type == 'info',
              'is-disabled': props.disabled
       }">
    <slot name="default"/>
  </div>
</template>

<script setup lang="ts">

const props = withDefaults(defineProps<{
  type?: "primary" | "success" | "warning" | "danger" | "info",
  plain?: boolean,
  disabled?: boolean
}>(), {
  type: "primary",
})
</script>


<style>
@import "tailwindcss";

.app-tag {
  @apply inline-block text-xs border  duration-150 cursor-default rounded p-1;

  &.is-primary {
    @apply bg-sky-100  text-sky-600 border-gray-200
  }

  &.is-success {
    @apply bg-green-100 text-green-600 border-gray-200
  }

  &.is-warning {
    @apply bg-yellow-100 text-yellow-600 border-gray-200
  }

  &.is-danger {
    @apply bg-red-100 text-red-600 border-gray-200
  }

  &.is-info {
    @apply bg-gray-100 text-gray-600 border-gray-200 ;
  }

  &.is-disabled {
    @apply line-through bg-gray-100 text-gray-600;
  }

  &.is-plain {
    @apply bg-blue-100 text-gray-600 border-gray-200 p-0 border-0 bg-none;
  }

}
</style>
