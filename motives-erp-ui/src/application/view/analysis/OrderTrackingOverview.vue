<template>
  <app-page>
    <div class="order-tracking rounded">
      <!-- 顶部：品牌感 header + KPI 条 -->
      <header class="tracking-header">
        <div class="tracking-header-inner">
          <div class="tracking-brand">
            <h1 class="tracking-title">在手订单跟踪一览</h1>
            <p class="tracking-desc">订单 · 采购 · 生产 · 出运 · 费用 全链路可视</p>
          </div>
          <div class="tracking-kpi">
            <div class="kpi-item">
              <span class="kpi-value">{{ orders.length }}</span>
              <span class="kpi-label">在手订单</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value">{{ totalQty }}</span>
              <span class="kpi-label">总件数</span>
            </div>
            <div class="kpi-divider" />
            <div class="kpi-item">
              <span class="kpi-value" :class="{ highlight: nearDeliveryCount > 0 }">{{ nearDeliveryCount }}</span>
              <span class="kpi-label">临近交期</span>
            </div>
          </div>
        </div>
      </header>

      <div class="tracking-body">
        <!-- 左侧：订单树 -->
        <aside class="tracking-tree-wrap">
          <div class="tree-title">订单列表</div>
          <el-tree
            ref="treeRef"
            :data="treeData"
            :props="{ label: 'label', children: 'children' }"
            node-key="id"
            default-expand-all
            highlight-current
            :expand-on-click-node="false"
            @node-click="onNodeClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node" :class="[data.type, { 'is-selected': selectedNode?.id === data.id }]">
                <template v-if="data.type === 'order'">
                  <div class="tree-node-order">
                    <span class="tree-node-order-no">{{ data.orderNo }}</span>
                    <span class="tree-node-order-meta">{{ data.styleNo }} · {{ data.customer }}</span>
                    <span class="tree-node-order-date">交期 {{ data.deliveryDate }}</span>
                  </div>
                  <div class="tree-node-order-qty">{{ data.qty?.toLocaleString() }} 件</div>
                </template>
                <template v-else>
                  <span class="tree-node-cat-icon" :class="data.type">
                    <el-icon v-if="data.type === 'procurement'"><ShoppingCart /></el-icon>
                    <el-icon v-else-if="data.type === 'production'"><Setting /></el-icon>
                    <el-icon v-else-if="data.type === 'shipment'"><Van /></el-icon>
                    <el-icon v-else><Money /></el-icon>
                  </span>
                  <span class="tree-node-cat">{{ data.label }}</span>
                  <span class="tree-node-summary">{{ data.summary }}</span>
                </template>
              </div>
            </template>
          </el-tree>
        </aside>

        <!-- 右侧：详情 -->
        <main class="tracking-detail">
          <template v-if="selectedNode">
            <!-- 订单概览 -->
            <template v-if="selectedNode.type === 'order'">
              <div class="detail-order-hero">
                <div class="hero-main">
                  <div class="hero-no">{{ selectedNode.orderNo }}</div>
                  <div class="hero-meta">{{ selectedNode.styleNo }} · {{ selectedNode.customer }}</div>
                  <el-tag type="success" size="small" class="hero-tag">已生效</el-tag>
                </div>
                <div class="hero-stats">
                  <div class="hero-stat">
                    <span class="hero-stat-value">{{ selectedNode.qty?.toLocaleString() }}</span>
                    <span class="hero-stat-label">订单数量（件）</span>
                  </div>
                  <div class="hero-stat">
                    <span class="hero-stat-value">¥ {{ orderAmountByOrder[selectedNode.id] ?? '—' }}</span>
                    <span class="hero-stat-label">订单金额</span>
                  </div>
                  <div class="hero-stat">
                    <span class="hero-stat-value">{{ selectedNode.deliveryDate }}</span>
                    <span class="hero-stat-label">交期</span>
                  </div>
                </div>
                <el-button type="primary" link class="hero-link" @click="go('/BulkOrderMgr')">前往订单管理</el-button>
              </div>
            </template>

            <!-- 采购 / 生产 / 出运 / 费用 -->
            <template v-else>
              <div class="detail-section">
                <div class="detail-section-head">
                  <span class="detail-section-title">{{ selectedNode.label }}</span>
                  <span class="detail-section-extra">{{ selectedNode.summary }}</span>
                </div>

                <!-- 采购：摘要条 + 表格 -->
                <template v-if="selectedNode.type === 'procurement'">
                  <div class="summary-bar">
                    <span>齐料项 <strong>{{ procurementSummary.ready }}</strong> / {{ procurementSummary.total }}</span>
                    <el-progress :percentage="procurementSummary.percent" :stroke-width="8" class="summary-progress" />
                  </div>
                  <el-table :data="selectedOrderProcurement" size="small" stripe class="detail-table">
                    <el-table-column label="物料/品类" prop="material" min-width="120" />
                    <el-table-column label="需求数量" prop="requiredQty" width="100" align="right">
                      <template #default="{ row }">{{ row.requiredQty?.toLocaleString() }}</template>
                    </el-table-column>
                    <el-table-column label="已采购" prop="purchasedQty" width="100" align="right">
                      <template #default="{ row }">{{ row.purchasedQty?.toLocaleString() }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="100">
                      <template #default="{ row }">
                        <el-tag :type="row.status === '齐料' ? 'success' : 'warning'" size="small" effect="plain">{{ row.status }}</el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                </template>

                <!-- 生产 -->
                <template v-else-if="selectedNode.type === 'production'">
                  <div class="summary-bar">
                    <span>整体生产进度 <strong>{{ productionSummary.percent }}%</strong></span>
                    <el-progress :percentage="productionSummary.percent" :stroke-width="8" class="summary-progress" :color="productionSummary.percent >= 80 ? '#67C23A' : productionSummary.percent >= 50 ? '#E6A23C' : '#F56C6C'" />
                  </div>
                  <el-table :data="selectedOrderProduction" size="small" stripe class="detail-table">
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
                  </el-table>
                </template>

                <!-- 出运 -->
                <template v-else-if="selectedNode.type === 'shipment'">
                  <div class="summary-bar">
                    <span>已出运 <strong>{{ shipmentSummary.done }}</strong> / {{ shipmentSummary.total }} 单</span>
                    <el-progress :percentage="shipmentSummary.total ? (shipmentSummary.done / shipmentSummary.total) * 100 : 0" :stroke-width="8" class="summary-progress" />
                  </div>
                  <el-table :data="selectedOrderShipment" size="small" stripe class="detail-table">
                    <el-table-column label="出运单号" prop="no" min-width="130" />
                    <el-table-column label="数量（件）" prop="qty" width="100" align="right">
                      <template #default="{ row }">{{ row.qty?.toLocaleString() }}</template>
                    </el-table-column>
                    <el-table-column label="状态" width="100">
                      <template #default="{ row }">
                        <el-tag :type="row.status === '已出运' ? 'success' : 'info'" size="small" effect="plain">{{ row.status }}</el-tag>
                      </template>
                    </el-table-column>
                    <template #empty>
                      <div class="table-empty">暂无出运记录</div>
                    </template>
                  </el-table>
                </template>

                <!-- 费用 -->
                <template v-else-if="selectedNode.type === 'cost'">
                  <div class="summary-bar">
                    <span>已发生 <strong>{{ costSummary.actual }}</strong>，预算 {{ costSummary.budget }}</span>
                    <el-progress :percentage="costSummary.percent" :stroke-width="8" class="summary-progress" :color="costSummary.percent <= 100 ? '#67C23A' : '#E6A23C'" />
                  </div>
                  <el-table :data="selectedOrderCost" size="small" stripe class="detail-table">
                    <el-table-column label="费用项" prop="name" min-width="100" />
                    <el-table-column label="预算" prop="budget" width="110" align="right" />
                    <el-table-column label="已发生" prop="actual" width="110" align="right" />
                    <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip />
                  </el-table>
                </template>
              </div>
            </template>
          </template>

          <div v-else class="detail-empty">
            <el-icon class="detail-empty-icon"><FolderOpened /></el-icon>
            <p class="detail-empty-text">从左侧选择订单或分类</p>
            <p class="detail-empty-hint">查看采购、生产、出运及费用执行详情</p>
          </div>
        </main>
      </div>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';
