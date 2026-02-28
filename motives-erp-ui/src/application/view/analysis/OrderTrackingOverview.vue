<template>
  <app-page>
    <div class="order-tracking-overview">
      <!-- Header -->
      <header class="tracking-header">
        <div class="header-content">
          <div class="header-title">
            <h1>在手订单跟踪一览</h1>
            <p>订单 · 采购 · 生产 · 出运 · 费用 全链路可视</p>
          </div>
        </div>
      </header>

      <!-- KPI 卡片 -->
      <section class="kpi-section">
        <div class="kpi-card" :class="{ active: kpiFilter === 'ALL' }" @click="setKpiFilter('ALL')">
          <div class="kpi-value">{{ overview.total }}</div>
          <div class="kpi-label">全部订单</div>
        </div>
        <div class="kpi-card risk-high" :class="{ active: kpiFilter === 'HIGH' }" @click="setKpiFilter('HIGH')">
          <div class="kpi-value">{{ overview.highRisk }}</div>
          <div class="kpi-label">🔴 交期风险</div>
        </div>
        <div class="kpi-card risk-medium" :class="{ active: kpiFilter === 'MEDIUM' }" @click="setKpiFilter('MEDIUM')">
          <div class="kpi-value">{{ overview.mediumRisk }}</div>
          <div class="kpi-label">🟡 生产异常</div>
        </div>
        <div class="kpi-card warning" :class="{ active: kpiFilter === 'PENDING_MATERIAL' }" @click="setKpiFilter('PENDING_MATERIAL')">
          <div class="kpi-value">{{ overview.pendingMaterial }}</div>
          <div class="kpi-label">🟠 待齐料</div>
        </div>
        <div class="kpi-card success" :class="{ active: kpiFilter === 'NORMAL' }" @click="setKpiFilter('NORMAL')">
          <div class="kpi-value">{{ overview.normal }}</div>
          <div class="kpi-label">🟢 正常进行</div>
        </div>
      </section>

      <!-- 筛选栏 -->
      <section class="filter-section">
        <div class="filter-row">
          <div class="filter-item">
            <span class="filter-label">客户</span>
            <el-select v-model="filters.customerId" placeholder="全部客户" clearable style="width: 180px">
              <el-option label="ABC Apparel" :value="1" />
              <el-option label="Global Textiles" :value="2" />
              <el-option label="Style Co." :value="3" />
            </el-select>
          </div>
          <div class="filter-item">
            <span class="filter-label">款号</span>
            <el-input v-model="filters.styleNo" placeholder="输入款号" clearable style="width: 150px" />
          </div>
          <div class="filter-item">
            <span class="filter-label">交期</span>
            <el-date-picker
              v-model="filters.deliveryDateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始"
              end-placeholder="结束"
              style="width: 240px"
            />
          </div>
          <div class="filter-item">
            <span class="filter-label">状态</span>
            <el-select v-model="filters.riskLevel" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="🔴 高风险" value="HIGH" />
              <el-option label="🟡 中风险" value="MEDIUM" />
              <el-option label="🟢 正常" value="LOW" />
            </el-select>
          </div>
          <div class="filter-actions">
            <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
            <el-button :icon="RefreshLeft" @click="resetFilters">重置</el-button>
          </div>
        </div>
      </section>

      <!-- 订单列表 -->
      <section class="table-section">
        <el-table
          :data="tableData"
          style="width: 100%"
          :height="tableHeight"
          stripe
          highlight-current-row
          @row-click="onRowClick"
        >
          <el-table-column label="订单编号" prop="orderNo" width="130" sortable>
            <template #default="{ row }">
              <span class="order-no-link">{{ row.orderNo }}</span>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="customer.name" width="150" sortable />
          <el-table-column label="款号" prop="styleNo" width="100" sortable />
          <el-table-column label="交期" prop="deliveryDate" width="110" sortable>
            <template #default="{ row }">
              <span :class="{ 'date-warning': row.daysUntilDelivery <= 7 }">
                {{ row.deliveryDate }}
                <el-tag v-if="row.daysUntilDelivery <= 7" size="small" type="danger" effect="plain">
                  剩{{ row.daysUntilDelivery }}天
                </el-tag>
              </span>
            </template>
          </el-table-column>
          <el-table-column label="订单数量" prop="orderQty" width="100" align="right" sortable>
            <template #default="{ row }">{{ row.orderQty?.toLocaleString() }}</template>
          </el-table-column>
          <el-table-column label="采购进度" width="140">
            <template #default="{ row }">
              <div class="progress-cell">
                <el-progress
                  :percentage="row.procurementProgress.percent"
                  :stroke-width="8"
                  :color="row.procurementProgress.percent === 100 ? '#67C23A' : '#409EFF'"
                />
                <span class="progress-text">{{ row.procurementProgress.ready }}/{{ row.procurementProgress.total }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="生产进度" width="140">
            <template #default="{ row }">
              <div class="progress-cell">
                <el-progress
                  :percentage="row.productionProgress.percent"
                  :stroke-width="8"
                  :color="getProductionProgressColor(row.productionProgress.percent)"
                />
                <span class="progress-text">{{ row.productionProgress.doneQty?.toLocaleString() }}/{{ row.productionProgress.totalQty?.toLocaleString() }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="出运状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag
                :type="row.shipmentStatus.status === 'SHIPPED' ? 'success' : row.shipmentStatus.status === 'BOOKED' ? 'warning' : 'info'"
                size="small"
                effect="plain"
              >
                {{ getShipmentStatusLabel(row.shipmentStatus.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="风险" width="70" align="center">
            <template #default="{ row }">
              <span class="risk-icon" :title="row.riskReasons.join('\n')">
                {{ getRiskIcon(row.riskLevel) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click.stop="onRowClick(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <!-- 详情抽屉 -->
      <el-drawer
        v-model="drawerVisible"
        size="600px"
        :title="selectedOrder?.orderNo"
        direction="rtl"
        class="tracking-drawer"
      >
        <div class="drawer-content">
          <template v-if="selectedOrder">
            <!-- 订单概览 -->
            <div class="detail-section">
              <div class="detail-header">
                <span class="section-title">订单概览</span>
                <div class="detail-risk" v-if="selectedOrder.riskLevel !== 'LOW'">
                  <el-alert
                    :title="getRiskAlertTitle(selectedOrder.riskLevel)"
                    :type="selectedOrder.riskLevel === 'HIGH' ? 'error' : 'warning'"
                    :closable="false"
                    show-icon
                    class="risk-alert"
                  />
                </div>
              </div>
              <el-descriptions :column="1" border size="small" class="order-descriptions">
                <el-descriptions-item label="订单编号">{{ selectedOrder.orderNo }}</el-descriptions-item>
                <el-descriptions-item label="客户">{{ selectedOrder.customer.name }}</el-descriptions-item>
                <el-descriptions-item label="款号">{{ selectedOrder.styleNo }}</el-descriptions-item>
                <el-descriptions-item label="交期">
                  <span :class="{ 'date-warning': selectedOrder.daysUntilDelivery <= 7 }">
                    {{ selectedOrder.deliveryDate }}
                    <span class="days-left">（剩{{ selectedOrder.daysUntilDelivery }}天）</span>
                  </span>
                </el-descriptions-item>
                <el-descriptions-item label="订单数量">{{ selectedOrder.orderQty?.toLocaleString() }} 件</el-descriptions-item>
                <el-descriptions-item label="订单金额">¥ {{ selectedOrder.orderAmount }}万</el-descriptions-item>
              </el-descriptions>
            </div>

            <!-- 采购进度 -->
            <div class="detail-section">
              <div class="detail-section-header">
                <span class="section-title">采购进度</span>
                <span class="section-summary">
                  齐料 {{ selectedOrder.procurementProgress.ready }}/{{ selectedOrder.procurementProgress.total }}
                </span>
              </div>
              <div class="progress-bar">
                <el-progress
                  :percentage="selectedOrder.procurementProgress.percent"
                  :stroke-width="6"
                  :color="selectedOrder.procurementProgress.percent === 100 ? '#67C23A' : '#409EFF'"
                  status="success"
                />
              </div>
              <el-table :data="procurementData" size="small" style="margin-top: 12px" :cell-style="{ padding: '8px 0' }">
                <el-table-column label="物料" prop="material" min-width="120" />
                <el-table-column label="需求" prop="requiredQty" width="80" align="right">
                  <template #default="{ row }">{{ (row.requiredQty / 1000).toFixed(1) }}k</template>
                </el-table-column>
                <el-table-column label="已采购" prop="purchasedQty" width="80" align="right">
                  <template #default="{ row }">{{ (row.purchasedQty / 1000).toFixed(1) }}k</template>
                </el-table-column>
                <el-table-column label="状态" width="70" align="center">
                  <template #default="{ row }">
                    <el-tag
                      :type="row.status === '齐料' ? 'success' : 'warning'"
                      size="small"
                      effect="flat"
                    >
                      {{ row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 生产进度 -->
            <div class="detail-section">
              <div class="detail-section-header">
                <span class="section-title">生产进度</span>
                <span class="section-summary">
                  {{ selectedOrder.productionProgress.percent }}%
                </span>
              </div>
              <div class="progress-bar">
                <el-progress
                  :percentage="selectedOrder.productionProgress.percent"
                  :stroke-width="6"
                  :color="getProductionProgressColor(selectedOrder.productionProgress.percent)"
                />
              </div>
              <el-table :data="productionData" size="small" style="margin-top: 12px" :cell-style="{ padding: '8px 0' }">
                <el-table-column label="工厂" prop="factory" min-width="140" />
                <el-table-column label="排产" prop="qty" width="80" align="right">
                  <template #default="{ row }">{{ (row.qty / 1000).toFixed(1) }}k</template>
                </el-table-column>
                <el-table-column label="已完成" prop="doneQty" width="80" align="right">
                  <template #default="{ row }">{{ (row.doneQty / 1000).toFixed(1) }}k</template>
                </el-table-column>
                <el-table-column label="进度" width="100">
                  <template #default="{ row }">
                    <span :style="{ color: getProductionProgressColor(row.percent) }" class="progress-percent">
                      {{ row.percent }}%
                    </span>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 出运状态 -->
            <div class="detail-section">
              <div class="detail-section-header">
                <span class="section-title">出运状态</span>
                <el-tag
                  :type="selectedOrder.shipmentStatus.status === 'SHIPPED' ? 'success' : selectedOrder.shipmentStatus.status === 'BOOKED' ? 'warning' : 'info'"
                  size="small"
                  effect="flat"
                >
                  {{ getShipmentStatusLabel(selectedOrder.shipmentStatus.status) }}
                </el-tag>
              </div>
              <div class="shipment-info">
                <div class="info-row">
                  <span class="info-label">出运单号</span>
                  <span class="info-value">{{ selectedOrder.shipmentStatus.shipmentNo || '—' }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">出运数量</span>
                  <span class="info-value">{{ selectedOrder.shipmentStatus.shipmentQty?.toLocaleString() || '—' }} 件</span>
                </div>
              </div>
            </div>

            <!-- 费用执行 -->
            <div class="detail-section">
              <div class="detail-section-header">
                <span class="section-title">费用执行</span>
                <span class="section-summary">
                  预算 ¥{{ selectedOrder.costExecution.budget }}万 / 已发生 ¥{{ selectedOrder.costExecution.actual }}万
                </span>
              </div>
              <div class="progress-bar">
                <el-progress
                  :percentage="Math.min(selectedOrder.costExecution.percent, 100)"
                  :stroke-width="6"
                  :color="selectedOrder.costExecution.percent <= 100 ? '#67C23A' : '#F56C6C'"
                />
              </div>
              <el-table :data="costData" size="small" style="margin-top: 12px" :cell-style="{ padding: '8px 0' }">
                <el-table-column label="费用项" prop="name" min-width="100" />
                <el-table-column label="预算" prop="budget" width="90" align="right">
                  <template #default="{ row }">¥{{ row.budget }}万</template>
                </el-table-column>
                <el-table-column label="已发生" prop="actual" width="90" align="right">
                  <template #default="{ row }">¥{{ row.actual }}万</template>
                </el-table-column>
                <el-table-column label="状态" width="70" align="center">
                  <template #default="{ row }">
                    <el-tag
                      :type="row.percent <= 100 ? 'success' : 'warning'"
                      size="small"
                      effect="flat"
                    >
                      {{ row.percent <= 100 ? '正常' : '超支' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 操作按钮 -->
            <div class="detail-actions">
              <el-button type="primary" size="default" @click="goToOrderDetail" class="action-btn">
                前往订单管理
              </el-button>
              <el-button size="default" @click="exportReport" class="action-btn">
                导出进度报告
              </el-button>
            </div>
          </template>
        </div>
      </el-drawer>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import {
  Search,
  RefreshLeft
} from '@element-plus/icons-vue';
import AppPage from '@/framework/component/AppPage.vue';

const router = useRouter();

// 筛选条件
const filters = ref({
  customerId: null as number | null,
  styleNo: '',
  deliveryDateRange: [] as Date[],
  riskLevel: '' as string
});

// KPI 筛选
const kpiFilter = ref('ALL');

// 详情抽屉
const drawerVisible = ref(false);
const selectedOrder = ref<OrderTrackingDto | null>(null);

// Mock 数据
const overview = ref({
  total: 28,
  highRisk: 5,
  mediumRisk: 3,
  pendingMaterial: 4,
  normal: 16
});

const allOrders = ref<OrderTrackingDto[]>([
  {
    id: 1,
    orderNo: 'BO-2025-0130',
    customer: { id: 1, name: 'ABC Apparel' },
    styleNo: 'ST-8801',
    deliveryDate: '2025-03-15',
    daysUntilDelivery: 5,
    orderQty: 12000,
    orderAmount: '128.50',
    procurementProgress: { total: 3, ready: 2, percent: 67 },
    productionProgress: { totalQty: 12000, doneQty: 9360, percent: 78 },
    shipmentStatus: { status: 'PENDING', shipmentNo: null, shipmentQty: null },
    costExecution: { budget: 82, actual: 58, percent: 71 },
    riskLevel: 'HIGH',
    riskReasons: ['交期临近但生产进度不足', '物料未齐料']
  },
  {
    id: 2,
    orderNo: 'BO-2025-0128',
    customer: { id: 2, name: 'Global Textiles' },
    styleNo: 'ST-8802',
    deliveryDate: '2025-03-20',
    daysUntilDelivery: 10,
    orderQty: 8000,
    orderAmount: '86.00',
    procurementProgress: { total: 2, ready: 2, percent: 100 },
    productionProgress: { totalQty: 8000, doneQty: 4000, percent: 50 },
    shipmentStatus: { status: 'PENDING', shipmentNo: null, shipmentQty: null },
    costExecution: { budget: 54, actual: 52, percent: 96 },
    riskLevel: 'MEDIUM',
    riskReasons: ['生产进度滞后']
  },
  {
    id: 3,
    orderNo: 'BO-2025-0125',
    customer: { id: 3, name: 'Style Co.' },
    styleNo: 'ST-8803',
    deliveryDate: '2025-03-25',
    daysUntilDelivery: 15,
    orderQty: 15000,
    orderAmount: '165.20',
    procurementProgress: { total: 2, ready: 1, percent: 50 },
    productionProgress: { totalQty: 15000, doneQty: 3000, percent: 20 },
    shipmentStatus: { status: 'PENDING', shipmentNo: null, shipmentQty: null },
    costExecution: { budget: 87, actual: 12, percent: 14 },
    riskLevel: 'MEDIUM',
    riskReasons: ['物料未齐料']
  },
  {
    id: 4,
    orderNo: 'BO-2025-0120',
    customer: { id: 1, name: 'ABC Apparel' },
    styleNo: 'ST-8804',
    deliveryDate: '2025-03-10',
    daysUntilDelivery: 0,
    orderQty: 10000,
    orderAmount: '95.00',
    procurementProgress: { total: 3, ready: 3, percent: 100 },
    productionProgress: { totalQty: 10000, doneQty: 10000, percent: 100 },
    shipmentStatus: { status: 'BOOKED', shipmentNo: 'SH-2025-0085', shipmentQty: 10000 },
    costExecution: { budget: 65, actual: 63, percent: 97 },
    riskLevel: 'LOW',
    riskReasons: []
  },
  {
    id: 5,
    orderNo: 'BO-2025-0118',
    customer: { id: 2, name: 'Global Textiles' },
    styleNo: 'ST-8805',
    deliveryDate: '2025-03-08',
    daysUntilDelivery: -2,
    orderQty: 6000,
    orderAmount: '72.00',
    procurementProgress: { total: 2, ready: 2, percent: 100 },
    productionProgress: { totalQty: 6000, doneQty: 2400, percent: 40 },
    shipmentStatus: { status: 'PENDING', shipmentNo: null, shipmentQty: null },
    costExecution: { budget: 48, actual: 35, percent: 73 },
    riskLevel: 'HIGH',
    riskReasons: ['已超期且生产进度严重滞后']
  }
]);

// 采购明细数据
const procurementData = ref([
  { material: '面料 A', requiredQty: 12000, purchasedQty: 12000, status: '齐料' },
  { material: '里料 B', requiredQty: 12000, purchasedQty: 12000, status: '齐料' },
  { material: '辅料 C', requiredQty: 12000, purchasedQty: 8400, status: '采购中' }
]);

// 生产明细数据
const productionData = ref([
  { factory: '某某服装厂', qty: 7000, doneQty: 5600, percent: 80 },
  { factory: '某某成衣厂', qty: 5000, doneQty: 3760, percent: 75 }
]);

// 费用明细数据
const costData = ref([
  { name: '面料', budget: '42', actual: '38', percent: 90 },
  { name: '加工费', budget: '28', actual: '18', percent: 64 },
  { name: '辅料', budget: '6', actual: '2', percent: 33 },
  { name: '物流', budget: '6', actual: '0', percent: 0 }
]);

// 表格数据（带筛选）
const tableData = computed(() => {
  let data = allOrders.value;

  // KPI 筛选
  if (kpiFilter.value === 'HIGH') {
    data = data.filter(o => o.riskLevel === 'HIGH');
  } else if (kpiFilter.value === 'MEDIUM') {
    data = data.filter(o => o.riskLevel === 'MEDIUM');
  } else if (kpiFilter.value === 'PENDING_MATERIAL') {
    data = data.filter(o => o.procurementProgress.percent < 100);
  } else if (kpiFilter.value === 'NORMAL') {
    data = data.filter(o => o.riskLevel === 'LOW');
  }

  // 客户筛选
  if (filters.value.customerId) {
    data = data.filter(o => o.customer.id === filters.value.customerId);
  }

  // 款号筛选
  if (filters.value.styleNo) {
    data = data.filter(o => o.styleNo.includes(filters.value.styleNo));
  }

  return data;
});

// 表格高度
const tableHeight = ref(500);

// 设置 KPI 筛选
function setKpiFilter(filter: string) {
  kpiFilter.value = filter;
}

// 重置筛选
function resetFilters() {
  filters.value = {
    customerId: null,
    styleNo: '',
    deliveryDateRange: [],
    riskLevel: ''
  };
  kpiFilter.value = 'ALL';
}

// 搜索
function handleSearch() {
  console.log('搜索条件:', filters.value);
}

// 行点击
function onRowClick(row: OrderTrackingDto) {
  selectedOrder.value = row;
  drawerVisible.value = true;

  // 更新明细数据（Mock）
  procurementData.value = [
    { material: '面料 A', requiredQty: 12000, purchasedQty: 12000, status: '齐料' },
    { material: '里料 B', requiredQty: 12000, purchasedQty: 12000, status: '齐料' },
    { material: '辅料 C', requiredQty: 12000, purchasedQty: 8400, status: '采购中' }
  ];

  productionData.value = [
    { factory: '某某服装厂', qty: 7000, doneQty: 5600, percent: 80 },
    { factory: '某某成衣厂', qty: 5000, doneQty: 3760, percent: 75 }
  ];

  costData.value = [
    { name: '面料', budget: '42', actual: '38', percent: 90 },
    { name: '加工费', budget: '28', actual: '18', percent: 64 },
    { name: '辅料', budget: '6', actual: '2', percent: 33 },
    { name: '物流', budget: '6', actual: '0', percent: 0 }
  ];
}

// 前往订单详情
function goToOrderDetail() {
  if (selectedOrder.value) {
    router.push(`/bulk/order/${selectedOrder.value.id}`);
  }
}

// 导出报告
function exportReport() {
  console.log('导出进度报告');
}

// 获取生产进度颜色
function getProductionProgressColor(percent: number): string {
  if (percent >= 80) return '#67C23A';
  if (percent >= 50) return '#E6A23C';
  return '#F56C6C';
}

// 获取出运状态标签
function getShipmentStatusLabel(status: string): string {
  const map: Record<string, string> = {
    'PENDING': '待出运',
    'BOOKED': '已订舱',
    'SHIPPED': '已出运'
  };
  return map[status] || status;
}

// 获取风险图标
function getRiskIcon(level: string): string {
  const map: Record<string, string> = {
    'HIGH': '🔴',
    'MEDIUM': '🟡',
    'LOW': '🟢'
  };
  return map[level] || '⚪';
}

// 获取风险预警标题
function getRiskAlertTitle(level: string): string {
  if (level === 'HIGH') return '高风险：交期临近但生产进度不足';
  if (level === 'MEDIUM') return '中风险：生产进度滞后';
  return '';
}

// 响应式调整
function handleResize() {
  const windowHeight = window.innerHeight;
  tableHeight.value = windowHeight - 380;
}

onMounted(() => {
  handleResize();
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
});

// 类型定义
interface OrderTrackingDto {
  id: number;
  orderNo: string;
  customer: { id: number; name: string };
  styleNo: string;
  deliveryDate: string;
  daysUntilDelivery: number;
  orderQty: number;
  orderAmount: string;
  procurementProgress: { total: number; ready: number; percent: number };
  productionProgress: { totalQty: number; doneQty: number; percent: number };
  shipmentStatus: { status: string; shipmentNo: string | null; shipmentQty: number | null };
  costExecution: { budget: number; actual: number; percent: number };
  riskLevel: 'HIGH' | 'MEDIUM' | 'LOW';
  riskReasons: string[];
}
</script>

<style scoped>
@reference "tailwindcss";

.order-tracking-overview {
  @apply h-full flex flex-col overflow-hidden;
  background: #f5f7fa;
}

.tracking-header {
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

.header-actions {
  @apply flex items-center gap-2;
}

/* KPI 卡片 - 扁平化风格 */
.kpi-section {
  @apply grid grid-cols-5 gap-3 px-6 py-4 bg-gray-50;
}

.kpi-card {
  @apply rounded-lg p-4 cursor-pointer transition-all duration-200;
  background: white;
  border: 1px solid #e5e7eb;
}

.kpi-card:hover {
  border-color: #d1d5db;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.kpi-card.active {
  border-color: #3b82f6;
  background: #eff6ff;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.15);
}

.kpi-card.risk-high {
  background: #fef2f2;
  border-color: #fee2e2;
}

.kpi-card.risk-high.active {
  border-color: #ef4444;
  background: #fef2f2;
}

.kpi-card.risk-medium {
  background: #fffbeb;
  border-color: #fef3c7;
}

.kpi-card.risk-medium.active {
  border-color: #f59e0b;
  background: #fffbeb;
}

.kpi-card.warning {
  background: #fff7ed;
  border-color: #ffedd5;
}

.kpi-card.success {
  background: #f0fdf4;
  border-color: #dcfce7;
}

.kpi-value {
  @apply text-2xl font-bold mb-1 text-gray-900;
}

.kpi-card.risk-high .kpi-value {
  color: #ef4444;
}

.kpi-card.risk-medium .kpi-value {
  color: #f59e0b;
}

.kpi-card.warning .kpi-value {
  color: #f97316;
}

.kpi-card.success .kpi-value {
  color: #10b981;
}

.kpi-label {
  @apply text-xs text-gray-600 font-medium;
}

/* 筛选栏 - 扁平化 */
.filter-section {
  @apply px-6 py-3 bg-white border-b border-gray-200;
}

.filter-row {
  @apply flex items-center gap-4 flex-wrap;
}

.filter-item {
  @apply flex items-center gap-2;
}

.filter-label {
  @apply text-xs text-gray-500 whitespace-nowrap font-medium;
}

.filter-actions {
  @apply flex items-center gap-2 ml-auto;
}

:deep(.filter-actions .el-button) {
  @apply text-xs px-3;
}

/* 表格区域 - 扁平化 */
.table-section {
  @apply flex-1 px-6 py-4 overflow-hidden;
}

:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: none;
  border: 1px solid #e5e7eb;
}

:deep(.el-table th.el-table__cell) {
  background: #f9fafb;
  color: #6b7280;
  font-weight: 600;
  font-size: 12px;
  border-bottom: 1px solid #e5e7eb;
}

:deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid #f3f4f6;
  padding: 12px 8px;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: #fafafa;
}

:deep(.el-table__row:hover) {
  cursor: pointer;
  background: #f5f7fa;
}

:deep(.el-table .cell) {
  font-size: 13px;
}

.order-no-link {
  @apply text-blue-600 font-medium hover:underline;
}

.date-warning {
  @apply text-red-600 font-medium;
}

.progress-cell {
  @apply flex items-center gap-2;
}

.progress-text {
  @apply text-xs text-gray-500 whitespace-nowrap font-medium;
  min-width: 50px;
  text-align: right;
}

.risk-icon {
  @apply text-base;
}

/* 详情抽屉 - 扁平化 + padding */
.tracking-drawer {
  padding: 0;
}

:deep(.tracking-drawer .el-drawer__header) {
  @apply mb-0 pb-4 border-b border-gray-200 px-6 py-4;
  background: #f9fafb;
}

:deep(.tracking-drawer .el-drawer__title) {
  @apply text-base font-semibold text-gray-900;
}

:deep(.tracking-drawer .el-drawer__body) {
  padding: 20px;
}

.drawer-content {
  @apply flex flex-col;
}

.detail-section {
  @apply mb-6 pb-6 border-b border-gray-200 last:border-0 last:mb-0 last:pb-0;
}

.detail-header {
  @apply flex items-center justify-between mb-4 gap-4;
}

.section-title {
  @apply text-sm font-semibold text-gray-800;
}

.section-summary {
  @apply text-xs text-gray-500 font-medium;
}

.detail-section-header {
  @apply flex items-center justify-between mb-3;
}

.progress-bar {
  @apply mb-3;
}

.days-left {
  @apply text-xs text-gray-500 ml-1;
}

.order-descriptions {
  @apply mt-3;
}

:deep(.order-descriptions .el-descriptions__label) {
  width: 100px;
  font-weight: 500;
  color: #6b7280;
  font-size: 13px;
}

:deep(.order-descriptions .el-descriptions__content) {
  font-size: 13px;
  color: #374151;
}

:deep(.order-descriptions .el-descriptions-item__content) {
  padding: 8px 12px;
}

.risk-alert {
  @apply text-xs;
}

:deep(.risk-alert .el-alert__title) {
  font-size: 12px;
}

:deep(.risk-alert .el-alert__content) {
  font-size: 12px;
}

.shipment-info {
  @apply mt-3 space-y-2;
}

.info-row {
  @apply flex items-center justify-between py-2 px-3 bg-gray-50 rounded;
}

.info-label {
  @apply text-xs text-gray-500 font-medium;
}

.info-value {
  @apply text-sm text-gray-900 font-medium;
}

.progress-percent {
  @apply text-sm font-semibold;
}

.detail-actions {
  @apply flex items-center gap-3 mt-6 pt-6 border-t border-gray-200;
  position: sticky;
  bottom: 0;
  background: white;
  padding-top: 16px;
}

.action-btn {
  flex: 1;
}

:deep(.el-table th.el-table__cell) {
  background: #f9fafb !important;
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background: #fafafa !important;
}

:deep(.el-progress__text) {
  font-size: 12px !important;
  font-weight: 600 !important;
}

:deep(.el-tag--small) {
  padding: 2px 8px;
  font-size: 12px;
}
</style>
