<template>
  <app-tag :type="entry.type" :plain="plain" :text="text">
    <span v-if="showValue">{{ entry.code ? entry.code + '-' : '' }}</span>
    <span>{{ entry.label || '-' }}</span>
  </app-tag>
</template>


<script lang="ts" setup>
import {computed} from "vue";
import {Dictionary, type DictionaryEntry, type DictionaryType} from "@/framework/util/Dictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = withDefaults(defineProps<{
  dictionary: Dictionary | Array<DictionaryEntry> | Object,
  value?: string | null | undefined,
  showValue?: boolean,
  plain?: boolean,
  type?: DictionaryType
  text?: boolean
}>(), {
  text: false,
  showValue: false,
})

let dict = props.dictionary instanceof Dictionary
  ? props.dictionary
  : props.dictionary instanceof Array
    ? Dictionary.fromEntries(props.dictionary)
    : Dictionary.fromObject(props.dictionary)

const entry = computed<DictionaryEntry>(() => {
  if (!props.dictionary) {
    return {
      code: '',
      label: props.value,
    } as DictionaryEntry;
  }
  let entry = dict.findEntry(props.value!);
  if (!entry) {
    return {
      code: '',
      label: props.value,
    } as DictionaryEntry;
  }
  return entry as DictionaryEntry;
})


</script>

