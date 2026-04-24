<template>
  <app-page>
    <div class="supplier-analysis">
      <!-- Header -->
      <header class="analysis-header">
        <div class="header-content">
          <div class="header-title">
            <h1>供应商分析</h1>
            <p>供应商绩效 · 交期准时率 · 质量合格率 · 价格趋势</p>
          </div>
        </div>
      </header>

      <!-- KPI 卡片 -->
      <section class="kpi-section">
        <div class="kpi-card">
          <div class="kpi-value">{{ kpi.totalSuppliers }}</div>
          <div class="kpi-label">全部供应商</div>
        </div>
        <div class="kpi-card active">
          <div class="kpi-value">{{ kpi.activeSuppliers }}</div>
          <div class="kpi-label">活跃供应商</div>
        </div>
        <div class="kpi-card success">
          <div class="kpi-value">{{ kpi.newSuppliers }}</div>
          <div class="kpi-label">本月新增</div>
        </div>
        <div class="kpi-card danger">
          <div class="kpi-value">{{ kpi.unqualified }}</div>
          <div class="kpi-label">不合格</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value">{{ kpi.onTimeRate }}%</div>
          <div class="kpi-label">平均交期准时率</div>
        </div>
      </section>

      <!-- 供应商绩效矩阵 -->
      <section class="matrix-section">
        <div class="section-header">
          <span class="section-title">供应商绩效矩阵</span>
          <span class="section-desc">基于采购金额和交期准时率</span>
        </div>
        <div class="matrix-grid">
          <div class="matrix-quadrant core">
            <div class="quadrant-title">核心供应商</div>
            <div class="quadrant-desc">战略合作</div>
            <div class="quadrant-list">
              <div v-for="s in suppliers.core" :key="s.id" class="supplier-item" @click="selectSupplier(s)">
                <span class="supplier-name">{{ s.name }}</span>
                <span class="supplier-metrics">
                  <span class="metric">¥{{ s.amount }}万</span>
                  <span class="metric">{{ s.onTime }}%</span>
                </span>
              </div>
            </div>
          </div>
          <div class="matrix-quadrant potential">
            <div class="quadrant-title">潜力供应商</div>
            <div class="quadrant-desc">加大合作</div>
            <div class="quadrant-list">
              <div v-for="s in suppliers.potential" :key="s.id" class="supplier-item" @click="selectSupplier(s)">
                <span class="supplier-name">{{ s.name }}</span>
                <span class="supplier-metrics">
                  <span class="metric">¥{{ s.amount }}万</span>
                  <span class="metric">{{ s.onTime }}%</span>
                </span>
              </div>
            </div>
          </div>
          <div class="matrix-quadrant general">
            <div class="quadrant-title">一般供应商</div>
            <div class="quadrant-desc">维持现状</div>
            <div class="quadrant-list">
              <div v-for="s in suppliers.general" :key="s.id" class="supplier-item" @click="selectSupplier(s)">
                <span class="supplier-name">{{ s.name }}</span>
                <span class="supplier-metrics">
                  <span class="metric">¥{{ s.amount }}万</span>
                  <span class="metric">{{ s.onTime }}%</span>
                </span>
              </div>
            </div>
          </div>
          <div class="matrix-quadrant eliminate">
            <div class="quadrant-title">淘汰供应商</div>
            <div class="quadrant-desc">逐步淘汰</div>
            <div class="quadrant-list">
              <div v-for="s in suppliers.eliminate" :key="s.id" class="supplier-item" @click="selectSupplier(s)">
                <span class="supplier-name">{{ s.name }}</span>
                <span class="supplier-metrics">
                  <span class="metric">¥{{ s.amount }}万</span>
                  <span class="metric">{{ s.onTime }}%</span>
                </span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 供应商品类分布 -->
      <section class="category-section">
        <div class="section-header">
          <span class="section-title">供应商品类分布</span>
        </div>
        <div class="category-grid">
          <div v-for="cat in categories" :key="cat.name" class="category-card">
            <div class="category-header">
              <span class="category-name">{{ cat.name }}</span>
              <span class="category-count">{{ cat.count }}家</span>
            </div>
            <div class="category-amount">¥ {{ cat.amount }}万</div>
            <el-progress :percentage="cat.percent" :stroke-width="6" :color="getCategoryColor(cat.percent)" />
          </div>
        </div>
      </section>

      <!-- 供应商排行 -->
      <section class="ranking-section">
        <div class="section-header">
          <div class="section-header-left">
            <span class="section-title">供应商排行</span>
            <div class="sort-tabs">
              <el-radio-group v-model="rankingSort" size="small" @change="loadRanking">
                <el-radio-button label="amount">采购金额</el-radio-button>
                <el-radio-button label="onTime">交期准时率</el-radio-button>
                <el-radio-button label="quality">质量合格率</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <el-button type="primary" size="small" @click="exportReport">导出报告</el-button>
        </div>
        <el-table :data="rankingList" style="width: 100%" stripe>
          <el-table-column label="排名" width="70" align="center">
            <template #default="{ $index }">
              <span class="rank-badge" :class="getRankClass($index + 1)">{{ $index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="供应商" min-width="180">
            <template #default="{ row }">
              <div class="supplier-cell">
                <span class="supplier-name">{{ row.name }}</span>
                <span class="supplier-code">{{ row.code }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="品类" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" effect="flat">{{ row.category }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="采购金额" width="120" align="right" sortable prop="amount">
            <template #default="{ row }">¥ {{ row.amount }}万</template>
          </el-table-column>
          <el-table-column label="交期准时率" width="110" align="center" sortable prop="onTimeRate">
            <template #default="{ row }">
              <el-tag :type="row.onTimeRate >= 95 ? 'success' : row.onTimeRate >= 90 ? 'warning' : 'danger'" size="small">{{ row.onTimeRate }}%</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="质量合格率" width="110" align="center" sortable prop="qualityRate">
            <template #default="{ row }">
              <span :style="{ color: row.qualityRate >= 99 ? '#10b981' : row.qualityRate >= 98 ? '#f59e0b' : '#ef4444' }">{{ row.qualityRate }}%</span>
            </template>
          </el-table-column>
          <el-table-column label="合作时长" width="100" align="center">
            <template #default="{ row }">{{ row.cooperationYears }}年</template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="selectSupplier(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <!-- 供应商详情抽屉 -->
      <el-drawer v-model="drawerVisible" size="600px" title="供应商详情" direction="rtl" class="supplier-drawer">
        <div v-if="selectedSupplier" class="drawer-content">
          <!-- 供应商概览 -->
          <div class="detail-section">
            <div class="detail-header">
              <span class="section-title">{{ selectedSupplier.name }}</span>
              <el-tag :type="getSupplierLevelTag(selectedSupplier.level)" size="small">{{ selectedSupplier.level }}</el-tag>
            </div>
            <el-descriptions :column="1" border size="small" class="detail-descriptions">
              <el-descriptions-item label="供应商编号">{{ selectedSupplier.code }}</el-descriptions-item>
              <el-descriptions-item label="联系人">{{ selectedSupplier.contact }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ selectedSupplier.phone }}</el-descriptions-item>
              <el-descriptions-item label="合作开始">{{ selectedSupplier.since }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 采购趋势 -->
          <div class="detail-section">
            <div class="detail-section-header">
              <span class="section-title">采购趋势</span>
              <span class="section-summary">近 12 个月</span>
            </div>
            <div ref="purchaseTrendChartRef" class="chart-container"></div>
          </div>

          <!-- 绩效指标 -->
          <div class="detail-section">
            <div class="detail-section-header">
              <span class="section-title">绩效指标</span>
            </div>
            <div class="metrics-grid">
              <div class="metric-card">
                <div class="metric-value">{{ selectedSupplier.onTimeRate }}%</div>
                <div class="metric-label">交期准时率</div>
                <el-progress :percentage="selectedSupplier.onTimeRate" :stroke-width="6" :color="selectedSupplier.onTimeRate >= 95 ? '#10b981' : '#f59e0b'" />
              </div>
              <div class="metric-card">
                <div class="metric-value">{{ selectedSupplier.qualityRate }}%</div>
                <div class="metric-label">质量合格率</div>
                <el-progress :percentage="selectedSupplier.qualityRate" :stroke-width="6" :color="selectedSupplier.qualityRate >= 99 ? '#10b981' : '#f59e0b'" />
              </div>
            </div>
          </div>

          <!-- 历史订单 -->
          <div class="detail-section">
            <div class="detail-section-header">
              <span class="section-title">采购订单</span>
              <el-button type="primary" link size="small">查看全部</el-button>
            </div>
            <el-table :data="orderHistory" size="small" :cell-style="{ padding: '8px 0' }">
              <el-table-column label="订单编号" prop="orderNo" min-width="120" />
              <el-table-column label="金额" prop="amount" width="90" align="right">
                <template #default="{ row }">¥{{ row.amount }}万</template>
              </el-table-column>
              <el-table-column label="交期" prop="delivery" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.status === '准时' ? 'success' : 'warning'" size="small">{{ row.delivery }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="日期" prop="date" width="100" />
            </el-table>
          </div>
        </div>
      </el-drawer>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { ref } from 'vue';
import * as echarts from 'echarts';
import AppPage from '@/framework/layout/AppPage.vue';

// KPI 数据
const kpi = ref({
  totalSuppliers: 89,
  activeSuppliers: 52,
  newSuppliers: 3,
  unqualified: 5,
  onTimeRate: 92,
});

// 供应商矩阵
const suppliers = ref({
  core: [
    { id: 1, name: 'XX 纺织', amount: 420, onTime: 98 },
    { id: 2, name: 'YY 面料厂', amount: 380, onTime: 96 },
  ],
  potential: [
    { id: 3, name: 'ZZ 辅料', amount: 180, onTime: 94 },
    { id: 4, name: 'AA 拉链', amount: 150, onTime: 95 },
  ],
  general: [
    { id: 5, name: 'BB 纽扣', amount: 85, onTime: 88 },
    { id: 6, name: 'CC 包装', amount: 65, onTime: 90 },
  ],
  eliminate: [
    { id: 7, name: 'DD 加工', amount: 45, onTime: 75 },
    { id: 8, name: 'EE 物流', amount: 30, onTime: 70 },
  ],
});

// 品类分布
const categories = ref([
  { name: '面料类', count: 35, amount: 1280, percent: 45 },
  { name: '辅料类', count: 28, amount: 680, percent: 24 },
  { name: '加工厂', count: 18, amount: 620, percent: 22 },
  { name: '其他', count: 8, amount: 260, percent: 9 },
]);

// 排行数据
const rankingSort = ref('amount');
const rankingList = ref([
  { id: 1, name: 'XX 纺织', code: 'SUP-001', category: '面料', amount: 420, onTimeRate: 98, qualityRate: 99.5, cooperationYears: 5, level: '核心' },
  { id: 2, name: 'YY 面料厂', code: 'SUP-002', category: '面料', amount: 380, onTimeRate: 96, qualityRate: 99.2, cooperationYears: 4, level: '核心' },
  { id: 3, name: 'ZZ 辅料', code: 'SUP-003', category: '辅料', amount: 180, onTimeRate: 94, qualityRate: 98.5, cooperationYears: 3, level: '潜力' },
  { id: 4, name: 'AA 拉链', code: 'SUP-004', category: '辅料', amount: 150, onTimeRate: 95, qualityRate: 98.8, cooperationYears: 2, level: '潜力' },
  { id: 5, name: 'BB 纽扣', code: 'SUP-005', category: '辅料', amount: 85, onTimeRate: 88, qualityRate: 97.5, cooperationYears: 3, level: '一般' },
]);

// 抽屉
const drawerVisible = ref(false);
const selectedSupplier = ref<any>(null);

// 订单历史
const orderHistory = ref([
  { orderNo: 'PO-2025-0088', amount: '45.0', delivery: '2025-03-10', status: '准时', date: '2025-02-25' },
  { orderNo: 'PO-2025-0082', amount: '38.0', delivery: '2025-03-05', status: '准时', date: '2025-02-18' },
  { orderNo: 'PO-2025-0075', amount: '52.0', delivery: '2025-02-28', status: '延迟', date: '2025-02-10' },
]);

// 图表
const purchaseTrendChartRef = ref<HTMLDivElement | null>(null);

function getRankClass(rank: number): string {
  if (rank === 1) return 'rank-1';
  if (rank === 2) return 'rank-2';
  if (rank === 3) return 'rank-3';
  return '';
}

function getCategoryColor(percent: number): string {
  if (percent >= 40) return '#3b82f6';
  if (percent >= 20) return '#10b981';
  return '#f59e0b';
}

function getSupplierLevelTag(level: string): string {
  const map: Record<string, string> = {
    核心: 'success',
    潜力: 'primary',
    一般: 'warning',
    淘汰: 'danger',
  };
  return map[level] || 'info';
}

function selectSupplier(supplier: any) {
  selectedSupplier.value = {
    ...supplier,
    code: 'SUP-' + String(supplier.id).padStart(3, '0'),
    contact: '李经理',
    phone: '139****5678',
    since: '2020-06-20',
    level: supplier.amount >= 300 ? '核心' : supplier.amount >= 100 ? '潜力' : supplier.amount >= 50 ? '一般' : '淘汰',
  };
  drawerVisible.value = true;

  setTimeout(() => {
    initCharts();
  }, 100);
}

function loadRanking() {
  console.log('加载排行:', rankingSort.value);
}

function exportReport() {
  console.log('导出报告');
}

function initCharts() {
  if (purchaseTrendChartRef.value) {
    const chart = echarts.init(purchaseTrendChartRef.value);
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, top: 20, bottom: 30 },
      xAxis: {
        type: 'category',
        data: ['2024-03', '2024-04', '2024-05', '2024-06', '2024-07', '2024-08', '2024-09', '2024-10', '2024-11', '2024-12', '2025-01', '2025-02'],
      },
      yAxis: { type: 'value', name: '万元' },
      series: [
        {
          type: 'bar',
          data: [32, 35, 38, 42, 38, 45, 48, 52, 45, 50, 55, 58],
          itemStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: '#3b82f6' },
                { offset: 1, color: '#60a5fa' },
              ],
            },
          },
        },
      ],
    });
  }
}
</script>

