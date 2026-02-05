<template>
  <section class="w-full ">
    <el-select v-model="input"
               :fit-input-width="false"
               :multiple="multiple"
               :tag-type="'success'"
               :clearable="clearable"
               filterable
               :placeholder="placeholder"
               :disabled="disabled===true?true:undefined"
               default-first-option
               :empty-values="[null, undefined]"
               :value-on-clear="null"
               @change="onSelect">

      <template #label="{ label, value }" v-if="showDetail">
        <span>{{ label }}: </span>
        <span class="font-medium text-sky-700">{{ value }}</span>
      </template>

      <el-option v-for="entry in entries" :value="entry.code" :label="entry.label">
        <span>{{ entry.label }}</span>
        <span v-if="showDetail"> : </span>
        <span v-if="showDetail">{{ entry.code }}</span>
      </el-option>

    </el-select>
  </section>
</template>

<script lang="ts" setup>
import {computed, ref, unref, watch} from "vue";
import {Dictionary} from "@/framework/util/Dictionary.ts";

const props = defineProps<{
  modelValue: String | Array<String> | null | undefined,
  multiple?: boolean,
  showDetail?: boolean,
  dictionary: Dictionary,
  disabled?: boolean,
  clearable?: boolean,
  placeholder?: string
}>()

const emits = defineEmits([
  'update:modelValue',
  'change'
])

const input = ref(props.modelValue);

watch(() => props.modelValue, _ => {
  input.value = props.modelValue
})

const entries = computed(() => {
  return props.dictionary?.entries??[];
})

const onSelect = (item: any) => {
  emits('update:modelValue', unref(input))
  emits('change', item)
}

</script>
