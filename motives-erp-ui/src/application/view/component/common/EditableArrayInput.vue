<script setup lang="ts">

import {useTemplateRef} from "vue";

const input = useTemplateRef('input')

const emits = defineEmits<{
  (e: 'update:modelValue', value: string): void;
  (e: 'input', value: string): void;
}>()

const props = withDefaults(
  defineProps<{
    modelValue?: string;
    isEditing: boolean;
    disabled?: boolean;
    display?: any;
    type?: 'text' | 'textarea' | 'number'
  }>(),
  {
    isEditing: false,
    disabled: false,
    display: null,
    type: 'text'
  }
)

const handleInput = (value: string) => {
  emits('update:modelValue', value);
  emits('input', value)
}

const handleDblCLick = () => {
  input.value.focus()
}


</script>

<template>
  <div @dblclick="handleDblCLick">

    <template v-if="props.isEditing">
      <input class="app-table-column-input"
             ref="input"
             :disabled="props.disabled"
             :value="props.display||props.modelValue"
             @input="e=>{handleInput((e.target as HTMLInputElement)?.value!)}"
             v-if="props.type==='text'||props.type==='number'"

             :type="props.type"/>
      <textarea class="app-table-column-input"
                ref="input"
                :disabled="props.disabled"
                :value="props.display||props.modelValue"
                @input="e=>{handleInput((e.target as HTMLInputElement)?.value!)}"
                v-if="props.type==='textarea'"/>
    </template>

    <span v-if="!props.isEditing"
          class="font-bold text-blue-600 grow"
          :class="{'line-through  line-through text-gray-300': props.disabled}">{{ props.display || props.modelValue }}</span>
  </div>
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