<style scoped>
.supplier-analysis {
  @apply h-full flex flex-col overflow-hidden;
  background: #f5f7fa;
}

.analysis-header {
  @apply shrink-0 px-6 py-4;
  background: white;
  border-bottom: 1px solid #e5e7eb;
}

.header-content {
  @apply flex items-center justify-between max-w-[1600px] mx-auto;
}

.header-title h1 {
  @apply text-lg font-semibold m-0 text-gray-900;
}

.header-title p {
  @apply text-sm m-0 mt-1 text-gray-500;
}

/* KPI 卡片 */
.kpi-section {
  @apply grid grid-cols-5 gap-3 px-6 py-4 bg-white border-b border-gray-200;
}

.kpi-card {
  @apply rounded-lg p-4 text-center;
  background: white;
  border: 1px solid #e5e7eb;
}

.kpi-card.active {
  background: #eff6ff;
  border-color: #3b82f6;
}

.kpi-card.success {
  background: #f0fdf4;
  border-color: #86efac;
}

.kpi-card.danger {
  background: #fef2f2;
  border-color: #fca5a5;
}

.kpi-value {
  @apply text-2xl font-bold mb-1 text-gray-900;
}

.kpi-card.danger .kpi-value {
  color: #ef4444;
}

.kpi-label {
  @apply text-xs text-gray-600 font-medium;
}

