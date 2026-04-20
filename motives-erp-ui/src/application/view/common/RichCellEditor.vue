<script lang="ts" setup>
import { computed, nextTick, useTemplateRef } from 'vue';
import utils from '@/framework/util/Utils.ts';

const input = useTemplateRef<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>('input');

const $slots = defineSlots<{
  display?: {};
  suffix?: {};
  input?: {};
}>();

const emits = defineEmits<{
  (e: 'update:modelValue', value: string | number): void;
  (e: 'input', value: string | number): void;
  (e: 'change'): void;
}>();

interface SelectOption {
  label: string;
  value?: string | number;
  code?: string | number;
}

const props = withDefaults(
  defineProps<{
    modelValue?: string | number;
    isEditing: boolean;
    disabled?: boolean;
    display?: any;
    suffix?: string;
    border?: boolean;
    type?: 'text' | 'textarea' | 'number' | 'select';
    rows?: number;
    precision?: number;
    options?: SelectOption[];
  }>(),
  {
    isEditing: false,
    disabled: false,
    display: null,
    type: 'text',
    border: false,
    precision: undefined,
    options: () => [],
  },
);

const handleInput = (value: string) => {
  let outputValue: string | number = value;
  if (props.type === 'number' && value !== '') {
    const numValue = parseFloat(value);
    if (!isNaN(numValue)) {
      outputValue = numValue;
    }
  }
  emits('update:modelValue', outputValue);
  emits('input', outputValue);
};

const handleSelectChange = (event: Event) => {
  const select = event.target as HTMLSelectElement;
  const value = select.value;
  const selectedOption = props.options.find(opt => String(opt.value ?? opt.code) === value);
  const outputValue = selectedOption ? (selectedOption.value ?? selectedOption.code ?? value) : value;
  emits('update:modelValue', outputValue);
  emits('input', outputValue);
  emits('change');
};

const handleChange = () => {
  emits('change');
};

const handleDblCLick = () => {
  nextTick(() => {
    setTimeout(() => input.value?.focus(), 100);
  });
};

const step = computed(() => {
  if (props.type === 'number' && props.precision !== undefined) {
    return Math.pow(10, -props.precision);
  }
  return undefined;
});

const showInput = computed(() => {
  return props.isEditing && !props.disabled;
});

const formattedDisplay = computed(() => {
  const value = props.display || props.modelValue;
  if (props.type === 'select' && props.options.length > 0) {
    const option = props.options.find(opt => (opt.value ?? opt.code) === value);
    return option ? option.label : value;
  }
  if (props.type === 'number' && props.precision !== undefined && value !== null && value !== undefined && value !== '') {
    const numValue = typeof value === 'string' ? parseFloat(value) : value;
    if (!isNaN(numValue)) {
      return utils.formatter.number(numValue, { digits: props.precision });
    }
  }
  return value;
});
</script>

<template>
  <div v-if="showInput" class="size-full">
    <div class="flex size-full min-h-6 relative">
      <div v-if="!$slots.input" class="absolute size-full min-h-6">
        <input
          v-if="(props.type === 'text' || props.type === 'number') && !$slots.input"
          ref="input"
          :disabled="props.disabled"
          :step="step"
          :type="props.type"
          :value="props.display != null ? props.display : props.modelValue != null ? String(props.modelValue) : ''"
          class="app-inline-editor bg-yellow-50 focus:bg-yellow-200 border border-gray-200 outline-0 px-1 w-full h-full rounded"
          @change="handleChange"
          @input="
            e => {
              handleInput((e.target as HTMLInputElement)?.value!);
            }
          "
        />
        <textarea
          v-if="props.type === 'textarea' && !$slots.input"
          ref="input"
          :disabled="props.disabled"
          :rows="rows"
          :value="props.display || props.modelValue"
          class="h-full w-full focus:bg-yellow-200 bg-yellow-50 rounded outline-0 leading-4 border border-gray-200 resize-none px-1"
          @change="handleChange"
          @input="
            e => {
              handleInput((e.target as HTMLInputElement)?.value!);
            }
          "
        />
        <select
          v-if="props.type === 'select' && !$slots.input"
          ref="input"
          :disabled="props.disabled"
          :value="props.modelValue != null ? String(props.modelValue) : ''"
          class="app-inline-editor bg-yellow-50 focus:bg-yellow-200 border border-gray-200 outline-0 px-1 w-full h-full rounded"
          @change="handleSelectChange"
        >
          <option v-for="option in props.options" :key="String(option.value ?? option.code)" :value="String(option.value ?? option.code)">
            {{ option.label }}
          </option>
        </select>
      </div>
    </div>
  </div>

  <div v-if="!showInput" class="size-full" @dblclick="handleDblCLick">
    <pre v-if="props.type === 'textarea'" :title="formattedDisplay" class="h-full text-wrap text-ellipsis overflow-hidden leading-4">{{ formattedDisplay }}</pre>
    <div v-else>
      <div v-if="!$slots.display">{{ formattedDisplay }} {{ suffix }}</div>
      <slot v-if="$slots.display" name="display" />
      <slot name="suffix"></slot>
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
