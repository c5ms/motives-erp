<template>
  <app-panel title="其他费用明细" :icon="TableFile">
    <div class="relative inline-block">
      <el-table :data="fees"
                border
                empty-text="暂无结算需求"
                header-align="center"
                show-summary
                :summary-method="summaryMethod"
                native-scrollbar>
        <el-table-column label="费用类型" prop="feeType" header-align="center" width="200" :formatter="appGridFormatter.dict(bizDictionary.FeeType)" />
        <el-table-column label="金额" prop="amount" width="200" header-align="center" align="right">
          <template #default="{row}">
            <span>{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="费用说明" prop="otherFeeDesc" header-align="center" width="450"/>
      </el-table>
    </div>
  </app-panel>
</template>

<script setup lang="ts">
import {TableFile} from "@icon-park/vue-next";
import {toRefs} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import utils from "@/framework/util/Utils.ts";
import type ProductionSettlementDto from "@/application/model/dto/ProductionSettlementDto";
import type ProductionSettlementOtherFeeDto from "@/application/model/dto/ProductionSettlementOtherFeeDto";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  settlement: ProductionSettlementDto;
  fees: ProductionSettlementOtherFeeDto[];
}>()

const {settlement} = toRefs(props)

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || 'CNY'
  return utils.formatter.money(amount || 0, {currency})
}

const summaryMethod = ({columns, data}: { columns: any[]; data: ProductionSettlementOtherFeeDto[] }) => {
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

defineExpose({
  loadItems: async () => {
  }
})
</script>

