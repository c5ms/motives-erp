<template>
  <app-page>
    <div class="overview-page">
      <header class="overview-header">
        <div class="overview-header-inner">
          <div class="overview-brand">
            <h1 class="overview-title">费用情况一览</h1>
            <p class="overview-desc">预算 · 已发生 · 执行率 · 超支预警</p>
          </div>
          <div class="overview-kpi">
            <div class="kpi-item">
              <span class="kpi-value">{{ orderCount }}</span>
              <span class="kpi-label">订单数</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value">¥ {{ totalBudget }}万</span>
              <span class="kpi-label">预算总额</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value">¥ {{ totalActual }}万</span>
              <span class="kpi-label">已发生</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value" :class="execRateClass">{{ execRate }}%</span>
              <span class="kpi-label">执行率</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value" :class="{ highlight: overCount > 0 }">{{ overCount }}</span>
              <span class="kpi-label">超支订单</span>
            </div>
          </div>
        </div>
      </header>

      <div class="overview-body">
        <div class="overview-card">
          <div class="card-toolbar">
            <span class="card-title">费用明细（按订单）</span>
            <el-button type="primary" link @click="go('/BulkBudgetMgr')">大货预算</el-button>
          </div>
          <el-table :data="costList" size="small" stripe class="overview-table">
            <el-table-column label="订单号" prop="orderNo" min-width="120" />
            <el-table-column label="款号" prop="styleNo" width="100" />
            <el-table-column label="费用项" prop="name" width="100" />
            <el-table-column label="预算" prop="budget" width="110" align="right" />
            <el-table-column label="已发生" prop="actual" width="110" align="right" />
            <el-table-column label="执行率" width="90" align="right">
              <template #default="{ row }">
                <span :class="row.over ? 'text-red-600' : ''">{{ row.rate }}%</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag v-if="row.over" type="danger" size="small" effect="plain">超支</el-tag>
                <el-tag v-else type="success" size="small" effect="plain">正常</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip />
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

const costList = [
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', name: '面料', budget: '¥ 42万', actual: '¥ 38万', rate: 91, over: false, remark: '' },
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', name: '加工费', budget: '¥ 28万', actual: '¥ 18万', rate: 64, over: false, remark: '按进度结算' },
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', name: '辅料', budget: '¥ 6万', actual: '¥ 2万', rate: 33, over: false, remark: '' },
  { orderNo: 'BO-2025-0130', styleNo: 'ST-8801', name: '物流', budget: '¥ 6万', actual: '¥ 0', rate: 0, over: false, remark: '出运后结算' },
  { orderNo: 'BO-2025-0128', styleNo: 'ST-8802', name: '面料', budget: '¥ 28万', actual: '¥ 28万', rate: 100, over: false, remark: '' },
  { orderNo: 'BO-2025-0128', styleNo: 'ST-8802', name: '加工费', budget: '¥ 22万', actual: '¥ 25万', rate: 114, over: true, remark: '' },
  { orderNo: 'BO-2025-0125', styleNo: 'ST-8803', name: '面料', budget: '¥ 52万', actual: '¥ 12万', rate: 23, over: false, remark: '' },
  { orderNo: 'BO-2025-0125', styleNo: 'ST-8803', name: '加工费', budget: '¥ 35万', actual: '¥ 0', rate: 0, over: false, remark: '' },
];

const orderCount = computed(() => new Set(costList.map((r) => r.orderNo)).size);
const totalBudget = computed(() =>
  costList.reduce((s, r) => s + (parseFloat(String(r.budget).replace(/[¥万]/g, '')) || 0), 0).toFixed(1)
);
const totalActual = computed(() =>
  costList.reduce((s, r) => s + (parseFloat(String(r.actual).replace(/[¥万]/g, '')) || 0), 0).toFixed(1)
);
const execRate = computed(() => {
  const b = costList.reduce((s, r) => s + (parseFloat(String(r.budget).replace(/[¥万]/g, '')) || 0), 0);
  const a = costList.reduce((s, r) => s + (parseFloat(String(r.actual).replace(/[¥万]/g, '')) || 0), 0);
  return b ? Math.round((a / b) * 100) : 0;
});
const execRateClass = computed(() => (execRate.value > 100 ? 'text-amber-500' : ''));
const overCount = computed(() => new Set(costList.filter((r) => r.over).map((r) => r.orderNo)).size);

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