import { FolderOpened, Money, Setting, ShoppingCart, Van } from '@element-plus/icons-vue';
import AppPage from '@/framework/component/AppPage.vue';

const router = useRouter();
const treeRef = ref();
const selectedNode = ref<{
  id: string;
  type: string;
  label: string;
  orderId?: string;
  orderNo?: string;
  styleNo?: string;
  customer?: string;
  deliveryDate?: string;
  qty?: number;
  summary?: string;
} | null>(null);

const orders = [
  { id: 'o1', orderNo: 'BO-2025-0130', styleNo: 'ST-8801', customer: 'ABC Apparel', deliveryDate: '2025-03-15', qty: 12000 },
  { id: 'o2', orderNo: 'BO-2025-0128', styleNo: 'ST-8802', customer: 'Global Textiles', deliveryDate: '2025-03-20', qty: 8000 },
  { id: 'o3', orderNo: 'BO-2025-0125', styleNo: 'ST-8803', customer: 'Style Co.', deliveryDate: '2025-03-25', qty: 15000 },
];

const orderAmountByOrder: Record<string, string> = {
  o1: '128.50万',
  o2: '86.00万',
  o3: '165.20万',
};

const treeData = computed(() =>
  orders.map((o) => ({
    id: o.id,
    type: 'order',
    label: o.orderNo,
    orderNo: o.orderNo,
    styleNo: o.styleNo,
    customer: o.customer,
    deliveryDate: o.deliveryDate,
    qty: o.qty,
    children: [
      { id: `${o.id}-procurement`, type: 'procurement', label: '采购情况', orderId: o.id, summary: '齐料 2 项，待跟进 1 项' },
      { id: `${o.id}-production`, type: 'production', label: '生产情况', orderId: o.id, summary: '2 家工厂，整体进度 78%' },
      { id: `${o.id}-shipment`, type: 'shipment', label: '出运情况', orderId: o.id, summary: '1 单待出运' },
      { id: `${o.id}-cost`, type: 'cost', label: '费用情况', orderId: o.id, summary: '预算 ¥ 82 万，已发生 ¥ 58 万' },
    ],
  }))
);

