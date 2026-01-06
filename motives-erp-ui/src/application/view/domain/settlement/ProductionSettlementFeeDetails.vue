<template>
  <app-panel title="扣补款明细" :icon="TableFile">
    <div  class="relative inline-block" >
      <el-table :data="items"
                border
                empty-text="暂无扣补款明细"
                show-summary
                :summary-method="summaryMethod"
                native-scrollbar>
        <el-table-column label="费用类型" prop="name" width="200" align="center" v-slot="{row}">
          <app-dict-render :dictionary="bizDictionary.FeeType" :value="row.name"/>
        </el-table-column>
        <el-table-column label="扣补款类型" prop="type" width="200" align="center" v-slot="{row}">
          <app-dict-render :dictionary="SysDictionary.SettlementOrderFeeDetailType" :value="row.type"/>
        </el-table-column>
        <el-table-column label="费用" prop="fee" width="200" align="right" v-slot="{row}">
          <span :style="{color: row.type === SettlementOrderFeeDetailType.DEDUCTION.name ? 'red' : row.type === SettlementOrderFeeDetailType.ADDITION.name ? 'green' : 'blue'}">
            <span v-if="row.type === SettlementOrderFeeDetailType.DEDUCTION.name">-</span>
            <span v-else-if="row.type === SettlementOrderFeeDetailType.ADDITION.name">+</span>
            {{row.fee != null ? utils.formatter.money(Math.abs(row.fee || 0), {currency: settlement.currency}) : '-'}}
          </span>
        </el-table-column>
        <el-table-column label="备注" prop="remark" header-align="center" width="450" v-slot="{row}">
          <span>{{ row.remark || '-' }}</span>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script setup lang="ts">
import {toRefs, watch, ref} from "vue";
import {TableFile} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type ProductionSettlementDto from "@/application/model/dto/ProductionSettlementDto";
import type SettlementOrderFeeDetailDto from "@/application/model/dto/SettlementOrderFeeDetailDto";
import productionSettlementApi from "@/application/api/productionSettlementApi.ts";
import utils from "@/framework/util/Utils.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SettlementOrderFeeDetailType from "@/application/model/enums/SettlementOrderFeeDetailType.ts";
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";

const props = defineProps<{
  settlement: ProductionSettlementDto;
  settlementOrderId?: number;
}>()

const {settlement} = toRefs(props)

const items = ref<SettlementOrderFeeDetailDto[]>([])
const bulkOrders = ref<BulkOrderVo[]>([])

const loadItems = async () => {
  if (!props.settlementOrderId) {
    items.value = []
    return
  }
  try {
    items.value = await productionSettlementApi.feeDetails(props.settlementOrderId)
  } catch (error) {
    console.error('加载扣补款明细失败:', error)
    items.value = []
  }
}

const loadBulkOrders = async () => {
  if (!settlement.value?.id) {
    bulkOrders.value = []
    return
  }
  try {
    bulkOrders.value = await productionSettlementApi.bulkOrders(settlement.value.id)
  } catch (error) {
    console.error('加载销售订单列表失败:', error)
    bulkOrders.value = []
  }
}


watch(() => props.settlementOrderId, () => {
  loadItems()
}, {immediate: false})

watch(() => settlement.value?.id, () => {
  loadBulkOrders()
}, {immediate: false})

defineExpose({
  loadItems
})

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || 'CNY'
  return utils.formatter.money(amount || 0, {currency})
}

const summaryMethod = ({columns, data}: { columns: any[]; data: SettlementOrderFeeDetailDto[] }) => {
  const sums: (string | number)[] = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    const columnLabel = column.label
    if (columnLabel === '费用') {
      const totalAmount = data.reduce((sum, row) => {
        const fee = row.fee || 0
        if (row.type === SettlementOrderFeeDetailType.DEDUCTION.name) {
          return sum - fee
        } else {
          return sum + fee
        }
      }, 0)
      sums[index] = formatMoney(totalAmount)
    } else {
      sums[index] = ''
    }
  })
  return sums
}
</script>

