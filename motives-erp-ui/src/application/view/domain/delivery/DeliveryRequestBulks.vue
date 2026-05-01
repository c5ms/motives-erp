<template>
  <app-panel :is-loading="loading.isLoading" title="走货计划">
    <template #title>
      <span>走货计划</span>
      <span v-if="bulksList.length" class="ml-2 text-gray-500">（{{ bulksList.length }} 个）</span>
    </template>
    <template #buttons>
      <template v-if="isEditing">
        <el-button :icon="Check" :loading="loading.isLoading" type="success" @click="handleSave">保存</el-button>
        <el-button :icon="Back" :loading="loading.isLoading" type="primary" @click="handleCancelEdit">取消</el-button>
      </template>
      <template v-else>
        <el-button v-if="canEdit" :icon="Edit" :loading="loading.isLoading" type="primary" @click="handleStartEdit">编辑</el-button>
        <el-button v-if="canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="showBulkSelector = true">添加走货计划</el-button>
      </template>
      <el-button :icon="Refresh" :loading="loading.isLoading" @click="loadBulks">刷新</el-button>
    </template>
    <el-table :data="bulksList" border empty-text="暂无走货计划" row-key="id" show-overflow-tooltip>
      <el-table-column label="走货发票号" prop="invoiceNo" width="140" />
      <el-table-column label="往来账户" prop="company.shortName" width="140" show-overflow-tooltip />
      <el-table-column label="品牌" width="120">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.brand" :is-editing="isEditing && canEdit" type="text" />
        </template>
      </el-table-column>
      <el-table-column label="境内货源地" width="140" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.inlandOrigin" :is-editing="isEditing && canEdit" type="text" />
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="客户" prop="customer.shortName" width="100" />
      <el-table-column label="订单" width="130">
        <template #default="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="加贸手册号" prop="emlHead.emlNo" width="130" />
      <el-table-column label="手册项号" prop="emlItemNo" width="90" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="出货工厂" prop="outboundFactory.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="接单工厂" prop="takingFactory.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="走货船期" prop="shipDate" width="100" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" label="付款方式" prop="paymentMethod" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" align="center" label="运输方式" prop="transportType" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" label="价格条款" prop="incoterms" width="90" />
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="85" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="单件毛重" prop="grossWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="单件净重" prop="netWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="挂法" prop="hangingMethod" width="90" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="纸箱箱型" prop="cartonType" width="90" />
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="纸箱数量" prop="cartonQuantity" width="85" />
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总价" prop="totalAmount" width="95" />
      <el-table-column align="right" label="分摊费用" width="95">
        <template #default="{ row }">
          <span v-if="row.shippingCost != null && row.shippingCost > 0">{{ utils.formatter.number(row.shippingCost, {digits: 2}) }}</span>
          <span v-else>--</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="成本价" width="95">
        <template #default="{ row }">{{ row.costUnitPrice != null ? utils.formatter.number(row.costUnitPrice, {digits: 2}) : '--' }}</template>
      </el-table-column>
      <el-table-column align="right" label="成本率" width="80">
        <template #default="{ row }">{{ row.costRate != null ? utils.formatter.number(row.costRate, {digits: 4}) : '--' }}</template>
      </el-table-column>
      <el-table-column align="right" label="报关单价" width="95">
        <template #default="{ row }">{{ row.customsUnitPrice != null ? utils.formatter.number(row.customsUnitPrice, {digits: 2}) : '--' }}</template>
      </el-table-column>
      <el-table-column align="right" label="清关单价" width="95">
        <template #default="{ row }">{{ row.clearanceUnitPrice != null ? utils.formatter.number(row.clearanceUnitPrice, {digits: 2}) : '--' }}</template>
      </el-table-column>
      <el-table-column align="right" label="税率(%)" width="80">
        <template #default="{ row }">
          <el-button v-if="row.customsTaxRate != null && row.customsTaxRate > 0" link type="primary" @click="showTaxRateDetail(row)">
            {{ (row.customsTaxRate * 100).toFixed(2) }}
          </el-button>
          <span v-else>{{ row.customsTaxRate != null ? (row.customsTaxRate * 100).toFixed(2) : '--' }}</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="税金(USD)" width="95">
        <template #default="{ row }">{{ row.customsTaxAmount != null ? utils.formatter.money(row.customsTaxAmount, {currency: 'USD', digits: 2}) : '--' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="包装方式" prop="packing" width="90" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="备注" min-width="100" prop="remark" show-overflow-tooltip />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentStatus)" align="center" label="运输状态" prop="status" width="90" />
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="100">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showBulkSelector" :close-on-click-modal="false" title="选择走货计划" width="960px">
      <p class="mb-3 text-gray-600">
        仅展示与当前委托客户一致、且
        <strong>未提出运委托</strong>
        的走货计划（草稿状态），便于识别与勾选。
      </p>
      <el-button :icon="Refresh" :loading="availableLoading" class="mb-2" @click="loadAvailableBulks">刷新</el-button>
      <el-table ref="bulkShipmentTable" :data="availableBulks" border empty-text="暂无可添加的走货计划" row-key="id" show-overflow-tooltip @row-click="handleRowClick" @selection-change="(rows: BulkShipmentDto[]) => (selectedBulks = rows)">
        <el-table-column align="center" type="selection" width="55" />
        <el-table-column label="走货发票号" prop="invoiceNo" min-width="130" />
        <el-table-column label="往来账户" prop="company.shortName" width="140" show-overflow-tooltip />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="客户" prop="customer.shortName" width="95" />
        <el-table-column label="大货订单" width="130">
          <template #default="{ row }">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="加贸手册号" prop="emlHead.emlNo" width="130" />
        <el-table-column label="手册项号" prop="emlItemNo" width="90" />
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="船期" prop="shipDate" width="100" />
        <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="90" />
        <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="85" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" label="运输方式" prop="transportType" width="90" />
      </el-table>
      <template #footer>
        <div class="flex justify-end gap-2">
          <el-button @click="showBulkSelector = false">取消</el-button>
          <el-button :disabled="selectedBulks.length === 0" type="primary" @click="confirmAddBulks">确定添加 ({{ selectedBulks.length }})</el-button>
        </div>
      </template>
    </el-dialog>

    <tax-rate-detail-dialog ref="taxRateDetailRef"/>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef, watch } from 'vue';