const totalQty = computed(() => orders.reduce((s, o) => s + (o.qty ?? 0), 0));
const nearDeliveryCount = computed(() => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const in7 = new Date(today);
  in7.setDate(in7.getDate() + 7);
  return orders.filter((o) => {
    const d = new Date(o.deliveryDate);
    return d >= today && d <= in7;
  }).length;
});

const procurementByOrder: Record<string, { material: string; requiredQty: number; purchasedQty: number; status: string }[]> = {
  o1: [
    { material: '面料 A', requiredQty: 12000, purchasedQty: 12000, status: '齐料' },
    { material: '里料 B', requiredQty: 12000, purchasedQty: 12000, status: '齐料' },
    { material: '辅料 C', requiredQty: 12000, purchasedQty: 8400, status: '采购中' },
  ],
  o2: [
    { material: '面料 D', requiredQty: 8000, purchasedQty: 8000, status: '齐料' },
    { material: '辅料 E', requiredQty: 8000, purchasedQty: 5600, status: '采购中' },
  ],
  o3: [
    { material: '面料 F', requiredQty: 15000, purchasedQty: 12000, status: '采购中' },
    { material: '里料 G', requiredQty: 15000, purchasedQty: 15000, status: '齐料' },
  ],
};
const productionByOrder: Record<string, { factory: string; qty: number; doneQty: number; percent: number }[]> = {
  o1: [
    { factory: '某某服装厂', qty: 7000, doneQty: 5600, percent: 80 },
    { factory: '某某成衣厂', qty: 5000, doneQty: 3760, percent: 75 },
  ],
  o2: [{ factory: '某某服装厂', qty: 8000, doneQty: 7200, percent: 90 }],
  o3: [{ factory: '某某成衣厂', qty: 15000, doneQty: 3000, percent: 20 }],
};
const shipmentByOrder: Record<string, { no: string; qty: number; status: string }[]> = {
  o1: [{ no: 'SH-2025-0088', qty: 12000, status: '待出运' }],
  o2: [{ no: 'SH-2025-0085', qty: 8000, status: '已出运' }],
  o3: [],
};
const costByOrder: Record<string, { name: string; budget: string; actual: string; remark: string }[]> = {
  o1: [
    { name: '面料', budget: '¥ 42万', actual: '¥ 38万', remark: '' },
    { name: '加工费', budget: '¥ 28万', actual: '¥ 18万', remark: '按进度结算' },
    { name: '辅料', budget: '¥ 6万', actual: '¥ 2万', remark: '' },
    { name: '物流', budget: '¥ 6万', actual: '¥ 0', remark: '出运后结算' },
  ],
  o2: [
    { name: '面料', budget: '¥ 28万', actual: '¥ 28万', remark: '' },
    { name: '加工费', budget: '¥ 22万', actual: '¥ 20万', remark: '' },
    { name: '物流', budget: '¥ 4万', actual: '¥ 4万', remark: '' },
  ],
  o3: [
    { name: '面料', budget: '¥ 52万', actual: '¥ 12万', remark: '' },
    { name: '加工费', budget: '¥ 35万', actual: '¥ 0', remark: '' },
  ],
};

