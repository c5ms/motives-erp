<template>
  <app-window v-model="show" height="85%" title="跨公司物料台账详情" width="1000px" @close="handleClose">
    <div v-if="detail.isLoading" class="text-center py-12">加载中...</div>
    <div v-else-if="detail.isReady && detail.data" class="space-y-4 p-4">
      <app-panel title="台账信息" :icon="House">
        <el-descriptions :column="2" border label-width="7em">
          <el-descriptions-item label="订单号">{{ detail.data.bulkOrder?.no || '-' }}</el-descriptions-item>
          <el-descriptions-item label="合同编号">{{ detail.data.contract?.no || '-' }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ detail.data.supplier?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ detail.data.customer?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="加工厂">{{ detail.data.factory?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="大货款号">{{ detail.data.style?.bulkStyleNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="卖方公司">{{ detail.data.seller?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="买方公司">{{ detail.data.buyer?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="供应商品号">{{ detail.data.material?.supplierArticle || '-' }}</el-descriptions-item>
          <el-descriptions-item label="开票品名">{{ detail.data.material?.invoiceName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="币种">
            <app-dict-render :dictionary="BizDictionary.Currency" :value="detail.data.currency" />
          </el-descriptions-item>
          <el-descriptions-item label="出运时间">{{ detail.data.businessDate || '-' }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel title="台账余额" :icon="Wallet">
        <el-descriptions :column="4" border label-width="7em">
          <el-descriptions-item label="入账数量">
            <span class="text-green-600 font-semibold">{{ formatNumber(detail.data.inQty) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="入账原成本">
            <span class="text-green-600">{{ formatMoney(detail.data.inOriginalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="入账加价">
            <span class="text-green-600">{{ formatMoney(detail.data.inMarkupAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="入账总额">
            <span class="text-green-600 font-semibold">{{ formatMoney(detail.data.inTotalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="出账数量">
            <span class="text-blue-600">{{ formatNumber(detail.data.outQty) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="出账原成本">
            <span class="text-blue-600">{{ formatMoney(detail.data.outOriginalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="出账加价">
            <span class="text-blue-600">{{ formatMoney(detail.data.outMarkupAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="出账总额">
            <span class="text-blue-600">{{ formatMoney(detail.data.outTotalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="库存数量">
            <span class="text-red-600 font-bold">{{ formatNumber(detail.data.balanceQty) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="库存原成本">
            <span class="text-red-600">{{ formatMoney(detail.data.balanceOriginalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="库存加价">
            <span class="text-red-600">{{ formatMoney(detail.data.balanceMarkupAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="库存总额">
            <span class="text-red-600 font-bold">{{ formatMoney(detail.data.balanceTotalAmount) }}</span>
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
              <app-tag :type="row.direction === 'IN' ? 'success' : 'primary'">
                {{ row.direction === 'IN' ? '入账' : '出账' }}
              </app-tag>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="100" align="right">
            <template #default="{row}">
              <span :class="row.direction === 'IN' ? 'text-green-600' : 'text-blue-600'">
                {{ formatNumber(row.qty) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="原成本" width="120" align="right">
            <template #default="{row}">
              <span :class="row.direction === 'IN' ? 'text-green-600' : 'text-blue-600'">
                {{ formatMoney(row.originalAmount) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="加价" width="120" align="right">
            <template #default="{row}">
              <span :class="row.direction === 'IN' ? 'text-green-600' : 'text-blue-600'">
                {{ formatMoney(row.markupAmount) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="总额" width="120" align="right">
            <template #default="{row}">
              <span :class="row.direction === 'IN' ? 'text-green-600' : 'text-blue-600'">
                {{ formatMoney(row.totalAmount) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="业务日期" prop="businessDate" width="120"/>
          <el-table-column label="交易时间" prop="transactionTime" width="180"/>
        </el-table>
      </app-panel>
    </div>
    <div v-else-if="!detail.isLoading" class="text-center py-12 text-gray-500">台账不存在</div>
  </app-window>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { House, List, Wallet } from '@element-plus/icons-vue'
import AppWindow from '@/framework/component/AppWindow.vue'
import AppPanel from '@/framework/component/AppPanel.vue'
import AppTag from '@/framework/component/AppTag.vue'
import AppDictRender from '@/framework/component/AppDictRender.vue'
import useDataDetail from '@/framework/util/useDataDetail.ts'
import type { MaterialIntercompanyLedgerDto } from '@/application/model/dto/MaterialIntercompanyLedgerDto.ts'
import type { MaterialIntercompanyLedgerTransactionDto } from '@/application/model/dto/MaterialIntercompanyLedgerTransactionDto.ts'
import materialIntercompanyLedgerApi from '@/application/api/materialIntercompanyLedgerApi.ts'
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

const detail = useDataDetail<MaterialIntercompanyLedgerDto>()
const transactionRows = ref<MaterialIntercompanyLedgerTransactionDto[]>([])

const formatMoney = (amount?: number | null) => {
  return utils.formatter.money(amount ?? 0, { currency: detail.data?.currency || 'CNY', digits: 2 })
}

const formatNumber = (value?: number | null) => {
  return utils.formatter.number(value ?? 0, { digits: 2 })
}

const bizTypeConfig: Record<string, { label: string; type: 'primary' | 'success' | 'warning' | 'danger' | 'info' }> = {
  SHIPMENT_IN: { label: '出运入账', type: 'success' },
  INTERNAL_TRANSFER: { label: '内部转移', type: 'warning' },
}

const loadDetail = async () => {
  if (!props.ledgerId) return
  try {
    detail.startLoading()
    const ledger = await materialIntercompanyLedgerApi.getById(props.ledgerId)
    detail.load(ledger)
    transactionRows.value = ledger?.transactions ?? []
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