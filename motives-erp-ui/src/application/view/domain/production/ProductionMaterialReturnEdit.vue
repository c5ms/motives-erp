<template>
  <app-page :is-loading="orderDetail.isLoading" :is-ready="orderDetail.isReady" use-scrollbar>
    <hero-header :title="orderDetail.data?.no ?? '核料单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ orderDetail.data?.factory?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>走货 {{ orderDetail.data?.shipmentCount ?? 0 }}</span>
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
        <el-descriptions v-if="orderDetail.isReady" :column="2" border size="small">
          <el-descriptions-item label="核料单号">{{ orderDetail.data?.no }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <app-dict-render :dictionary="SysDictionary.ProductionMaterialReturnStatus" :value="orderDetail.data?.status" />
          </el-descriptions-item>
          <el-descriptions-item label="加工厂">{{ orderDetail.data?.factory?.shortName ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="已选走货">{{ orderDetail.data?.shipmentCount ?? 0 }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel v-if="orderDetail.isReady" :icon="List" title="已选走货">
        <template #buttons>
          <el-button v-if="permissions.canEdit()" :icon="Plus" :loading="orderDetail.isWriting" type="primary" size="small" @click="showAddShipment = true">添加走货</el-button>
        </template>
        <el-table :data="linkedShipments" border size="small" empty-text="暂未添加走货">
          <el-table-column label="订单号" width="130" v-slot="{ row }">
            <span class="font-medium">{{ row.bulkOrderNo || '–' }}</span>
          </el-table-column>
          <el-table-column label="款号" width="100" prop="styleStyleNo" />
          <el-table-column label="客户" width="100" prop="customerShortName" />
          <el-table-column label="走货日期" width="110" prop="shipDate" />
          <el-table-column label="数量" width="90" align="right" v-slot="{ row }">
            <span>{{ utils.formatter.number(row.shipQuantity || 0) }}</span>
          </el-table-column>
          <el-table-column v-if="permissions.canEdit()" label="操作" width="70" align="center" v-slot="{ row }">
            <el-button type="danger" :icon="Delete" link @click="handleRemoveShipment(row.id)">移除</el-button>
          </el-table-column>
        </el-table>
      </app-panel>

      <app-panel :icon="List" title="核料明细">
        <template #buttons>
          <el-button v-if="orderDetail.isReady && permissions.canEdit()" :loading="orderDetail.isWriting" type="success" size="small" @click="handleGenerateLines">生成核料明细</el-button>
          <el-button v-if="orderDetail.isReady && permissions.canEdit()" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleSaveItems">保存明细</el-button>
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

    <el-dialog v-model="showAddShipment" append-to-body width="80%" title="添加走货" @open="onAddShipmentOpen">
      <div class="flex items-center gap-2 mb-3">
        <el-input v-model="filter.no" clearable placeholder="订单号" style="width: 160px" />
        <el-input v-model="filter.styleNo" clearable placeholder="款号" style="width: 140px" />
        <span class="text-xs text-gray-400 ml-2">共 {{ filteredShipments.length }} 条</span>
      </div>
      <el-table :data="filteredShipments" border height="400" highlight-current-row row-key="id" @row-click="toggleShipSelection" @selection-change="onShipSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column label="订单号" width="130" v-slot="{ row }">
          <span class="font-medium">{{ row.bulkOrderNo || '–' }}</span>
        </el-table-column>
        <el-table-column label="款号" width="100" prop="styleStyleNo" />
        <el-table-column label="客户" width="100" prop="customerShortName" />
        <el-table-column label="走货日期" width="110" prop="shipDate" />
        <el-table-column label="数量" width="90" align="right" v-slot="{ row }">
          <span>{{ utils.formatter.number(row.shipQuantity || 0) }}</span>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="showAddShipment = false">取消</el-button>
        <el-button type="primary" :disabled="selectedShipments.length === 0" @click="confirmAddShipments">确定 ({{ selectedShipments.length }})</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, onMounted, reactive, ref} from 'vue';
import {Check, Close, DataLine, Delete, List, Plus} from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import type {ProductionMaterialReturnDto} from '@/application/model/dto/ProductionMaterialReturnDto';
import type {MaterialConsumptionDto} from '@/application/model/dto/MaterialConsumptionDto';
import productionMaterialReturnApi from '@/application/api/productionMaterialReturnApi.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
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
const linkedShipments = ref<any[]>([]);
const showAddShipment = ref(false);
const availableShipments = ref<any[]>([]);
const selectedShipments = ref<any[]>([]);
const filter = reactive({ no: '', styleNo: '' });

const filteredShipments = computed(() => {
  let list = availableShipments.value;
  if (filter.no) {
    const kw = filter.no.toLowerCase();
    list = list.filter((s: any) => s.bulkOrderNo?.toLowerCase().includes(kw));
  }
  if (filter.styleNo) {
    const kw = filter.styleNo.toLowerCase();
    list = list.filter((s: any) => s.styleStyleNo?.toLowerCase().includes(kw));
  }
  return list;
});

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

const calcRemainingDiff = (row: MaterialConsumptionDto): number | null => {
  if (row.actualRemainQty == null || row.expectedRemainQty == null) return null;
  const rate = row.material?.conversionRate || 1;
  return row.actualRemainQty - row.expectedRemainQty / rate;
};

const calcDeviationRate = (row: MaterialConsumptionDto): number | null => {
  if (row.actualConsumeQty == null || row.expectedConsumeQty == null || row.expectedConsumeQty === 0) return null;
  const rate = row.material?.conversionRate || 1;
  const expectedInPurchase = row.expectedConsumeQty / rate;
  if (expectedInPurchase === 0) return null;
  return ((row.actualConsumeQty - expectedInPurchase) / expectedInPurchase) * 100;
};

const formatConsumption = (row: MaterialConsumptionDto): string => {
  if (row.productionConsumption == null) return '—';
  const rate = row.material?.conversionRate || 1;
  const val = row.productionConsumption / rate;
  const unit = BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit || '') || row.material?.purchaseUnit || '';
  return `${utils.formatter.number(val, { digits: 4 })} ${unit}`;
};

const formatRemainingDiff = (row: MaterialConsumptionDto): string => {
  const diff = calcRemainingDiff(row);
  if (diff == null) return '—';
  const unit = BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit || '') || row.material?.purchaseUnit || '';
  const abs = utils.formatter.number(Math.abs(diff), { digits: 2 });
  return diff >= 0 ? `+${abs} ${unit}` : `-${abs} ${unit}`;
};

const formatDeviationRate = (row: MaterialConsumptionDto): string => {
  const rate = calcDeviationRate(row);
  if (rate == null) return '—';
  const sign = rate >= 0 ? '+' : '';
  return `${sign}${utils.formatter.number(rate, { digits: 1 })}%`;
};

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

    const [lineList, ships] = await Promise.all([
      productionMaterialReturnApi.getLines(props.id),
      productionMaterialReturnApi.getLinkedShipments(props.id),
    ]);

    lines.value = lineList;
    linkedShipments.value = ships;
  } finally {
    orderDetail.finishLoading();
  }
};