const selectedOrderProcurement = computed(() => {
  const id = selectedNode.value?.orderId;
  return id ? (procurementByOrder[id] ?? []) : [];
});
const selectedOrderProduction = computed(() => {
  const id = selectedNode.value?.orderId;
  return id ? (productionByOrder[id] ?? []) : [];
});
const selectedOrderShipment = computed(() => {
  const id = selectedNode.value?.orderId;
  return id ? (shipmentByOrder[id] ?? []) : [];
});
const selectedOrderCost = computed(() => {
  const id = selectedNode.value?.orderId;
  return id ? (costByOrder[id] ?? []) : [];
});

const procurementSummary = computed(() => {
  const list = selectedOrderProcurement.value;
  const total = list.length;
  const ready = list.filter((r) => r.status === '齐料').length;
  return { total, ready, percent: total ? Math.round((ready / total) * 100) : 0 };
});
const productionSummary = computed(() => {
  const list = selectedOrderProduction.value;
  if (!list.length) return { percent: 0 };
  const totalQ = list.reduce((s, r) => s + r.qty, 0);
  const doneQ = list.reduce((s, r) => s + r.doneQty, 0);
  return { percent: totalQ ? Math.round((doneQ / totalQ) * 100) : 0 };
});
const shipmentSummary = computed(() => {
  const list = selectedOrderShipment.value;
  const total = list.length;
  const done = list.filter((r) => r.status === '已出运').length;
  return { total, done };
});
const costSummary = computed(() => {
  const list = selectedOrderCost.value;
  const budgetNum = list.reduce((s, r) => s + (parseFloat(String(r.budget).replace(/[¥万]/g, '')) || 0), 0);
  const actualNum = list.reduce((s, r) => s + (parseFloat(String(r.actual).replace(/[¥万]/g, '')) || 0), 0);
  const percent = budgetNum ? Math.min(150, Math.round((actualNum / budgetNum) * 100)) : 0;
  const budget = budgetNum ? `¥ ${budgetNum}万` : '—';
  const actual = actualNum ? `¥ ${actualNum}万` : '—';
  return { budget, actual, percent };
});

function onNodeClick(data: {
  id: string;
  type: string;
  label: string;
  orderId?: string;
  orderNo?: string;
  styleNo?: string;
  customer?: string;
  deliveryDate?: string;
  qty?: number;
  summary?: string;
}) {
  selectedNode.value = data;
}

function go(path: string) {
  router.push(path);
}
</script>

<style scoped>
@reference "tailwindcss";

