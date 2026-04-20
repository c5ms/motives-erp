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
                   placeholder="请选择第三方公司"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.shortName || item.name || '-' }}</span>
        <span v-if="item.name" class="text-gray-400 text-sm ml-1">({{ item.name }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <third-company-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@element-plus/icons-vue";
import ThirdCompanySelectWindow from "@/application/view/support/select/ThirdCompanySelectWindow.vue";
import thirdCompanyApi from "@/application/api/thirdCompanyApi.ts";
import type {ThirdCompanyDto} from "@/application/model/dto/ThirdCompanyDto";
import {useDebounceFn} from "@vueuse/core";

const props = defineProps<{
  disabled?: boolean
}>()

const body = window.document.body;

const emits = defineEmits<{
  select: [item: ThirdCompanyDto | null]
}>()

const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<ThirdCompanyDto | null>(null)
const modelValue = defineModel<number | null>()

const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    emits('select', null)
    return
  }

  if (loading.value) return

  loading.value = true
  try {
    const item = await thirdCompanyApi.getById(id)
    if (item) select(item)
    else clear()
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

const search = async (queryString: string, cb: (list: ThirdCompanyDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const res = await thirdCompanyApi.search(queryString.trim())
    cb(res?.items ?? [])
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

const select = (item: ThirdCompanyDto | null) => {
  if (!item?.id) {
    clear()
    return
  }
  modelValue.value = item.id
  selected.value = item
  display.value = item.shortName || item.name || ''
  emits('select', item)
}

const debouncedLoad = useDebounceFn(load, 300)

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) debouncedLoad(newId!)
}, {immediate: true})
</script>