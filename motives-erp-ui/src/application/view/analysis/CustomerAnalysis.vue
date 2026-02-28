<template>
  <app-page>
    <div class="customer-analysis">
      <!-- Header -->
      <header class="analysis-header">
        <div class="header-content">
          <div class="header-title">
            <h1>客户分析</h1>
            <p>客户价值分层 · 订单趋势 · 利润贡献 · 流失预警</p>
          </div>
        </div>
      </header>

      <!-- KPI 卡片 -->
      <section class="kpi-section">
        <div class="kpi-card">
          <div class="kpi-value">{{ kpi.totalCustomers }}</div>
          <div class="kpi-label">全部客户</div>
        </div>
        <div class="kpi-card active">
          <div class="kpi-value">{{ kpi.activeCustomers }}</div>
          <div class="kpi-label">活跃客户</div>
        </div>
        <div class="kpi-card success">
          <div class="kpi-value">{{ kpi.newCustomers }}</div>
          <div class="kpi-label">本月新增</div>
        </div>
        <div class="kpi-card danger">
          <div class="kpi-value">{{ kpi.churnRisk }}</div>
          <div class="kpi-label">高风险流失</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value">¥ {{ kpi.avgOrderAmount }}万</div>
          <div class="kpi-label">平均订单金额</div>
        </div>
      </section>

      <!-- 客户价值矩阵 -->
      <section class="matrix-section">
        <div class="section-header">
          <span class="section-title">客户价值矩阵</span>
          <span class="section-desc">基于订单金额和毛利率的四象限分析</span>
        </div>
        <div class="matrix-grid">
          <div class="matrix-quadrant high-value">
            <div class="quadrant-title">高价值客户</div>
            <div class="quadrant-desc">重点维护</div>
            <div class="quadrant-list">
              <div v-for="c in customers.highValue" :key="c.id" class="customer-item" @click="selectCustomer(c)">
                <span class="customer-name">{{ c.name }}</span>
                <span class="customer-metrics">
                  <span class="metric">¥{{ c.amount }}万</span>
                  <span class="metric">{{ c.margin }}%</span>
                </span>
              </div>
            </div>
          </div>
          <div class="matrix-quadrant potential">
            <div class="quadrant-title">潜力客户</div>
            <div class="quadrant-desc">加强跟进</div>
            <div class="quadrant-list">
              <div v-for="c in customers.potential" :key="c.id" class="customer-item" @click="selectCustomer(c)">
                <span class="customer-name">{{ c.name }}</span>
                <span class="customer-metrics">
                  <span class="metric">¥{{ c.amount }}万</span>
                  <span class="metric">{{ c.margin }}%</span>
                </span>
              </div>
            </div>
          </div>
          <div class="matrix-quadrant low-value">
            <div class="quadrant-title">低价值客户</div>
            <div class="quadrant-desc">优化成本</div>
            <div class="quadrant-list">
              <div v-for="c in customers.lowValue" :key="c.id" class="customer-item" @click="selectCustomer(c)">
                <span class="customer-name">{{ c.name }}</span>
                <span class="customer-metrics">
                  <span class="metric">¥{{ c.amount }}万</span>
                  <span class="metric">{{ c.margin }}%</span>
                </span>
              </div>
            </div>
          </div>
          <div class="matrix-quadrant risk">
            <div class="quadrant-title">风险客户</div>
            <div class="quadrant-desc">评估去留</div>
            <div class="quadrant-list">
              <div v-for="c in customers.risk" :key="c.id" class="customer-item" @click="selectCustomer(c)">
                <span class="customer-name">{{ c.name }}</span>
                <span class="customer-metrics">
                  <span class="metric">¥{{ c.amount }}万</span>
                  <span class="metric">{{ c.margin }}%</span>
                </span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 客户排行 -->
      <section class="ranking-section">
        <div class="section-header">
          <div class="section-header-left">
            <span class="section-title">客户排行</span>
            <div class="sort-tabs">
              <el-radio-group v-model="rankingSort" size="small" @change="loadRanking">
                <el-radio-button label="amount">订单金额</el-radio-button>
                <el-radio-button label="margin">毛利率</el-radio-button>
                <el-radio-button label="frequency">下单频次</el-radio-button>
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
          <el-table-column label="客户" min-width="180">
            <template #default="{ row }">
              <div class="customer-cell">
                <span class="customer-name">{{ row.name }}</span>
                <span class="customer-code">{{ row.code }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="订单金额" width="120" align="right" sortable>
            <template #default="{ row }">¥ {{ row.amount }}万</template>
          </el-table-column>
          <el-table-column label="毛利率" width="100" align="center" sortable>
            <template #default="{ row }">
              <el-tag :type="row.margin >= 25 ? 'success' : row.margin >= 20 ? 'warning' : 'danger'" size="small">
                {{ row.margin }}%
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="订单数" width="90" align="center" sortable prop="orderCount" />
          <el-table-column label="平均账期" width="100" align="center">
            <template #default="{ row }">{{ row.paymentTerm }}天</template>
          </el-table-column>
          <el-table-column label="最近订单" width="110">
            <template #default="{ row }">{{ row.lastOrderDate }}</template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="selectCustomer(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <!-- 客户详情抽屉 -->
      <el-drawer v-model="drawerVisible" size="600px" title="客户详情" direction="rtl" class="customer-drawer">
        <div v-if="selectedCustomer" class="drawer-content">
          <!-- 客户概览 -->
          <div class="detail-section">
            <div class="detail-header">
              <span class="section-title">{{ selectedCustomer.name }}</span>
              <el-tag :type="getCustomerLevelTag(selectedCustomer.level)" size="small">{{ selectedCustomer.level }}</el-tag>
            </div>
            <el-descriptions :column="1" border size="small" class="detail-descriptions">
              <el-descriptions-item label="客户编号">{{ selectedCustomer.code }}</el-descriptions-item>
              <el-descriptions-item label="联系人">{{ selectedCustomer.contact }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ selectedCustomer.phone }}</el-descriptions-item>
              <el-descriptions-item label="合作开始">{{ selectedCustomer.since }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 订单趋势 -->
          <div class="detail-section">
            <div class="detail-section-header">
              <span class="section-title">月度订单趋势</span>
              <span class="section-summary">近 12 个月</span>
            </div>
            <div ref="orderTrendChartRef" class="chart-container"></div>
          </div>

          <!-- 利润趋势 -->
          <div class="detail-section">
            <div class="detail-section-header">
              <span class="section-title">毛利率趋势</span>
              <span class="section-summary">近 12 个月</span>
            </div>
            <div ref="marginTrendChartRef" class="chart-container"></div>
          </div>

          <!-- 历史订单 -->
          <div class="detail-section">
            <div class="detail-section-header">
              <span class="section-title">历史订单</span>
              <el-button type="primary" link size="small">查看全部</el-button>
            </div>
            <el-table :data="orderHistory" size="small" :cell-style="{ padding: '8px 0' }">
              <el-table-column label="订单编号" prop="orderNo" min-width="120" />
              <el-table-column label="金额" prop="amount" width="90" align="right">
                <template #default="{ row }">¥{{ row.amount }}万</template>
              </el-table-column>
              <el-table-column label="毛利率" prop="margin" width="80" align="center">
                <template #default="{ row }">
                  <span :style="{ color: row.margin >= 25 ? '#10b981' : row.margin >= 20 ? '#f59e0b' : '#ef4444' }">
                    {{ row.margin }}%
                  </span>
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
import { ref, onMounted } from 'vue';
import * as echarts from 'echarts';
import AppPage from '@/framework/component/AppPage.vue';

// KPI 数据
const kpi = ref({
  totalCustomers: 156,
  activeCustomers: 48,
  newCustomers: 5,
  churnRisk: 8,
  avgOrderAmount: 85
});

// 客户价值矩阵
const customers = ref({
  highValue: [
    { id: 1, name: 'ABC Apparel', amount: 850, margin: 28 },
    { id: 2, name: 'Global Textiles', amount: 620, margin: 26 },
    { id: 3, name: 'Fashion Corp', amount: 580, margin: 27 }
  ],
  potential: [
    { id: 4, name: 'Style Co.', amount: 320, margin: 22 },
    { id: 5, name: 'Trend Ltd.', amount: 280, margin: 24 }
  ],
  lowValue: [
    { id: 6, name: 'Small Shop', amount: 120, margin: 18 },
    { id: 7, name: 'Local Store', amount: 95, margin: 15 }
  ],
  risk: [
    { id: 8, name: 'Problem Inc.', amount: 150, margin: 8 },
    { id: 9, name: 'Loss Co.', amount: 80, margin: -5 }
  ]
});

// 排行数据
const rankingSort = ref('amount');
const rankingList = ref([
  { id: 1, name: 'ABC Apparel', code: 'CUST-001', amount: 850, margin: 28, orderCount: 12, paymentTerm: 45, lastOrderDate: '2025-02-25', level: '高价值' },
  { id: 2, name: 'Global Textiles', code: 'CUST-002', amount: 620, margin: 26, orderCount: 8, paymentTerm: 60, lastOrderDate: '2025-02-20', level: '高价值' },
  { id: 3, name: 'Fashion Corp', code: 'CUST-003', amount: 580, margin: 27, orderCount: 10, paymentTerm: 45, lastOrderDate: '2025-02-22', level: '高价值' },
  { id: 4, name: 'Style Co.', code: 'CUST-004', amount: 320, margin: 22, orderCount: 6, paymentTerm: 30, lastOrderDate: '2025-02-18', level: '潜力' },
  { id: 5, name: 'Trend Ltd.', code: 'CUST-005', amount: 280, margin: 24, orderCount: 5, paymentTerm: 45, lastOrderDate: '2025-02-15', level: '潜力' },
]);

// 抽屉
const drawerVisible = ref(false);
const selectedCustomer = ref<any>(null);

// 订单历史
const orderHistory = ref([
  { orderNo: 'BO-2025-0130', amount: '128.5', margin: 28, date: '2025-02-25' },
  { orderNo: 'BO-2025-0125', amount: '95.0', margin: 26, date: '2025-02-18' },
  { orderNo: 'BO-2025-0118', amount: '72.0', margin: 30, date: '2025-02-10' }
]);

// 图表
const orderTrendChartRef = ref<HTMLDivElement | null>(null);
const marginTrendChartRef = ref<HTMLDivElement | null>(null);

function getRankClass(rank: number): string {
  if (rank === 1) return 'rank-1';
  if (rank === 2) return 'rank-2';
  if (rank === 3) return 'rank-3';
  return '';
}

function getCustomerLevelTag(level: string): string {
  const map: Record<string, string> = {
    '高价值': 'success',
    '潜力': 'primary',
    '低价值': 'warning',
    '风险': 'danger'
  };
  return map[level] || 'info';
}

function selectCustomer(customer: any) {
  selectedCustomer.value = {
    ...customer,
    code: 'CUST-' + String(customer.id).padStart(3, '0'),
    contact: '张经理',
    phone: '138****1234',
    since: '2020-03-15',
    level: customer.amount >= 500 ? '高价值' : customer.amount >= 200 ? '潜力' : customer.amount >= 100 ? '低价值' : '风险'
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
  if (orderTrendChartRef.value) {
    const chart = echarts.init(orderTrendChartRef.value);
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, top: 20, bottom: 30 },
      xAxis: {
        type: 'category',
        data: ['2024-03', '2024-04', '2024-05', '2024-06', '2024-07', '2024-08', '2024-09', '2024-10', '2024-11', '2024-12', '2025-01', '2025-02']
      },
      yAxis: { type: 'value', name: '万元' },
      series: [{
        type: 'line',
        data: [65, 72, 68, 85, 92, 88, 95, 102, 98, 105, 110, 115],
        smooth: true,
        areaStyle: { color: 'rgba(59, 130, 246, 0.1)' },
        itemStyle: { color: '#3b82f6' }
      }]
    });
  }
  
  if (marginTrendChartRef.value) {
    const chart = echarts.init(marginTrendChartRef.value);
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 50, right: 20, top: 20, bottom: 30 },
      xAxis: {
        type: 'category',
        data: ['2024-03', '2024-04', '2024-05', '2024-06', '2024-07', '2024-08', '2024-09', '2024-10', '2024-11', '2024-12', '2025-01', '2025-02']
      },
      yAxis: { type: 'value', name: '%', min: 20, max: 35 },
      series: [{
        type: 'line',
        data: [25, 26, 24, 27, 28, 27, 29, 28, 27, 29, 28, 28],
        smooth: true,
        itemStyle: { color: '#10b981' }
      }]
    });
  }
}
</script>