.order-tracking {
  @apply h-full flex flex-col overflow-hidden;
  background: var(--tracking-bg, #f5f6f8);
}

/* Header：深色品牌区 + KPI */
.tracking-header {
  @apply shrink-0;
  background: linear-gradient(135deg, #1e293b 0%, #334155 100%);
  color: #e2e8f0;
}

.tracking-header-inner {
  @apply flex items-center justify-between px-5 py-4 max-w-[1600px] mx-auto;
}

.tracking-brand {
  @apply flex flex-col gap-0.5;
}

.tracking-title {
  @apply text-lg font-semibold m-0 text-white;
}

.tracking-desc {
  @apply text-sm m-0 opacity-90;
}

.tracking-kpi {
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

/* Body */
.tracking-body {
  @apply flex-1 flex min-h-0 gap-4 p-4;
}

/* 左侧树 */
.tracking-tree-wrap {
  @apply w-[340px] shrink-0 overflow-hidden flex flex-col rounded-xl border bg-white shadow-sm;
  border-color: var(--el-border-color-lighter);
}

.tree-title {
  @apply px-4 py-3 text-sm font-medium text-gray-600 border-b;
  border-color: var(--el-border-color-lighter);
}

.tracking-tree-wrap :deep(.el-tree) {
  @apply flex-1 overflow-auto p-2;
}

.tracking-tree-wrap :deep(.el-tree-node__content) {
  @apply h-auto py-2.5 px-2 rounded-lg;
}

.tracking-tree-wrap :deep(.el-tree-node.is-current > .el-tree-node__content) {
  background: #f0f9ff;
}

.tree-node {
  @apply flex items-center gap-2 w-full;
}

.tree-node.order {
  @apply flex-col items-stretch gap-1;
}

.tree-node-order-no {
  @apply font-medium text-gray-900;
}

.tree-node-order-meta {
  @apply text-xs text-gray-500;
}

.tree-node-order-date {
  @apply text-xs text-gray-500;
}

.tree-node-order-qty {
  @apply text-xs text-gray-400;
}

.tree-node-cat-icon {
  @apply flex items-center justify-center w-6 h-6 rounded;
}

.tree-node-cat-icon.procurement {
  background: #dbeafe;
  color: #2563eb;
}

.tree-node-cat-icon.production {
  background: #d1fae5;
  color: #059669;
}

.tree-node-cat-icon.shipment {
  background: #fef3c7;
  color: #d97706;
}

.tree-node-cat-icon.cost {
  background: #e0e7ff;
  color: #4f46e5;
}

.tree-node-cat {
  @apply text-sm font-medium text-gray-700 flex-1;
}

.tree-node-summary {
  @apply text-xs text-gray-500 truncate max-w-[120px];
}

/* 右侧详情 */
.tracking-detail {
  @apply flex-1 min-w-0 overflow-auto flex flex-col;
}

.detail-order-hero {
  @apply rounded-xl border bg-white p-5 shadow-sm flex flex-wrap items-start justify-between gap-4;
  border-color: var(--el-border-color-lighter);
}

.hero-main {
  @apply flex flex-col gap-1;
}

.hero-no {
  @apply text-lg font-semibold text-gray-900;
}

.hero-meta {
  @apply text-sm text-gray-500;
}

.hero-tag {
  @apply mt-2 w-fit;
}

.hero-stats {
  @apply flex gap-8;
}

.hero-stat {
  @apply flex flex-col items-center gap-0.5;
}

.hero-stat-value {
  @apply text-base font-semibold text-gray-900;
}

.hero-stat-label {
  @apply text-xs text-gray-500;
}

.hero-link {
  @apply self-center;
}

.detail-section {
  @apply rounded-xl border bg-white p-5 shadow-sm;
  border-color: var(--el-border-color-lighter);
}

.detail-section-head {
  @apply flex items-center justify-between mb-4;
}

.detail-section-title {
  @apply text-base font-medium text-gray-800;
}

.detail-section-extra {
  @apply text-sm text-gray-500;
}

.summary-bar {
  @apply flex items-center gap-4 mb-4;
}

.summary-bar span {
  @apply text-sm text-gray-600 shrink-0;
}

.summary-progress {
  @apply flex-1 max-w-[240px];
}

.detail-table {
  @apply rounded overflow-hidden;
}

.table-empty {
  @apply py-8 text-center text-gray-500 text-sm;
}

.detail-empty {
  @apply flex-1 flex flex-col items-center justify-center gap-2 min-h-[320px] rounded-xl border border-dashed bg-white;
  border-color: var(--el-border-color-lighter);
}

.detail-empty-icon {
  font-size: 48px;
  color: var(--el-border-color);
}

.detail-empty-text {
  @apply text-gray-600 font-medium m-0;
}

.detail-empty-hint {
  @apply text-sm text-gray-400 m-0;
}
</style>
