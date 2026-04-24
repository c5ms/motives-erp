<template>
  <app-tag :type="entry.type" :plain="plain" :text="text">
    <span v-if="showValue">{{ entry.code ? entry.code + '-' : '' }}</span>
    <span>{{ entry.label || '-' }}</span>
  </app-tag>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import { Dictionary, type DictionaryEntry, type DictionaryType } from '@/framework/util/Dictionary.ts';
import AppTag from '@/framework/component/AppTag.vue';

const props = withDefaults(
  defineProps<{
    dictionary?: Dictionary | Array<DictionaryEntry> | object | null;
    value?: string | null | undefined;
    showValue?: boolean;
    plain?: boolean;
    type?: DictionaryType;
    text?: boolean;
  }>(),
  {
    text: false,
    showValue: false,
  },
);

const dict = computed(() => {
  const d = props.dictionary;
  if (d == null) return Dictionary.fromEntries([]);
  if (d instanceof Dictionary) return d;
  if (Array.isArray(d)) return Dictionary.fromEntries(d);
  return Dictionary.fromObject(d);
});

const entry = computed<DictionaryEntry>(() => {
  if (props.dictionary == null) {
    return {
      code: '',
      label: props.value,
    } as DictionaryEntry;
  }
  let entry = dict.value.findEntry(props.value!);
  if (!entry) {
    return {
      code: '',
      label: props.value,
    } as DictionaryEntry;
  }
  return entry as DictionaryEntry;
});
</script>
