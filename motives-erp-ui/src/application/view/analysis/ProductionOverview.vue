<template>
  <app-page :is-loading="isLoading">
    <el-table :data="styles" size="small" stripe border row-key="id" @expand-change="handleStyleExpand"  show-overflow-tooltip>
      <el-table-column type="expand" width="50">
        <template #default="{ row }">
          <div class="expand-wrapper" v-if="row._orders?.length">
            <el-table :data="row._orders" size="small" stripe border row-key="id"  show-overflow-tooltip @expand-change="(order: OrderWithSchedules, expandedRows: OrderWithSchedules[]) => handleOrderExpand(order, expandedRows)">
              <el-table-column type="expand" width="50">
                <template #default="{ row: order }">
                  <div class="expand-wrapper" v-if="order._schedules?.length">
                    <el-table :data="order._schedules" size="small"  show-overflow-tooltip stripe border row-key="id" @expand-change="(schedule: ScheduleWithMaterials, expandedRows: ScheduleWithMaterials[]) => handleScheduleExpand(schedule, expandedRows)">
                      <el-table-column type="expand" width="50">
                        <template #default="{ row: schedule }">
                          <div class="expand-wrapper" v-if="schedule._materials?.length">
                            <el-table :data="schedule._materials" size="small" stripe border row-key="id" max-height="300" show-overflow-tooltip>
                              <el-table-column label="开票品名" prop="material.invoiceName" min-width="120"/>
                              <el-table-column label="供应商品号" prop="material.supplierArticle" width="120"/>
                              <el-table-column label="客户品号" prop="material.customerArticle" width="120"/>
                              <el-table-column label="规格" prop="material.specification" min-width="150"/>
                              <el-table-column label="成分" prop="material.composition" min-width="120"/>
                              <el-table-column label="颜色" prop="material.color" width="80"/>
                              <el-table-column label="采购单位" prop="material.purchaseUnit" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)"/>
                              <el-table-column label="使用单位" prop="material.baseUnit" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)"/>
                              <el-table-column label="转换比率" prop="material.conversionRate" width="90" align="right" :formatter="appGridFormatter.number(4)"/>
                              <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
                              <el-table-column label="用途" prop="bulkMaterial.purpose" width="80"/>
                              <el-table-column label="分类" prop="bulkMaterial.category" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
                              <el-table-column label="采购单耗" prop="bulkMaterial.purchaseConsumption" width="90" align="right" :formatter="appGridFormatter.number(4)"/>
                              <el-table-column label="生产单耗" prop="bulkMaterial.productionConsumption" width="90" align="right" :formatter="appGridFormatter.number(4)"/>
                              <el-table-column label="生产需求量" prop="productionDemandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
                              <el-table-column label="采购需求量" prop="purchaseDemandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
                              <el-table-column label="到料量" prop="receivedQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
                              <el-table-column label="到料情况" width="180">
                                <template #default="{ row: mat }">
                                  <progress-line :total="mat.productionDemandQty || 0" :value="mat.receivedQty || 0" warning-if-overflow/>
                                </template>
                              </el-table-column>
                              <el-table-column label="齐料状态" width="100" align="center" prop="isReady" :formatter="appGridFormatter.onTrue('已齐料', 'success')"/>
                              <el-table-column label="预计消耗" prop="expectedConsumeQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
                              <el-table-column label="预计剩余" prop="expectedRemainQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
                              <el-table-column label="实际消耗" prop="actualConsumeQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
                              <el-table-column label="实际剩余" prop="actualRemainQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
                              <el-table-column label="业务备注" prop="businessRemark" min-width="150"/>
                              <el-table-column label="工厂备注" prop="factoryRemark" min-width="150"/>
                            </el-table>
                          </div>
                          <div v-else class="expand-empty">暂无物料需求</div>
                        </template>
                      </el-table-column>
                      <el-table-column label="工厂" prop="factory.shortName" width="120"/>
                      <el-table-column label="工厂交期" prop="deliveryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
                      <el-table-column label="排产数量" prop="scheduleQty" width="100" align="right" :formatter="appGridFormatter.number()"/>
                      <el-table-column label="已生产" prop="producedQty" width="100" align="right" :formatter="appGridFormatter.number()"/>
                      <el-table-column label="已发货" prop="deliveredQty" width="100" align="right" :formatter="appGridFormatter.number()"/>
                      <el-table-column label="进度" width="150">
                        <template #default="{ row: sch }">
                          <div class="progress-cell">
                            <el-progress :percentage="getProgress(sch)" :stroke-width="6" :color="getProgressColor(sch)"/>
                            <span class="progress-text">{{ sch.producedQty || 0 }}/{{ sch.scheduleQty || 0 }}</span>
                          </div>
                        </template>
                      </el-table-column>
                      <el-table-column label="加工单价" width="120" align="right">
                        <template #default="{ row: sch }">
                          <span v-if="sch.unitPrice && sch.currency">{{ utils.formatter.money(sch.unitPrice, { currency: sch.currency }) }}</span>
                        </template>
                      </el-table-column>
                      <el-table-column label="加工金额" width="120" align="right">
                        <template #default="{ row: sch }">
                          <span v-if="sch.productionAmount && sch.currency">{{ utils.formatter.money(sch.productionAmount, { currency: sch.currency }) }}</span>
                        </template>
                      </el-table-column>
                      <el-table-column label="额外费用" width="120" align="right">
                        <template #default="{ row: sch }">
                          <span v-if="sch.extraAmount && sch.currency">{{ utils.formatter.money(sch.extraAmount, { currency: sch.currency }) }}</span>
                        </template>
                      </el-table-column>
                      <el-table-column label="合同号" prop="contract.no" width="120"/>
                      <el-table-column label="合同状态" width="100" align="center" prop="contract.status" :formatter="appGridFormatter.dict(SysDictionary.ProductionContractStatus)"/>
                      <el-table-column label="手册编号" prop="emlHead.emlNo" width="120"/>
                      <el-table-column label="排产状态" width="100" align="center" prop="status" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleStatus)"/>
                      <el-table-column label="核料状态" width="100" align="center" prop="stockStatus" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)"/>
                      <el-table-column label="发货状态" width="100" align="center" prop="deliveryStatus" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)"/>
                      <el-table-column label="齐料日" prop="materialReadyDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
                      <el-table-column label="放料日" prop="materialReleaseDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
                      <el-table-column label="开裁日" prop="actualCuttingDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
                      <el-table-column label="投产日" prop="productionStartDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
                      <el-table-column label="第一周产能" prop="firstWeekCapacity" width="100" align="right" :formatter="appGridFormatter.number()"/>
                      <el-table-column label="第二周产能" prop="secondWeekCapacity" width="100" align="right" :formatter="appGridFormatter.number()"/>
                      <el-table-column label="排产明细" min-width="200">
                        <template #default="{ row: sch }">
                          <div v-if="sch.items?.length" class="items-summary">
                                  <span v-for="item in sch.items" :key="item.id" class="item-tag">
                                    {{ item.size }}: {{ item.scheduleQty }}
                                  </span>
                          </div>
                        </template>
                      </el-table-column>
                    </el-table>
                  </div>
                  <div v-else class="expand-empty">暂无排产记录</div>
                </template>
              </el-table-column>
              <el-table-column label="订单号" prop="no" width="150"/>
              <el-table-column label="下单日期" prop="orderDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
              <el-table-column label="PO" width="150">
                <template #default="{ row: order }">
                  <span v-if="order.po">{{ order.po }}{{ order.poItem ? '-' + order.poItem : '' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="单价" width="120" align="right">
                <template #default="{ row: order }">
                  <span v-if="order.unitPrice && order.currency">{{ utils.formatter.money(order.unitPrice, { currency: order.currency }) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="订单数量" prop="totalOrderQuantity" width="100" align="right" :formatter="appGridFormatter.number()"/>
              <el-table-column label="订单金额" width="120" align="right">
                <template #default="{ row: order }">
                  <span v-if="order.totalOrderAmount && order.currency">{{ utils.formatter.money(order.totalOrderAmount, { currency: order.currency }) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="交期" prop="deliveryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
              <el-table-column label="交货地址" prop="deliveryAddress" min-width="200"/>
              <el-table-column label="颜色" prop="color" width="80"/>
              <el-table-column label="尺码" min-width="150">
                <template #default="{ row: order }">
                  <span v-if="order.sizes?.length">{{ order.sizes.join(', ') }}</span>
                </template>
              </el-table-column>
              <el-table-column label="贸易条款" prop="incoterms" width="100"/>
              <el-table-column label="付款方式" prop="paymentMethod" width="100"/>
              <el-table-column label="主面料" prop="mainFabric" width="120"/>
              <el-table-column label="主成分" prop="mainComposition" width="120"/>
              <el-table-column label="接单工厂" prop="takingFactory.shortName" width="120"/>
              <el-table-column label="报价单号" prop="quotation.no" width="120"/>
              <el-table-column label="BOM号" prop="bom.no" width="120"/>
              <el-table-column label="VAS BOM号" prop="vasBom.no" width="120"/>
              <el-table-column label="工艺单号" prop="technic.no" width="120"/>
              <el-table-column label="预算单号" prop="budget.no" width="120"/>
              <el-table-column label="订单状态" width="100" align="center" prop="status" :formatter="appGridFormatter.dict(SysDictionary.BulkOrderStatus)"/>
              <el-table-column label="排产状态" width="100" align="center" prop="scheduleStatus" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)"/>
              <el-table-column label="生产状态" width="100" align="center" prop="productionStatus" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)"/>
              <el-table-column label="发货状态" width="100" align="center" prop="deliveryStatus" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)"/>
              <el-table-column label="已发货" width="80" align="center" prop="isDelivered" :formatter="appGridFormatter.yesOrNo()"/>
              <el-table-column label="排产汇总" min-width="200">
                <template #default="{ row: order }">
                  <div v-if="order.scheduleSummary" class="schedule-summary">
                    <div class="summary-row">
                      <span>总排产: {{ order.scheduleSummary.totalScheduleQty }}</span>
                      <span>已生产: {{ order.scheduleSummary.totalProducedQty }}</span>
                      <span>已发货: {{ order.scheduleSummary.totalDeliveredQty }}</span>
                    </div>
                    <div v-if="order.scheduleSummary.factories?.length" class="factories-row">
                            <span v-for="f in order.scheduleSummary.factories" :key="f.factoryId" class="factory-tag">
                              {{ f.factoryName }}: {{ f.scheduleQty }}
                            </span>
                    </div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="备注" prop="remark" min-width="200"/>
            </el-table>
          </div>
          <div v-else class="expand-empty">暂无订单</div>
        </template>
      </el-table-column>
      <el-table-column label="款号" prop="styleNo" width="120"/>
      <el-table-column label="款名" prop="styleName" min-width="150"/>
      <el-table-column label="客户" prop="customer.shortName" width="150"/>
      <el-table-column label="季节" prop="styleSeason" width="80"/>
      <el-table-column label="年份" prop="styleYear" width="80"/>
      <el-table-column label="单位" prop="garmentUnit" width="80"/>
      <el-table-column label="状态" width="100" align="center" prop="status" :formatter="appGridFormatter.dict(SysDictionary.StyleStatus)"/>
      <el-table-column label="描述" prop="styleDescription" min-width="200"/>
      <el-table-column label="款式图片" width="80" align="center">
        <template #default="{ row }">
          <el-image v-if="row.styleImageFile?.url" :src="row.styleImageFile.url" :preview-src-list="[row.styleImageFile.url]" fit="cover" class="style-image"/>
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" min-width="200"/>
    </el-table>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, reactive } from 'vue';
import AppPage from '@/framework/layout/AppPage.vue';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import styleApi from '@/application/api/styleApi.ts';
import bulkOrderApi from '@/application/api/bulkOrderApi.ts';
import productionScheduleApi from '@/application/api/productionScheduleApi.ts';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { ProductionMaterialRequestDto } from '@/application/model/dto/ProductionMaterialRequestDto.ts';
import { SystemConsts } from '@/application/common/SystemConsts';

interface StyleWithOrders extends StyleDto {
  _orders?: OrderWithSchedules[];
  _ordersLoaded?: boolean;
}

interface OrderWithSchedules extends BulkOrderDto {
  _schedules?: ProductionScheduleDto[];
  _schedulesLoaded?: boolean;
}

interface ScheduleWithMaterials extends ProductionScheduleDto {
  _materials?: ProductionMaterialRequestDto[];
  _materialsLoaded?: boolean;
}

const isLoading = ref(false);
const styles = ref<StyleWithOrders[]>([]);

const kpi = reactive({
  styleCount: 0,
  orderCount: 0,
  scheduleCount: 0,
  totalQty: 0,
  avgProgress: 0,
  delayCount: 0,
  notReadyCount: 0,
});

const loadStyles = async () => {
  isLoading.value = true;
  try {
    const result = await styleApi.query({}, { page: 0, size: 1000 });
    styles.value = (result?.items || []).map(s => ({ ...s, _ordersLoaded: false }));
    kpi.styleCount = styles.value.length;
  } finally {
    isLoading.value = false;
  }
};

const handleStyleExpand = async (row: StyleWithOrders, expandedRows: StyleWithOrders[]) => {
  const isExpanded = expandedRows.some(r => r.id === row.id);
  if (isExpanded && !row._ordersLoaded && row.id) {
    try {
      const result = await bulkOrderApi.query({ styleId: row.id }, { page: 0, size: 1000 });
      row._orders = (result?.items || []).map(o => ({ ...o, _schedulesLoaded: false })) as OrderWithSchedules[];
      row._ordersLoaded = true;
      kpi.orderCount += row._orders?.length || 0;
    } catch (e) {
      console.error('加载订单失败:', e);
    }
  }
};

const handleOrderExpand = async (order: OrderWithSchedules, expandedRows: OrderWithSchedules[]) => {
  const isExpanded = expandedRows.some(r => r.id === order.id);
  if (isExpanded && !order._schedulesLoaded && order.id) {
    try {
      const schedules = await productionScheduleApi.listByBulkOrderId(order.id);
      order._schedules = (schedules || []).map(s => ({ ...s, _materialsLoaded: false }));
      order._schedulesLoaded = true;
      kpi.scheduleCount += order._schedules?.length || 0;
      kpi.totalQty += order._schedules?.reduce((sum, s) => sum + (s.scheduleQty || 0), 0) || 0;
      updateProgressKpi();
    } catch (e) {
      console.error('加载排产失败:', e);
    }
  }
};

const handleScheduleExpand = async (schedule: ScheduleWithMaterials, expandedRows: ScheduleWithMaterials[]) => {
  const isExpanded = expandedRows.some(r => r.id === schedule.id);
  if (isExpanded && !schedule._materialsLoaded && schedule.id) {
    try {
      const materials = await productionScheduleApi.listMaterialRequests(schedule.id);
      schedule._materials = materials || [];
      schedule._materialsLoaded = true;
      kpi.notReadyCount += schedule._materials?.filter(m => !m.isReady).length || 0;
    } catch (e) {
      console.error('加载物料失败:', e);
    }
  }
};

const getProgress = (schedule: ProductionScheduleDto) => {
  const qty = schedule.scheduleQty || 0;
  const done = schedule.producedQty || 0;
  return qty > 0 ? Math.min(Math.round((done / qty) * 100), 100) : 0;
};

const getProgressColor = (schedule: ProductionScheduleDto) => {
  const percent = getProgress(schedule);
  if (percent >= 100) return '#67C23A';
  if (percent >= 80) return '#67C23A';
  if (percent >= 50) return '#E6A23C';
  return '#409EFF';
};

const updateProgressKpi = () => {
  let totalQty = 0;
  let totalDone = 0;
  let delay = 0;
  for (const s of styles.value) {
    for (const o of s._orders || []) {
      for (const sch of o._schedules || []) {
        totalQty += sch.scheduleQty || 0;
        totalDone += sch.producedQty || 0;
        const progress = getProgress(sch);
        const today = new Date().toISOString().split('T')[0];
        if (sch.deliveryDate && sch.deliveryDate < today && progress < 100) {
          delay++;
        }
      }
    }
  }
  kpi.avgProgress = totalQty > 0 ? Math.round((totalDone / totalQty) * 100) : 0;
  kpi.delayCount = delay;
};

onMounted(() => {
  loadStyles();
});
</script>

<style scoped>
@reference "tailwindcss";

.overview-page {
  @apply h-full flex flex-col overflow-hidden;
}

.overview-header {
  @apply shrink-0;
  background: linear-gradient(135deg, #1e293b 0%, #334155 100%);
  color: #e2e8f0;
}

.overview-header-inner {
  @apply flex items-center justify-between px-5 py-4  mx-auto;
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

.kpi-value.warning {
  color: #f97316;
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
  @apply rounded-xl border bg-white shadow-sm p-4 max-w-[1800px] mx-auto;
  border-color: var(--el-border-color-lighter);
}

.card-toolbar {
  @apply flex items-center justify-between mb-4;
}

.card-title {
  @apply text-base font-medium text-gray-800;
}

.expand-wrapper {
  @apply p-4 bg-slate-50;
}

.expand-empty {
  @apply p-4 text-center text-gray-400;
}

.progress-cell {
  @apply flex items-center gap-2;
}

.progress-text {
  @apply text-xs text-gray-500;
}

.style-image {
  @apply w-12 h-12 rounded cursor-pointer;
}

.items-summary {
  @apply flex flex-wrap gap-1;
}

.item-tag {
  @apply px-1 py-0.5 bg-blue-50 text-blue-600 text-xs rounded;
}

.schedule-summary {
  @apply text-xs space-y-1;
}

.summary-row {
  @apply flex gap-2 text-gray-600;
}

.factories-row {
  @apply flex flex-wrap gap-1;
}

.factory-tag {
  @apply px-1 py-0.5 bg-green-50 text-green-600 text-xs rounded;
}
</style>
