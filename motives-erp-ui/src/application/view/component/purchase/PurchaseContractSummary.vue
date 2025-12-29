<template>
  <app-panel title="合同汇总" :icon="List">
    <el-table :data="summaryList" border empty-text="暂无汇总数据" native-scrollbar row-key="id" show-overflow-tooltip :showHeader="false">

      <el-table-column label="订单" min-width="300" v-slot="{row}">
        <bulk-order-summary :bulk-order="row.bulkOrder"/>
      </el-table-column>
      <el-table-column label="品名" min-width="220" align="left" v-slot="{row}">
        <div v-if="row.supplierMaterial" class="text-sm space-y-0.5 grid grid-cols-1">
          <div><span class="text-gray-600 ">品名：</span>
            <span class="text-blue-700 font-semibold">{{ row.supplierMaterial.name || '' }} </span>
            <span> {{ row.supplierMaterial.supplierProductNo || '' }} </span>
          </div>
          <div><span class="text-gray-600">开票品名：</span>{{ row.supplierMaterial.invoiceName || '' }}</div>
          <div><span class="text-gray-600">报关品名：</span>{{ row.supplierMaterial.customsName || '' }}</div>
        </div>
      </el-table-column>
      <el-table-column label="颜色/尺码" align="left" v-slot="{row}">
        <div class="text-sm space-y-0.5">
          <div><span class="text-gray-600">颜色：</span> <span class="text-blue-700 font-semibold">{{ row.supplierMaterialColor || '' }}</span></div>
          <div><span class="text-gray-600">尺码：</span> <span class="text-blue-700 font-semibold">{{ row.supplierMaterialSize || '' }}</span></div>
          <div><span class="text-gray-600">成分：</span>{{ row.supplierMaterial.composition || '' }}</div>
        </div>
      </el-table-column>
      <el-table-column label="幅宽克重" align="left" v-slot="{row}">
        <div v-if="row.supplierMaterial" class="text-sm space-y-0.5">
          <div><span class="text-gray-600">规格：</span>{{ row.supplierMaterial.specification || '' }}</div>
          <div><span class="text-gray-600">幅宽：</span>{{ row.supplierMaterial.width || '' }}</div>
          <div><span class="text-gray-600">克重：</span>{{ row.supplierMaterial.gramWeight != null ? utils.formatter.number(row.supplierMaterial.gramWeight, {digits: 2}) + 'g' : '' }}</div>
        </div>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="数量 x 单价 = 金额" min-width="120" align="right" v-slot="{row}">
        <div v-if="row.quantity != null && row.price != null && row.supplierMaterial?.unit" class="text-sm space-y-0.5 text-right">
          <div class="text-blue-700 font-semibold">
            {{ formatQuantity(row.quantity, row.supplierMaterial.unit) }}
          </div>
          <div class="text-gray-500 ">
            × {{ formatPrice(row.price) }}
          </div>
          <div class="text-blue-700 font-semibold border-t border-gray-200 pt-0.5">
            = {{ formatAmount(row.quantity, row.price) }}
          </div>
        </div>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>

    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import BulkOrderSummary from "@/application/view/component/bulk/BulkOrderSummary.vue";
import type {PurchaseContractSummaryDto} from "@/application/model/dto/PurchaseContractSummaryDto";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  summaryList?: Array<PurchaseContractSummaryDto>;
  currency?: string;
}>()

const formatConversionRate = (conversionRate: number, unit: string): string => {
  if (!conversionRate || conversionRate === 0) {
    return '-';
  }
  const baseUnit = unit || '轴';
  const targetUnit = '米';
  return `1${baseUnit} = ${utils.formatter.number(conversionRate, {digits: 2})}${targetUnit}`;
}

const formatQuantity = (quantity: number, unit: string): string => {
  if (quantity == null) {
    return '-';
  }
  return `${utils.formatter.number(quantity, {digits: 2})} ${unit || ''}`;
}

const formatPrice = (price: number): string => {
  if (price == null) {
    return '-';
  }
  return utils.formatter.money(price, {currency: props.currency || 'CNY'});
}

const formatAmount = (quantity: number, price: number): string => {
  if (quantity == null || price == null) {
    return '-';
  }
  const totalAmount = quantity * price;
  return utils.formatter.money(totalAmount, {currency: props.currency || 'CNY'});
}
</script>

