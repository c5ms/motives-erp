<template>
  <app-panel title="合同汇总" :icon="List">
    <el-table :data="summaryList" empty-text="暂无汇总数据" native-scrollbar row-key="id" show-overflow-tooltip :showHeader="false">

      <el-table-column label="订单" min-width="300"  v-slot="{row}">
        <sales-order-summary    :sales-order="row.salesOrder" />
      </el-table-column>

<!--      <el-table-column label="物料名称/分类" align="left" min-width="150" v-slot="{row}">-->
<!--        <div v-if="row.material" class="space-y-1">-->
<!--          <div class="font-semibold">{{ row.material.name || '' }}</div>-->
<!--          <div class="flex items-center gap-1 text-sm">-->
<!--            <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" plain/>-->
<!--            <span v-if="row.material.subcategory" class="text-gray-500">/</span>-->
<!--            <app-dict-render v-if="row.material.category === 'FABRIC'" :dictionary="bizDictionary.FabricType" :value="row.material.subcategory" plain/>-->
<!--            <app-dict-render v-else-if="row.material.category === 'ACCESSORY'" :dictionary="bizDictionary.AccessoryType" :value="row.material.subcategory" plain/>-->
<!--          </div>-->
<!--        </div>-->
<!--      </el-table-column>-->
      <el-table-column label="品名" min-width="220" align="left" v-slot="{row}">
        <div v-if="row.supplierMaterial" class="text-sm space-y-0.5 grid grid-cols-2">
          <div><span class="text-gray-600 ">品名：</span> <span class="text-blue-700 font-semibold"> {{ row.supplierMaterial.name || '' }} </span></div>
          <div><span class="text-gray-600">品号：</span> <span class="text-blue-700 font-semibold"> {{ row.supplierMaterial.supplierProductNo || '' }} </span></div>
          <div><span class="text-gray-600">开票品名：</span>{{ row.supplierMaterial.invoiceName || '' }}</div>
          <div><span class="text-gray-600">报关品名：</span>{{ row.supplierMaterial.customsName || '' }}</div>
        </div>
      </el-table-column>
      <el-table-column label="颜色/尺码" align="left" v-slot="{row}">
        <div class="text-sm space-y-0.5">
          <div><span class="text-gray-600">颜色：</span> <span class="text-blue-700 font-semibold">{{ row.supplierMaterialColor || '' }}</span></div>
          <div><span class="text-gray-600">尺码：</span> <span class="text-blue-700 font-semibold">{{ row.supplierMaterialSize || '' }}</span></div>
        </div>
      </el-table-column>
      <el-table-column label="规格成分" align="left" v-slot="{row}">
        <div v-if="row.supplierMaterial" class="text-sm space-y-0.5">
          <div><span class="text-gray-600">规格：</span>{{ row.supplierMaterial.specification || '' }}</div>
          <div><span class="text-gray-600">成分：</span>{{ row.supplierMaterial.composition || '' }}</div>
        </div>
      </el-table-column>
      <el-table-column label="幅宽克重" align="left" v-slot="{row}">
        <div v-if="row.supplierMaterial" class="text-sm space-y-0.5">
          <div><span class="text-gray-600">幅宽：</span>{{ row.supplierMaterial.width || '' }}</div>
          <div><span class="text-gray-600">克重：</span>{{ row.supplierMaterial.gramWeight != null ? utils.formatter.number(row.supplierMaterial.gramWeight, {digits: 2}) + 'g' : '' }}</div>
        </div>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="采购数量" align="left" v-slot="{row}">
        <div class="text-sm space-y-0.5">
          <div v-if="row.supplierMaterial?.conversionRate && row.supplierMaterial?.unit">
            <span class="text-gray-600">转换率：</span>{{ formatConversionRate(row.supplierMaterial.conversionRate, row.supplierMaterial.unit) }}
          </div>
          <div v-if="row.supplierMaterial?.unit">
            <span class="text-gray-600">采购数量：</span>{{ row.quantity != null ? utils.formatter.number(row.quantity, {digits: 2}) + row.supplierMaterial.unit : '' }}
          </div>
        </div>
      </el-table-column>
      <el-table-column label="到料日期" width="100" align="center" v-slot="{row}">
        <span class="text-blue-700 font-semibold">{{ row.deliveryDate ? utils.formatter.date(row.deliveryDate, SystemFormats.date) : '-' }}</span>
      </el-table-column>
      <el-table-column label="数量 x 单价 = 金额" min-width="200" align="right" v-slot="{row}">
        <span v-if="row.quantity != null && row.price != null && row.supplierMaterial?.unit" class="text-blue-700 font-semibold">
          {{ formatQuantityPrice(row.quantity, row.price, row.supplierMaterial.unit) }}
        </span>
      </el-table-column>

    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {computed} from "vue";
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SalesOrderSummary from "@/application/view/component/sales-order/SalesOrderSummary.vue";
import type {PurchaseContractSummaryDto} from "@/application/model/dto/PurchaseContractSummaryDto";
import utils from "@/framework/util/Utils.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";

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

const formatQuantityPrice = (quantity: number, price: number, unit: string): string => {
  if (quantity == null || price == null) {
    return '-';
  }
  const formattedQuantity = utils.formatter.number(quantity, {digits: 2});
  const formattedPrice = utils.formatter.money(price, {currency: props.currency || 'CNY'});
  const totalAmount = quantity * price;
  const formattedTotal = utils.formatter.money(totalAmount, {currency: props.currency || 'CNY'});
  return `${formattedQuantity} ${unit || ''} x ${formattedPrice} = ${formattedTotal}`;
}
</script>

