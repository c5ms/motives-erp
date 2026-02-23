<template>
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :disabled="disabled===true?true:undefined"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   :append-to="body"
                   highlight-first-item
                   clearable
                   @clear="clear"
                   placeholder="请选择款式"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.styleName || item.customerStyleNo || '-' }}</span>
        <span v-if="item.customerStyleNo" class="text-gray-400 text-sm ml-1">({{ item.customerStyleNo }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <style-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@icon-park/vue-next";
import StyleSelectWindow from "@/application/view/support/select/StyleSelectWindow.vue";
import styleApi from "@/application/api/styleApi.ts";
import type { StyleDto } from "@/application/model/dto/StyleDto";
import {useDebounceFn} from "@vueuse/core";

defineProps<{
  disabled?: boolean
}>()

const body = window.document.body;

const emits = defineEmits<{
  select: [style: StyleDto | null]
}>()

const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<StyleDto | null>(null)
const modelValue = defineModel<number | null>()

const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    return
  }
  if (loading.value) return
  loading.value = true
  try {
    const style = await styleApi.getById(id)
    style ? select(style) : clear()
  } catch {
    clear()
  } finally {
    loading.value = false
  }
}

const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)
}

const search = async (queryString: string, cb: (list: StyleDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const res = await styleApi.search(queryString.trim())
    const list = res?.items ?? []
    cb(list)
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

const select = (style: StyleDto | null) => {
  if (!style?.id) {
    clear()
    return
  }
  modelValue.value = style.id
  selected.value = style
  display.value = style.styleName ? (style.customerStyleNo ? `${style.styleName} (${style.customerStyleNo})` : style.styleName) : (style.customerStyleNo || '-')
  emits('select', style)
}

const debouncedLoad = useDebounceFn(load, 300)

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) {
    debouncedLoad(newId!)
  }
}, {immediate: true})
</script>
