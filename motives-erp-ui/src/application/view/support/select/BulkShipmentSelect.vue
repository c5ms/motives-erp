<template>
  <el-select v-model="modelValue"
             :disabled="disabled"
             clearable
             filterable
             remote
             :remote-method="search"
             :loading="loading"
             placeholder="请选择出货单"
             @change="handleChange">
    <el-option v-for="item in options" :key="item.id" :label="item.invoiceNo" :value="item.id!">
      <div class="flex items-center justify-between">
        <span>{{ item.invoiceNo }}</span>
        <span class="text-gray-400 text-sm">{{ item.customer?.shortName }}</span>
      </div>
    </el-option>
  </el-select>
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue'
import bulkShipmentApi from '@/application/api/bulkShipmentApi'
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto'

defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits<{
  change: [shipment: BulkShipmentDto | null]
}>()

const modelValue = defineModel<number | null>()
const loading = ref(false)
const options = ref<BulkShipmentDto[]>([])

const search = async (query: string) => {
  if (!query) {
    await load()
    return
  }
  try {
    loading.value = true
    const result = await bulkShipmentApi.query({ invoiceNo: query }, { page: 0, size: 20 })
    options.value = result.content ?? []
  } finally {
    loading.value = false
  }
}

const load = async () => {
  try {
    loading.value = true
    const result = await bulkShipmentApi.query({}, { page: 0, size: 20 })
    options.value = result.content ?? []
  } finally {
    loading.value = false
  }
}

const handleChange = (id: number | null) => {
  const shipment = options.value.find(item => item.id === id)
  emits('change', shipment || null)
}

onMounted(load)
</script>