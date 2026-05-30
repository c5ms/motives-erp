<template>
  <el-dialog v-model="visible" title="选择出货单" width="900px" :close-on-click-modal="false">
    <div class="mb-2">
      <el-date-picker v-model="shipDateStart" type="date" placeholder="走货日期开始" value-format="YYYY-MM-DD" style="width: 150px" clearable />
      <el-date-picker v-model="shipDateEnd" type="date" placeholder="走货日期结束" value-format="YYYY-MM-DD" style="width: 150px; margin-left: 8px" clearable />
      <el-button type="primary" @click="load" style="margin-left: 8px">查询</el-button>
    </div>
    <el-table :data="shipments" v-loading="loading" border height="350px" row-key="id" highlight-current-row @current-change="handleCurrentChange">
      <el-table-column label="出货单号" prop="no" min-width="120" />
      <el-table-column label="走货日期" prop="shipDate" align="center" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
      <el-table-column label="出运数量" prop="shipQuantity" align="center" width="90" />
      <el-table-column align="right" label="报关金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.currency)" />
      <el-table-column align="right" label="报关税金（参考）" min-width="140" prop="tariffAmount" :formatter="appGridFormatter.moneyFromRow(r => r.currency)" />
    </el-table>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="!selected" type="primary" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import { SystemConsts } from '@/application/common/SystemConsts';
import tariffSettlementApi from '@/application/api/tariffSettlementApi';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';

const props = defineProps<{
  settlementId: number;
}>();

const visible = defineModel<boolean>({ required: true });
const emits = defineEmits<{ change: [shipment: BulkShipmentDto | null] }>();

const shipments = ref<BulkShipmentDto[]>([]);
const selected = ref<BulkShipmentDto | null>(null);
const loading = ref(false);
const shipDateStart = ref<string>();
const shipDateEnd = ref<string>();

const load = async () => {
  try {
    loading.value = true;
    shipments.value = await tariffSettlementApi.listAvailableShipments(props.settlementId, shipDateStart.value, shipDateEnd.value);
  } finally {
    loading.value = false;
  }
};

const handleCurrentChange = (row: BulkShipmentDto | null) => {
  selected.value = row;
};

const confirm = () => {
  emits('change', selected.value);
  visible.value = false;
};

watch(visible, v => {
  if (v) {
    selected.value = null;
    shipDateStart.value = undefined;
    shipDateEnd.value = undefined;
    load();
  }
});
</script>