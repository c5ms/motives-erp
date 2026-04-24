<template>
  <span class="app-tag" :class="[`is-${type}`, plain && 'is-plain', text && 'is-text', disabled && 'is-disabled']">
    <slot />
  </span>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    type?: 'primary' | 'success' | 'warning' | 'danger' | 'info';
    plain?: boolean;
    text?: boolean;
    disabled?: boolean;
  }>(),
  { type: 'primary' },
);
</script>

<style>
@reference "tailwindcss";

.app-tag {
  @apply inline-block duration-150 cursor-default;
}

/* fill 模式：背景 + 边框 */
.app-tag:not(.is-text) {
  @apply text-xs rounded p-0.5 border;
}

.app-tag.is-primary:not(.is-text) {
  @apply bg-sky-100 text-sky-600 border-gray-200;
}
.app-tag.is-success:not(.is-text) {
  @apply bg-green-100 text-green-600 border-gray-200;
}
.app-tag.is-warning:not(.is-text) {
  @apply bg-yellow-100 text-yellow-600 border-gray-200;
}
.app-tag.is-danger:not(.is-text) {
  @apply bg-red-100 text-red-600 border-gray-200;
}
.app-tag.is-info:not(.is-text) {
  @apply bg-gray-100 text-gray-600 border-gray-200;
}
.app-tag.is-plain:not(.is-text) {
  @apply bg-blue-100 text-gray-800 border-gray-300;
}

.app-tag.is-text {
  /*@apply font-semibold;*/
}
.app-tag.is-text.is-primary {
  @apply text-sky-600;
}
.app-tag.is-text.is-success {
  @apply text-green-600;
}
.app-tag.is-text.is-warning {
  @apply text-yellow-600;
}
.app-tag.is-text.is-danger {
  @apply text-red-600;
}
.app-tag.is-text.is-info {
  @apply text-gray-600;
}
.app-tag.is-text.is-plain {
  @apply text-gray-800;
}

/* disabled */
.app-tag.is-disabled:not(.is-text) {
  @apply line-through bg-gray-100 text-gray-600;
}
.app-tag.is-disabled.is-text {
  @apply line-through text-gray-500;
}
</style>
