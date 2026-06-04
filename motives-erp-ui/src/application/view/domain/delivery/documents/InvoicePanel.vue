<template>
  <div class="document-panel">
    <div class="document-header">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="发票号">{{ invoice.invoiceNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发票日期">{{ invoice.invoiceDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="币种">{{ invoice.currency || '-' }}</el-descriptions-item>
        <el-descriptions-item label="卖方名称">{{ invoice.sellerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="卖方地址" :span="2">{{ invoice.sellerAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买方名称">{{ invoice.importerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买方TIN">{{ invoice.importerTin || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买方地址">{{ invoice.importerAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="价格条款">{{ invoice.incoterms || '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款条款">{{ invoice.paymentTerms || '-' }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ utils.formatter.money(invoice.totalAmount, { currency: invoice.currency, digits: 2 }) }}</el-descriptions-item>
      </el-descriptions>
    </div>
    <div class="document-items">
      <el-table :data="invoice.items || []" border empty-text="暂无明细" show-overflow-tooltip native-scrollbar>
        <el-table-column label="项号" prop="itemNo" width="60" align="center" />
        <el-table-column label="PO号" prop="po" width="120" />
        <el-table-column label="PO子单号" prop="poItem" width="120" />
        <el-descriptions-item label="英文描述" prop="descriptionEn" min-width="180" show-overflow-tooltip />
        <el-table-column label="规格" prop="width" width="100" />
        <el-table-column label="成分" prop="composition" width="120" show-overflow-tooltip />
        <el-table-column label="海关编码" prop="hsCode" width="100" />
        <el-table-column label="原产国" prop="originCountry" width="80" />
        <el-table-column label="成交方式" prop="purchaseMode" width="80" />
        <el-table-column label="数量" prop="quantity" width="80" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="单位(英)" prop="unitEn" width="80" />
        <el-table-column label="单价" prop="unitPrice" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(() => invoice.currency)" />
        <el-table-column label="总价" prop="totalPrice" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(() => invoice.currency)" />
        <el-table-column label="中文品名" prop="goodsNameCn" width="120" show-overflow-tooltip />
        <el-table-column label="单位(中)" prop="unitCn" width="80" />
        <el-table-column label="境内货源地" prop="domesticSource" width="100" />
      </el-table>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { ExportInvoice } from '@/application/model/dto/ExportInvoice';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import utils from '@/framework/util/Utils.ts';

defineProps<{
  invoice: ExportInvoice;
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