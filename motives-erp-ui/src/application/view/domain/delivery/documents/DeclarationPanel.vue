<template>
  <div class="document-panel">
    <div class="document-header">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="报关单号">{{ declaration.no || '-' }}</el-descriptions-item>
        <el-descriptions-item label="预录入号">{{ declaration.preEntryNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="海关编号">{{ declaration.customsNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="境内发货人">{{ declaration.domesticSender || '-' }}</el-descriptions-item>
        <el-descriptions-item label="发货人代码">{{ declaration.domesticSenderCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="境外收货人">{{ declaration.overseasReceiver || '-' }}</el-descriptions-item>
        <el-descriptions-item label="境外收货人代码">{{ declaration.overseasReceiverCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="生产单位">{{ declaration.productionUnit || '-' }}</el-descriptions-item>
        <el-descriptions-item label="生产单位代码">{{ declaration.productionUnitCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出口口岸">{{ declaration.exitCustoms || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出口日期">{{ declaration.exportDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申报日期">{{ declaration.declareDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="运输方式">{{ declaration.transportMode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="运输工具">{{ declaration.transportTool || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提单号">{{ declaration.billNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="监管方式">{{ declaration.superviseMode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="征免性质">{{ declaration.exemptionNature || '-' }}</el-descriptions-item>
        <el-descriptions-item label="许可证号">{{ declaration.licenseNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="合同号">{{ declaration.contractNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="贸易国">{{ declaration.tradeCountry || '-' }}</el-descriptions-item>
        <el-descriptions-item label="运抵国">{{ declaration.arrivalCountry || '-' }}</el-descriptions-item>
        <el-descriptions-item label="指运港">{{ declaration.destinationPort || '-' }}</el-descriptions-item>
        <el-descriptions-item label="离境口岸">{{ declaration.exitPort || '-' }}</el-descriptions-item>
        <el-descriptions-item label="包装种类">{{ declaration.packageType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="件数">{{ declaration.packageCount || '-' }}</el-descriptions-item>
        <el-descriptions-item label="毛重">{{ utils.formatter.number(declaration.grossWeight, { digits: 3 }) }} KG</el-descriptions-item>
        <el-descriptions-item label="净重">{{ utils.formatter.number(declaration.netWeight, { digits: 3 }) }} KG</el-descriptions-item>
      </el-descriptions>
    </div>
    <div class="document-items">
      <el-table :data="declaration.items || []" border empty-text="暂无明细" show-overflow-tooltip native-scrollbar>
        <el-table-column label="项号" prop="itemNo" width="60" align="center" />
        <el-table-column label="PO号" prop="po" width="120" />
        <el-table-column label="PO子单号" prop="poItem" width="120" />
        <el-table-column label="海关编码" prop="hsCode" width="100" />
        <el-table-column label="商品名称" prop="goodsName" min-width="140" show-overflow-tooltip />
        <el-table-column label="商品名称(英)" prop="goodsNameEn" min-width="140" show-overflow-tooltip />
        <el-table-column label="规格型号" prop="goodsSpec" width="120" show-overflow-tooltip />
        <el-table-column label="申报数量" prop="declareQty" width="90" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="申报单位" prop="declareUnit" width="80" />
        <el-table-column label="申报单价" prop="declarePrice" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.currency)" />
        <el-table-column label="申报总价" prop="declareTotalPrice" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.currency)" />
        <el-table-column label="币制" prop="currency" width="60" />
        <el-table-column label="原产国" prop="originCountry" width="80" />
        <el-table-column label="最终国" prop="finalCountry" width="80" />
        <el-table-column label="境内货源地" prop="domesticSource" width="100" />
        <el-table-column label="征免方式" prop="exemptionMode" width="80" />
        <el-table-column label="成分" prop="composition" width="120" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { ExportDeclaration } from '@/application/model/dto/ExportDeclaration';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import utils from '@/framework/util/Utils.ts';

defineProps<{
  declaration: ExportDeclaration;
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