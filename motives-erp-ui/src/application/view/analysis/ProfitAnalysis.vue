<template>
  <app-page>
    <div class="profit-analysis">
      <!-- Header -->
      <header class="analysis-header">
        <div class="header-content">
          <div class="header-title">
            <h1>利润分析</h1>
            <p>订单利润 · 成本结构 · 毛利趋势 · 亏损预警</p>
          </div>
        </div>
      </header>

      <!-- 利润 KPI -->
      <section class="kpi-section">
        <div class="kpi-card">
          <div class="kpi-label">本月总收入</div>
          <div class="kpi-value primary">¥ {{ kpi.totalRevenue }}万</div>
          <div class="kpi-trend positive">↑ 12% 同比</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-label">本月总成本</div>
          <div class="kpi-value">¥ {{ kpi.totalCost }}万</div>
          <div class="kpi-trend negative">↑ 8% 同比</div>
        </div>
        <div class="kpi-card success">
          <div class="kpi-label">毛利润</div>
          <div class="kpi-value">¥ {{ kpi.grossProfit }}万</div>
          <div class="kpi-trend positive">↑ 18% 同比</div>
        </div>
        <div class="kpi-card active">
          <div class="kpi-label">毛利率</div>
          <div class="kpi-value">{{ kpi.grossMargin }}%</div>
          <div class="kpi-trend">目标 {{ kpi.targetMargin }}%</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-label">目标达成率</div>
          <div class="kpi-value">{{ kpi.achievementRate }}%</div>
          <el-progress :percentage="kpi.achievementRate" :stroke-width="6" :color="kpi.achievementRate >= 100 ? '#10b981' : '#f59e0b'" />
        </div>
      </section>

      <!-- 利润结构分析 -->
      <section class="structure-section">
        <div class="section-header">
          <span class="section-title">成本结构分析</span>
        </div>
        <div class="structure-grid">
          <div class="structure-chart">
            <div ref="costPieChartRef" class="pie-chart"></div>
          </div>
          <div class="structure-details">
            <div v-for="item in costStructure" :key="item.name" class="cost-item">
              <div class="cost-item-header">
                <span class="cost-dot" :style="{ backgroundColor: item.color }"></span>
                <span class="cost-name">{{ item.name }}</span>
                <span class="cost-percent">{{ item.percent }}%</span>
              </div>
              <div class="cost-amount">¥ {{ item.amount }}万</div>
              <el-progress :percentage="item.percent" :stroke-width="6" :color="item.color" />
            </div>
          </div>
        </div>
      </section>

      <!-- 订单利润分布 -->
      <section class="distribution-section">
        <div class="section-header">
          <span class="section-title">订单利润分布</span>
        </div>
        <div class="distribution-grid">
          <div class="distribution-card high">
            <div class="dist-count">{{ profitDist.high.count }}单</div>
            <div class="dist-label">毛利率 &gt; 30%</div>
            <div class="dist-desc">高利润订单</div>
          </div>
          <div class="distribution-card normal">
            <div class="dist-count">{{ profitDist.normal.count }}单</div>
            <div class="dist-label">毛利率 25-30%</div>
            <div class="dist-desc">正常利润</div>
          </div>
          <div class="distribution-card low">
            <div class="dist-count">{{ profitDist.low.count }}单</div>
            <div class="dist-label">毛利率 20-25%</div>
            <div class="dist-desc">偏低利润</div>
          </div>
          <div class="distribution-card risk danger">
            <div class="dist-count">{{ profitDist.risk.count }}单</div>
            <div class="dist-label">毛利率 &lt; 20%</div>
            <div class="dist-desc">亏损风险</div>
          </div>
        </div>
      </section>

      <!-- 亏损/低利润订单 -->
      <section class="risk-section">
        <div class="section-header">
          <div class="section-header-left">
            <span class="section-title">亏损/低利润订单 TOP5</span>
            <el-tag type="danger" size="small">重点关注</el-tag>
          </div>
          <el-button type="primary" size="small" @click="viewAllRiskOrders">查看全部</el-button>
        </div>
        <el-table :data="riskOrders" style="width: 100%" stripe>
          <el-table-column label="订单编号" prop="orderNo" width="130" />
          <el-table-column label="客户" prop="customer" min-width="150" />
          <el-table-column label="收入" width="100" align="right">
            <template #default="{ row }">¥ {{ row.revenue }}万</template>
          </el-table-column>
          <el-table-column label="成本" width="100" align="right">
            <template #default="{ row }">¥ {{ row.cost }}万</template>
          </el-table-column>
          <el-table-column label="毛利率" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.margin >= 0 ? 'warning' : 'danger'" size="small">{{ row.margin >= 0 ? row.margin : row.margin }}%</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="毛利润" width="100" align="right">
            <template #default="{ row }">
              <span :style="{ color: row.profit >= 0 ? '#f59e0b' : '#ef4444', fontWeight: 600 }">{{ row.profit >= 0 ? '+' : '' }}¥ {{ row.profit }}万</span>
            </template>
          </el-table-column>
          <el-table-column label="原因分析" prop="reason" min-width="180" />
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="viewOrderDetail(row.orderId)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <!-- 利润趋势 -->
      <section class="trend-section">
        <div class="section-header">
          <span class="section-title">利润趋势</span>
          <div class="trend-tabs">
            <el-radio-group v-model="trendPeriod" size="small">
              <el-radio-button label="6m">近 6 个月</el-radio-button>
              <el-radio-button label="12m">近 12 个月</el-radio-button>
            </el-radio-group>
          </div>
        </div>
        <div class="trend-grid">
          <div class="trend-chart">
            <div ref="profitTrendChartRef" class="line-chart"></div>
          </div>
          <div class="margin-chart">
            <div ref="marginTrendChartRef" class="line-chart"></div>
          </div>
        </div>
      </section>

      <!-- 高利润订单排行 -->
      <section class="top-section">
        <div class="section-header">
          <span class="section-title">高利润订单 TOP5</span>
        </div>
        <el-table :data="topProfitOrders" style="width: 100%" stripe>
          <el-table-column label="排名" width="70" align="center">
            <template #default="{ $index }">
              <span class="rank-badge" :class="getRankClass($index + 1)">{{ $index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="订单编号" prop="orderNo" width="130" />
          <el-table-column label="客户" prop="customer" min-width="150" />
          <el-table-column label="收入" width="100" align="right">
            <template #default="{ row }">¥ {{ row.revenue }}万</template>
          </el-table-column>
          <el-table-column label="成本" width="100" align="right">
            <template #default="{ row }">¥ {{ row.cost }}万</template>
          </el-table-column>
          <el-table-column label="毛利率" width="100" align="center">
            <template #default="{ row }">
              <el-tag type="success" size="small">{{ row.margin }}%</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="毛利润" width="100" align="right">
            <template #default="{ row }">
              <span style="color: #10b981; font-weight: 600">+¥ {{ row.profit }}万</span>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import * as echarts from 'echarts';
import AppPage from '@/framework/layout/AppPage.vue';

// KPI 数据
const kpi = ref({
  totalRevenue: 2850,
  totalCost: 2120,
  grossProfit: 730,
  grossMargin: 25.6,
  targetMargin: 24,
  achievementRate: 107,
});

// 成本结构
const costStructure = ref([
  { name: '面料成本', amount: 980, percent: 45, color: '#3b82f6' },
  { name: '加工费', amount: 720, percent: 35, color: '#10b981' },
  { name: '辅料', amount: 280, percent: 12, color: '#f59e0b' },
  { name: '物流', amount: 100, percent: 5, color: '#8b5cf6' },
  { name: '其他', amount: 60, percent: 3, color: '#6b7280' },
]);

// 利润分布
const profitDist = ref({
  high: { count: 8, percent: 32 },
  normal: { count: 12, percent: 48 },
  low: { count: 6, percent: 24 },
  risk: { count: 2, percent: 8 },
});

// 风险订单
const riskOrders = ref([
  { orderId: 1, orderNo: 'BO-2025-0118', customer: 'ABC Apparel', revenue: 72, cost: 77, margin: -6.9, profit: -5, reason: '面料价格上涨 15%' },
  { orderId: 2, orderNo: 'BO-2025-0125', customer: 'XYZ Textiles', revenue: 95, cost: 108, margin: -13.7, profit: -13, reason: '生产返工增加成本' },
  { orderId: 3, orderNo: 'BO-2025-0122', customer: 'Fashion Corp', revenue: 68, cost: 78, margin: 14.7, profit: -10, reason: '报价偏低' },
  { orderId: 4, orderNo: 'BO-2025-0120', customer: 'Style Co.', revenue: 52, cost: 58, margin: 11.5, profit: -6, reason: '物流成本超支' },
  { orderId: 5, orderNo: 'BO-2025-0115', customer: 'Trend Ltd.', revenue: 45, cost: 50, margin: 11.1, profit: -5, reason: '原材料涨价' },
]);

// 高利润订单
const topProfitOrders = ref([
  { orderNo: 'BO-2025-0130', customer: 'ABC Apparel', revenue: 128.5, cost: 92.5, margin: 28, profit: 36 },
  { orderNo: 'BO-2025-0128', customer: 'Global Textiles', revenue: 86, cost: 64, margin: 26, profit: 22 },
  { orderNo: 'BO-2025-0126', customer: 'Fashion Corp', revenue: 72, cost: 54, margin: 25, profit: 18 },
  { orderNo: 'BO-2025-0124', customer: 'Style Co.', revenue: 65, cost: 50, margin: 23, profit: 15 },
  { orderNo: 'BO-2025-0121', customer: 'Trend Ltd.', revenue: 58, cost: 45, margin: 22, profit: 13 },
]);

// 图表
const trendPeriod = ref('12m');
const costPieChartRef = ref<HTMLDivElement | null>(null);
const profitTrendChartRef = ref<HTMLDivElement | null>(null);
const marginTrendChartRef = ref<HTMLDivElement | null>(null);

function getRankClass(rank: number): string {
  if (rank === 1) return 'rank-1';
  if (rank === 2) return 'rank-2';
  if (rank === 3) return 'rank-3';
  return '';
}

function viewAllRiskOrders() {
  console.log('查看全部风险订单');
}

function viewOrderDetail(orderId: number) {
  console.log('查看订单详情:', orderId);
}

function initCharts() {
  // 成本结构饼图
  if (costPieChartRef.value) {
    const chart = echarts.init(costPieChartRef.value);
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: ¥{c}万 ({d}%)' },
      legend: { top: 'bottom', textStyle: { color: '#6b7280' } },
      series: [
        {
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '45%'],
          itemStyle: {
            borderRadius: 6,
            borderColor: '#fff',
            borderWidth: 2,
          },
          label: { color: '#374151', fontSize: 12 },
          data: [
            { value: 980, name: '面料成本', itemStyle: { color: '#3b82f6' } },
            { value: 720, name: '加工费', itemStyle: { color: '#10b981' } },
            { value: 280, name: '辅料', itemStyle: { color: '#f59e0b' } },
            { value: 100, name: '物流', itemStyle: { color: '#8b5cf6' } },
            { value: 60, name: '其他', itemStyle: { color: '#6b7280' } },
          ],
        },
      ],
    });
  }

  // 利润趋势图
  if (profitTrendChartRef.value) {
    const chart = echarts.init(profitTrendChartRef.value);
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 60, right: 20, top: 20, bottom: 30 },
      xAxis: {
        type: 'category',
        data: ['2024-09', '2024-10', '2024-11', '2024-12', '2025-01', '2025-02'],
        axisLine: { lineStyle: { color: '#e5e7eb' } },
        axisLabel: { color: '#6b7280' },
      },
      yAxis: {
        type: 'value',
        name: '万元',
        nameTextStyle: { color: '#6b7280' },
        axisLine: { show: false },
        splitLine: { lineStyle: { color: '#f3f4f6' } },
        axisLabel: { color: '#6b7280' },
      },
      series: [
        {
          type: 'bar',
          data: [580, 620, 680, 720, 710, 730],
          itemStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: '#10b981' },
                { offset: 1, color: '#34d399' },
              ],
            },
            borderRadius: [4, 4, 0, 0],
          },
        },
      ],
    });
  }

  // 毛利率趋势图
  if (marginTrendChartRef.value) {
    const chart = echarts.init(marginTrendChartRef.value);
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 60, right: 20, top: 20, bottom: 30 },
      xAxis: {
        type: 'category',
        data: ['2024-09', '2024-10', '2024-11', '2024-12', '2025-01', '2025-02'],
        axisLine: { lineStyle: { color: '#e5e7eb' } },
        axisLabel: { color: '#6b7280' },
      },
      yAxis: {
        type: 'value',
        name: '%',
        min: 20,
        max: 30,
        nameTextStyle: { color: '#6b7280' },
        axisLine: { show: false },
        splitLine: { lineStyle: { color: '#f3f4f6' } },
        axisLabel: { color: '#6b7280' },
      },
      series: [
        {
          type: 'line',
          data: [23.5, 24.2, 24.8, 25.0, 24.9, 25.6],
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 2, color: '#3b82f6' },
          itemStyle: { color: '#3b82f6' },
          areaStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: 'rgba(59, 130, 246, 0.2)' },
                { offset: 1, color: 'rgba(59, 130, 246, 0.02)' },
              ],
            },
          },
        },
      ],
    });
  }
}

