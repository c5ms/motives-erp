<template>
  <app-panel title="其他费用明细" :icon="TableFile">
    <div class="relative inline-block">
      <el-table :data="fees"
                border
                empty-text="暂无结算项"
                header-align="center"
                show-summary
                :summary-method="summaryMethod"
                native-scrollbar>
        <el-table-column label="费用名称" prop="feeName" header-align="center" width="200"/>
        <el-table-column label="款号" prop="styleNo" header-align="center" width="200"/>
        <el-table-column label="金额" prop="amount" width="200" header-align="center" align="right">
          <template #default="{row}">
            <span>{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" header-align="center" width="450"/>
      </el-table>
      <purchase-settlement-stat-line :settlement="settlement"/>
    </div>
  </app-panel>
</template>

<script setup lang="ts">
import {TableFile} from "@icon-park/vue-next";
import {toRefs} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import utils from "@/framework/util/Utils.ts";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import type PurchaseSettlementOtherFeeDto from "@/application/model/dto/PurchaseSettlementOtherFeeDto";
import PurchaseSettlementStatLine from "@/application/view/component/settlement/PurchaseSettlementStatLine.vue";

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  fees: PurchaseSettlementOtherFeeDto[];
}>()

const {settlement} = toRefs(props)

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || 'CNY'
  return utils.formatter.money(amount || 0, {currency})
}

const summaryMethod = ({columns, data}: { columns: any[]; data: PurchaseSettlementOtherFeeDto[] }) => {
  const sums: (string | number)[] = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    if (column.property === 'amount') {
      const total = data.reduce((sum, row) => {
        const val = Number(row.amount || 0)
        return sum + (isNaN(val) ? 0 : val)
      }, 0)
      sums[index] = formatMoney(total)
    } else {
      sums[index] = ''
    }
  })
  return sums
}
</script>



