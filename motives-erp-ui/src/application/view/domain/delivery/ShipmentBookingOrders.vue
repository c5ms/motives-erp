<template>
  <app-panel title="">
    <template #title>
      <span>关联出运单</span>
      （
      <span>{{ shipmentOrders.length }} 条</span>
      ）
    </template>

    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" size="small" type="primary" @click="showSelector = true">添加出运单</el-button>
      <el-button :icon="Refresh" :loading="loadingOrders" size="small" @click="loadShipmentOrders">刷新</el-button>
    </template>

    <el-table v-if="shipmentOrders.length" :data="shipmentOrders" border empty-text="暂无关联出运单" row-key="id" show-overflow-tooltip size="small" @expand-change="handleExpandChange">
      <el-table-column type="expand">
        <template #default="{ row }">
          <shipment-booking-order-goods v-if="row.id" :order-id="row.id" />
        </template>
      </el-table-column>
      <el-table-column label="出运单号" width="140">
        <template #default="{ row }">
          <router-link :to="{ name: 'ShipmentOrderEdit', params: { id: row.id } }" class="text-blue-600 hover:underline">
            {{ row.no }}
          </router-link>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentOrderStatus)" />
      <el-table-column label="买方" width="150">
        <template #default="{ row }">
          <span v-if="row.buyerType === 'CUSTOMER'">{{ row.buyerCustomerVo?.shortName ?? row.buyerCustomerVo?.name ?? '-' }}</span>
          <span v-else-if="row.buyerType === 'COMPANY'">{{ row.buyerCompanyVo?.shortName ?? row.buyerCompanyVo?.name ?? '-' }}</span>
          <span v-else-if="row.buyerType === 'FACTORY'">{{ row.buyerFactoryVo?.shortName ?? row.buyerFactoryVo?.name ?? '-' }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="收货方" width="150">
        <template #default="{ row }">
          <span v-if="row.consigneeType === 'CUSTOMER'">{{ row.consigneeCustomerVo?.shortName ?? row.consigneeCustomerVo?.name ?? '-' }}</span>
          <span v-else-if="row.consigneeType === 'FACTORY'">{{ row.consigneeFactoryVo?.shortName ?? row.consigneeFactoryVo?.name ?? '-' }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="发票号" prop="invoiceNo" width="140" />
      <el-table-column label="货物类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="80">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemove(row.id)" />
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-8">暂无关联出运单，请点击"添加出运单"按钮</div>

    <el-dialog v-model="showSelector" title="选择出运单" width="900px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="loadingAvailable" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table ref="availableTableRef" :data="availableOrders" border empty-text="暂无可添加的出运单" row-key="id" show-overflow-tooltip @row-click="handleAvailableRowClick" @selection-change="handleSelectionChange">
        <el-table-column align="center" type="selection" width="50" />
        <el-table-column label="出运单号" prop="no" width="140" />
        <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ShipmentOrderStatus)" />
        <el-table-column label="买方" width="150">
          <template #default="{ row }">
            <span v-if="row.buyerType === 'CUSTOMER'">{{ row.buyerCustomerVo?.shortName ?? row.buyerCustomerVo?.name ?? '-' }}</span>
            <span v-else-if="row.buyerType === 'COMPANY'">{{ row.buyerCompanyVo?.shortName ?? row.buyerCompanyVo?.name ?? '-' }}</span>
            <span v-else-if="row.buyerType === 'FACTORY'">{{ row.buyerFactoryVo?.shortName ?? row.buyerFactoryVo?.name ?? '-' }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="收货方" width="150">
          <template #default="{ row }">
            <span v-if="row.consigneeType === 'CUSTOMER'">{{ row.consigneeCustomerVo?.shortName ?? row.consigneeCustomerVo?.name ?? '-' }}</span>
            <span v-else-if="row.consigneeType === 'FACTORY'">{{ row.consigneeFactoryVo?.shortName ?? row.consigneeFactoryVo?.name ?? '-' }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="发票号" prop="invoiceNo" width="140" />
        <el-table-column label="货物类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ selectedOrderIds.length }} 个</span>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="selectedOrderIds.length === 0" :loading="addingOrders" type="primary" @click="handleConfirmAdd">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Delete, Plus, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import SysDictionary from '@/application/dictionary/SysDictionary';
import shipmentBookingApi from '@/application/api/shipmentBookingApi';
import Notifier from '@/framework/util/Notifier';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import ShipmentBookingOrderGoods from './ShipmentBookingOrderGoods.vue';

const props = defineProps<{
  booking: ShipmentBookingDto;
  canEdit: boolean;
}>();

const emits = defineEmits<{ (e: 'changed'): void }>();

const bookingId = computed(() => props.booking?.id ?? 0);
const shipmentOrders = ref<ShipmentOrderDto[]>([]);

const showSelector = ref(false);
const availableOrders = ref<ShipmentOrderDto[]>([]);
const availableTableRef = ref<any>(null);
const selectedOrderIds = ref<number[]>([]);
const loadingAvailable = ref(false);
const addingOrders = ref(false);
const loadingOrders = ref(false);

const loadShipmentOrders = async () => {
  if (!bookingId.value) return;
  try {
    loadingOrders.value = true;
    shipmentOrders.value = await shipmentBookingApi.getShipmentOrders(bookingId.value);
  } finally {
    loadingOrders.value = false;
  }
};

const loadAvailable = async () => {
  if (!bookingId.value) return;
  try {
    loadingAvailable.value = true;
    availableOrders.value = await shipmentBookingApi.listAvailableShipmentOrders(bookingId.value);
  } finally {
    loadingAvailable.value = false;
  }
};

const handleSelectionChange = (selection: ShipmentOrderDto[]) => {
  selectedOrderIds.value = selection.map(r => r.id!);
};

const handleAvailableRowClick = (row: ShipmentOrderDto) => {
  availableTableRef.value?.toggleRowSelection?.(row);
};

const handleConfirmAdd = async () => {
  if (selectedOrderIds.value.length === 0 || !bookingId.value) return;
  try {
    addingOrders.value = true;
    await shipmentBookingApi.linkShipmentOrders(bookingId.value, selectedOrderIds.value);
    Notifier.messageSuccess('已添加出运单');
    showSelector.value = false;
    selectedOrderIds.value = [];
    emits('changed');
  } finally {
    addingOrders.value = false;
  }
};

const handleRemove = async (orderId: number) => {
  await Notifier.messageConfirm('确认移除该出运单吗？');
  await shipmentBookingApi.unlinkShipmentOrders(bookingId.value, [orderId]);
  Notifier.messageSuccess('已移除出运单');
  emits('changed');
};

const handleExpandChange = (row: ShipmentOrderDto, expandedRows: ShipmentOrderDto[]) => {
};

watch(showSelector, val => {
  if (val) loadAvailable();
});

watch(
  () => props.booking?.version,
  () => {
    loadShipmentOrders();
  },
  { immediate: true },
);
</script>
