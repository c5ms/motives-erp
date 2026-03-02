<template>
  <app-page>
    <div class="dashboard">
      <header class="dashboard-hero">
        <div class="dashboard-hero-bg"></div>
        <div class="dashboard-hero-inner">
          <div class="dashboard-brand">
            <div class="dashboard-logo">
              <span class="hero-icon">◇</span>
              <h1 class="dashboard-title">经营看板</h1>
            </div>
            <p class="dashboard-desc">本月经营核心 KPI · 成本收益 · 执行进度 · 风险预警</p>
          </div>
          <div class="dashboard-meta">
            <span class="dashboard-date">{{ displayDate }}</span>
            <span class="dashboard-dot">·</span>
            <span class="dashboard-update">数据 {{ updateTime }}</span>
          </div>
        </div>
      </header>

      <div class="dashboard-content">
        <!-- 一、本月经营核心 KPI -->
        <section class="section kpi-section">
          <h2 class="section-title">
            <span class="section-title-icon">▣</span>
            本月经营核心 KPI
          </h2>
          <div class="kpi-grid">
            <div
              v-for="k in kpiList"
              :key="k.key"
              class="kpi-card"
              :class="k.status"
            >
              <div class="kpi-label">{{ k.label }}</div>
              <div class="kpi-value">{{ k.value }}</div>
              <div class="kpi-target">目标 {{ k.target }}</div>
            </div>
          </div>
        </section>

        <!-- 二、风险预警 -->
        <section class="section risk-section">
          <h2 class="section-title">
            <span class="section-title-icon">▣</span>
            风险预警
          </h2>
          <div class="risk-list">
            <div
              v-for="r in riskList"
              :key="r.key"
              class="risk-item"
              :class="r.level"
            >
              <div class="risk-item-head">
                <span class="risk-item-name">{{ r.name }}</span>
                <el-tag size="small" :type="r.level === 'fatal' ? 'danger' : r.level === 'serious' ? 'warning' : 'info'">
                  {{ r.count }} 单
                </el-tag>
              </div>
              <div class="risk-item-desc">{{ r.desc }}</div>
              <el-button type="primary" link size="small" class="risk-item-link" @click="go(r.link)">处理</el-button>
            </div>
          </div>
        </section>

        <!-- 三、待办事项 -->
        <section class="section todo-section">
          <h2 class="section-title">
            <span class="section-title-icon">▣</span>
            待办事项
          </h2>
          <div class="todo-kanban">
            <div v-for="col in todoColumns" :key="col.type" class="todo-column">
              <div class="todo-column-head">
                <span class="todo-column-title">{{ col.title }}</span>
                <el-tag size="small" :type="col.urgent ? 'danger' : 'info'">{{ col.count }} 项</el-tag>
              </div>
              <ul class="todo-list">
                <li v-for="t in col.items" :key="t.id" class="todo-item" :class="{ urgent: t.urgent }">
                  <span class="todo-item-text">{{ t.text }}</span>
                  <span class="todo-item-meta">{{ t.meta }}</span>
                </li>
              </ul>
            </div>
          </div>
        </section>
      </div>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed} from 'vue';
import {useRouter} from 'vue-router';
import AppPage from '@/framework/component/AppPage.vue';

const router = useRouter();

