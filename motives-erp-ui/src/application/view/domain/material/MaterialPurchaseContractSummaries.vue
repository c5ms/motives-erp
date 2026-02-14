<template>
  <div class="space-y-4">
    <app-panel :icon="List" title="采购项目">
      <el-table :data="summaryList" border empty-text="暂无汇总数据" row-key="id" show-overflow-tooltip>
        <el-table-column v-slot="{row}" label="物料编码" min-width="120" prop="material.code">
          {{ row.material?.code }}
        </el-table-column>
        <el-table-column v-slot="{row}" label="物料名称" min-width="160" prop="material.name">
          {{ row.material?.name }}
        </el-table-column>
        <el-table-column v-slot="{row}" label="颜色" width="100" prop="material.color">
          {{ row.material?.color }}
        </el-table-column>
        <el-table-column v-slot="{row}" label="规格" width="100" prop="material.specification">
          {{ row.material?.specification }}
        </el-table-column>
        <el-table-column v-slot="{row}" label="供应商货号" min-width="120" prop="material.supplierArticle">
          {{ row.material?.supplierArticle }}
        </el-table-column>
        <el-table-column v-slot="{row}" label="数量" width="120" prop="quantity">
          {{ utils.formatter.number(row.quantity, {digits: 2}) }} {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
        </el-table-column>
        <el-table-column v-slot="{row}" label="含税总额" width="130" prop="totalAmountWithTax">
          {{ row.totalAmountWithTax != null ? formatMoney(row.totalAmountWithTax, props.currency) : '-' }}
        </el-table-column>
      </el-table>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseContractSummaryDto} from "@/application/model/dto/MaterialPurchaseContractSummaryDto.ts";
import utils from "@/framework/util/Utils.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemDefaults} from "@/application/common/const.ts";

const props = defineProps<{
  summaryList?: Array<MaterialPurchaseContractSummaryDto>;
  currency?: string;
}>();

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || SystemDefaults.currency});
};
</script>