/* 矩阵 */
.matrix-section {
  @apply px-6 py-4;
}

.section-header {
  @apply flex items-center justify-between mb-4;
}

.section-header-left {
  @apply flex items-center gap-4;
}

.section-title {
  @apply text-base font-semibold text-gray-800;
}

.section-desc {
  @apply text-sm text-gray-500 ml-3;
}

.matrix-grid {
  @apply grid grid-cols-2 gap-4;
}

.matrix-quadrant {
  @apply rounded-lg p-4 min-h-[180px];
  border: 1px solid #e5e7eb;
  background: white;
}

.matrix-quadrant.core {
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-color: #86efac;
}

.matrix-quadrant.potential {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border-color: #93c5fd;
}

.matrix-quadrant.general {
  background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%);
  border-color: #fcd34d;
}

.matrix-quadrant.eliminate {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-color: #fca5a5;
}

.quadrant-title {
  @apply text-sm font-semibold mb-1;
}

.core .quadrant-title {
  color: #16a34a;
}

.potential .quadrant-title {
  color: #2563eb;
}

.general .quadrant-title {
  color: #d97706;
}

.eliminate .quadrant-title {
  color: #dc2626;
}

.quadrant-desc {
  @apply text-xs text-gray-500 mb-3;
}

.quadrant-list {
  @apply space-y-2;
}