const displayDate = computed(() => {
  const d = new Date();
  const week = ['日', '一', '二', '三', '四', '五', '六'][d.getDay()];
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 周${week}`;
});
const updateTime = computed(() => {
  const d = new Date();
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
});

const kpiList = [
  {key: 'order', label: '本月订单总额', value: '¥ 285 万', target: '¥ 300 万', rate: 95, status: 'success' as const},
  {key: 'margin', label: '毛利 / 毛利率', value: '¥ 73 万 (25.6%)', target: '≥24%', rate: 107, status: 'success' as const},
  {key: 'material', label: '齐料率', value: '94%', target: '95%', rate: 99, status: 'warning' as const},
  {key: 'ship', label: '出运准时率', value: '96%', target: '95%', rate: 101, status: 'success' as const},
  {key: 'stock', label: '库存周转天数', value: '42 天', target: '≤45 天', rate: 93, status: 'success' as const},
];

const todoColumns = [
  {
    type: 'prepare',
    title: '订单准备',
    count: 4,
    urgent: false,
    items: [
      {id: 1, text: '待做 BOM · BO-2025-0132', meta: '客户 A', urgent: false},
      {id: 2, text: '待工艺单 · BO-2025-0131', meta: '客户 B', urgent: true},
    ],
  },
  {
    type: 'supply',
    title: '供应链执行',
    count: 6,
    urgent: true,
    items: [
      {id: 3, text: '待确认 PO · 供应商 X', meta: '款号 ST-8801', urgent: true},
      {id: 4, text: '来料待检 · 批次 20250207', meta: '面料', urgent: false},
      {id: 5, text: '欠料跟进 · BO-2025-0125', meta: '里料 30%', urgent: true},
    ],
  },
  {
    type: 'ship',
    title: '出运收尾',
    count: 3,
    urgent: false,
    items: [
      {id: 6, text: '待提报关资料 · SH-2025-0088', meta: '2 日内截关', urgent: true},
      {id: 7, text: '待确认提单 · SH-2025-0085', meta: '船东 M', urgent: false},
    ],
  },
];

const riskList = [
  {key: 'delay', name: '订单交期延误', count: 2, level: 'serious' as const, desc: '2 单已逾交期或 3 日内到期', link: '/BulkOrderMgr'},
  {key: 'material', name: '物料采购欠料', count: 1, level: 'fatal' as const, desc: '1 单欠料影响排产', link: '/MaterialRequestMgr'},
  {key: 'production', name: '生产进度滞后', count: 2, level: 'serious' as const, desc: '2 单排产进度落后计划', link: '/ProductionScheduleMgr'},
  {key: 'cost', name: '成本超支', count: 1, level: 'serious' as const, desc: '1 单成本超预算>10%', link: '/BulkOrderMgr'},
];

function go(path: string) {
  router.push(path);
}
</script>

<style scoped>
@reference "tailwindcss";

.dashboard {
  @apply min-h-full;
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
}

.dashboard-hero {
  @apply relative shrink-0;
  background: linear-gradient(135deg, #1e293b 0%, #334155 50%, #475569 100%);
  color: #e2e8f0;
}

.dashboard-hero-bg {
  @apply absolute inset-0 opacity-60;
  background: radial-gradient(ellipse 70% 60% at 50% 0%, rgba(99, 102, 241, 0.25) 0%, transparent 55%);
}

.dashboard-hero-inner {
  @apply relative flex items-center justify-between max-w-[1400px] mx-auto px-6 py-6;
}

.dashboard-brand {
  @apply flex flex-col gap-1;
}

.dashboard-logo {
  @apply flex items-center gap-3;
}

.hero-icon {
  @apply flex items-center justify-center w-10 h-10 rounded-lg text-indigo-300 text-xl font-light;
  background: rgba(255, 255, 255, 0.08);
}

.dashboard-title {
  @apply text-xl font-semibold text-white m-0 tracking-tight;
}

.dashboard-desc {
  @apply text-sm m-0 text-slate-300;
}

.dashboard-meta {
  @apply flex items-center gap-2 text-sm text-slate-400;
}

.dashboard-dot {
  @apply text-slate-500;
}

.dashboard-update {
  @apply text-slate-500;
}

.dashboard-content {
  @apply max-w-[1400px] mx-auto px-5 py-6;
}

.section {
  @apply mb-6;
}

.section-title {
  @apply flex items-center gap-2 text-sm font-medium text-slate-600 mb-4;
}

.section-title-icon {
  @apply text-indigo-500 text-xs;
}

/* KPI */
.kpi-section .kpi-grid {
  @apply grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4;
}

.kpi-card {
  @apply bg-white rounded-xl p-5 text-center shadow-sm border border-slate-100/80 transition-shadow;
}

.kpi-card:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.kpi-card.success {
  border-left: 4px solid #059669;
}

.kpi-card.warning {
  border-left: 4px solid #d97706;
}

.kpi-card.danger {
  border-left: 4px solid #dc2626;
}

.kpi-label {
  @apply text-xs text-slate-500 mb-2 uppercase tracking-wider;
}

.kpi-value {
  @apply text-xl font-bold text-slate-800;
}

.kpi-target {
  @apply text-xs text-slate-400 mt-2;
}

/* 风险预警 */
.risk-section .risk-list {
  @apply grid grid-cols-2 gap-4;
}

.risk-list {
  @apply space-y-2.5;
}

.risk-item {
  @apply bg-white rounded-xl border p-4 shadow-sm transition-shadow;
  border-color: rgba(226, 232, 240, 0.8);
}

.risk-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.risk-item.fatal {
  border-left: 4px solid #dc2626;
}

.risk-item.serious {
  border-left: 4px solid #d97706;
}

.risk-item.normal {
  border-left: 4px solid #64748b;
}

.risk-item-head {
  @apply flex items-center justify-between mb-1.5;
}

.risk-item-name {
  @apply text-sm font-semibold text-slate-800;
}

.risk-item-desc {
  @apply text-xs text-slate-500 mb-2 leading-relaxed;
}

.risk-item-link {
  @apply p-0 h-auto font-medium;
}

/* 待办 */
.todo-section .section-title {
  @apply mb-3;
}

.todo-kanban {
  @apply grid grid-cols-3 gap-3;
}

.todo-column {
  @apply bg-white rounded-xl overflow-hidden shadow-sm border border-slate-100/80;
}

.todo-column-head {
  @apply flex items-center justify-between px-4 py-3 bg-slate-50/80 border-b border-slate-100;
}

.todo-column-title {
  @apply text-xs font-semibold text-slate-700 uppercase tracking-wider;
}

.todo-list {
  @apply list-none p-0 m-0 max-h-[220px] overflow-y-auto;
}

.todo-item {
  @apply px-4 py-2.5 border-b border-slate-50 text-sm;
}

.todo-item.urgent {
  @apply bg-amber-50/80;
}

.todo-item-text {
  @apply block text-slate-800 font-medium;
}

.todo-item-meta {
  @apply block text-xs text-slate-500 mt-0.5;
}
</style>
