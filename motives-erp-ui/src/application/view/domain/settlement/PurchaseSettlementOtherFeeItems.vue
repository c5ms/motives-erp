<template>
  <app-panel :icon="Tickets" title="其他费用明细">
    <div class="relative inline-block">
      <el-table :data="fees"
                :summary-method="summaryMethod"
                border
                empty-text="暂无合同附加费用"
                header-align="center"
                show-summary
      >
        <el-table-column :formatter="appGridFormatter.dict(bizDictionary.FeeType)" header-align="center" label="费用类型" prop="feeType" width="200"/>
        <el-table-column align="center" header-align="center" label="结算状态" prop="isSettled" width="100">
          <template #default="{ row }">
            <app-tag v-if="row.isSettled" size="small" type="success">已结算</app-tag>
            <app-tag v-else size="small" type="info">未结算</app-tag>
          </template>
        </el-table-column>
        <el-table-column align="right" header-align="center" label="金额" prop="amount" width="200">
          <template #default="{row}">
            <span>{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column header-align="center" label="备注" prop="remark" min-width="300"/>
      </el-table>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import {Tickets} from "@element-plus/icons-vue";
import {toRefs} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";
import type {PurchaseSettlementDto} from "@/application/model/dto/PurchaseSettlementDto"
import type {MaterialPurchaseContractFeeDto} from "@/application/model/dto/MaterialPurchaseContractFeeDto"
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  fees: MaterialPurchaseContractFeeDto[];
}>()

const {settlement} = toRefs(props)

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || 'CNY'
  return utils.formatter.money(amount || 0, {currency})
}

const summaryMethod = ({columns, data}: { columns: any[]; data: MaterialPurchaseContractFeeDto[] }) => {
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


