<template>
  <app-panel :icon="List" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>订舱委托申请</span>
      （
      <span>{{ requests.length }} 个</span>
      ）
    </template>
    <template #buttons>
      <el-button :disabled="!LogisticsAcceptanceService.canAddRequests(booking)" :icon="Plus" type="primary" @click="showSelector = true">添加委托</el-button>
      <el-button :icon="Refresh" @click="loadRequests()">刷新</el-button>
    </template>

    <el-table :data="requests" border empty-text="暂无关联委托" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="出运委托号" prop="no" width="130" />
      <el-table-column label="客户" prop="customerVo.shortName" width="95" />
      <el-table-column label="卖方" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.seller?.shortName }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" align="center" label="货物类型" prop="deliveryType" width="85" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.CustomsType)" align="center" label="报关模式" prop="customsType" width="75" />
      <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Port)" label="启运港" prop="portOfLoading" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Port)" label="目的港" prop="portOfDestination" width="90" />
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="船期" prop="shipDate" width="105" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="发票号" min-width="140" prop="invoiceNo" />
      <el-table-column align="right" label="总毛重" prop="totalGrossWeight" width="85" />
      <el-table-column align="right" label="总净重" prop="totalNetWeight" width="85" />
      <el-table-column align="right" label="总体积" prop="totalVolume" width="80" />
      <el-table-column align="right" label="总价值" prop="totalValue" width="95" :formatter="appGridFormatter.number(2)" />
      <el-table-column align="right" label="总纸箱" prop="totalCarton" width="75" />
      <el-table-column label="运输方式" prop="transportType" width="90" :formatter="appGridFormatter.dict(SysDictionary.TransportType)" />
      <el-table-column label="集装箱规格" prop="containerType" show-overflow-tooltip width="95" />
      <el-table-column align="right" label="总集装箱" prop="containerQuantity" width="65" />
      <el-table-column label="装箱方式" prop="packingDescription" show-overflow-tooltip width="90" />
      <el-table-column align="right" label="装箱顺序" prop="packingSequence" width="85" />
      <el-table-column align="center" label="订舱箱型" width="85">
        <template #default="{ row }">{{ row.containerMode === 'LCL' ? '拼箱' : row.containerMode === 'FCL' ? '整箱' : (row.containerMode ?? '') }}</template>
      </el-table-column>
      <el-table-column label="预排箱号" prop="prePackingNo" show-overflow-tooltip width="95" />
      <el-table-column label="实际箱号" min-width="100" width="110">
        <template #default="{ row }">
          <template v-if="editingPackingRowId === row.id">
            <el-input v-model="editingPackingValue" clearable maxlength="100" size="small" />
          </template>
          <template v-else>
            <span>{{ row.actualPackingNo || '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="90" prop="remark" show-overflow-tooltip />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.ShipmentOrderStatus)" align="center" label="状态" prop="status" width="85" />
      <el-table-column align="center" fixed="right" label="操作" width="220">
        <template #default="{ row }">
          <template v-if="editingPackingRowId === row.id">
            <el-button-group>
              <el-button :icon="Check" :loading="savingActualPackingId === row.id" size="small" type="success" @click="handleSaveActualPacking(row)">保存</el-button>
              <el-button :icon="Back" size="small" @click="handleCancelActualPacking(row)">取消</el-button>
            </el-button-group>
          </template>
          <template v-else>
            <el-button :icon="Printer" size="small" @click="handlePrint(row)">打印</el-button>
            <el-button :icon="Edit" size="small" @click="handleEditActualPacking(row)">编辑</el-button>
            <el-button v-if="LogisticsAcceptanceService.canAddRequests(booking)" :icon="Delete" size="small" type="danger" @click="handleRemove(row)">移除</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <ShipmentOrderPrintContent ref="printContentRef" :request="printRequest" />

    <el-dialog v-model="showSelector" title="选择出运委托" width="1000px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="availableGrid.isLoading" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table :data="availableGrid.rows" border empty-text="暂无可添加的委托" row-key="id" show-overflow-tooltip @selection-change="(sel: ShipmentOrderDto[]) => availableGrid.select(sel)">
        <el-table-column align="center" type="selection" width="55" />
        <el-table-column label="出运委托号" prop="no" width="130" />
        <el-table-column label="客户" prop="customerVo.shortName" width="95" />
        <el-table-column label="卖方" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">{{ row.seller?.shortName }}</template>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" align="center" label="货物类型" prop="deliveryType" width="85" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.CustomsType)" align="center" label="报关模式" prop="customsType" width="75" />
        <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Port)" label="启运港" prop="portOfLoading" width="90" />
        <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Port)" label="目的港" prop="portOfDestination" width="90" />
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="船期" prop="shipDate" width="105" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="发票号" min-width="140" prop="invoiceNo" />
        <el-table-column align="right" label="总毛重" prop="totalGrossWeight" width="85" />
        <el-table-column align="right" label="总净重" prop="totalNetWeight" width="85" />
        <el-table-column align="right" label="总体积" prop="totalVolume" width="80" />
        <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总价值" prop="totalValue" width="95" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.ShipmentOrderStatus)" align="center" label="状态" prop="status" width="85" />
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ availableGrid.selection.length }} 个</span>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="availableGrid.selection.length === 0" type="primary" @click="handleConfirmAdd">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Back, Check, Delete, Edit, List, Plus, Printer, Refresh } from '@element-plus/icons-vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { LogisticsAcceptanceDto } from '@/application/model/dto/LogisticsAcceptanceDto';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import logisticsAcceptanceApi from '@/application/api/logisticsAcceptanceApi.ts';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import LogisticsAcceptanceService from '@/application/service/LogisticsAcceptanceService.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import ShipmentOrderPrintContent from '@/application/view/domain/delivery/ShipmentOrderPrintContent.vue';