<style scoped>
.customer-analysis {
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
  @apply rounded-lg p-4 min-h-[200px];
  border: 1px solid #e5e7eb;
  background: white;
}

.matrix-quadrant.high-value {
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-color: #86efac;
}

.matrix-quadrant.potential {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border-color: #93c5fd;
}

.matrix-quadrant.low-value {
  background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%);
  border-color: #fcd34d;
}

.matrix-quadrant.risk {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-color: #fca5a5;
}

.quadrant-title {
  @apply text-sm font-semibold mb-1;
}

.high-value .quadrant-title { color: #16a34a; }
.potential .quadrant-title { color: #2563eb; }
.low-value .quadrant-title { color: #d97706; }
.risk .quadrant-title { color: #dc2626; }

.quadrant-desc {
  @apply text-xs text-gray-500 mb-3;
}

.quadrant-list {
  @apply space-y-2;
}

.customer-item {
  @apply flex items-center justify-between px-3 py-2 rounded bg-white/80 cursor-pointer hover:bg-white transition-colors;
}

.customer-name {
  @apply text-sm font-medium text-gray-800;
}

.customer-metrics {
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

.customer-cell {
  @apply flex flex-col;
}

.customer-code {
  @apply text-xs text-gray-500 mt-0.5;
}

/* 抽屉 */
:deep(.customer-drawer .el-drawer__header) {
  @apply mb-0 pb-4 border-b border-gray-200 px-6 py-4;
  background: #f9fafb;
}

:deep(.customer-drawer .el-drawer__body) {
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

:deep(.el-table th.el-table__cell) {
  background: #f9fafb !important;
}
</style>
