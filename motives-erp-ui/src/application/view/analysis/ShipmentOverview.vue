<template>
  <app-page>
    <div class="overview-page">
      <header class="overview-header">
        <div class="overview-header-inner">
          <div class="overview-brand">
            <h1 class="overview-title">在手出运一览</h1>
            <p class="overview-desc">出运单 · 数量 · 状态 · 船期</p>
          </div>
          <div class="overview-kpi">
            <div class="kpi-item">
              <span class="kpi-value">{{ shipmentList.length }}</span>
              <span class="kpi-label">出运单</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value success">{{ doneCount }}</span>
              <span class="kpi-label">已出运</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value" :class="{ highlight: pendingCount > 0 }">{{ pendingCount }}</span>
              <span class="kpi-label">待出运</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value">{{ totalQty.toLocaleString() }}</span>
              <span class="kpi-label">总件数</span>
            </div>
          </div>
        </div>
      </header>

      <div class="overview-body">
        <div class="overview-card">
          <div class="card-toolbar">
            <span class="card-title">出运明细</span>
            <el-button type="primary" link @click="go('/BulkShipmentMgr')">大货出运</el-button>
          </div>
          <el-table :data="shipmentList" size="small" stripe class="overview-table">
            <el-table-column label="出运单号" prop="no" min-width="130" />
            <el-table-column label="客户" prop="customer" width="120" />
            <el-table-column label="款号" prop="styleNos" width="120" />
            <el-table-column label="数量（件）" prop="qty" width="100" align="right">
              <template #default="{ row }">{{ row.qty?.toLocaleString() }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '已出运' ? 'success' : 'info'" size="small" effect="plain">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="预计船期" prop="etd" width="110" />
            <el-table-column label="发票号" prop="invoiceNo" min-width="100" show-overflow-tooltip />
            <template #empty>
              <div class="table-empty">暂无出运记录</div>
            </template>
          </el-table>
        </div>
      </div>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import AppPage from '@/framework/component/AppPage.vue';

const router = useRouter();

const shipmentList = [
  { no: 'SH-2025-0088', customer: 'ABC Apparel', styleNos: 'ST-8801', qty: 12000, status: '待出运', etd: '2025-03-10', invoiceNo: 'INV-2025-0088' },
  { no: 'SH-2025-0085', customer: 'Global Textiles', styleNos: 'ST-8802', qty: 8000, status: '已出运', etd: '2025-02-28', invoiceNo: 'INV-2025-0085' },
];

const doneCount = computed(() => shipmentList.filter((r) => r.status === '已出运').length);
const pendingCount = computed(() => shipmentList.filter((r) => r.status === '待出运').length);
const totalQty = computed(() => shipmentList.reduce((s, r) => s + (r.qty ?? 0), 0));

function go(path: string) {
  router.push(path);
}
</script>

<style scoped>
@reference "tailwindcss";

.overview-page {
  @apply h-full flex flex-col overflow-hidden;
  background: var(--tracking-bg, #f5f6f8);
}

.overview-header {
  @apply shrink-0;
  background: linear-gradient(135deg, #1e293b 0%, #334155 100%);
  color: #e2e8f0;
}

.overview-header-inner {
  @apply flex items-center justify-between px-5 py-4 max-w-[1600px] mx-auto;
}

.overview-brand {
  @apply flex flex-col gap-0.5;
}

.overview-title {
  @apply text-lg font-semibold m-0 text-white;
}

.overview-desc {
  @apply text-sm m-0 opacity-90;
}

.overview-kpi {
  @apply flex items-center gap-6;
}

.kpi-item {
  @apply flex flex-col items-center gap-0.5;
}

.kpi-value {
  @apply text-xl font-semibold text-white;
}

.kpi-value.success {
  color: #86efac;
}

.kpi-value.highlight {
  color: #fbbf24;
}

.kpi-label {
  @apply text-xs opacity-80;
}

.kpi-divider {
  @apply w-px h-8 bg-white/20;
}

.overview-body {
  @apply flex-1 min-h-0 overflow-auto p-4;
}

.overview-card {
  @apply rounded-xl border bg-white shadow-sm p-4 max-w-[1600px] mx-auto;
  border-color: var(--el-border-color-lighter);
}

.card-toolbar {
  @apply flex items-center justify-between mb-4;
}

.card-title {
  @apply text-base font-medium text-gray-800;
}

.overview-table {
  @apply rounded overflow-hidden;
}

.table-empty {
  @apply py-8 text-center text-gray-500 text-sm;
}
</style>
