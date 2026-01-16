<template>
  <div class="flex items-center gap-2 w-full">
    <el-input v-model="displayText" :disabled="disabled" class="flex-1" clearable placeholder="请选择供应商" readonly @dblclick.stop.prevent="showSelectWindow = true">
      <template #suffix>
        <el-icon v-if="loading" class="is-loading">
          <Loading/>
        </el-icon>
        <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
        <el-button v-if="modelValue" :disabled="disabled" :icon="Clear" link @click="handleClear"/>
      </template>
    </el-input>

    <supplier-select-window v-model="showSelectWindow" @change="handleSelectSupplier"/>
  </div>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Clear, Loading, Search} from "@icon-park/vue-next";
import SupplierSelectWindow from "@/application/view/support/select/SupplierSelectWindow.vue";
import supplierApi from "@/application/api/supplierApi.ts";
import type SupplierDto from "@/application/model/dto/SupplierDto";
import {useDebounceFn} from "@vueuse/core";

defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits<{
  'update:modelValue': [id: number | null]
  select: [supplier: SupplierDto | null]
}>()

const modelValue = defineModel<number | null>()

const displayText = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const currentSupplier = ref<SupplierDto | null>(null)

const loadSupplier = async (id: number | null) => {
  if (!id) {
    displayText.value = ''
    currentSupplier.value = null
    emits('select', null)
    return
  }

  if (loading.value) {
    return
  }

  loading.value = true
  try {
    const supplier = await supplierApi.getById(id)
    if (supplier) {
      currentSupplier.value = supplier
      displayText.value = `${supplier.shortName || supplier.name}`
      emits('select', supplier)
    } else {
      displayText.value = ''
      currentSupplier.value = null
      emits('select', null)
    }
  } catch (e) {
    displayText.value = ''
    currentSupplier.value = null
    emits('select', null)
  } finally {
    loading.value = false
  }
}

const debouncedLoadSupplier = useDebounceFn(loadSupplier, 300)

const handleSelectSupplier = (supplier: SupplierDto | null) => {
  if (supplier?.id) {
    modelValue.value = supplier.id
    currentSupplier.value = supplier
    displayText.value = `${supplier.shortName || supplier.name}`
    emits('select', supplier)
  } else {
    handleClear()
  }
}

const handleClear = () => {
  modelValue.value = null
  displayText.value = ''
  currentSupplier.value = null
  emits('select', null)
}

watch(modelValue, (newId) => {
  if (newId !== currentSupplier.value?.id) {
    debouncedLoadSupplier(newId!)
  }
}, {immediate: true})
</script>