.supplier-item {
  @apply flex items-center justify-between px-3 py-2 rounded bg-white/80 cursor-pointer hover:bg-white transition-colors;
}

.supplier-name {
  @apply text-sm font-medium text-gray-800;
}

.supplier-metrics {
  @apply flex items-center gap-2;
}

.metric {
  @apply text-xs font-medium;
}

.metric:first-child {
  color: #3b82f6;
}

.metric:last-child {
  color: #10b981;
}

/* 品类分布 */
.category-section {
  @apply px-6 py-4;
}

.category-grid {
  @apply grid grid-cols-4 gap-4;
}

.category-card {
  @apply rounded-lg p-4 bg-white border border-gray-200;
}

.category-header {
  @apply flex items-center justify-between mb-2;
}

.category-name {
  @apply text-sm font-medium text-gray-800;
}

.category-count {
  @apply text-xs text-gray-500;
}

.category-amount {
  @apply text-lg font-bold text-blue-600 mb-2;
}

/* 排行 */
.ranking-section {
  @apply px-6 py-4 flex-1 overflow-hidden;
}

.sort-tabs {
  @apply ml-4;
}

:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  box-shadow: none;
}

:deep(.el-table th.el-table__cell) {
  background: #f9fafb;
  border-bottom: 1px solid #e5e7eb;
}

:deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid #f3f4f6;
  padding: 12px 8px;
}

.rank-badge {
  @apply inline-flex items-center justify-center w-6 h-6 rounded-full text-xs font-semibold;
  background: #e5e7eb;
  color: #6b7280;
}

.rank-badge.rank-1 {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
}

.rank-badge.rank-2 {
  background: linear-gradient(135deg, #9ca3af 0%, #6b7280 100%);
  color: white;
}

.rank-badge.rank-3 {
  background: linear-gradient(135deg, #d97706 0%, #b45309 100%);
  color: white;
}

.supplier-cell {
  @apply flex flex-col;
}

.supplier-code {
  @apply text-xs text-gray-500 mt-0.5;
}

/* 抽屉 */
:deep(.supplier-drawer .el-drawer__header) {
  @apply mb-0 pb-4 border-b border-gray-200 px-6 py-4;
  background: #f9fafb;
}

:deep(.supplier-drawer .el-drawer__body) {
  padding: 20px;
}

.drawer-content {
  @apply flex flex-col;
}

.detail-section {
  @apply mb-6 pb-6 border-b border-gray-200 last:border-0 last:mb-0 last:pb-0;
}

.detail-header {
  @apply flex items-center justify-between mb-4;
}

.detail-section-header {
  @apply flex items-center justify-between mb-3;
}

.detail-descriptions {
  @apply mt-3;
}

:deep(.detail-descriptions .el-descriptions__label) {
  width: 100px;
  font-weight: 500;
  color: #6b7280;
}

.chart-container {
  @apply h-[200px] w-full;
}

.metrics-grid {
  @apply grid grid-cols-2 gap-4;
}

.metric-card {
  @apply rounded-lg p-4 bg-gray-50 border border-gray-200;
}

.metric-value {
  @apply text-2xl font-bold text-gray-900 mb-1;
}

.metric-label {
  @apply text-xs text-gray-600 mb-2;
}

:deep(.el-table th.el-table__cell) {
  background: #f9fafb !important;
}
</style>
