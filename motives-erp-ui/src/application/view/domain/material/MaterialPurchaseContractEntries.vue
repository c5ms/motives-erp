<template>
  <app-panel :icon="List" title="采购条目">
    <el-table :data="contract?.entries" border empty-text="暂无条目数据" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="ID" prop="id" width="60" />
      <el-table-column label="物料分类" prop="material.category" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
      <el-table-column label="开票品名" prop="material.invoiceName" min-width="140" />
      <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
      <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
      <el-table-column label="颜色" prop="material.color" width="80" />
      <el-table-column label="规格" prop="material.specification" width="100" />
      <el-table-column label="成分" prop="material.composition" />
      <el-table-column label="采购数量" prop="purchaseQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="采购单位" prop="material.purchaseUnit" width="80" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
      <el-table-column label="交期" prop="deliveryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
      <el-table-column label="单价" prop="contractUnitPrice" width="100" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="币种" prop="currency" width="80" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="含税总额" prop="totalAmountWithTax" width="120" align="right" :formatter="appGridFormatter.number(2)" />
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { List } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';

defineProps<{
  contract?: MaterialPurchaseContractDto;
}>();
</script>
