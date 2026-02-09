<template>
  <app-page>
    <div class="overview-page">
      <header class="overview-header">
        <div class="overview-header-inner">
          <div class="overview-brand">
            <h1 class="overview-title">在手生产一览</h1>
            <p class="overview-desc">排产 · 工厂 · 进度 · 交期</p>
          </div>
          <div class="overview-kpi">
            <div class="kpi-item">
              <span class="kpi-value">{{ productionList.length }}</span>
              <span class="kpi-label">排产单</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value">{{ totalQty.toLocaleString() }}</span>
              <span class="kpi-label">总数量（件）</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value success">{{ overallPercent }}%</span>
              <span class="kpi-label">整体进度</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value" :class="{ highlight: delayCount > 0 }">{{ delayCount }}</span>
              <span class="kpi-label">进度滞后</span>
            </div>
          </div>
        </div>
      </header>

      <div class="overview-body">
        <div class="overview-card">
          <div class="card-toolbar">
            <span class="card-title">排产明细</span>
            <el-button type="primary" link @click="go('/ProductionScheduleMgr')">生产跟踪</el-button>
          </div>
          <el-table :data="productionList" size="small" stripe class="overview-table">
            <el-table-column label="订单号" prop="orderNo" min-width="120" />
            <el-table-column label="款号" prop="styleNo" width="100" />
            <el-table-column label="工厂" prop="factory" min-width="110" />
            <el-table-column label="排产数量" prop="qty" width="100" align="right">
              <template #default="{ row }">{{ row.qty?.toLocaleString() }}</template>
            </el-table-column>
            <el-table-column label="已生产" prop="doneQty" width="100" align="right">
              <template #default="{ row }">{{ row.doneQty?.toLocaleString() }}</template>
            </el-table-column>
            <el-table-column label="进度" width="140">
              <template #default="{ row }">
                <el-progress :percentage="row.percent" :stroke-width="6" :color="row.percent >= 80 ? '#67C23A' : row.percent >= 50 ? '#E6A23C' : '#409EFF'" />
              </template>
            </el-table-column>
            <el-table-column label="交期" prop="deliveryDate" width="110" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag v-if="row.delay" type="warning" size="small" effect="plain">滞后</el-tag>
                <el-tag v-else-if="row.percent >= 100" type="success" size="small" effect="plain">完成</el-tag>
                <el-tag v-else type="info" size="small" effect="plain">生产中</el-tag>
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

const productionList = [
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', factory: '某某服装厂', qty: 7000, doneQty: 5600, percent: 80, deliveryDate: '2025-03-15', delay: false },
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', factory: '某某成衣厂', qty: 5000, doneQty: 3760, percent: 75, deliveryDate: '2025-03-15', delay: false },
  { orderNo: 'BO-2025-0128', styleNo: 'ST-8802', factory: '某某服装厂', qty: 8000, doneQty: 7200, percent: 90, deliveryDate: '2025-03-20', delay: false },
  { orderNo: 'BO-2025-0125', styleNo: 'ST-8803', factory: '某某成衣厂', qty: 15000, doneQty: 3000, percent: 20, deliveryDate: '2025-03-25', delay: true },
];

const totalQty = computed(() => productionList.reduce((s, r) => s + (r.qty ?? 0), 0));
const overallPercent = computed(() => {
  const total = productionList.reduce((s, r) => s + (r.qty ?? 0), 0);
  const done = productionList.reduce((s, r) => s + (r.doneQty ?? 0), 0);
  return total ? Math.round((done / total) * 100) : 0;
});
const delayCount = computed(() => productionList.filter((r) => r.delay).length);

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
