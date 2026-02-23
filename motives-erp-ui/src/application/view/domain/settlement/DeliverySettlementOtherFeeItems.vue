<template>
  <app-panel :icon="TableFile" title="其他费用明细">
    <div class="relative inline-block">
      <el-table :data="fees"
                :summary-method="summaryMethod"
                border
                empty-text="暂无结算需求"
                header-align="center"
                show-summary
      >
        <el-table-column :formatter="appGridFormatter.dict(bizDictionary.FeeType)" header-align="center" label="费用类型" prop="feeType" width="200"/>
        <el-table-column align="right" header-align="center" label="金额" prop="amount" width="200">
          <template #default="{row}">
            <span>{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column header-align="center" label="费用说明" prop="otherFeeDesc" width="450"/>
      </el-table>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import {TableFile} from "@icon-park/vue-next";
import {toRefs} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import utils from "@/framework/util/Utils.ts";
import type { DeliverySettlementDto } from "@/application/model/dto/DeliverySettlementDto";
import type { ProductionSettlementOtherFeeDto } from "@/application/model/dto/ProductionSettlementOtherFeeDto";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  settlement: DeliverySettlementDto;
  fees: ProductionSettlementOtherFeeDto[];
}>();

const {settlement} = toRefs(props);

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || 'CNY';
  return utils.formatter.money(amount || 0, {currency});
};

const summaryMethod = ({columns, data}: { columns: any[]; data: ProductionSettlementOtherFeeDto[] }) => {
  const sums: (string | number)[] = [];
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计';
      return;
    }
    if (column.property === 'amount') {
      const total = data.reduce((sum, row) => {
        const val = Number(row.amount || 0);
        return sum + (isNaN(val) ? 0 : val);
      }, 0);
      sums[index] = formatMoney(total);
    } else {
      sums[index] = '';
    }
  });
  return sums;
};

defineExpose({
  loadItems: async () => {
  }
});
</script>
