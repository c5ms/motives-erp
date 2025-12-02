<template>
  <div class="flex gap-2">
    <el-input v-model="quotationNo" readonly :placeholder="isQueryReady ? '请选择报价单' : '请先选择客户和订单款号'" :disabled="disabled || !isQueryReady" style="flex: 1"/>
    <el-button type="primary" :icon="Search" @click="openDialog" :disabled="disabled || !isQueryReady">选择</el-button>
    <el-button v-if="input" :icon="Close" @click="clearSelection" :disabled="disabled">清空</el-button>
  </div>
  <quotation-select-dialog v-model="dialogVisible" :customer-id="customerId" :customer-name="customerName" :style-no="styleNo" @confirm="handleConfirm" @cancel="handleCancel"/>
</template>

<script setup lang="ts">
import {computed, ref, watch} from "vue";
import {Close, Search} from "@icon-park/vue-next";
import QuotationSelectDialog from "@/application/view/component/select/QuotationSelectDialog.vue";
import quotationApi from "@/application/api/quotationApi.ts";
import type {SalesOrderItemDto} from "@/application/model/dto/SalesOrderItemDto";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";

const props = defineProps<{
  disabled?: boolean
  customerId?: number
  customerName?: string
  styleNo?: string
  salesOrderId?: number
}>()

const emits = defineEmits(['change', 'items-saved'])

const input = defineModel<number | null>()
const dialogVisible = ref(false)
const quotationNo = ref('')
const loading = useLoading()

const isQueryReady = computed(() => {
  return !!(props.customerId && props.styleNo)
})

const openDialog = () => {
  if (isQueryReady.value) {
    dialogVisible.value = true
  }
}

const clearSelection = () => {
  input.value = null
  quotationNo.value = ''
  emits('change', null)
}

const handleConfirm = async (data: { quotationId?: number; items: SalesOrderItemDto[] }) => {
  if (!props.salesOrderId) {
    Notifier.messageWarning('订单ID不存在，无法保存明细')
    return
  }
  try {
    loading.startLoading()
    input.value = data.quotationId || null
    if (data.items && data.items.length > 0) {
      const savedItems = await salesOrderApi.saveItems(props.salesOrderId, data.items)
      Notifier.messageSuccess(`已成功添加 ${savedItems.length} 条订单明细`)
      emits('items-saved')
    }
    if (data.quotationId) {
      await loadQuotationNo(data.quotationId)
    }
    emits('change', input.value)
  } catch (e) {
    console.error('保存订单明细失败:', e)
    Notifier.messageError('保存失败: ' + (e as Error).message)
  } finally {
    loading.finishLoading()
    dialogVisible.value = false
  }
}

const handleCancel = () => {
  dialogVisible.value = false
}

const loadQuotationNo = async (quotationId: number | null) => {
  if (!quotationId) {
    quotationNo.value = ''
    return
  }
  try {
    const quotation = await quotationApi.getById(quotationId)
    if (quotation) {
      quotationNo.value = quotation.no || `报价单-${quotation.id}`
    } else {
      quotationNo.value = ''
    }
  } catch (e) {
    console.error('加载报价单失败:', e)
    quotationNo.value = ''
  }
}

watch(() => input.value, (val) => {
  loadQuotationNo(val ?? null)
}, {immediate: true})
</script>

