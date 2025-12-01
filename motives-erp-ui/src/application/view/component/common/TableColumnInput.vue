<script setup lang="ts">

import {computed} from "vue";

const emits = defineEmits<{
  (e: 'update:input', value: string): void;
  (e: 'input', value: string): void;
}>()

const props = defineProps<{
  input?: string;
  isEditing: boolean;
  disabled?: boolean;
  displayValue?: any;
}>()

const handleInput = (value: string) => {
  emits('update:input', value);
  emits('input', value)
}


const display= computed(() => {
  if (props.displayValue) {
    return props.displayValue
  }
  return props.input
})

</script>

<template>
  <input class="app-table-column-input"
         :disabled="props.disabled"
         :value="display"
         @input="e=>{handleInput((e.target as HTMLInputElement)?.value!)}"
         v-if="props.isEditing"/>
  <span v-if="!props.isEditing"
        class="font-bold text-blue-600 grow">{{ display }}</span>
</template>

<style>
@import "tailwindcss";

.app-table-column-input {
  @apply w-full outline-none focus:bg-yellow-200 bg-yellow-50 resize-none  border border-gray-200 px-1;

  &:disabled {
    @apply bg-gray-100 line-through text-gray-300;
  }

  &::-webkit-outer-spin-button,
  &::-webkit-inner-spin-button {
    -webkit-appearance: none;
    margin: 0; /* 移除默认边距，避免布局偏移 */
  }
}

</style>
