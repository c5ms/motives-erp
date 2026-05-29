<template>
  <div class="document-panel">
    <div class="document-header">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="装箱单号">{{ packingList.packingListNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发票号">{{ packingList.invoiceNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发票日期">{{ packingList.invoiceDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="卖方名称">{{ packingList.sellerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="卖方地址" :span="2">{{ packingList.sellerAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买方名称">{{ packingList.importerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买方TIN">{{ packingList.importerTin || '-' }}</el-descriptions-item>
        <el-descriptions-item label="买方地址">{{ packingList.importerAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="总净重">{{ utils.formatter.number(packingList.totalNetWeight, { digits: 3 }) }} KG</el-descriptions-item>
        <el-descriptions-item label="总毛重">{{ utils.formatter.number(packingList.totalGrossWeight, { digits: 3 }) }} KG</el-descriptions-item>
        <el-descriptions-item label="总件数">{{ packingList.totalPackages || '-' }}</el-descriptions-item>
        <el-descriptions-item label="总体积">{{ utils.formatter.number(packingList.totalMeasurement, { digits: 3 }) }} CBM</el-descriptions-item>
        <el-descriptions-item label="尺寸">{{ packingList.dimension || '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>
    <div class="document-items">
      <el-table :data="packingList.items || []" border empty-text="暂无明细" show-overflow-tooltip native-scrollbar>
        <el-table-column label="项号" prop="itemNo" width="60" align="center" />
        <el-table-column label="英文描述" prop="descriptionEn" min-width="180" show-overflow-tooltip />
        <el-table-column label="规格" prop="width" width="100" />
        <el-table-column label="成分" prop="composition" width="120" show-overflow-tooltip />
        <el-table-column label="数量" prop="quantity" width="80" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="单位(英)" prop="unitEn" width="80" />
        <el-table-column label="净重" prop="netWeight" width="90" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="毛重" prop="grossWeight" width="90" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="体积" prop="measurement" width="90" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="件数" prop="packageCount" width="80" align="right" :formatter="appGridFormatter.number(0)" />
      </el-table>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { ExportPackingList } from '@/application/model/dto/ExportPackingList';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import utils from '@/framework/util/Utils.ts';

defineProps<{
  packingList: ExportPackingList;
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