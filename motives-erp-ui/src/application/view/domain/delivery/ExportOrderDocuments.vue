<template>
  <app-panel :is-loading="loading.isLoading" title="报关单据">
    <template #buttons>
      <el-button :icon="Download" :loading="loading.isLoading" type="primary" @click="handleExport">导出Excel</el-button>
      <el-button :icon="Refresh" :loading="loading.isLoading" @click="loadDocuments">刷新</el-button>
    </template>
    <el-tabs v-if="documents" v-model="activeTab" type="border-card">
      <el-tab-pane label="发票" name="invoice">
        <invoice-panel v-if="documents.invoice" :invoice="documents.invoice" />
        <el-empty v-else description="暂无发票数据" />
      </el-tab-pane>
      <el-tab-pane label="装箱单" name="packingList">
        <packing-list-panel v-if="documents.packingList" :packing-list="documents.packingList" />
        <el-empty v-else description="暂无装箱单数据" />
      </el-tab-pane>
      <el-tab-pane label="合同" name="contract">
        <contract-panel v-if="documents.contract" :contract="documents.contract" />
        <el-empty v-else description="暂无合同数据" />
      </el-tab-pane>
      <el-tab-pane label="报关单" name="declaration">
        <declaration-panel v-if="documents.declaration" :declaration="documents.declaration" />
        <el-empty v-else description="暂无报关单数据" />
      </el-tab-pane>
    </el-tabs>
    <el-empty v-else description="暂无报关单据数据" />
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Download, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import type { ExportDocumentsDto } from '@/application/model/dto/ExportDocumentsDto';
import { useLoading } from '@/framework/util/UseLoading.ts';
import InvoicePanel from './documents/InvoicePanel.vue';
import PackingListPanel from './documents/PackingListPanel.vue';
import ContractPanel from './documents/ContractPanel.vue';
import DeclarationPanel from './documents/DeclarationPanel.vue';

const props = defineProps<{
  orderId: number;
}>();

const loading = useLoading();
const documents = ref<ExportDocumentsDto | null>(null);
const activeTab = ref('invoice');

async function loadDocuments() {
  if (!props.orderId) return;
  try {
    loading.startLoading();
    documents.value = await exportOrderApi.generateDocuments(props.orderId);
  } finally {
    loading.finishLoading();
  }
}

async function handleExport() {
  if (!props.orderId) return;
  try {
    loading.startLoading();
    await exportOrderApi.exportDocuments(props.orderId);
  } finally {
    loading.finishLoading();
  }
}

watch(
  () => props.orderId,
  id => {
    if (id) loadDocuments();
  },
  { immediate: true },
);
</script>