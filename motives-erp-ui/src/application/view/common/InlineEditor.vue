<script setup lang="ts">

import {computed, nextTick, useTemplateRef} from "vue";
import utils from "@/framework/util/Utils.ts";

const input = useTemplateRef<HTMLInputElement | HTMLTextAreaElement>('input')

const $slots = defineSlots<{
  display?: {},
  suffix?: {},
  input?: {},
}>()

const emits = defineEmits<{
  (e: 'update:modelValue', value: string | number): void;
  (e: 'input', value: string | number): void;
  (e: 'change'): void;
}>()

const props = withDefaults(
  defineProps<{
    modelValue?: string | number;
    isEditing: boolean;
    disabled?: boolean;
    display?: any;
    suffix?: string;
    border?: boolean;
    type?: 'text' | 'textarea' | 'number';
    rows?: number;
    precision?: number;
  }>(),
  {
    isEditing: false,
    disabled: false,
    display: null,
    type: 'text',
    border: false,
    precision: undefined
  }
)

const handleInput = (value: string) => {
  let outputValue: string | number = value
  if (props.type === 'number' && value !== '') {
    const numValue = parseFloat(value)
    if (!isNaN(numValue)) {
      outputValue = numValue
    }
  }
  emits('update:modelValue', outputValue);
  emits('input', outputValue)
}

const handleChange = () => {
  emits('change')
}

const handleDblCLick = () => {
  nextTick(() => {
    setTimeout(() => (input.value)?.focus(), 100)
  })
}

const step = computed(() => {
  if (props.type === 'number' && props.precision !== undefined) {
    return Math.pow(10, -props.precision)
  }
  return undefined
})


const showInput = computed(() => {
  return props.isEditing && !props.disabled
})

const formattedDisplay = computed(() => {
  const value = props.display || props.modelValue
  if (props.type === 'number' && props.precision !== undefined && value !== null && value !== undefined && value !== '') {
    const numValue = typeof value === 'string' ? parseFloat(value) : value
    if (!isNaN(numValue)) {
      return utils.formatter.number(numValue, {digits: props.precision})
    }
  }
  return value
})

</script>

<template>
  <div @dblclick="handleDblCLick" class="space-x-1 w-full">
    <div v-if="showInput" class="flex">
      <input class="app-inline-editor min-h-full px-1 w-full"
             ref="input"
             :disabled="props.disabled"
             :value="props.display != null ? props.display : (props.modelValue != null ? String(props.modelValue) : '')"
             @input="e=>{handleInput((e.target as HTMLInputElement)?.value!)}"
             @change="handleChange"
             v-if="(props.type==='text'||props.type==='number') && !$slots.input"
             :type="props.type"
             :step="step"/>
      <textarea class="app-inline-editor min-h-full px-1 w-full"
                ref="input"
                :rows="rows"
                :disabled="props.disabled"
                :value="props.display||props.modelValue"
                @input="e=>{handleInput((e.target as HTMLInputElement)?.value!)}"
                @change="handleChange"
                v-if="props.type==='textarea' && !$slots.input"/>
      <slot name="input"/>
      <div class="ml-1">
        <slot name="suffix"> {{ suffix }}</slot>
      </div>
    </div>

    <div v-if="!showInput"
         :title="formattedDisplay"
         class="app-inline-editor-display "
         :class="{'border border-gray-100 bg-gray-50 px-1':props.border,'is-disabled': props.disabled}">
      <slot name="display" v-if="$slots.display"/>
      <span v-else>{{ formattedDisplay || '-' }}
        <slot name="suffix"> {{ suffix }}</slot>
      </span>
    </div>
  </div>
</template>

<style>
@reference "tailwindcss";

.app-inline-editor {
  @apply outline-none focus:bg-yellow-200 bg-yellow-50 resize-none  border border-gray-200 ;

  &:disabled {
    @apply bg-gray-100 line-through text-gray-300;
  }

  &::-webkit-outer-spin-button,
  &::-webkit-inner-spin-button {
    -webkit-appearance: none;
    margin: 0;
  }
}

.app-inline-editor-display {
  @apply  grow size-full ;

  &.is-disabled {
    @apply line-through text-gray-300;
  }

}

</style>