import { Back, Check, Delete, Edit, Plus, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import utils from '@/framework/util/Utils.ts';
import TaxRateDetailDialog from '@/application/view/domain/delivery/TaxRateDetailDialog.vue';
import deliveryRequestApi from '@/application/api/deliveryRequestApi.ts';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import { SystemConsts } from '@/application/common/SystemConsts';
import notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import { get } from '@vueuse/core';
import type { TableInstance } from 'element-plus';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';

const props = defineProps<{
  requestId: number;
  canEdit: boolean;
}>();

const emit = defineEmits<{ (e: 'updated', dto: DeliveryRequestDto): void }>();

const loading = useLoading();
const bulksList = ref<BulkShipmentDto[]>([]);
const deliveryRequest = ref<DeliveryRequestDto | null>(null);
const showBulkSelector = ref(false);
const availableBulks = ref<BulkShipmentDto[]>([]);
const availableLoading = ref(false);
const selectedBulks = ref<BulkShipmentDto[]>([]);
const bulkShipmentTable = useTemplateRef<TableInstance>('bulkShipmentTable');
const taxRateDetailRef = useTemplateRef<InstanceType<typeof TaxRateDetailDialog>>('taxRateDetailRef');

const isEditing = ref(false);
const originalMap = ref<Record<number, { brand: string | null; inlandOrigin: string | null }>>({});

async function loadBulks() {
  if (!props.requestId) return;
  try {
    loading.startLoading();
    bulksList.value = await deliveryRequestApi.listBulks(props.requestId);
    deliveryRequest.value = await deliveryRequestApi.getById(props.requestId);
  } finally {
    loading.finishLoading();
  }
}

function handleStartEdit() {
  const map: Record<number, { brand: string | null; inlandOrigin: string | null }> = {};
  for (const r of bulksList.value) {
    if (r.id != null) map[r.id] = { brand: r.brand ?? null, inlandOrigin: r.inlandOrigin ?? null };
  }
  originalMap.value = map;
  isEditing.value = true;
}

async function handleCancelEdit() {
  for (const r of bulksList.value) {
    if (r.id == null) continue;
    const old = originalMap.value[r.id];
    if (!old) continue;
    r.brand = old.brand ?? undefined;
    r.inlandOrigin = old.inlandOrigin ?? undefined;
  }
  isEditing.value = false;
}

async function handleSave() {
  if (!props.requestId) return;
  try {
    loading.startLoading();
    const saved = await deliveryRequestApi.updateBulkShipments(props.requestId, bulksList.value);
    notifier.messageSuccess('保存成功');
    await loadBulks();
    isEditing.value = false;
    emit('updated', saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    loading.finishLoading();
  }
}

async function loadAvailableBulks() {
  if (!props.requestId) return;
  try {
    availableLoading.value = true;
    availableBulks.value = await deliveryRequestApi.listAvailableBulkShipments(props.requestId);
  } finally {
    availableLoading.value = false;
  }
}

async function handleRemove(row: BulkShipmentDto) {
  const id = row.id;
  if (id == null || !props.requestId) return;
  try {
    await notifier.messageConfirm('确认从本委托移除该走货计划？');
    loading.startLoading();
    const saved = await deliveryRequestApi.removeBulk(props.requestId, id);
    notifier.messageSuccess('已移除');
    await loadBulks();
    emit('updated', saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '移除失败');
  } finally {
    loading.finishLoading();
  }
}

async function confirmAddBulks() {
  const ids = selectedBulks.value.filter(s => s.id != null).map(s => s.id!);
  if (!ids.length || !props.requestId) return;
  try {
    loading.startLoading();
    const saved = await deliveryRequestApi.addBulks(props.requestId, ids);
    showBulkSelector.value = false;
    selectedBulks.value = [];
    notifier.messageSuccess('已添加');
    await loadBulks();
    emit('updated', saved);
  } catch (e) {
  } finally {
    loading.finishLoading();
  }
}

const handleRowClick = (row: BulkShipmentDto) => {
  get(bulkShipmentTable)?.toggleRowSelection(row);
};

const showTaxRateDetail = (row: BulkShipmentDto) => {
  if (!deliveryRequest.value?.portOfDestination || !deliveryRequest.value?.shipDate) {
    notifier.messageWarning('缺少目的港或船期信息，无法查询税率明细');
    return;
  }
  taxRateDetailRef.value?.open(deliveryRequest.value.portOfDestination, deliveryRequest.value.shipDate);
};

watch(
  () => props.requestId,
  id => {
    if (id) loadBulks();
  },
  { immediate: true },
);

watch(showBulkSelector, visible => {
  if (visible) loadAvailableBulks();
});
</script>
