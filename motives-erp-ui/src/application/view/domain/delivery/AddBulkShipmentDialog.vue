<template>
  <el-dialog v-model="visible" title="添加走货计划" width="960px" @close="handleClose">
    <p class="mb-3 text-gray-600">
      仅展示与出货单最终客户一致、走货日期相同、且<strong>未绑定出货单</strong>的已确认走货计划。
    </p>
    <el-button :icon="Refresh" :loading="loading" class="mb-2" @click="loadAvailableBulks">刷新</el-button>
    <el-table ref="bulkShipmentTable" :data="availableBulks" border empty-text="暂无可添加的走货计划" row-key="id" show-overflow-tooltip @row-click="handleRowClick" @selection-change="(rows: BulkShipmentDto[]) => (selectedBulks = rows)">
      <el-table-column align="center" type="selection" width="55" />
      <el-table-column label="走货发票号" prop="invoiceNo" min-width="130" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="往来账户" prop="company.shortName" width="140" show-overflow-tooltip />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="客户" prop="customer.shortName" width="95" />
      <el-table-column label="大货订单" width="130">
        <template #default="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="走货船期" prop="shipDate" width="100" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" label="付款方式" prop="paymentMethod" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" align="center" label="运输方式" prop="transportType" width="90" />
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="85" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentStatus)" align="center" label="状态" prop="status" width="90" />
    </el-table>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :disabled="selectedBulks.length === 0" :loading="submitting" type="primary" @click="handleSubmit">确认添加</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from 'vue';
import { Refresh } from '@element-plus/icons-vue';
import type { TableInstance } from 'element-plus';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts.ts';
import bulkShipmentOrderApi from '@/application/api/bulkShipmentOrderApi.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import Notifier from '@/framework/util/Notifier.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { BulkShipmentOrderDto } from '@/application/model/dto/BulkShipmentOrderDto.ts';

const props = defineProps<{
  bulkShipmentOrderId?: number;
  shipmentOrder?: BulkShipmentOrderDto;
}>();

const emit = defineEmits<{
  success: [order: BulkShipmentOrderDto];
  close: [];
}>();

const visible = ref(false);
const loading = ref(false);
const submitting = ref(false);
const availableBulks = ref<BulkShipmentDto[]>([]);
const selectedBulks = ref<BulkShipmentDto[]>([]);
const bulkShipmentTable = useTemplateRef<TableInstance>('bulkShipmentTable');

const open = () => {
  availableBulks.value = [];
  selectedBulks.value = [];
  visible.value = true;
  loadAvailableBulks();
};

const handleClose = () => {
  visible.value = false;
  emit('close');
};

const loadAvailableBulks = async () => {
  if (!props.bulkShipmentOrderId) return;
  loading.value = true;
  try {
    availableBulks.value = await bulkShipmentOrderApi.listAvailableBulkShipments(props.bulkShipmentOrderId);
  } finally {
    loading.value = false;
  }
};

const handleRowClick = (row: BulkShipmentDto) => {
  bulkShipmentTable.value?.toggleRowSelection(row);
};

const handleSubmit = async () => {
  if (!props.bulkShipmentOrderId) return;
  const ids = selectedBulks.value.filter(s => s.id != null).map(s => s.id!);
  if (!ids.length) return;
  submitting.value = true;
  try {
    const saved = await bulkShipmentOrderApi.addBulkShipments(props.bulkShipmentOrderId, ids);
    Notifier.messageSuccess(`已添加 ${ids.length} 个走货计划`);
    emit('success', saved);
    handleClose();
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? '添加失败');
  } finally {
    submitting.value = false;
  }
};

defineExpose({ open });
</script>