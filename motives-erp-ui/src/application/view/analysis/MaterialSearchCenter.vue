<template>
  <app-page>
    <div class="material-center">
      <!-- 指挥中心 Header -->
      <header class="center-header">
        <div class="center-header-bg"></div>
        <div class="center-header-inner">
          <div class="center-brand">
            <div class="center-logo">
              <el-icon class="logo-icon">
                <Box/>
              </el-icon>
              <span class="logo-text">采购物料指挥中心</span>
            </div>
            <p class="center-desc">全文检索 · 高亮显示 · 暂存对比 · 辅助采购决策</p>
          </div>
          <div class="center-kpi">
            <div class="kpi-item">
              <span class="kpi-value">{{ total }}</span>
              <span class="kpi-label">检索结果</span>
            </div>
            <div class="kpi-divider"/>
            <div class="kpi-item">
              <span class="kpi-value" :class="{ glow: stagingList.length > 0 }">{{ stagingList.length }}</span>
              <span class="kpi-label">暂存物料</span>
            </div>
          </div>
        </div>
      </header>

      <!-- 搜索英雄区 -->
      <section class="search-hero">
        <div class="search-hero-inner">
          <div class="search-box">
            <el-input
              v-model="keyword"
              placeholder="输入品名、品号、成分、规格等任意关键词，全文模糊检索"
              size="large"
              clearable
              class="search-input"
              @keyup.enter="doSearch"
            >
              <template #prefix>
                <el-icon>
                  <Search/>
                </el-icon>
              </template>
            </el-input>
          </div>
        </div>
      </section>

      <div class="center-body">
        <!-- 左侧：检索结果 -->
        <main class="result-main">
          <div v-if="hasSearched" class="result-area">
            <div class="result-toolbar">
              <span class="result-summary">共 <strong>{{ total }}</strong> 条</span>
              <el-button v-if="keyword" type="primary" link @click="clearSearch">清空</el-button>
            </div>
            <div v-if="loading" class="result-loading">
              <el-icon class="is-loading">
                <Loading/>
              </el-icon>
              <span>检索中…</span>
            </div>
            <div v-else-if="!list.length" class="result-empty">
              <el-icon class="empty-icon">
                <Search/>
              </el-icon>
              <p>未找到与「{{ keyword }}」相关的结果</p>
              <p class="hint">尝试其他关键词或放宽条件</p>
            </div>
            <div v-else class="result-list">
              <div
                v-for="item in list"
                :key="item.id"
                class="result-card"
                :class="{ staged: isStaged(item.id) }"
              >
                <div class="result-card-body">
                  <div class="result-card-title">
                    <span class="title-text" v-html="highlight(item.name, keyword) || '未命名'"></span>
                    <span class="title-id">#{{ item.id }}</span>
                  </div>
                  <div class="result-card-meta">
                    <template v-if="item.invoiceName">
                      <span class="meta-label">开票品名：</span>
                      <span class="meta-val" v-html="highlight(item.invoiceName, keyword)"></span>
                    </template>
                    <template v-if="item.supplierArticle">
                      <span class="meta-label">品号：</span>
                      <span class="meta-val" v-html="highlight(item.supplierArticle, keyword)"></span>
                    </template>
                    <template v-if="item.internalArticle">
                      <span class="meta-label">我司品号：</span>
                      <span class="meta-val" v-html="highlight(item.internalArticle, keyword)"></span>
                    </template>
                    <template v-if="item.supplier?.shortName">
                      <span class="meta-label">供应商：</span>
                      <span class="meta-val">{{ item.supplier.shortName }}</span>
                    </template>
                    <template v-if="item.price != null">
                      <span class="meta-label">价格：</span>
                      <span class="meta-val price">{{ item.purchaseCurrency || 'USD' }} {{ formatNum(item.price) }}</span>
                    </template>
                  </div>
                  <div v-if="item.technique || item.composition || item.specification" class="result-card-extra">
                    <span v-if="item.technique" v-html="highlight(item.technique, keyword)"></span>
                    <span v-if="item.composition" v-html="highlight(item.composition, keyword)"></span>
                    <span v-if="item.specification" v-html="highlight(item.specification, keyword)"></span>
                  </div>
                </div>
                <div class="result-card-actions">
                  <el-button
                    v-if="!isStaged(item.id)"
                    type="primary"
                    size="small"
                    @click="addToStaging(item)"
                  >
                    加入暂存
                  </el-button>
                  <el-button v-else type="info" size="small" @click="removeFromStaging(item.id)">已暂存</el-button>
                </div>
              </div>
            </div>
            <div v-if="list.length && total > pageSize" class="result-pager">
              <el-pagination
                v-model:current-page="pageCurr"
                :page-size="pageSize"
                :total="total"
                layout="prev, pager, next"
                @current-change="onPageChange"
              />
            </div>
          </div>
          <div v-else class="result-placeholder">
            <el-icon class="ph-icon">
              <Search/>
            </el-icon>
            <p>输入关键词开始检索物料档案</p>
          </div>
        </main>

        <!-- 右侧：暂存区 -->
        <aside class="staging-panel">
          <div class="staging-head">
            <span class="staging-title">暂存区</span>
            <el-button v-if="stagingList.length" type="danger" link size="small" @click="clearStaging">清空</el-button>
          </div>
          <div class="staging-hint" v-if="!stagingList.length">
            <p>将检索结果「加入暂存」后可在此对比查看</p>
          </div>
          <div v-else class="staging-list">
            <div v-for="m in stagingList" :key="m.id" class="staging-item">
              <div class="staging-item-main">
                <span class="staging-item-name">{{ m.name || '未命名' }}</span>
                <span class="staging-item-meta">#{{ m.id }} · {{ m.supplier?.shortName || '—' }}</span>
              </div>
              <el-button type="danger" link size="small" class="staging-item-remove" @click="removeFromStaging(m.id)">移除</el-button>
            </div>
          </div>
          <div v-if="stagingList.length >= 2" class="staging-compare">
            <el-button type="primary" plain size="small" @click="compareMode = !compareMode">
              {{ compareMode ? '退出对比' : '对比查看' }}
            </el-button>
          </div>
        </aside>
      </div>

      <!-- 对比弹层 -->
      <el-drawer v-model="compareMode" title="暂存物料对比" direction="rtl" size="80%">
        <div class="compare-grid" :style="{ gridTemplateColumns: `repeat(${stagingList.length}, 1fr)` }">
          <div v-for="m in stagingList" :key="m.id" class="compare-col">
            <div class="compare-card">
              <div class="compare-name">{{ m.name || '未命名' }}</div>
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="ID">{{ m.id }}</el-descriptions-item>
                <el-descriptions-item label="开票品名">{{ m.invoiceName || '—' }}</el-descriptions-item>
                <el-descriptions-item label="品号">{{ m.supplierArticle || '—' }}</el-descriptions-item>
                <el-descriptions-item label="我司品号">{{ m.internalArticle || '—' }}</el-descriptions-item>
                <el-descriptions-item label="供应商">{{ m.supplier?.shortName || '—' }}</el-descriptions-item>
                <el-descriptions-item label="价格">{{ m.price != null ? (m.purchaseCurrency || '') + ' ' + formatNum(m.price) : '—' }}</el-descriptions-item>
                <el-descriptions-item label="成分">{{ m.composition || '—' }}</el-descriptions-item>
                <el-descriptions-item label="规格">{{ m.specification || '—' }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </div>
        </div>
      </el-drawer>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {ref} from 'vue';
import {Box, Loading, Search} from '@element-plus/icons-vue';
import AppPage from '@/framework/component/AppPage.vue';
import materialApi from '@/application/api/materialApi';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import type {PageResult} from '@/framework/util/useApiClient';

const keyword = ref('');
const loading = ref(false);
const hasSearched = ref(false);
const list = ref<MaterialDto[]>([]);
const total = ref(0);
const pageCurr = ref(1);
const pageSize = 20;

const stagingList = ref<MaterialDto[]>([]);
const compareMode = ref(false);

function escapeHtml(s: string): string {
  if (!s) return '';
  return String(s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function escapeRegex(s: string): string {
  return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

function highlight(text: string | undefined, kw: string): string {
  if (!text) return '';
  if (!kw?.trim()) return escapeHtml(text);
  const re = new RegExp(escapeRegex(kw.trim()), 'gi');
  return escapeHtml(text).replace(re, (match) => `<mark>${match}</mark>`);
}

function formatNum(n: number | undefined): string {
  if (n == null) return '—';
  return Number(n).toLocaleString(undefined, {minimumFractionDigits: 2, maximumFractionDigits: 2});
}

async function doSearch() {
  loading.value = true;
  hasSearched.value = true;
  const q = keyword.value?.trim();
  try {
    const res = await materialApi.query(
      q ? {keyword: q} : {},
      {page: pageCurr.value - 1, size: pageSize}
    ) as PageResult<MaterialDto>;
    list.value = res.items ?? [];
    total.value = res.total ?? 0;
  } finally {
    loading.value = false;
  }
}

function clearSearch() {
  keyword.value = '';
  list.value = [];
  total.value = 0;
  hasSearched.value = false;
  pageCurr.value = 1;
}

function onPageChange() {
  doSearch();
}

function isStaged(id: number | undefined): boolean {
  return id != null && stagingList.value.some((m) => m.id === id);
}

function addToStaging(m: MaterialDto) {
  if (m.id == null || isStaged(m.id)) return;
  stagingList.value = [...stagingList.value, m];
}

function removeFromStaging(id: number | undefined) {
  if (id == null) return;
  stagingList.value = stagingList.value.filter((m) => m.id !== id);
}

function clearStaging() {
  stagingList.value = [];
  compareMode.value = false;
}
</script>

<style scoped>
@reference "tailwindcss";

.material-center {
  @apply h-full flex flex-col overflow-hidden;
  background: #0f172a;
}

.center-header {
  @apply relative shrink-0;
}

.center-header-bg {
  @apply absolute inset-0 opacity-90;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #334155 100%);
}

.center-header-bg::after {
  content: '';
  @apply absolute inset-0 opacity-30;
  background: radial-gradient(ellipse 80% 50% at 50% 0%, #38bdf8 0%, transparent 50%);
}

.center-header-inner {
  @apply relative flex items-center justify-between px-6 py-5 max-w-[1600px] mx-auto;
}

.center-logo {
  @apply flex items-center gap-3;
}

.logo-icon {
  font-size: 32px;
  color: #38bdf8;
}

.logo-text {
  @apply text-xl font-bold text-white tracking-wide;
}

.center-desc {
  @apply text-sm text-sky-200/90 mt-1 m-0;
}

.center-kpi {
  @apply flex items-center gap-8;
}

.kpi-item {
  @apply flex flex-col items-center gap-0.5;
}

.kpi-value {
  @apply text-2xl font-bold text-white;
}

.kpi-value.glow {
  color: #38bdf8;
  text-shadow: 0 0 12px rgba(56, 189, 248, 0.5);
}

.kpi-label {
  @apply text-xs text-sky-200/70;
}

.kpi-divider {
  @apply w-px h-10 bg-white/20;
}

.search-hero {
  @apply shrink-0 px-6 py-4 border-b border-white/10;
}

.search-hero-inner {
  @apply max-w-[900px] mx-auto;
}

.search-box {
  @apply w-full;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.center-body {
  @apply flex-1 flex min-h-0 bg-slate-100;
}

.result-main {
  @apply flex-1 min-w-0 overflow-auto p-4;
}

.result-area {
  @apply max-w-[960px] mx-auto;
}

.result-toolbar {
  @apply flex items-center justify-between mb-3;
}

.result-summary {
  @apply text-sm text-gray-600;
}

.result-summary strong {
  @apply text-sky-600;
}

.result-loading {
  @apply flex items-center justify-center gap-2 py-12 text-gray-500;
}

.result-empty {
  @apply text-center py-16;
}

.empty-icon {
  font-size: 48px;
  color: #cbd5e1;
}

.result-empty p {
  @apply m-0 mt-2 text-gray-600;
}

.result-empty .hint {
  @apply text-sm text-gray-400;
}

.result-list {
  @apply space-y-3;
}

.result-card {
  @apply rounded-xl border bg-white shadow-sm overflow-hidden flex;
  border-color: var(--el-border-color-lighter);
}

.result-card.staged {
  border-color: #38bdf8;
  box-shadow: 0 0 0 1px #38bdf8;
}

.result-card-body {
  @apply flex-1 p-4 min-w-0;
}

.result-card-title {
  @apply flex items-baseline gap-2 mb-2;
}

.title-text {
  @apply font-medium text-gray-900;
}

.title-text :deep(mark) {
  background: #fef08a;
  color: #854d0e;
  padding: 0 2px;
  border-radius: 2px;
}

.title-id {
  @apply text-xs text-gray-400;
}

.result-card-meta {
  @apply text-sm text-gray-600 space-x-4 flex flex-wrap gap-x-4 gap-y-1;
}

.meta-label {
  @apply text-gray-500;
}

.meta-val.price {
  @apply text-amber-600 font-medium;
}

.result-card-meta :deep(mark),
.result-card-extra :deep(mark) {
  background: #fef08a;
  color: #854d0e;
  padding: 0 2px;
  border-radius: 2px;
}

.result-card-extra {
  @apply text-xs text-gray-500 mt-2 space-x-3;
}

.result-card-actions {
  @apply shrink-0 p-4 flex items-center border-l;
  border-color: var(--el-border-color-lighter);
}

.result-pager {
  @apply mt-4 flex justify-center;
}

.result-placeholder {
  @apply flex flex-col items-center justify-center py-24 text-gray-400;
}

.ph-icon {
  font-size: 56px;
  margin-bottom: 12px;
}

.result-placeholder p {
  @apply m-0 text-sm;
}

.staging-panel {
  @apply w-80 shrink-0 border-l bg-white flex flex-col overflow-hidden;
  border-color: var(--el-border-color-lighter);
}

.staging-head {
  @apply flex items-center justify-between px-4 py-3 border-b;
  border-color: var(--el-border-color-lighter);
}

.staging-title {
  @apply font-medium text-gray-800;
}

.staging-hint {
  @apply flex-1 p-4 text-sm text-gray-500;
}

.staging-hint p {
  @apply m-0;
}

.staging-list {
  @apply flex-1 overflow-auto p-2 space-y-2;
}

.staging-item {
  @apply flex items-center justify-between gap-2 rounded-lg border p-2;
  border-color: var(--el-border-color-lighter);
}

.staging-item-main {
  @apply flex flex-col min-w-0;
}

.staging-item-name {
  @apply text-sm font-medium text-gray-800 truncate;
}

.staging-item-meta {
  @apply text-xs text-gray-500;
}

.staging-item-remove {
  @apply shrink-0;
}

.staging-compare {
  @apply p-3 border-t;
  border-color: var(--el-border-color-lighter);
}

.compare-grid {
  @apply grid gap-4 p-4;
}

.compare-col {
  @apply min-w-0;
}

.compare-card {
  @apply rounded-lg border bg-gray-50 p-4;
  border-color: var(--el-border-color-lighter);
}

.compare-name {
  @apply font-medium text-gray-800 mb-3;
}
</style>
