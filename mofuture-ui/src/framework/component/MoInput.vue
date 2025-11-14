<template>
  <div class="motives-input">
    <label :for="id" v-if="props.label">
      <span class="motives-input__label" :class="labelClass">{{ props.label }}</span>
    </label>
    <div class="motives-input__wrapper"
         :class="{border: props.border}">
      <input :type="type"
             :id="id"
             @change="onChange"
             class="motives-input__inner"
             :class="{'bg':props.bg}"
             :maxlength="maxLength"
             autocomplete="off"
             :placeholder="placeholder"
             v-model="value"/>
      <div v-if="$slots.append">
        <slot name="append"/>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">

import {computed, useId} from "vue";

interface Props {
  bg?: boolean,
  label?: string;
  placeholder?: string,
  labelWidth?: string;
  border?: boolean;
  maxLength?: number;
  min?: number;
  type?: "number" | "text" | "time" | "url" | "week" | "year" | "color" | "date" | "email" | "textarea";
}

const value = defineModel<any>()
const props = withDefaults(defineProps<Props>(), {
  type: "text",
})
const emits = defineEmits(['change'])


const id = useId()
const labelClass = computed(() => {
  return {
    'width': props.labelWidth
  };
})

const onChange = () => {
  emits('change', value.value)
}

</script>

<style>
@import "tailwindcss";

.motives-input {
  @apply space-x-1 text-sm flex w-full justify-center items-center;
}

.motives-input__label {
  @apply mr-2  inline-block text-right;
}

.motives-input__wrapper {
  @apply grow flex  border-b border-gray-300    box-border;

  &.border {
    @apply border rounded focus:bg-amber-100 hover:bg-amber-50;
  }
}

.motives-input__inner {
  @apply grow border-none outline-0 space-x-1 p-1;

  &::-webkit-outer-spin-button,
  &::-webkit-inner-spin-button {
    -webkit-appearance: none;
    margin: 0; /* 移除默认边距，避免布局偏移 */
  }

  &.bg {
    @apply focus:bg-yellow-200  ;
  }
}

</style>
