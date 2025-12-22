<template>
  <app-panel title="采购历史" :icon="History">
    <el-table height="400px" row-key="id" border :data="historyList" highlight-current-row show-overflow-tooltip size="small">
        <el-table-column label="采购日期" prop="purchaseDate" width="110" align="center" :formatter="appGridFormatter.date(SystemFormats.date)" fixed="left"/>
        <el-table-column label="合同编号" prop="contractNo" width="150" v-slot="{row}">
          <span v-if="row.contractNo">{{ row.contractNo }}</span>
          <span v-else-if="row.customContractNo" class="text-gray-500">{{ row.customContractNo }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="物料" prop="material.name" width="120"/>
        <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
        <el-table-column label="采购数量" prop="quantity" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="单价" prop="unitPrice" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
        <el-table-column label="总金额" width="120" align="right" v-slot="{row}">
          <span v-if="row.quantity && row.unitPrice">{{ (row.quantity * row.unitPrice).toFixed(2) }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
      </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {onMounted, ref, watch} from "vue";
import materialPurchaseHistoryApi from "@/application/api/materialPurchaseHistoryApi.ts";
import type MaterialPurchaseHistoryDto from "@/application/model/dto/MaterialPurchaseHistoryDto";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import {History} from "@icon-park/vue-next";

const props = defineProps<{
  supplierMaterialId?: number
}>()

const historyList = ref<MaterialPurchaseHistoryDto[]>([]);
const loading = ref(false);

const loadHistory = async () => {
  if (!props.supplierMaterialId) {
    historyList.value = [];
    return;
  }
  try {
    loading.value = true;
    const result = await materialPurchaseHistoryApi.queryBySupplierMaterial(props.supplierMaterialId);
    historyList.value = result || [];
  } catch (e) {
    console.error('加载采购历史失败', e);
    historyList.value = [];
  } finally {
    loading.value = false;
  }
};

watch(() => props.supplierMaterialId, () => {
  loadHistory();
}, {immediate: true});

onMounted(() => {
  loadHistory();
});
</script>
