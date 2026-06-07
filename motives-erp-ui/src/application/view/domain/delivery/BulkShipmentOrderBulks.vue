<template>
  <app-panel title="成衣走货计划">
    <template #title>
      <span>成衣走货计划</span>
      <span v-if="bulks.length" class="ml-2 text-gray-500">({{ bulks.length }} 个)</span>
    </template>
    <template #buttons>
      <el-button v-if="canEdit" :icon="Plus" :loading="isLoading" type="primary" @click="handleAdd">添加走货计划</el-button>
      <el-button :icon="Refresh" :loading="isLoading" @click="loadBulks">刷新</el-button>
    </template>

    <el-table :data="bulks" border empty-text="暂无关联的成衣走货计划" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="走货发票号" prop="invoiceNo" width="140" fixed="left">
        <template #default="{ row }">
          <bulk-shipment-link v-if="row.id" :id="row.id" :no="row.invoiceNo" />
          <span v-else>{{ row.invoiceNo || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentStatus)" align="center" label="确认状态" prop="status" width="90" fixed="left" />
      <el-table-column :formatter="appGridFormatter.yesOrNo('已走货', '待走货')" align="center" label="走货状态" prop="isShipped" width="85" fixed="left" />
      <el-table-column :formatter="appGridFormatter.yesOrNo('已结算', '未结算')" align="center" label="结算状态" prop="isSettled" width="85" fixed="left" />
      <el-table-column :formatter="appGridFormatter.yesOrNo('最后出货', '分批出货')" align="center" label="最后出货" prop="isFinal" width="85" fixed="left" />
      <el-table-column label="成本单号" prop="bulkCostNo" width="130" />
      <el-table-column label="成本状态" width="100" align="center">
        <template #default="{ row }">
          {{ row.bulkCostStatus ? SysDictionary.BulkCostStatus.findLabel(row.bulkCostStatus) : '未做成本' }}
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="客户" prop="customer.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="大货款号" prop="style.bulkStyleNo" width="100" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="款名" prop="style.styleName" width="120" />
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="走货船期" prop="shipDate" width="100" />
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="90" />
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="到仓数量" prop="stockedQuantity" width="90" />
      <el-table-column label="客户订单号" width="120">
        <template #default="{ row }">
          {{ [row.bulkOrder?.po, row.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="大货单号" width="130">
        <template #default="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="出货工厂" prop="outboundFactory.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="接单工厂" prop="takingFactory.shortName" width="100" />
      <el-table-column label="出口单号" width="130">
        <template #default="{ row }">
          <span>{{ row.exportOrder?.no || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" label="付款方式" prop="paymentMethod" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" align="center" label="运输方式" prop="transportType" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" label="价格条款" prop="incoterms" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="totalVolume" width="90" />
      <el-table-column label="加贸手册号" prop="emlHead.emlNo" width="130" />
      <el-table-column label="手册项号" prop="emlItemNo" width="90" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="备注" min-width="100" prop="remark" show-overflow-tooltip />
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="120">
        <template #default="{ row }">
          <el-button :disabled="row.exportOrderId != null" link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button :disabled="row.exportOrderId != null" link type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <add-bulk-shipment-dialog ref="addDialogRef" :bulk-shipment-order-id="orderId" :shipment-order="order" @success="handleAddSuccess" />
    <edit-bulk-shipment-dialog ref="editDialogRef" :bulk-shipment="editingRow" @success="handleEditSuccess" />
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Delete, Plus, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts.ts';
import bulkShipmentOrderApi from '@/application/api/bulkShipmentOrderApi.ts';
import BulkShipmentLink from '@/application/view/support/link/BulkShipmentLink.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import AddBulkShipmentDialog from '@/application/view/domain/delivery/AddBulkShipmentDialog.vue';
import EditBulkShipmentDialog from '@/application/view/domain/shipment/EditBulkShipmentDialog.vue';
import Notifier from '@/framework/util/Notifier.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { BulkShipmentOrderDto } from '@/application/model/dto/BulkShipmentOrderDto.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';

const props = defineProps<{
  orderId: number;
  order?: BulkShipmentOrderDto;
  canEdit?: boolean;
}>();

const emit = defineEmits<{
  updated: [order: BulkShipmentOrderDto];
}>();

const { isLoading, startLoading, finishLoading } = useLoading();
const bulks = ref<BulkShipmentDto[]>([]);
const addDialogRef = useTemplateRef<InstanceType<typeof AddBulkShipmentDialog>>('addDialogRef');
const editDialogRef = useTemplateRef<InstanceType<typeof EditBulkShipmentDialog>>('editDialogRef');
const editingRow = ref<BulkShipmentDto | null>(null);

const canEdit = computed(() => props.canEdit ?? false);

const loadBulks = async () => {
  try {
    startLoading();
    bulks.value = await bulkShipmentOrderApi.listBulkShipments(props.orderId);
  } finally {
    finishLoading();
  }
};

const handleAdd = () => {
  addDialogRef.value?.open();
};

const handleAddSuccess = async (order: BulkShipmentOrderDto) => {
  await loadBulks();
  emit('updated', order);
};

const handleEdit = (row: BulkShipmentDto) => {
  editingRow.value = { ...row };
  editDialogRef.value?.open();
};

const handleEditSuccess = async () => {
  await loadBulks();
  if (props.order) {
    emit('updated', props.order);
  }
};

const handleRemove = async (row: BulkShipmentDto) => {
  if (row.id == null) return;
  try {
    await Notifier.messageConfirm('确认从出货单移除该走货计划？');
    startLoading();
    const saved = await bulkShipmentOrderApi.removeBulkShipment(props.orderId, row.id);
    Notifier.messageSuccess('已移除');
    await loadBulks();
    emit('updated', saved);
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? '移除失败');
  } finally {
    finishLoading();
  }
};

onMounted(loadBulks);
</script>
