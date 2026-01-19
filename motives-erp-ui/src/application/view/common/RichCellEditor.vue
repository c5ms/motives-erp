<script lang="ts" setup>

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
  <div v-if="showInput" class="size-full ">
    <div class="flex size-full min-h-6 relative">
      <div v-if="!$slots.input" class="absolute size-full min-h-6">
        <input v-if="(props.type==='text'||props.type==='number') && !$slots.input"
               ref="input"
               :disabled="props.disabled"
               :step="step"
               :type="props.type"
               :value="props.display != null ? props.display : (props.modelValue != null ? String(props.modelValue) : '')"
               class="app-inline-editor bg-yellow-50  focus:bg-yellow-200 border border-gray-200 outline-0 py-0.5 px-1 w-full h-full"
               @change="handleChange"
               @input="e=>{handleInput((e.target as HTMLInputElement)?.value!)}"/>
        <textarea v-if="props.type==='textarea' && !$slots.input"
                  ref="input"
                  :disabled="props.disabled"
                  :rows="rows"
                  :value="props.display||props.modelValue"
                  class="h-full w-full  focus:bg-yellow-200 bg-yellow-50  rounded outline-0 leading-4 border border-gray-200 resize-none"
                  @change="handleChange"
                  @input="e=>{handleInput((e.target as HTMLInputElement)?.value!)}"/>
      </div>
    </div>
  </div>

  <div v-if="!showInput" class="size-full " @dblclick="handleDblCLick">
    <pre :title="formattedDisplay"
         v-if="props.type==='textarea'"
         class="h-full text-wrap text-ellipsis overflow-hidden leading-4">{{ formattedDisplay || '-' }}</pre>
    <div v-else class="flex items-center">
      <div>{{ formattedDisplay || '-' }}</div>
      <slot v-if="$slots.display" name="display"/>
      <slot name="suffix"> {{ suffix }}</slot>
    </div>
  </div>
</template>

<style>
@reference "tailwindcss";

.app-inline-editor {
  &::-webkit-outer-spin-button,
  &::-webkit-inner-spin-button {
    -webkit-appearance: none;
    margin: 0;
  }
}

</style>
