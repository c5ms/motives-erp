<template>
  <div class="space-y-2">
    <div class="bg-gray-50 rounded p-4">
      <div class="flex items-center justify-between mb-2">
        <span class="font-semibold text-lg">{{ budget.no ?? '大货预算' }}</span>
        <el-tag :type="statusTagType">{{ SysDictionary.BulkBudgetStatus.findLabel(budget.status) }}</el-tag>
      </div>
      <div class="grid grid-cols-4 gap-4 text-sm">
        <div>
          <span class="text-gray-500">客户：</span>
          <span>{{ budget.customer?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">款式：</span>
          <span>{{ budget.style?.styleName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">面料费：</span>
          <span>{{ budget.fabricFee != null ? utils.formatter.money(budget.fabricFee) : '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">辅料费：</span>
          <span>{{ budget.accessoryFee != null ? utils.formatter.money(budget.accessoryFee) : '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">汇率：</span>
          <span>{{ budget.exchangeRate ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">税率：</span>
          <span>{{ budget.taxRate != null ? `${budget.taxRate}%` : '-' }}</span>
        </div>
      </div>
    </div>

    <app-panel title="预算明细">
      <el-table v-if="budget.items && budget.items.length > 0" :data="budget.items" border size="small">
        <el-table-column label="订单号" prop="bulkOrder.no" min-width="150" />
        <el-table-column label="单价" min-width="120" v-slot="{ row }">
          <span>{{ row.unitPrice != null ? utils.formatter.money(row.unitPrice) : '-' }}</span>
        </el-table-column>
        <el-table-column label="总成本" min-width="120" v-slot="{ row }">
          <span>{{ row.totalCost != null ? utils.formatter.money(row.totalCost) : '-' }}</span>
        </el-table-column>
        <el-table-column label="GP" min-width="100" v-slot="{ row }">
          <span>{{ row.gp != null ? `${row.gp.toFixed(2)}%` : '-' }}</span>
        </el-table-column>
      </el-table>
      <div v-else class="text-gray-500 text-sm">暂无预算明细</div>
    </app-panel>

    <app-panel title="物料清单">
      <el-table v-if="budget.materials && budget.materials.length > 0" :data="budget.materials" border size="small">
        <el-table-column label="物料类型" min-width="100" v-slot="{ row }">
          <span>{{ SysDictionary.MaterialCategory.findLabel(row.category) ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="用途" prop="purpose" min-width="100" />
        <el-table-column label="用料名称" prop="name" min-width="150" />
        <el-table-column label="物料品号" prop="materialCode" min-width="150" />
        <el-table-column label="物料品名" prop="materialName" min-width="150" />
        <el-table-column label="物料颜色" prop="materialColor" min-width="100" />
        <el-table-column label="物料规格" prop="materialSpecification" min-width="150" />
        <el-table-column label="使用单位" prop="useUnit" min-width="80" />
        <el-table-column label="预算单耗" min-width="80" v-slot="{ row }">
          <span>{{ row.consumption ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="转换比率" min-width="80" v-slot="{ row }">
          <span>{{ row.conversionRate ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="采购单价" min-width="80" v-slot="{ row }">
          <span>{{ row.purchasePrice != null ? utils.formatter.money(row.purchasePrice) : '-' }}</span>
        </el-table-column>
        <el-table-column label="采购币种" min-width="100" v-slot="{ row }">
          <span>{{ BizDictionary.Currency.findLabel(row.purchaseCurrency) ?? row.purchaseCurrency ?? '-' }}</span>
        </el-table-column>
        <el-table-column label="去税金额（人民币）" min-width="130" v-slot="{ row }">
          <span class="font-semibold text-orange-600">{{ row.amountExcludingTax != null ? utils.formatter.money(row.amountExcludingTax) : '-' }}</span>
        </el-table-column>
        <el-table-column label="去税金额（美元）" min-width="130" v-slot="{ row }">
          <span class="font-semibold text-blue-600">{{ row.usdAmountExcludingTax != null ? utils.formatter.money(row.usdAmountExcludingTax) : '-' }}</span>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="200" />
      </el-table>
      <div v-else class="text-gray-500 text-sm">暂无物料清单</div>
    </app-panel>

    <app-panel title="备注">
      <div class="text-sm">{{ budget.remark ?? '-' }}</div>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import type { BulkBudgetDto } from '@/application/model/dto/BulkBudgetDto';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import BulkBudgetStatus from '@/application/model/enums/BulkBudgetStatus.ts';

const props = defineProps<{
  budget: BulkBudgetDto;
}>();

const statusTagType = computed(() => {
  const status = props.budget.status;
  if (status === BulkBudgetStatus.DRAFT.name) return 'warning';
  if (status === BulkBudgetStatus.REVIEW.name) return 'info';
  if (status === BulkBudgetStatus.EFFECTIVE.name) return 'success';
  if (status === BulkBudgetStatus.REVOKED.name || status === BulkBudgetStatus.REFUSE.name) return 'danger';
  return '';
});
</script>