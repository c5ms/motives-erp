<template>
  <app-window v-model="visible" width="80%" height="80%" @close="handleCancel">
    <template #title>
      <app-icon :icon="FileText"/>
      <span>选择报价单</span>
    </template>
    <div class="h-full flex flex-col">
      <div class="p-4 border-b">
        <div class="grid grid-cols-2 gap-4">
          <div>
            <span class="text-gray-600">客户：</span>
            <span>{{ customerName || '-' }}</span>
          </div>
          <div>
            <span class="text-gray-600">订单款号：</span>
            <span>{{ styleNo || '-' }}</span>
          </div>
        </div>
      </div>
      <div class="flex-1 flex overflow-hidden">
        <div class="w-1/2 border-r overflow-auto">
          <el-table ref="quotationTable" :data="quotations" border highlight-current-row @current-change="handleQuotationChange" :loading="loading.isLoading" empty-text="暂无报价单">
            <el-table-column label="报价单号" prop="no" width="150" header-align="center"/>
            <el-table-column label="客户名称" prop="customerName" header-align="center"/>
            <el-table-column label="款号" prop="styleNo" width="120" header-align="center"/>
            <el-table-column label="品名" prop="productName" header-align="center"/>
            <el-table-column label="季节" prop="season" width="100" header-align="center"/>
          </el-table>
        </div>
        <div class="w-1/2 overflow-auto">
          <el-table :data="currentQuotationItems" border highlight-current-row :loading="loadingItems.isLoading" empty-text="请先选择报价单">
            <el-table-column label="颜色" prop="color" width="120" header-align="center"/>
            <el-table-column label="数量" prop="qty" width="100" align="right" header-align="center"/>
            <el-table-column label="单件成本" prop="unitCost" width="120" align="right" header-align="center" v-slot="{row}">
              <span>{{ formatMoney(row.unitCost, row.currency) }}</span>
            </el-table-column>
            <el-table-column label="单件报价" prop="unitPrice" width="120" align="right" header-align="center" v-slot="{row}">
              <span>{{ formatMoney(row.unitPrice, row.currency) }}</span>
            </el-table-column>
            <el-table-column label="GP" prop="gp" width="100" align="right" header-align="center" v-slot="{row}">
              <span>{{ formatMoney(row.gp, row.currency) }}</span>
            </el-table-column>
            <el-table-column label="币种" prop="currency" width="80" header-align="center"/>
            <el-table-column label="备注" prop="remark" header-align="center"/>
          </el-table>
        </div>
      </div>
      <div class="p-4 border-t flex justify-end gap-2">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleConfirm" :disabled="!currentQuotation">确定</el-button>
      </div>
    </div>
  </app-window>
</template>

<script setup lang="ts">
import {ref, watch, useTemplateRef} from "vue";
import AppWindow from "@/framework/component/AppWindow.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import quotationApi from "@/application/api/quotationApi.ts";
import type {QuotationDto} from "@/application/model/dto/QuotationDto";
import type {QuotationItemDto} from "@/application/model/dto/QuotationItemDto";
import {FileText} from "@icon-park/vue-next";
import {useLoading} from "@/framework/util/UseLoading.ts";
import type {TableInstance} from "element-plus";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  customerId?: number;
  customerName?: string;
  styleNo?: string;
}>()

const emits = defineEmits(['confirm', 'cancel'])

const visible = defineModel<boolean>({default: false})
const loading = useLoading()
const loadingItems = useLoading()
const quotationTable = useTemplateRef<TableInstance>('quotationTable')
const quotations = ref<QuotationDto[]>([])
const currentQuotation = ref<QuotationDto | null>(null)
const currentQuotationItems = ref<QuotationItemDto[]>([])

const loadQuotations = async () => {
  if (!props.customerId || !props.styleNo) {
    quotations.value = []
    return
  }
  try {
    loading.startLoading()
    const result = await quotationApi.list({
      customerId: props.customerId,
      styleNo: props.styleNo
    })
    quotations.value = result || []
  } catch (e) {
    console.error('加载报价单失败:', e)
  } finally {
    loading.finishLoading()
  }
}

const loadQuotationItems = async (quotationId: number) => {
  try {
    loadingItems.startLoading()
    const quotation = await quotationApi.getById(quotationId)
    if (quotation) {
      currentQuotation.value = quotation
      currentQuotationItems.value = quotation.items || []
    } else {
      currentQuotation.value = null
      currentQuotationItems.value = []
    }
  } catch (e) {
    console.error('加载报价单明细失败:', e)
    currentQuotation.value = null
    currentQuotationItems.value = []
  } finally {
    loadingItems.finishLoading()
  }
}

const handleQuotationChange = (quotation: QuotationDto | null) => {
  if (quotation?.id) {
    loadQuotationItems(quotation.id)
  } else {
    currentQuotation.value = null
    currentQuotationItems.value = []
  }
}

const formatMoney = (amount: number | null | undefined, currency?: string) => {
  if (amount === null || amount === undefined || isNaN(amount)) {
    return '-'
  }
  return utils.formatter.money(amount, {currency: currency || 'CNY', digits: 2})
}

const handleConfirm = () => {
  emits('confirm', {
    quotationId: currentQuotation.value?.id,
    items: currentQuotationItems.value
  })
  visible.value = false
}

const handleCancel = () => {
  emits('cancel')
  visible.value = false
}

watch(() => props.customerId, () => {
  if (visible.value) {
    loadQuotations()
  }
})

watch(() => props.styleNo, () => {
  if (visible.value) {
    loadQuotations()
  }
})

watch(visible, (val) => {
  if (val) {
    loadQuotations()
    currentQuotation.value = null
    currentQuotationItems.value = []
    setTimeout(() => {
      quotationTable.value?.setCurrentRow(null)
    }, 100)
  }
})
</script>