const onAddShipmentOpen = async () => {
  if (!orderDetail.data?.factoryId) return;
  filter.no = '';
  filter.styleNo = '';
  const list = await productionMaterialReturnApi.listAvailableShipments(orderDetail.data.factoryId);
  availableShipments.value = list ?? [];
  selectedShipments.value = [];
};

const onShipSelectionChange = (selection: any[]) => {
  selectedShipments.value = selection;
};

const toggleShipSelection = (row: any) => {
  const idx = selectedShipments.value.findIndex((s: any) => s.id === row.id);
  if (idx >= 0) {
    selectedShipments.value.splice(idx, 1);
  } else {
    selectedShipments.value.push(row);
  }
};

const confirmAddShipments = () => {
  const ids = selectedShipments.value.map((s: any) => s.id);
  showAddShipment.value = false;
  if (ids.length) {
    handleAddShipments(ids);
  }
};

const handleAddShipments = async (shipmentIds: number[]) => {
  if (!shipmentIds.length) return;
  try {
    orderDetail.startWriting();
    await productionMaterialReturnApi.addShipments(props.id, shipmentIds);

    const [updated, ships] = await Promise.all([
      productionMaterialReturnApi.getById(props.id),
      productionMaterialReturnApi.getLinkedShipments(props.id),
    ]);
    orderDetail.load(updated);
    linkedShipments.value = ships;

    Notifier.messageSuccess('走货已添加');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleRemoveShipment = async (shipmentId: number) => {
  await Notifier.messageConfirm('确认移除该走货吗？');
  try {
    orderDetail.startWriting();
    await productionMaterialReturnApi.removeShipment(props.id, shipmentId);

    const [updated, ships] = await Promise.all([
      productionMaterialReturnApi.getById(props.id),
      productionMaterialReturnApi.getLinkedShipments(props.id),
    ]);
    orderDetail.load(updated);
    linkedShipments.value = ships;
    lines.value = [];

    Notifier.messageSuccess('走货已移除');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleGenerateLines = async () => {
  await Notifier.messageConfirm('确认生成核料明细吗？生成后将基于当前已选走货计算理论消耗。');
  try {
    orderDetail.startWriting();
    const lineList = await productionMaterialReturnApi.generateLines(props.id);
    lines.value = lineList;

    const updated = await productionMaterialReturnApi.getById(props.id);
    orderDetail.load(updated);

    Notifier.messageSuccess('核料明细已生成');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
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
  await Notifier.messageConfirm('确认删除该核料单吗？');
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