const props = defineProps<{
  booking: LogisticsAcceptanceDto;
}>();

const emits = defineEmits<{ (e: 'requests-changed'): void }>();

const loading = useLoading();
const showSelector = ref(false);
const availableGrid = useDataGrid<ShipmentOrderDto>();
const requests = ref<ShipmentOrderDto[]>([]);

const printContentRef = ref<InstanceType<typeof ShipmentOrderPrintContent> | null>(null);
const printRequest = ref<ShipmentOrderDto | undefined>(undefined);

const handlePrint = async (row: ShipmentOrderDto) => {
  printRequest.value = row;
  await new Promise(resolve => setTimeout(resolve, 100));
  printContentRef.value?.handlePrint();
};

// 实际箱号行内编辑状态
const editingPackingRowId = ref<number | null>(null);
const editingPackingValue = ref<string>('');
const savingActualPackingId = ref<number | null>(null);

const loadRequests = async () => {
  if (!props.booking?.id) return;
  try {
    loading.startLoading();
    requests.value = await logisticsAcceptanceApi.listBoundShipmentOrders(props.booking.id);
  } finally {
    loading.finishLoading();
  }
};

const loadAvailable = async () => {
  if (!props.booking?.id) return;
  try {
    availableGrid.startLoading();
    const rows = await logisticsAcceptanceApi.listAvailableShipmentOrders(props.booking.id);
    availableGrid.updateRows(rows);
  } finally {
    availableGrid.finishLoading();
  }
};

const handleConfirmAdd = async () => {
  const selected = availableGrid.selection;
  if (selected.length === 0) {
    Notifier.messageWarning('请选择要添加的委托');
    return;
  }
  try {
    await logisticsAcceptanceApi.addShipmentOrders(
      props.booking.id!,
      selected.map(r => r.id!),
    );
    Notifier.messageSuccess('已添加');
    showSelector.value = false;
    await loadRequests();
    emits('requests-changed');
  } catch (e) {}
};

const handleRemove = async (row: ShipmentOrderDto) => {
  await Notifier.messageConfirm('确定要移除该委托吗？');
  await logisticsAcceptanceApi.removeShipmentOrders(props.booking.id!, [row.id!]);
  Notifier.messageSuccess('已移除');
  await loadRequests();
  emits('requests-changed');
};

const handleEditActualPacking = (row: ShipmentOrderDto) => {
  if (row.id == null) return;
  editingPackingRowId.value = row.id;
  editingPackingValue.value = (row.actualPackingNo ?? '').trim();
};

const handleCancelActualPacking = (row: ShipmentOrderDto) => {
  // 取消时只退出编辑态，不调用后端，行数据保持为最后一次已保存的值
  editingPackingRowId.value = null;
  editingPackingValue.value = '';
};

const handleSaveActualPacking = async (row: ShipmentOrderDto) => {
  if (row.id == null) return;
  const original = (row.actualPackingNo ?? '').trim();
  const next = editingPackingValue.value.trim();

  // 避免无变化也发请求
  if (original === next) {
    editingPackingRowId.value = null;
    editingPackingValue.value = '';
    return;
  }

  try {
    savingActualPackingId.value = row.id;
    const updated = await shipmentOrderApi.updateActualPackingNo(row.id, next || undefined);

    const idx = requests.value.findIndex(r => r.id === row.id);
    if (idx >= 0) {
      requests.value[idx] = { ...requests.value[idx], ...updated };
    }

    editingPackingRowId.value = null;
    editingPackingValue.value = '';
    Notifier.messageSuccess('已保存');
    emits('requests-changed');
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    savingActualPackingId.value = null;
  }
};

watch(
  () => props.booking?.version,
  () => {
    loadRequests();
  },
  { immediate: true },
);

watch(showSelector, val => {
  if (val) loadAvailable();
  else availableGrid.clear();
});
</script>
