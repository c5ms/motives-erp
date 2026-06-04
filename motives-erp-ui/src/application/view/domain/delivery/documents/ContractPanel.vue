<template>
  <div class="document-panel">
    <div class="document-header">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="合同号">{{ contract.contractNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="合同日期">{{ contract.contractDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出口日期">{{ contract.exportDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="卖方">{{ contract.seller || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买方">{{ contract.buyer || '-' }}</el-descriptions-item>
        <el-descriptions-item label="销售确认号">{{ contract.salesConfirmationNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="装货港">{{ contract.loadingPort || '-' }}</el-descriptions-item>
        <el-descriptions-item label="目的地">{{ contract.destination || '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款条款">{{ contract.paymentTerms || '-' }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ utils.formatter.money(contract.totalAmount, { digits: 2 }) }}</el-descriptions-item>
      </el-descriptions>
    </div>
    <div class="document-items">
      <el-table :data="contract.items || []" border empty-text="暂无明细" show-overflow-tooltip native-scrollbar>
        <el-table-column label="项号" prop="itemNo" width="60" align="center" />
        <el-table-column label="PO号" prop="po" width="120" />
        <el-table-column label="PO子单号" prop="poItem" width="120" />
        <el-table-column label="描述" prop="itemDescription" min-width="180" show-overflow-tooltip />
        <el-table-column label="数量" prop="quantity" width="80" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="单位" prop="unit" width="80" />
        <el-table-column label="单价" prop="unitPrice" width="95" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="总价" prop="totalPrice" width="95" align="right" :formatter="appGridFormatter.number(2)" />
      </el-table>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { ExportContract } from '@/application/model/dto/ExportContract';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import utils from '@/framework/util/Utils.ts';

defineProps<{
  contract: ExportContract;
}>();
</script>

<style scoped>
.document-panel {
  padding: 16px;
}
.document-header {
  margin-bottom: 16px;
}
.document-items {
  margin-top: 16px;
}
</style>