onMounted(() => {
  setTimeout(() => {
    initCharts();
  }, 100);

  window.addEventListener('resize', () => {
    costPieChartRef.value && echarts.getInstanceByDom(costPieChartRef.value)?.resize();
    profitTrendChartRef.value && echarts.getInstanceByDom(profitTrendChartRef.value)?.resize();
    marginTrendChartRef.value && echarts.getInstanceByDom(marginTrendChartRef.value)?.resize();
  });
});
</script>

<style scoped>
.profit-analysis {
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

/* KPI */
.kpi-section {
  @apply grid grid-cols-5 gap-3 px-6 py-4 bg-white border-b border-gray-200;
}

.kpi-card {
  @apply rounded-lg p-4;
  background: white;
  border: 1px solid #e5e7eb;
}

.kpi-card.primary .kpi-value {
  color: #3b82f6;
}

.kpi-card.success {
  background: #f0fdf4;
  border-color: #86efac;
}

.kpi-card.active {
  background: #eff6ff;
  border-color: #3b82f6;
}

.kpi-label {
  @apply text-xs text-gray-600 mb-2;
}

.kpi-value {
  @apply text-2xl font-bold mb-2 text-gray-900;
}

.kpi-trend {
  @apply text-xs font-medium;
}

.kpi-trend.positive {
  color: #10b981;
}

.kpi-trend.negative {
  color: #ef4444;
}

/* 结构分析 */
.structure-section {
  @apply px-6 py-4;
}

.section-header {
  @apply flex items-center justify-between mb-4;
}

.section-header-left {
  @apply flex items-center gap-3;
}

.section-title {
  @apply text-base font-semibold text-gray-800;
}

.structure-grid {
  @apply grid grid-cols-2 gap-6 bg-white rounded-lg p-6 border border-gray-200;
}

.pie-chart {
  @apply h-[280px];
}

.cost-item {
  @apply mb-4 last:mb-0;
}

.cost-item-header {
  @apply flex items-center justify-between mb-2;
}

.cost-dot {
  @apply w-3 h-3 rounded-full mr-2;
}

.cost-name {
  @apply text-sm font-medium text-gray-800 flex-1;
}

.cost-percent {
  @apply text-sm font-semibold text-gray-900;
}

.cost-amount {
  @apply text-lg font-bold text-gray-900 mb-2;
}

/* 利润分布 */
.distribution-section {
  @apply px-6 py-4;
}

.distribution-grid {
  @apply grid grid-cols-4 gap-4;
}

.distribution-card {
  @apply rounded-lg p-5 text-center border;
}

.distribution-card.high {
  background: #f0fdf4;
  border-color: #86efac;
}

.distribution-card.normal {
  background: #eff6ff;
  border-color: #93c5fd;
}

.distribution-card.low {
  background: #fffbeb;
  border-color: #fcd34d;
}

.distribution-card.risk {
  background: #fef2f2;
  border-color: #fca5a5;
}

.dist-count {
  @apply text-3xl font-bold mb-1;
}

.high .dist-count {
  color: #16a34a;
}

.normal .dist-count {
  color: #2563eb;
}

.low .dist-count {
  color: #d97706;
}

.risk .dist-count {
  color: #dc2626;
}

.dist-label {
  @apply text-sm font-semibold mb-1;
}

.dist-desc {
  @apply text-xs text-gray-500;
}

/* 风险订单 */
.risk-section {
  @apply px-6 py-4;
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

/* 趋势 */
.trend-section {
  @apply px-6 py-4;
}

.trend-tabs {
  @apply ml-4;
}

.trend-grid {
  @apply grid grid-cols-2 gap-6 bg-white rounded-lg p-6 border border-gray-200;
}

.line-chart {
  @apply h-[280px];
}

/* 排行 */
.top-section {
  @apply px-6 py-4 flex-1 overflow-hidden;
}

:deep(.el-table th.el-table__cell) {
  background: #f9fafb !important;
}
</style>
