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
                   placeholder="请选择打样单"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.no ?? '-' }}</span>
        <span v-if="item.customer?.shortName" class="text-gray-400 text-sm ml-1">({{ item.customer.shortName }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <sample-order-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@icon-park/vue-next";
import SampleOrderSelectWindow from "@/application/view/support/select/SampleOrderSelectWindow.vue";
import sampleOrderApi from "@/application/api/sampleOrderApi.ts";
import type { SampleOrderDto } from "@/application/model/dto/SampleOrderDto"
import {useDebounceFn} from "@vueuse/core";

defineProps<{disabled?: boolean}>()

const body = window.document.body;

const emits = defineEmits<{select: [order: SampleOrderDto | null]}>()

const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<SampleOrderDto | null>(null)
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
    const order = await sampleOrderApi.getById(id)
    order ? select(order) : clear()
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

const search = async (queryString: string, cb: (list: SampleOrderDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const res = await sampleOrderApi.query({no: queryString.trim()}, {page: 0, size: 20})
    const list = res?.items ?? []
    cb(list)
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

const select = (order: SampleOrderDto | null) => {
  if (!order?.id) {
    clear()
    return
  }
  modelValue.value = order.id
  selected.value = order
  display.value = `${order.no ?? ''}${order.customer?.shortName ? ` (${order.customer.shortName})` : ''}`.trim() || '-'
  emits('select', order)
}

const debouncedLoad = useDebounceFn(load, 300)

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) {
    debouncedLoad(newId!)
  }
}, {immediate: true})
</script>
