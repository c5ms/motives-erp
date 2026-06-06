<template>
  <el-dialog v-model="visible" destroy-on-close title="选择走货数据" width="900px">
    <div class="mb-2">
      <el-form :inline="true" size="small">
        <el-form-item label="走货单号">
          <el-input v-model="query.no" clearable placeholder="走货单号" style="width: 140px" />
        </el-form-item>
        <el-form-item label="发票号">
          <el-input v-model="query.invoiceNo" clearable placeholder="发票号" style="width: 140px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-table
      ref="tableRef"
      :data="rows"
      border
      max-height="400px"
      row-key="id"
      size="small"
      show-overflow-tooltip
      @selection-change="(s: AvailableShipmentDto[]) => selected = s"
    >
      <el-table-column type="selection" width="40" />
      <el-table-column label="走货单号" prop="no" width="140" />
      <el-table-column label="发票号" prop="invoiceNo" width="120" />
      <el-table-column label="出货日期" prop="shipDate" width="100" />
      <el-table-column label="出货工厂" min-width="100">
        <template #default="{ row }">{{ row.outboundFactory?.shortName || '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" min-width="100">
        <template #default="{ row }">{{ row.customer?.shortName || '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" min-width="100">
        <template #default="{ row }">{{ row.style?.bulkStyleNo || '-' }}</template>
      </el-table-column>
      <el-table-column align="right" label="走货数量" prop="shipQuantity" width="80" />
      <el-table-column align="right" label="总价" width="100">
        <template #default="{ row }">{{ moneyCn(row.totalAmount) }}</template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="selected.length === 0" type="primary" @click="handleConfirm">确认 ({{ selected.length }})</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch, computed } from "vue";
import materialInvoiceCounterpartRegisterApi, { type AvailableShipmentQuery } from "@/application/api/materialInvoiceCounterpartRegisterApi.ts";
import type { AvailableShipmentDto } from "@/application/model/dto/AvailableShipmentDto.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";

const props = defineProps<{
  modelValue: boolean;
  companyId?: number;
}>();

const emit = defineEmits<{
  (e: "update:modelValue", v: boolean): void;
  (e: "confirm", shipments: AvailableShipmentDto[]): void;
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit("update:modelValue", v),
});

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

const query = ref<AvailableShipmentQuery>({});
const rows = ref<AvailableShipmentDto[]>([]);
const selected = ref<AvailableShipmentDto[]>([]);
const loading = ref(false);

const handleQuery = async () => {
  if (!props.companyId) {
    Notifier.messageWarning("请先选择往来账户");
    return;
  }
  loading.value = true;
  try {
    rows.value = await materialInvoiceCounterpartRegisterApi.listAvailableShipments({
      companyId: props.companyId,
      ...query.value,
    });
  } finally {
    loading.value = false;
  }
};

const handleConfirm = () => {
  emit("confirm", selected.value);
  visible.value = false;
};

watch(visible, (v) => {
  if (v && props.companyId) {
    query.value = { companyId: props.companyId };
    handleQuery();
  }
});
</script>