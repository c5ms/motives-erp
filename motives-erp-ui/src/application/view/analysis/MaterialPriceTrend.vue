<template>
  <app-page>
    <div class="material-trend">
      <!-- Header -->
      <header class="analysis-header">
        <div class="header-content">
          <div class="header-title">
            <h1>物料价格趋势</h1>
            <p>价格监控 · 波动分析 · 采购建议 · 成本预测</p>
          </div>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="addMaterial">+ 添加关注物料</el-button>
          </div>
        </div>
      </header>

      <!-- 关注物料 -->
      <section class="materials-section">
        <div class="materials-tabs">
          <div v-for="m in materials" :key="m.id" class="material-tab" :class="{ active: selectedMaterial?.id === m.id }" @click="selectMaterial(m)">
            <span class="material-name">{{ m.name }}</span>
            <span class="material-spec">{{ m.spec }}</span>
            <el-icon class="tab-close" @click.stop="removeMaterial(m.id)">
              <Close />
            </el-icon>
          </div>
          <div class="material-tab add-tab" @click="addMaterial">
            <el-icon>
              <Plus />
            </el-icon>
            <span>添加物料</span>
          </div>
        </div>
      </section>

      <!-- 价格趋势图 -->
      <section class="trend-section">
        <div class="section-header">
          <div class="section-header-left">
            <span class="section-title">价格走势</span>
            <div class="period-tabs">
              <el-radio-group v-model="trendPeriod" size="small" @change="loadTrendData">
                <el-radio-button label="3m">近 3 个月</el-radio-button>
                <el-radio-button label="6m">近 6 个月</el-radio-button>
                <el-radio-button label="12m">近 12 个月</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="section-actions">
            <el-button size="small" @click="toggleCompare">对比模式</el-button>
            <el-dropdown size="small">
              <el-button>
                导出
                <el-icon>
                  <ArrowDown />
                </el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="exportData('png')">导出图片</el-dropdown-item>
                  <el-dropdown-item @click="exportData('excel')">导出 Excel</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        <div class="trend-chart-wrap">
          <div ref="trendChartRef" class="trend-chart"></div>
        </div>
      </section>

      <!-- 价格波动分析 -->
      <section class="fluctuation-section">
        <div class="section-header">
          <span class="section-title">价格波动分析</span>
        </div>
        <el-table :data="fluctuationData" style="width: 100%" stripe>
          <el-table-column label="物料" min-width="150">
            <template #default="{ row }">
              <div class="material-cell">
                <span class="material-name">{{ row.name }}</span>
                <span class="material-spec">{{ row.spec }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="当前价" width="100" align="right">
            <template #default="{ row }">{{ row.currentPrice }}</template>
          </el-table-column>
          <el-table-column label="上月价" width="100" align="right">
            <template #default="{ row }">{{ row.lastPrice }}</template>
          </el-table-column>
          <el-table-column label="涨跌" width="100" align="center">
            <template #default="{ row }">
              <span :class="['change-value', row.change >= 0 ? 'up' : 'down']">{{ row.change >= 0 ? '+' : '' }}{{ row.change }}%</span>
            </template>
          </el-table-column>
          <el-table-column label="趋势" width="120" align="center">
            <template #default="{ row }">
              <div class="trend-indicator" :class="row.trend">
                <el-icon>
                  <Top />
                </el-icon>
                <span>{{ getTrendText(row.trend) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="波动率" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getVolatilityType(row.volatility)" size="small">{{ row.volatility }}%</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="viewMaterialDetail(row.id)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <!-- 价格预警 -->
      <section class="alert-section">
        <div class="section-header">
          <div class="section-header-left">
            <span class="section-title">价格异常预警</span>
            <el-badge :value="alerts.length" :hidden="alerts.length === 0" type="danger" />
          </div>
        </div>
        <div v-if="alerts.length === 0" class="empty-alert">
          <el-icon class="empty-icon">
            <CircleCheck />
          </el-icon>
          <p>暂无价格异常</p>
        </div>
        <div v-else class="alert-list">
          <div v-for="alert in alerts" :key="alert.id" class="alert-item" :class="alert.level">
            <div class="alert-icon">
              <el-icon v-if="alert.level === 'error'">
                <Warning />
              </el-icon>
              <el-icon v-else>
                <InfoFilled />
              </el-icon>
            </div>
            <div class="alert-content">
              <div class="alert-title">{{ alert.title }}</div>
              <div class="alert-desc">{{ alert.desc }}</div>
            </div>
            <div class="alert-time">{{ alert.time }}</div>
          </div>
        </div>
      </section>

      <!-- 采购建议 -->
      <section class="suggestion-section">
        <div class="section-header">
          <span class="section-title">采购建议</span>
        </div>
        <div class="suggestion-list">
          <div v-for="s in suggestions" :key="s.id" class="suggestion-card">
            <div class="suggestion-header">
              <span class="suggestion-material">{{ s.material }}</span>
              <el-tag :type="s.action === 'buy' ? 'success' : s.action === 'hold' ? 'warning' : 'info'" size="small">
                {{ getActionText(s.action) }}
              </el-tag>
            </div>
            <div class="suggestion-content">
              <p>{{ s.content }}</p>
            </div>
            <div class="suggestion-footer">
              <span class="suggestion-reason">建议理由：{{ s.reason }}</span>
            </div>
          </div>
        </div>
      </section>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import * as echarts from 'echarts';
import { ArrowDown, CircleCheck, Close, InfoFilled, Plus, Top, Warning } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';

// 关注物料
const materials = ref([
  { id: 1, name: '面料 A', spec: '210D 涤纶' },
  { id: 2, name: '里料 B', spec: '190T 涤丝纺' },
  { id: 3, name: '拉链 C', spec: '#5 尼龙' },
  { id: 4, name: '纽扣 D', spec: '树脂 4 孔' },
]);

const selectedMaterial = ref(materials.value[0]);

// 趋势周期
const trendPeriod = ref('6m');

// 图表
const trendChartRef = ref<HTMLDivElement | null>(null);
let trendChart: echarts.ECharts | null = null;

// 波动数据
const fluctuationData = ref([
  { id: 1, name: '面料 A', spec: '210D 涤纶', currentPrice: '¥ 25/米', lastPrice: '¥ 23/米', change: 8.7, trend: 'up', volatility: 12 },
  { id: 2, name: '里料 B', spec: '190T 涤丝纺', currentPrice: '¥ 12/米', lastPrice: '¥ 12.5/米', change: -4.0, trend: 'down', volatility: 5 },
  { id: 3, name: '拉链 C', spec: '#5 尼龙', currentPrice: '¥ 3.5/条', lastPrice: '¥ 3.5/条', change: 0, trend: 'stable', volatility: 2 },
  { id: 4, name: '纽扣 D', spec: '树脂 4 孔', currentPrice: '¥ 0.8/粒', lastPrice: '¥ 0.75/粒', change: 6.7, trend: 'up', volatility: 8 },
]);

// 预警
const alerts = ref([
  { id: 1, level: 'error', title: '面料 A 价格上涨 8.7%', desc: '连续 3 周上涨，超过阈值 5%', time: '2 小时前' },
  { id: 2, level: 'warning', title: '纽扣 D 供应紧张', desc: '多家供应商反馈交期延长', time: '1 天前' },
]);

// 采购建议
const suggestions = ref([
  { id: 1, material: '面料 A', action: 'buy', content: '价格持续上涨，建议提前锁定采购，锁定未来 3 个月用量', reason: '原材料 PET 价格上涨，预计继续走高' },
  { id: 2, material: '里料 B', action: 'hold', content: '价格小幅下跌，可按需采购，无需囤货', reason: '市场供应充足，价格趋于稳定' },
  { id: 3, material: '拉链 C', action: 'hold', content: '价格稳定，保持正常库存', reason: '供需平衡，无明显波动' },
]);

function getTrendText(trend: string): string {
  const map: Record<string, string> = {
    up: '上涨',
    down: '下跌',
    stable: '平稳',
  };
  return map[trend] || trend;
}

function getActionText(action: string): string {
  const map: Record<string, string> = {
    buy: '建议采购',
    hold: '按需采购',
    wait: '暂缓采购',
  };
  return map[action] || action;
}

function getVolatilityType(volatility: number): string {
  if (volatility >= 10) return 'danger';
  if (volatility >= 5) return 'warning';
  return 'success';
}

function selectMaterial(material: (typeof materials.value)[0]) {
  selectedMaterial.value = material;
  loadTrendData();
}

function addMaterial() {
  console.log('添加物料');
}

function removeMaterial(id: number) {
  materials.value = materials.value.filter(m => m.id !== id);
}

function toggleCompare() {
  console.log('切换对比模式');
}

function loadTrendData() {
  if (!trendChartRef.value) return;

  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value);
  }

  const periodMap: Record<string, string[]> = {
    '3m': ['2024-12', '2025-01', '2025-02'],
    '6m': ['2024-09', '2024-10', '2024-11', '2024-12', '2025-01', '2025-02'],
    '12m': ['2024-03', '2024-04', '2024-05', '2024-06', '2024-07', '2024-08', '2024-09', '2024-10', '2024-11', '2024-12', '2025-01', '2025-02'],
  };

  const dataMap: Record<string, number[]> = {
    '3m': [23, 24, 25],
    '6m': [21, 22, 23, 23, 24, 25],
    '12m': [20, 20.5, 21, 21.5, 22, 22.5, 23, 23, 23.5, 24, 24.5, 25],
  };

  trendChart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}: ¥{c}/米' },
    grid: { left: 60, right: 40, top: 30, bottom: 40 },
    xAxis: {
      type: 'category',
      data: periodMap[trendPeriod.value],
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280' },
    },
    yAxis: {
      type: 'value',
      name: '元/米',
      nameTextStyle: { color: '#6b7280' },
      axisLine: { show: false },
      splitLine: { lineStyle: { color: '#f3f4f6' } },
      axisLabel: { color: '#6b7280' },
    },
    series: [
      {
        type: 'line',
        data: dataMap[trendPeriod.value],
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 3, color: '#3b82f6' },
        itemStyle: { color: '#3b82f6', borderWidth: 2, borderColor: '#fff' },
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

function exportData(type: string) {
  console.log('导出:', type);
}

function viewMaterialDetail(id: number) {
  console.log('查看物料详情:', id);
}

onMounted(() => {
  setTimeout(() => {
    loadTrendData();
  }, 100);

  window.addEventListener('resize', () => {
    trendChart?.resize();
  });
});
</script>

<style scoped>
.material-trend {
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

/* 关注物料 */
.materials-section {
  @apply px-6 py-4 bg-white border-b border-gray-200;
}

.materials-tabs {
  @apply flex items-center gap-2;
}

.material-tab {
  @apply flex items-center gap-2 px-4 py-2 rounded-lg cursor-pointer border transition-all;
  background: #f9fafb;
  border-color: #e5e7eb;
}

.material-tab:hover {
  background: #f3f4f6;
}

.material-tab.active {
  background: #eff6ff;
  border-color: #3b82f6;
}

.material-tab.add-tab {
  @apply text-blue-600;
  background: #eff6ff;
  border-color: #bfdbfe;
  border-style: dashed;
}

.material-tab.add-tab:hover {
  background: #dbeafe;
}

.material-name {
  @apply text-sm font-medium text-gray-800;
}

.material-spec {
  @apply text-xs text-gray-500;
}

.tab-close {
  @apply text-gray-400 hover:text-gray-600 cursor-pointer;
  font-size: 14px;
}

/* 趋势 */
.trend-section {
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

.period-tabs {
  @apply ml-4;
}

.trend-chart-wrap {
  @apply bg-white rounded-lg p-6 border border-gray-200;
}

.trend-chart {
  @apply h-[350px];
}

/* 波动分析 */
.fluctuation-section {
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

.material-cell {
  @apply flex flex-col;
}

.change-value {
  @apply text-sm font-semibold;
}

.change-value.up {
  color: #ef4444;
}

.change-value.down {
  color: #10b981;
}

.trend-indicator {
  @apply flex items-center justify-center gap-1 text-sm font-medium;
}

.trend-indicator.up {
  color: #ef4444;
}

.trend-indicator.down {
  color: #10b981;
}

.trend-indicator.stable {
  color: #6b7280;
}

/* 预警 */
.alert-section {
  @apply px-6 py-4;
}

.empty-alert {
  @apply flex flex-col items-center justify-center py-12 bg-white rounded-lg border border-gray-200;
}

.empty-icon {
  @apply text-5xl text-green-500 mb-3;
}

.empty-alert p {
  @apply text-gray-500;
}

.alert-list {
  @apply space-y-3;
}

.alert-item {
  @apply flex items-start gap-3 p-4 rounded-lg border;
  background: white;
}

.alert-item.error {
  border-color: #fca5a5;
  background: #fef2f2;
}

.alert-item.warning {
  border-color: #fcd34d;
  background: #fffbeb;
}

.alert-icon {
  @apply flex-shrink-0 mt-0.5;
}

.alert-item.error .alert-icon {
  color: #ef4444;
}

.alert-item.warning .alert-icon {
  color: #f59e0b;
}

.alert-content {
  @apply flex-1;
}

.alert-title {
  @apply text-sm font-semibold mb-1;
}

.alert-item.error .alert-title {
  color: #dc2626;
}

.alert-item.warning .alert-title {
  color: #d97706;
}

.alert-desc {
  @apply text-xs text-gray-600;
}

.alert-time {
  @apply text-xs text-gray-500 whitespace-nowrap;
}

/* 采购建议 */
.suggestion-section {
  @apply px-6 py-4 flex-1 overflow-hidden;
}

.suggestion-list {
  @apply grid grid-cols-3 gap-4;
}

.suggestion-card {
  @apply rounded-lg p-5 border;
  background: white;
  border-color: #e5e7eb;
}

.suggestion-header {
  @apply flex items-center justify-between mb-3;
}

.suggestion-material {
  @apply text-sm font-semibold text-gray-800;
}

.suggestion-content {
  @apply mb-3;
}

.suggestion-content p {
  @apply text-sm text-gray-700 leading-relaxed;
}

.suggestion-footer {
  @apply pt-3 border-t border-gray-100;
}

.suggestion-reason {
  @apply text-xs text-gray-500;
}

:deep(.el-table th.el-table__cell) {
  background: #f9fafb !important;
}
</style>
