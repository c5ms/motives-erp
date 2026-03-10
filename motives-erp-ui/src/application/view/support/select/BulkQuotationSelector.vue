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
                   placeholder="请选择报价单"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <template #default="{ item }">
      <div class="flex items-center gap-2">
        <span>{{ item.no ?? '-' }}</span>
        <span v-if="item.style?.styleNo" class="text-gray-400 text-sm">({{ item.style?.styleNo }})</span>
        <span class="text-gray-500 text-sm">{{ utils.formatter.money(item.unitPrice ?? 0, {currency: item.currency}) }}</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <bulk-quotation-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from 'vue'
import {Search} from "@element-plus/icons-vue";
import type {BulkQuotationDto} from '@/application/model/dto/BulkQuotationDto.ts'
import bulkQuotationApi from '@/application/api/bulkQuotationApi.ts'
import BulkQuotationSelectWindow from '@/application/view/support/select/BulkQuotationSelectWindow.vue'
import {useDebounceFn} from '@vueuse/core'
import utils from '@/framework/util/Utils.ts'

const props = defineProps<{
  disabled?: boolean
  customerId?: number
}>()

const body = window.document.body

const emits = defineEmits<{
  select: [quotation: BulkQuotationDto | null]
}>()

const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<BulkQuotationDto | null>(null)
const modelValue = defineModel<number | null>()

const formatDisplay = (q: BulkQuotationDto) =>
  `${q.no ?? ''} ${utils.formatter.money(q.unitPrice ?? 0, {currency: q.currency})}`.trim()

const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)
}

const search = async (queryString: string, cb: (list: BulkQuotationDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const keyword = queryString.trim()
    const res = await bulkQuotationApi.search(keyword, props.customerId, {page: 0, size: 20})
    cb(res?.items ?? [])
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

const select = (quotation: BulkQuotationDto | null) => {
  if (!quotation?.id) {
    clear()
    return
  }
  modelValue.value = quotation.id
  selected.value = quotation
  display.value = formatDisplay(quotation)
  emits('select', quotation)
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
    const q = await bulkQuotationApi.getById(id)
    q ? select(q) : clear()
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
