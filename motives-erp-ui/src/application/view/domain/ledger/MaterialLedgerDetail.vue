<template>
  <app-window v-model="show" height="85%" title="物料台账详情" width="1000px" @close="handleClose">
    <div v-if="detail.isLoading" class="text-center py-12">加载中...</div>
    <div v-else-if="detail.isReady && detail.data" class="space-y-4 p-4">
      <app-panel title="台账信息" :icon="House">
        <el-descriptions :column="2" border label-width="7em">
          <el-descriptions-item label="订单号">{{ detail.data.bulkOrder?.no || '-' }}</el-descriptions-item>
          <el-descriptions-item label="合同编号">{{ detail.data.contract?.no || '-' }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ detail.data.supplier?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ detail.data.customer?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="加工厂">{{ detail.data.factory?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="PO号">{{ detail.data.bulkOrder?.po || '-' }}</el-descriptions-item>
          <el-descriptions-item label="PO子单号">{{ detail.data.bulkOrder?.poItem || '-' }}</el-descriptions-item>
          <el-descriptions-item label="款号">{{ detail.data.style?.styleNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="款式名称">{{ detail.data.style?.styleName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="季节">{{ detail.data.style?.styleSeason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="年份">{{ detail.data.style?.styleYear || '-' }}</el-descriptions-item>
          <el-descriptions-item label="供应商品号">{{ detail.data.material?.supplierArticle || '-' }}</el-descriptions-item>
          <el-descriptions-item label="开票品名">{{ detail.data.material?.invoiceName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="采购单位">{{ getUnitLabel(detail.data.material?.purchaseUnit) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="结算单价">{{ formatMoney(detail.data.settledUnitPrice) }}</el-descriptions-item>
          <el-descriptions-item label="开票单价">{{ formatMoney(detail.data.invoiceUnitPrice) }}</el-descriptions-item>
          <el-descriptions-item label="币种">
            <app-dict-render :dictionary="BizDictionary.Currency" :value="detail.data.currency" text />
          </el-descriptions-item>
          <el-descriptions-item label="入库时间">{{ detail.data.businessDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="入账数量">
            <span class="text-green-600 font-semibold">{{ formatNumber(detail.data.inQty) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="入账金额">
            <span class="text-green-600 font-semibold">{{ formatMoney(detail.data.inAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="出账数量">
            <span class="text-red-600">{{ formatNumber(detail.data.outQty) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="出账金额">
            <span class="text-red-600">{{ formatMoney(detail.data.outAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="库存数量">
            <span class="text-orange-600 font-bold">{{ formatNumber(detail.data.balanceQty) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="库存余额">
            <span class="text-orange-600 font-bold">{{ formatMoney(detail.data.balanceAmount) }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel title="出入库流水" :icon="List">
        <el-table :data="transactionRows" border empty-text="暂无流水记录" show-overflow-tooltip>
          <el-table-column label="业务类型" width="100" align="center">
            <template #default="{row}">
              <app-tag :type="bizTypeConfig[row.bizType]?.type || 'info'">
                {{ bizTypeConfig[row.bizType]?.label || row.bizType }}
              </app-tag>
            </template>
          </el-table-column>
          <el-table-column label="方向" width="80" align="center">
            <template #default="{row}">
              <app-tag :type="row.direction === 'IN' ? 'success' : 'danger'">
                {{ row.direction === 'IN' ? '入账' : '出账' }}
              </app-tag>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="100" align="right">
            <template #default="{row}">
              <span :class="row.direction === 'IN' ? 'text-green-600' : 'text-red-600'">
                {{ formatNumber(row.changeQty) }}{{ getUnitLabel(detail.data?.material?.purchaseUnit) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="120" align="right">
            <template #default="{row}">
              <span :class="row.direction === 'IN' ? 'text-green-600' : 'text-red-600'">
                {{ formatMoney(row.amount) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="业务日期" prop="businessDate" width="120"/>
          <el-table-column label="交易时间" prop="transactionTime" width="180"/>
        </el-table>
      </app-panel>

      <app-panel title="发票信息" :icon="DocumentCopy">
        <el-descriptions :column="2" border label-width="7em">
          <el-descriptions-item label="开票状态">
            <app-dict-render :dictionary="SysDictionary.MaterialPurchaseReceiptInvoiceStatus" :value="detail.data?.invoiceStatus" text />
          </el-descriptions-item>
          <el-descriptions-item label="结算金额">{{ formatMoney(detail.data?.inAmount) }}</el-descriptions-item>
          <el-descriptions-item label="已开票金额">{{ formatMoney(detail.data?.invoicedAmount) }}</el-descriptions-item>
          <el-descriptions-item label="未开票金额">{{ formatMoney(detail.data?.uninvoicedAmount) }}</el-descriptions-item>
          <el-descriptions-item label="发票号" :span="2">
            {{ detail.data?.invoiceNos?.join(', ') || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>
    </div>
    <div v-else-if="!detail.isLoading" class="text-center py-12 text-gray-500">台账不存在</div>
  </app-window>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { House, List, DocumentCopy } from '@element-plus/icons-vue'
import AppWindow from '@/framework/component/AppWindow.vue'
import AppPanel from '@/framework/component/AppPanel.vue'
import AppTag from '@/framework/component/AppTag.vue'
import AppDictRender from '@/framework/component/AppDictRender.vue'
import useDataDetail from '@/framework/util/useDataDetail.ts'
import type { MaterialLedgerDto } from '@/application/model/dto/MaterialLedgerDto.ts'
import type { MaterialLedgerTransactionDto } from '@/application/model/dto/MaterialLedgerTransactionDto.ts'
import materialLedgerApi from '@/application/api/materialLedgerApi.ts'
import SysDictionary from '@/application/dictionary/SysDictionary.ts'
import BizDictionary from '@/application/dictionary/BizDictionary.ts'
import utils from '@/framework/util/Utils.ts'

const props = defineProps<{
  modelValue: boolean
  ledgerId?: number
}>()

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
}>()

const show = ref(props.modelValue)
watch(() => props.modelValue, (v) => (show.value = v))
watch(show, (v) => emits('update:modelValue', v))

const detail = useDataDetail<MaterialLedgerDto>()
const transactionRows = ref<MaterialLedgerTransactionDto[]>([])

const formatMoney = (amount?: number | null) => {
  if (amount == null) return '-'
  return utils.formatter.money(amount, { currency: detail.data?.currency || 'CNY', digits: 2 })
}

const formatNumber = (value?: number | null) => {
  if (value == null) return '-'
  return utils.formatter.number(value, { digits: 2 })
}

const bizTypeConfig: Record<string, { label: string; type: string }> = {
  SETTLEMENT: { label: '结算入账', type: 'success' },
  BULK_SHIPMENT: { label: '成衣出货', type: 'warning' },
  MATERIAL_SHIPMENT: { label: '物料出运', type: 'warning' },
}

const getUnitLabel = (unitCode?: string | null) => {
  if (!unitCode) return ''
  return BizDictionary.MaterialUnit.findLabel(unitCode) || unitCode
}

const loadDetail = async () => {
  if (!props.ledgerId) return
  try {
    detail.startLoading()
    const [ledger, transactions] = await Promise.all([
      materialLedgerApi.getById(props.ledgerId),
      materialLedgerApi.listTransactions(props.ledgerId)
    ])
    detail.load(ledger)
    transactionRows.value = transactions ?? []
  } finally {
    detail.finishLoading()
  }
}

const handleClose = () => {
  show.value = false
}

watch(
  [() => props.modelValue, () => props.ledgerId],
  ([modelVal, id]) => {
    if (modelVal && id) {
      loadDetail()
    }
  },
  { immediate: true }
)
</script>