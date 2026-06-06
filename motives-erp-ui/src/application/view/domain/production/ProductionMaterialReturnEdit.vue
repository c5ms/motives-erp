<template>
  <app-page :is-loading="orderDetail.isLoading" :is-ready="orderDetail.isReady" use-scrollbar>
    <hero-header :title="orderDetail.data?.no ?? '核料单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ orderDetail.data?.factory?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ orderDetail.data?.customer?.shortName ?? '-' }}</span>
          <span v-if="orderDetail.data?.bulkOrder?.no">·</span>
          <span>{{ orderDetail.data?.bulkOrder?.no ?? '' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ProductionMaterialReturnStatus" :value="orderDetail.data?.status" />
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="permissions.submit()" :icon="Check" :loading="orderDetail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="permissions.revoke()" :icon="Close" :loading="orderDetail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="permissions.delete()" :icon="Delete" :loading="orderDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="DataLine" title="核料单信息" :is-loading="orderDetail.isLoading">
        <el-descriptions v-if="orderDetail.isReady" :column="3" border size="small">
          <el-descriptions-item label="核料单号">{{ orderDetail.data?.no }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <app-dict-render :dictionary="SysDictionary.ProductionMaterialReturnStatus" :value="orderDetail.data?.status" />
          </el-descriptions-item>
          <el-descriptions-item label="订单编号">
            <bulk-order-link v-if="orderDetail.data?.bulkOrder?.no" :no="orderDetail.data.bulkOrder.no" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="加工厂">{{ orderDetail.data?.factory?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ orderDetail.data?.customer?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="款号">{{ bulkOrderData?.style?.styleNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单数量">{{ utils.formatter.number(bulkOrderData?.totalOrderQuantity || 0) }}</el-descriptions-item>
          <el-descriptions-item label="走货日期">{{ shipmentData?.shipDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="本次走货">{{ utils.formatter.number(shipmentData?.shipQuantity || 0) }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel v-if="shipmentData?.items?.length" :icon="List" title="走货明细">
        <el-table :data="shipmentData.items" border size="small">
          <el-table-column label="颜色" width="100" v-slot="{ row }">
            <span>{{ row.color || '-' }}</span>
          </el-table-column>
          <el-table-column label="尺码" width="100" v-slot="{ row }">
            <span>{{ row.size || '-' }}</span>
          </el-table-column>
          <el-table-column label="件数" align="right" width="100" v-slot="{ row }">
            <span>{{ utils.formatter.number(row.shipQuantity) }}</span>
          </el-table-column>
        </el-table>
      </app-panel>

      <app-panel :icon="List" title="核料明细">
        <template #buttons>
          <el-button v-if="permissions.canEdit()" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleSaveItems">保存明细</el-button>
        </template>
        <el-table :data="lines" border empty-text="暂无核料明细" row-key="id" show-overflow-tooltip>
          <el-table-column label="品号" width="100" v-slot="{ row }">
            <span>{{ row.material?.internalArticle || '-' }}</span>
          </el-table-column>
          <el-table-column label="品名" min-width="120" v-slot="{ row }">
            <span>{{ row.material?.invoiceName || '-' }}</span>
          </el-table-column>
          <el-table-column label="规格" width="90" v-slot="{ row }">
            <span>{{ row.material?.specification || '-' }}</span>
          </el-table-column>
          <el-table-column label="颜色" width="80" v-slot="{ row }">
            <span>{{ row.material?.color || '-' }}</span>
          </el-table-column>
          <el-table-column label="用途" width="80" v-slot="{ row }">
            <span>{{ row.purpose || '-' }}</span>
          </el-table-column>
          <el-table-column label="单耗" align="right" width="110" v-slot="{ row }">
            <span>{{ formatConsumption(row) }}</span>
          </el-table-column>
          <el-table-column label="领料数量" align="right" width="140" v-slot="{ row }">
            <span>{{ formatDualUnitQty(row.receivedQty, row.material, true) }}</span>
          </el-table-column>
          <el-table-column label="理论消耗" align="right" width="140" v-slot="{ row }">
            <span class="text-orange-600">{{ formatDualUnitQty(row.expectedConsumeQty, row.material, true) }}</span>
          </el-table-column>
          <el-table-column label="理论余料" align="right" width="140" v-slot="{ row }">
            <span class="text-red-600">{{ formatDualUnitQty(row.expectedRemainQty, row.material, true) }}</span>
          </el-table-column>
          <el-table-column label="实际余料" align="right" width="160">
            <template v-slot="{ row }">
              <div v-if="permissions.canEdit()" class="flex items-center space-x-1">
                <el-input-number v-model="row.actualRemainQty" :min="0" :max="maxActualRemain(row)" :precision="2" :controls="false" size="small" class="flex-1" />
              </div>
              <span v-else>{{ formatDualUnitQty(row.actualRemainQty, row.material, false) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="实际消耗" align="right" width="140" v-slot="{ row }">
            <span>{{ formatDualUnitQty(row.actualConsumeQty, row.material, false) }}</span>
          </el-table-column>
          <el-table-column label="余料差异" align="right" width="130" v-slot="{ row }">
            <span :style="{ color: diffColor(row) }" :class="diffFontClass(row)">{{ formatRemainingDiff(row) }}</span>
          </el-table-column>
          <el-table-column label="偏差率" align="right" width="85" v-slot="{ row }">
            <span>{{ formatDeviationRate(row) }}</span>
          </el-table-column>
          <el-table-column label="业务备注" min-width="120">
            <template v-slot="{ row }">
              <el-input v-if="permissions.canEdit()" v-model="row.businessRemark" type="textarea" :autosize="{ minRows: 1, maxRows: 3 }" size="small" />
              <span v-else>{{ row.businessRemark }}</span>
            </template>
          </el-table-column>
          <el-table-column label="工厂备注" min-width="120">
            <template v-slot="{ row }">
              <el-input v-if="permissions.canEdit()" v-model="row.factoryRemark" type="textarea" :autosize="{ minRows: 1, maxRows: 3 }" size="small" />
              <span v-else>{{ row.factoryRemark }}</span>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref} from 'vue';
import {Check, Close, DataLine, Delete, List} from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import type {ProductionMaterialReturnDto} from '@/application/model/dto/ProductionMaterialReturnDto';
import type {MaterialConsumptionDto} from '@/application/model/dto/MaterialConsumptionDto';
import type {BulkOrderDto} from '@/application/model/dto/BulkOrderDto';
import type {BulkShipmentDto} from '@/application/model/dto/BulkShipmentDto';
import productionMaterialReturnApi from '@/application/api/productionMaterialReturnApi.ts';
import bulkOrderApi from '@/application/api/bulkOrderApi.ts';
import bulkShipmentApi from '@/application/api/bulkShipmentApi.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import Notifier from '@/framework/util/Notifier.ts';
import utils from '@/framework/util/Utils.ts';
import ProductionMaterialReturnService from '@/application/service/ProductionMaterialReturnService.ts';
import {formatDualUnitQty} from '@/application/util/MaterialQtyFormatter.ts';

const props = defineProps<{ id: number }>();
const emits = defineEmits(['deleted', 'saved']);

const orderDetail = useDataDetail<ProductionMaterialReturnDto>();
const lines = ref<MaterialConsumptionDto[]>([]);
const bulkOrderData = ref<BulkOrderDto | null>(null);
const shipmentData = ref<BulkShipmentDto | null>(null);

const permissions = {
  canEdit() {
    return !!orderDetail.data?.id && ProductionMaterialReturnService.canEdit(orderDetail.data);
  },
  submit() {
    return !!orderDetail.data?.id && ProductionMaterialReturnService.canSubmit(orderDetail.data);
  },
  revoke() {
    return !!orderDetail.data?.id && ProductionMaterialReturnService.canRevoke(orderDetail.data);
  },
  delete() {
    return !!orderDetail.data?.id && ProductionMaterialReturnService.canDelete(orderDetail.data);
  },
};

// 公式：余料差异 = 实际余料 - 理论余料（均转为采购单位）
const calcRemainingDiff = (row: MaterialConsumptionDto): number | null => {
  if (row.actualRemainQty == null || row.expectedRemainQty == null) return null;
  const rate = row.material?.conversionRate || 1;
  return row.actualRemainQty - row.expectedRemainQty / rate;
};

// 公式：消耗偏差率 = (实际消耗 - 理论消耗采购单位) / 理论消耗采购单位 × 100
const calcDeviationRate = (row: MaterialConsumptionDto): number | null => {
  if (row.actualConsumeQty == null || row.expectedConsumeQty == null || row.expectedConsumeQty === 0) return null;
  const rate = row.material?.conversionRate || 1;
  const expectedInPurchase = row.expectedConsumeQty / rate;
  if (expectedInPurchase === 0) return null;
  return ((row.actualConsumeQty - expectedInPurchase) / expectedInPurchase) * 100;
};

// 单耗显示：productionConsumption / conversionRate → 采购单位/件
const formatConsumption = (row: MaterialConsumptionDto): string => {
  if (row.productionConsumption == null) return '—';
  const rate = row.material?.conversionRate || 1;
  const val = row.productionConsumption / rate;
  const unit = BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit || '') || row.material?.purchaseUnit || '';
  return `${utils.formatter.number(val, { digits: 4 })} ${unit}`;
};

// 余料差异格式化（带±符号）
const formatRemainingDiff = (row: MaterialConsumptionDto): string => {
  const diff = calcRemainingDiff(row);
  if (diff == null) return '—';
  const unit = BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit || '') || row.material?.purchaseUnit || '';
  const abs = utils.formatter.number(Math.abs(diff), { digits: 2 });
  return diff >= 0 ? `+${abs} ${unit}` : `-${abs} ${unit}`;
};

// 消耗偏差率格式化
const formatDeviationRate = (row: MaterialConsumptionDto): string => {
  const rate = calcDeviationRate(row);
  if (rate == null) return '—';
  const sign = rate >= 0 ? '+' : '';
  return `${sign}${utils.formatter.number(rate, { digits: 1 })}%`;
};

// 差异阈值 = max(理论余料采购单位 × 5%, 0.01)
const diffThreshold = (row: MaterialConsumptionDto): number => {
  const rate = row.material?.conversionRate || 1;
  const expectedRemainInPurchase = (row.expectedRemainQty || 0) / rate;
  return Math.max(expectedRemainInPurchase * 0.05, 0.01);
};

const diffColor = (row: MaterialConsumptionDto): string => {
  const diff = calcRemainingDiff(row);
  if (diff == null) return '';
  const threshold = diffThreshold(row);
  const rate = row.material?.conversionRate || 1;
  const expectedRemainInPurchase = (row.expectedRemainQty || 0) / rate;
  if (Math.abs(diff) <= threshold) return '#22c55e';
  if (diff < -expectedRemainInPurchase * 0.5) return '#ef4444';
  if (diff < -threshold) return '#f59e0b';
  return '#3b82f6';
};

const diffFontClass = (row: MaterialConsumptionDto): string => {
  const diff = calcRemainingDiff(row);
  if (diff == null) return '';
  const threshold = diffThreshold(row);
  if (Math.abs(diff) <= threshold) return '';
  return 'font-semibold';
};

// 实际余料上限 = 到料数量 / 转换比率
const maxActualRemain = (row: MaterialConsumptionDto): number | undefined => {
  if (row.receivedQty == null) return undefined;
  const rate = row.material?.conversionRate || 1;
  return row.receivedQty / rate;
};

const loadOrder = async () => {
  try {
    orderDetail.startLoading();
    const order = await productionMaterialReturnApi.getById(props.id);
    orderDetail.load(order);

    const [lineList, bulkOrder, shipment] = await Promise.all([
      productionMaterialReturnApi.getLines(props.id),
      order.bulkOrderId ? bulkOrderApi.getById(order.bulkOrderId) : null,
      order.shipmentId ? bulkShipmentApi.getById(order.shipmentId) : null,
    ]);

    lines.value = lineList;
    bulkOrderData.value = bulkOrder ?? null;
    shipmentData.value = shipment ?? null;
  } finally {
    orderDetail.finishLoading();
  }
};

const handleSaveItems = async () => {
  if (!lines.value.length) {
    Notifier.messageWarning('暂无核料明细');
    return;
  }
  const payload = lines.value.map(i => ({
    id: i.id,
    actualRemainQty: i.actualRemainQty,
    businessRemark: i.businessRemark,
    factoryRemark: i.factoryRemark,
  }));
  try {
    orderDetail.startWriting();
    const saved = await productionMaterialReturnApi.updateItems(props.id, payload);
    orderDetail.merge(saved);

    const lineList = await productionMaterialReturnApi.getLines(props.id);
    lines.value = lineList;

    Notifier.messageSuccess('明细已保存');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确认提交核料单吗？提交后将按实际余量计算消耗。');
  try {
    orderDetail.startWriting();
    const saved = await productionMaterialReturnApi.submit(props.id);
    orderDetail.merge(saved);
    Notifier.messageSuccess('核料单已提交');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确认撤销该核料单吗？撤销后将恢复为待完成状态。');
  try {
    orderDetail.startWriting();
    const saved = await productionMaterialReturnApi.revoke(props.id);
    orderDetail.merge(saved);
    Notifier.messageSuccess('核料单已撤销');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确认删除该核料单吗？删除后将恢复排产的核料状态。');
  try {
    orderDetail.startWriting();
    await productionMaterialReturnApi.delete(props.id);
    Notifier.messageSuccess('核料单已删除');
    emits('deleted');
  } finally {
    orderDetail.finishWriting();
  }
};

onMounted(loadOrder);
</script>
