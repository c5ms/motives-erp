<template>
  <div v-if="props.value" class="app-dictionary" :class="{
    'is-plain': props.plain,
    'is-info': entry.type == 'info'|| !entry.type && !props.plain,
    'is-primary': entry.type == 'primary'|| !entry.type && !props.plain,
    'is-warning': props.type=='warning'||entry.type == 'warning'  && !props.plain,
    'is-danger': props.type=='danger'||entry.type == 'danger'  && !props.plain ,
    'is-success':props.type=='success'|| entry.type == 'success'   && !props.plain,
    'is-disabled': props.disabled || entry.disabled
  }">
    <span v-if="showValue">{{ entry.code }} - </span>
    <span>{{ entry.label }}</span>
  </div>
</template>


<script lang="ts" setup>
import {computed} from "vue";
import {Dictionary, type DictionaryEntry, type DictionaryType} from "@/framework/util/Dictionary.ts";

const props = withDefaults(defineProps<{
  dictionary: Dictionary,
  value?: string | null | undefined,
  showValue?: boolean,
  disabled?: boolean,
  plain?: boolean,
  type?: DictionaryType
}>(), {
  showValue: false,
})

const entry = computed<DictionaryEntry>(() => {
  let entry = props.dictionary.findEntry(props.value!);
  if (!entry) {
    return {
      code: '',
      label: props.value,
    } as DictionaryEntry;
  }
  return entry as DictionaryEntry;
})


</script>


<style>
@import "tailwindcss";

.app-dictionary {
  @apply inline-block text-xs border  duration-150 cursor-default rounded p-1;

  &.is-info {
    @apply bg-sky-100  text-gray-600 border-gray-800
  }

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

  &.is-disabled {
    @apply bg-gray-100 text-gray-600 border-gray-200 line-through;
  }

  &.is-disabled:hover {
    @apply bg-gray-100 text-gray-600 border-gray-200 line-through;
  }

  &.is-plain {
    @apply text-gray-600 border-gray-200 p-0 border-0 bg-transparent font-semibold;
  }

}
</style>
