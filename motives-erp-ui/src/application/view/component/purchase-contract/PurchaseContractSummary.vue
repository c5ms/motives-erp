<template>
  <app-panel title="合同汇总" :icon="List">
    <el-table :data="summaryList" border empty-text="暂无汇总数据" native-scrollbar row-key="id" show-overflow-tooltip>
      <el-table-column label="供应商品名" min-width="200" align="left" v-slot="{row}">
        <span v-if="row.supplierMaterial">{{ row.supplierMaterial.name }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="供应商品号" width="120" align="left" v-slot="{row}">
        <span>{{ row.supplierMaterial?.supplierProductNo || '-' }}</span>
      </el-table-column>
      <el-table-column label="物料颜色" width="120" align="left" v-slot="{row}">
        <span v-if="row.supplierMaterialColor" class="text-blue-700 font-semibold">{{ row.supplierMaterialColor }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>

      <el-table-column label="物料尺码" width="120" align="left" v-slot="{row}">
        <span v-if="row.supplierMaterialSize" class="text-blue-700 font-semibold">{{ row.supplierMaterialSize }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="采购数量" width="120" align="right" v-slot="{row}">
        <span>{{ row.quantity != null ? utils.formatter.number(row.quantity, {digits: 2}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="单位" width="80" align="center" v-slot="{row}">
        <span>{{ row.supplierMaterial?.unit || '-' }}</span>
      </el-table-column>
      <el-table-column label="采购单价" width="140" align="right" v-slot="{row}">
        <span>{{ row.price != null ? utils.formatter.money(row.price, {currency: currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="含税总金额" width="150" align="right" v-slot="{row}">
        <span>{{ row.totalAmountWithTax != null ? utils.formatter.money(row.totalAmountWithTax, {currency: currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="不含税金额" width="140" align="right" v-slot="{row}">
        <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, {currency: currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="税额" width="120" align="right" v-slot="{row}">
        <span>{{ row.taxAmount != null ? utils.formatter.money(row.taxAmount, {currency: currency}) : '-' }}</span>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {PurchaseContractSummaryDto} from "@/application/model/dto/PurchaseContractSummaryDto";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  summaryList?: Array<PurchaseContractSummaryDto>;
  currency?: string;
}>()
</script>

