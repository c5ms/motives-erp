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
                   placeholder="请选择手册编号"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <template #default="{ item }">
      <div class="flex items-center gap-2">
        <span>{{ item.emlNo ?? '-' }}</span>
        <span v-if="item.bizopEtpsNm" class="text-gray-400 text-sm">({{ item.bizopEtpsNm }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <sas-npts-eml-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from 'vue'
import {Search} from "@element-plus/icons-vue";
import type {SasNptsEmlHeadDto} from '@/application/model/dto/SasNptsEmlHeadDto.ts'
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi.ts'
import SasNptsEmlSelectWindow from '@/application/view/support/select/SasNptsEmlSelectWindow.vue'
import {useDebounceFn} from '@vueuse/core'

const props = defineProps<{
  disabled?: boolean
}>()

const body = window.document.body

const emits = defineEmits<{
  select: [eml: SasNptsEmlHeadDto | null]
}>()

const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<SasNptsEmlHeadDto | null>(null)
const modelValue = defineModel<number | null>()

const formatDisplay = (e: SasNptsEmlHeadDto) =>
  `${e.emlNo ?? ''}`.trim()

const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)
}

const search = async (queryString: string, cb: (list: SasNptsEmlHeadDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const keyword = queryString.trim()
    const res = await sasNptsEmlApi.search(keyword, {page: 0, size: 20})
    cb(res?.items ?? [])
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

const select = (eml: SasNptsEmlHeadDto | null) => {
  if (!eml?.id) {
    clear()
    return
  }
  modelValue.value = eml.id
  selected.value = eml
  display.value = formatDisplay(eml)
  emits('select', eml)
}

const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    return
  }
  if (loading.value) return
  loading.value = true
  try {
    const e = await sasNptsEmlApi.getById(id)
    if (e) {
      select(e)
    } else {
      clear()
    }
  } catch {
    clear()
  } finally {
    loading.value = false
  }
}

const debouncedLoad = useDebounceFn(load, 300)

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) debouncedLoad(newId!)
}, {immediate: true})
</script>
