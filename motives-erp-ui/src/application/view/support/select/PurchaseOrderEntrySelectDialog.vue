<template>
  <el-dialog v-model="visible" :title="dialogTitle" append-to-body width="80%" @close="handleClose">
    <div class="p-2">
      <div v-if="contract" class="mb-4 p-4 bg-gray-50 rounded">
        <div class="grid grid-cols-4 gap-4 text-sm">
          <div>
            <span class="text-gray-500">合同编号：</span>
            <span class="font-medium">{{ contract.no }}</span>
          </div>
          <div>
            <span class="text-gray-500">供应商：</span>
            <span class="font-medium">{{ contract.supplier?.shortName || contract.supplier?.name || '-' }}</span>
          </div>
          <div>
            <span class="text-gray-500">客户：</span>
            <span class="font-medium">{{ contract.customer?.shortName || contract.customer?.name || '-' }}</span>
          </div>
          <div>
            <span class="text-gray-500">币种：</span>
            <span class="font-medium">{{ contract.currency || '-' }}</span>
          </div>
        </div>
      </div>

      <el-table
        ref="tableRef"
        :data="entries"
        border
        height="300"
        row-key="id"
        show-overflow-tooltip
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" :selectable="canSelectEntry" />
        <el-table-column label="物料编码" prop="material.code" width="120">
          <template #default="{ row }">
            <span>{{ row.material?.code || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="物料名称" prop="material.name" width="150">
          <template #default="{ row }">
            <span>{{ row.material?.name || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="款式" prop="style.name" width="120">
          <template #default="{ row }">
            <span>{{ row.style?.name || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="合同单价" prop="contractUnitPrice" width="100" align="right">
          <template #default="{ row }">
            <span>{{ formatMoney(row.contractUnitPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="采购数量" prop="purchaseQty" width="100" align="right">
          <template #default="{ row }">
            <span>{{ formatNumber(row.purchaseQty) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="已结算数量" prop="settledQty" width="100" align="right">
          <template #default="{ row }">
            <span>{{ formatNumber(row.settledQty) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="可用数量" width="100" align="right">
          <template #default="{ row }">
            <span :class="getAvailableQty(row) > 0 ? 'text-green-600' : 'text-gray-400'">
              {{ getAvailableQty(row) > 0 ? formatNumber(getAvailableQty(row)) : '已全部出货' }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="selectedEntries.length > 0" class="mt-4 p-4 bg-blue-50 rounded">
        <div class="text-sm text-blue-700 mb-3">以下信息将应用到所有选中条目</div>
        <el-form ref="formRef" :model="shipmentForm" label-width="8em" class="pr-8">
          <div class="grid grid-cols-3 gap-4">
            <el-form-item label="出口数量" prop="exportQuantity">
              <el-input-number v-model="shipmentForm.exportQuantity" :min="0" :precision="2" style="width: 100%" @change="handleExportQuantityChange" />
              <div v-if="quantityError" class="text-red-500 text-xs mt-1">{{ quantityError }}</div>
            </el-form-item>
            <el-form-item label="总毛重" prop="totalGrossWeight">
              <el-input-number v-model="shipmentForm.totalGrossWeight" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item label="总净重" prop="totalNetWeight">
              <el-input-number v-model="shipmentForm.totalNetWeight" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item label="总体积" prop="totalVolume">
              <el-input-number v-model="shipmentForm.totalVolume" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item label="总件数" prop="totalPackages">
              <el-input-number v-model="shipmentForm.totalPackages" :min="0" :precision="0" style="width: 100%" />
            </el-form-item>
            <el-form-item label="包装方式" prop="packagingMethod">
              <el-input v-model="shipmentForm.packagingMethod" />
            </el-form-item>
          </div>
        </el-form>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleCancel">取消</el-button>
      <el-button :disabled="selectedEntries.length === 0 || !!quantityError" :loading="loading" type="primary" @click="handleConfirm">确认添加</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, ref, useTemplateRef, watch } from 'vue';
import type { FormInstance, TableInstance } from 'element-plus';
import utils from '@/framework/util/Utils';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { PurchaseOrderEntryDto } from '@/application/model/dto/PurchaseOrderEntryDto';
import type { MaterialItem } from '@/application/model/command/AddMaterialFromContractCommand';

const visible = defineModel<boolean>();

const props = defineProps<{
  contract?: PurchaseOrderDto | null;
  entries?: PurchaseOrderEntryDto[];
  loading?: boolean;
}>();

const emits = defineEmits<{
  confirm: [items: MaterialItem[]];
  cancel: [];
}>();

const tableRef = useTemplateRef<TableInstance>('tableRef');
const formRef = useTemplateRef<FormInstance>('formRef');

const selectedEntries = ref<PurchaseOrderEntryDto[]>([]);
const quantityError = ref<string>('');

const shipmentForm = ref<MaterialItem>({
  exportQuantity: undefined,
  totalGrossWeight: undefined,
  totalNetWeight: undefined,
  totalVolume: undefined,
  totalPackages: undefined,
  packagingMethod: undefined,
});

const dialogTitle = computed(() => {
  return props.contract ? `选择合同条目 - 合同编号：${props.contract.no}` : '选择合同条目';
});

const formatNumber = (val?: number | null) => (val != null ? utils.formatter.number(val, { digits: 2 }) : '-');
const formatMoney = (val?: number | null) => (val != null ? utils.formatter.money(val) : '-');

const getAvailableQty = (entry: PurchaseOrderEntryDto) => {
  const purchaseQty = entry.purchaseQty || 0;
  const settledQty = entry.settledQty || 0;
  return purchaseQty - settledQty;
};

const canSelectEntry = (entry: PurchaseOrderEntryDto) => {
  return getAvailableQty(entry) > 0;
};

const handleSelectionChange = (entries: PurchaseOrderEntryDto[]) => {
  selectedEntries.value = entries;
  if (entries.length > 0) {
    const firstEntry = entries[0];
    shipmentForm.value.exportQuantity = getAvailableQty(firstEntry);
    validateQuantity();
  } else {
    shipmentForm.value.exportQuantity = undefined;
    quantityError.value = '';
  }
};

const handleExportQuantityChange = () => {
  validateQuantity();
};

const validateQuantity = () => {
  if (selectedEntries.value.length === 0 || shipmentForm.value.exportQuantity == null) {
    quantityError.value = '';
    return;
  }

  const exportQty = shipmentForm.value.exportQuantity;
  const hasExceeded = selectedEntries.value.some(entry => {
    const availableQty = getAvailableQty(entry);
    return exportQty > availableQty;
  });

  if (hasExceeded) {
    quantityError.value = '超过可用数量，请重新填写';
  } else {
    quantityError.value = '';
  }
};

const handleConfirm = () => {
  if (selectedEntries.value.length === 0) {
    return;
  }

  if (quantityError.value) {
    return;
  }

  const items: MaterialItem[] = selectedEntries.value.map(entry => ({
    purchaseOrderEntryId: entry.id,
    exportQuantity: shipmentForm.value.exportQuantity || getAvailableQty(entry),
    totalGrossWeight: shipmentForm.value.totalGrossWeight,
    totalNetWeight: shipmentForm.value.totalNetWeight,
    totalVolume: shipmentForm.value.totalVolume,
    totalPackages: shipmentForm.value.totalPackages,
    packagingMethod: shipmentForm.value.packagingMethod,
  }));

  emits('confirm', items);
};

const handleCancel = () => {
  visible.value = false;
  emits('cancel');
};

const handleClose = () => {
  selectedEntries.value = [];
  shipmentForm.value = {
    exportQuantity: undefined,
    totalGrossWeight: undefined,
    totalNetWeight: undefined,
    totalVolume: undefined,
    totalPackages: undefined,
    packagingMethod: undefined,
  };
  quantityError.value = '';
};

watch(visible, (newVal) => {
  if (!newVal) {
    handleClose();
  }
});
</script>
