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
                     placeholder="请选择供应商"
                     @dblclick.stop.prevent="showSelectWindow = true"
                     @select="select">
      <template #default="{ item }">
        <div class="flex items-center justify-center">
          <span class="grow">{{ item.shortName || item.name || '-' }}</span>
          <span v-if="item.code" class="text-gray-400 text-sm ml-1">({{ item.code }})</span>
        </div>
      </template>
      <template #suffix>
        <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
      </template>
    </el-autocomplete>

    <supplier-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@icon-park/vue-next";
import SupplierSelectWindow from "@/application/view/support/select/SupplierSelectWindow.vue";
import supplierApi from "@/application/api/supplierApi.ts";
import type SupplierDto from "@/application/model/dto/SupplierDto";
import {useDebounceFn} from "@vueuse/core";

defineProps<{
  disabled?: boolean
}>()

const body = window.document.body;

const emits = defineEmits<{
  select: [supplier: SupplierDto | null]
}>()


const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<SupplierDto | null>(null)
const modelValue = defineModel<number | null>()

const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    emits('select', null)
    return
  }

  if (loading.value) {
    return
  }

  loading.value = true
  try {
    const supplier = await supplierApi.getById(id)
    select(supplier);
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

const search = async (queryString: string, cb: (list: SupplierDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const res = await supplierApi.search(queryString.trim())
    const list = res?.items ?? []
    cb(list)
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

const select = (supplier: SupplierDto|null) => {
  if (!supplier?.id) {
    clear()
    return;
  }
  modelValue.value = supplier.id
  selected.value = supplier
  display.value = `${supplier.shortName || supplier.name}(${supplier.code})`
  emits('select', supplier)
}

const debouncedLoadSupplier = useDebounceFn(load, 300)

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) {
    debouncedLoadSupplier(newId!)
  }
}, {immediate: true})
</script>
