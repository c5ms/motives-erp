<template>
  <app-panel title="合同汇总" :icon="List">
    <el-table :data="summaryList" border empty-text="暂无汇总数据" native-scrollbar row-key="id" show-overflow-tooltip>
      <el-table-column label="供应商物料" min-width="200" v-slot="{row}">
        <span v-if="row.supplierMaterial">{{ row.supplierMaterial.name }}{{ row.supplierMaterial.supplierProductNo ? ` [${row.supplierMaterial.supplierProductNo}]` : '' }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="采购单位" prop="unitLabel" width="100" align="center"/>
      <el-table-column label="采购数量" prop="quantity" width="120" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="采购单价" prop="price" width="120" align="right" v-slot="{row}">
        <span>{{ row.price != null ? utils.formatter.money(row.price, {currency: currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="含税总金额" prop="totalAmountWithTax" width="120" align="right" v-slot="{row}">
        <span>{{ row.totalAmountWithTax != null ? utils.formatter.money(row.totalAmountWithTax, {currency: currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="不含税总金额" prop="totalAmount" width="120" align="right" v-slot="{row}">
        <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, {currency: currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="税额" prop="taxAmount" width="120" align="right" v-slot="{row}">
        <span>{{ row.taxAmount != null ? utils.formatter.money(row.taxAmount, {currency: currency}) : '-' }}</span>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {PurchaseContractSummaryDto} from "@/application/model/dto/PurchaseContractSummaryDto";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  summaryList?: Array<PurchaseContractSummaryDto>;
  currency?: string;
}>()
</script>

