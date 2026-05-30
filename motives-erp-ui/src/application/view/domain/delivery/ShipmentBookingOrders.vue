<template>
  <app-panel title="关联出运单">
    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" size="small" type="primary" @click="showSelector = true">添加出运单</el-button>
    </template>

 
    <el-table :data="shipmentOrders" border empty-text="暂无关联出运单" row-key="id" show-overflow-tooltip size="small" >
      <el-table-column label="出运单号" width="140" prop="no"/>
      <el-table-column label="状态" prop="status" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)" size="small">
            {{ getStatusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="买方" width="180">
        <template #default="{ row }">
          <span v-if="row.buyerType === 'CUSTOMER'">{{ row.buyerCustomerVo?.shortName ?? row.buyerCustomerVo?.name ?? '-' }} (客户)</span>
          <span v-else-if="row.buyerType === 'COMPANY'">{{ row.buyerCompanyVo?.shortName ?? row.buyerCompanyVo?.name ?? '-' }} (公司)</span>
          <span v-else-if="row.buyerType === 'FACTORY'">{{ row.buyerFactoryVo?.shortName ?? row.buyerFactoryVo?.name ?? '-' }} (工厂)</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="收货方" width="180">
        <template #default="{ row }">
          <span v-if="row.consigneeType === 'CUSTOMER'">{{ row.consigneeCustomerVo?.shortName ?? row.consigneeCustomerVo?.name ?? '-' }} (客户)</span>
          <span v-else-if="row.consigneeType === 'FACTORY'">{{ row.consigneeFactoryVo?.shortName ?? row.consigneeFactoryVo?.name ?? '-' }} (工厂)</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="发票号" prop="invoiceNo" width="160" />
      <el-table-column label="货物类型" prop="goodType" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.DeliveryType" :value="row.goodType" />
        </template>
      </el-table-column>
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="80">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemove(row.id)" />
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showSelector" title="选择出运单" width="900px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="loadingAvailable" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table ref="availableTableRef" :data="availableOrders" border empty-text="暂无可添加的出运单" row-key="id" show-overflow-tooltip @row-click="handleAvailableRowClick" @selection-change="handleSelectionChange">
        <el-table-column align="center" type="selection" width="50" />
        <el-table-column label="出运单号" prop="no" width="140" />
        <el-table-column label="状态" prop="status" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="买方" width="180">
          <template #default="{ row }">
            <span v-if="row.buyerType === 'CUSTOMER'">{{ row.buyerCustomerVo?.shortName ?? row.buyerCustomerVo?.name ?? '-' }} (客户)</span>
            <span v-else-if="row.buyerType === 'COMPANY'">{{ row.buyerCompanyVo?.shortName ?? row.buyerCompanyVo?.name ?? '-' }} (公司)</span>
            <span v-else-if="row.buyerType === 'FACTORY'">{{ row.buyerFactoryVo?.shortName ?? row.buyerFactoryVo?.name ?? '-' }} (工厂)</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="收货方" width="180">
          <template #default="{ row }">
            <span v-if="row.consigneeType === 'CUSTOMER'">{{ row.consigneeCustomerVo?.shortName ?? row.consigneeCustomerVo?.name ?? '-' }} (客户)</span>
            <span v-else-if="row.consigneeType === 'FACTORY'">{{ row.consigneeFactoryVo?.shortName ?? row.consigneeFactoryVo?.name ?? '-' }} (工厂)</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="发票号" prop="invoiceNo" width="160" />
        <el-table-column label="货物类型" prop="goodType" width="90" align="center">
          <template #default="{ row }">
            <app-dict-render :dictionary="SysDictionary.DeliveryType" :value="row.goodType" />
          </template>
        </el-table-column>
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
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import shipmentBookingApi from '@/application/api/shipmentBookingApi';
import notifier from '@/framework/util/Notifier';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';

const props = defineProps<{
  booking: ShipmentBookingDto | null;
  canEdit: boolean;
}>();

const emits = defineEmits<{ (e: 'changed'): void }>();

const shipmentOrders = ref<ShipmentOrderDto[]>([]);
const showSelector = ref(false);
const availableOrders = ref<ShipmentOrderDto[]>([]);
const availableTableRef = ref<any>(null);
const selectedOrderIds = ref<number[]>([]);
const loadingAvailable = ref(false);
const addingOrders = ref(false);

const loadShipmentOrders = async () => {
  if (!props.booking?.id) return;
  shipmentOrders.value = await shipmentBookingApi.listShipmentOrders(props.booking.id);
};

const loadAvailable = async () => {
  if (!props.booking?.id) return;
  try {
    loadingAvailable.value = true;
    availableOrders.value = await shipmentBookingApi.listAvailableShipmentOrders(props.booking.id);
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
  if (selectedOrderIds.value.length === 0 || !props.booking?.id) return;
  try {
    addingOrders.value = true;
    await shipmentBookingApi.linkShipmentOrders(props.booking.id, selectedOrderIds.value);
    notifier.messageSuccess('已添加出运单');
    showSelector.value = false;
    selectedOrderIds.value = [];
    emits('changed');
  } finally {
    addingOrders.value = false;
  }
};

const handleRemove = async (orderId: number) => {
  if (!props.booking?.id) return;
  await notifier.messageConfirm('确认移除该出运单吗？');
  await shipmentBookingApi.unlinkShipmentOrders(props.booking.id, [orderId]);
  notifier.messageSuccess('已移除出运单');
  emits('changed');
};

watch(
  () => props.booking?.version,
  ()=> loadShipmentOrders(),
  { immediate: true }
);

watch(showSelector, val => {
  if (val) loadAvailable();
});

const getStatusTagType = (status: string) => {
  const statusMap: Record<string, string> = {
    DRAFT: 'warning',
    EFFECTIVE: 'primary',
    COMPLETED: 'success',
  };
  return statusMap[status] || 'info';
};

const getStatusLabel = (status: string) => {
  const statusMap: Record<string, string> = {
    DRAFT: '草稿',
    EFFECTIVE: '生效',
    COMPLETED: '已完成',
  };
  return statusMap[status] || status;
};

defineExpose({ loadShipmentOrders });
</script>
