<template>
  <app-page>
    <div class="overview-page">
      <header class="overview-header">
        <div class="overview-header-inner">
          <div class="overview-brand">
            <h1 class="overview-title">在手采购一览</h1>
            <p class="overview-desc">采购计划 · 齐料进度 · 供应商 · 异常预警</p>
          </div>
          <div class="overview-kpi">
            <div class="kpi-item">
              <span class="kpi-value">{{ procurementList.length }}</span>
              <span class="kpi-label">采购项</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value success">{{ readyCount }}</span>
              <span class="kpi-label">已齐料</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value" :class="{ highlight: pendingCount > 0 }">{{ pendingCount }}</span>
              <span class="kpi-label">待跟进</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value" :class="{ highlight: alertCount > 0 }">{{ alertCount }}</span>
              <span class="kpi-label">超采/欠料</span>
            </div>
          </div>
        </div>
      </header>

      <div class="overview-body">
        <div class="overview-card">
          <div class="card-toolbar">
            <span class="card-title">采购明细</span>
            <el-button type="primary" link @click="go('/MaterialRequestMgr')">采购计划</el-button>
          </div>
          <el-table :data="procurementList" size="small" stripe class="overview-table">
            <el-table-column label="订单号" prop="orderNo" min-width="130" />
            <el-table-column label="款号" prop="styleNo" width="100" />
            <el-table-column label="物料/品类" prop="material" min-width="130" />
            <el-table-column label="供应商" prop="supplier" width="100" />
            <el-table-column label="需求数量" prop="requiredQty" width="100" align="right">
              <template #default="{ row }">{{ row.requiredQty?.toLocaleString() }}</template>
            </el-table-column>
            <el-table-column label="已采购" prop="purchasedQty" width="100" align="right">
              <template #default="{ row }">{{ row.purchasedQty?.toLocaleString() }}</template>
            </el-table-column>
            <el-table-column label="齐料率" width="90" align="right">
              <template #default="{ row }">{{ row.percent }}%</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.alert" type="danger" size="small" effect="plain">{{ row.alertText }}</el-tag>
                <el-tag v-else-if="row.status === '齐料'" type="success" size="small" effect="plain">齐料</el-tag>
                <el-tag v-else type="warning" size="small" effect="plain">采购中</el-tag>
              </template>
            </el-table-column>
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

const procurementList = [
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', material: '面料 A', supplier: '供应商甲', requiredQty: 12000, purchasedQty: 12000, percent: 100, status: '齐料', alert: false, alertText: '' },
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', material: '里料 B', supplier: '供应商乙', requiredQty: 12000, purchasedQty: 12000, percent: 100, status: '齐料', alert: false, alertText: '' },
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', material: '辅料 C', supplier: '供应商丙', requiredQty: 12000, purchasedQty: 8400, percent: 70, status: '采购中', alert: false, alertText: '' },
  { orderNo: 'BO-2025-0128', styleNo: 'ST-8802', material: '面料 D', supplier: '供应商甲', requiredQty: 8000, purchasedQty: 8000, percent: 100, status: '齐料', alert: false, alertText: '' },
  { orderNo: 'BO-2025-0128', styleNo: 'ST-8802', material: '辅料 E', supplier: '供应商丁', requiredQty: 8000, purchasedQty: 5600, percent: 70, status: '采购中', alert: false, alertText: '' },
  { orderNo: 'BO-2025-0125', styleNo: 'ST-8803', material: '面料 F', supplier: '供应商甲', requiredQty: 15000, purchasedQty: 18000, percent: 120, status: '齐料', alert: true, alertText: '超采' },
  { orderNo: 'BO-2025-0125', styleNo: 'ST-8803', material: '里料 G', supplier: '供应商乙', requiredQty: 15000, purchasedQty: 15000, percent: 100, status: '齐料', alert: false, alertText: '' },
];

const readyCount = computed(() => procurementList.filter((r) => r.status === '齐料').length);
const pendingCount = computed(() => procurementList.filter((r) => r.status === '采购中').length);
const alertCount = computed(() => procurementList.filter((r) => r.alert).length);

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
</style>
