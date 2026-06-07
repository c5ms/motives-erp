<template>
  <el-dialog v-model="visible" append-to-body title="添加进口物料复出口" width="90%" @close="handleClose">
    <div class="p-2">
      <div class="mb-4 flex items-center gap-4">
        <el-input v-model="queryParams.importOrderNo" clearable placeholder="进口单号" style="width: 150px" />
        <el-input v-model="queryParams.materialName" clearable placeholder="物料名称" style="width: 150px" />
        <el-button :icon="Search" type="primary" @click="handleQuery">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="handleReset">重置</el-button>
      </div>

      <el-table
        ref="tableRef"
        :data="filteredRows"
        border
        height="500px"
        :row-key="(row: any) => row.materialImportId"
        show-overflow-tooltip
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="40" align="center" />
        <el-table-column label="进口单号" prop="importOrderNo" width="120" />
        <el-table-column label="物料名称" prop="materialName" width="120" />
        <el-table-column label="供应商" prop="supplierShortName" width="100" />
        <el-table-column label="进口数量" width="90" align="right">
          <template #default="{ row }">
            <span>{{ formatNumber(row.importQty) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="已复出口" width="90" align="right">
          <template #default="{ row }">
            <span>{{ formatNumber(row.reExportedQty) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="可复出口" width="90" align="right">
          <template #default="{ row }">
            <span class="text-green-600 font-medium">{{ formatNumber(row.availableQty) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="复出口数量" width="100">
          <template #default="{ row }">
            <el-input
              v-if="row.materialImportId && selectedIds.includes(row.materialImportId)"
              v-model="row.exportQuantity"
              type="number"
              :disabled="!row.materialImportId || !selectedIds.includes(row.materialImportId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="毛重(KG)" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.materialImportId && selectedIds.includes(row.materialImportId)"
              v-model="row.totalGrossWeight"
              type="number"
              :disabled="!row.materialImportId || !selectedIds.includes(row.materialImportId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="净重(KG)" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.materialImportId && selectedIds.includes(row.materialImportId)"
              v-model="row.totalNetWeight"
              type="number"
              :disabled="!row.materialImportId || !selectedIds.includes(row.materialImportId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="体积(M³)" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.materialImportId && selectedIds.includes(row.materialImportId)"
              v-model="row.totalVolume"
              type="number"
              :disabled="!row.materialImportId || !selectedIds.includes(row.materialImportId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="件数" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.materialImportId && selectedIds.includes(row.materialImportId)"
              v-model="row.totalPackages"
              type="number"
              :disabled="!row.materialImportId || !selectedIds.includes(row.materialImportId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="包装方式" width="100">
          <template #default="{ row }">
            <el-input
              v-if="row.materialImportId && selectedIds.includes(row.materialImportId)"
              v-model="row.packagingMethod"
              :disabled="!row.materialImportId || !selectedIds.includes(row.materialImportId)"
              size="small"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-2 flex items-center justify-between">
        <div class="text-sm text-gray-500">
          已选：<span class="text-blue-600 font-medium">{{ selectedItems.length }}</span> 条进口物料
        </div>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleCancel">取消</el-button>
      <el-button :disabled="selectedItems.length === 0" :loading="submitting" type="primary" @click="handleConfirm">确认添加</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, ref, useTemplateRef, watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import type { TableInstance } from 'element-plus';
import utils from '@/framework/util/Utils';
import materialExportOrderApi from '@/application/api/materialExportOrderApi';
import type { AvailableImportDto } from '@/application/model/dto/AvailableImportDto';
import type { ImportItem } from '@/application/model/command/AddMaterialFromImportCommand';

interface RowData extends AvailableImportDto {
  exportQuantity?: number;
  totalGrossWeight?: number;
  totalNetWeight?: number;
  totalVolume?: number;
  totalPackages?: number;
  packagingMethod?: string;
}

const visible = defineModel<boolean>();

const props = defineProps<{
  loading?: boolean;
}>();

const emits = defineEmits<{
  confirm: [items: ImportItem[]];
  cancel: [];
}>();

const tableRef = useTemplateRef<TableInstance>('tableRef');

const allRows = ref<RowData[]>([]);
const selectedItems = ref<RowData[]>([]);
const selectedIds = ref<number[]>([]);
const submitting = ref(false);

const queryParams = ref({
  importOrderNo: '',
  materialName: '',
});

const filteredRows = computed(() => {
  return allRows.value.filter(row => {
    if (queryParams.value.importOrderNo && !row.importOrderNo?.includes(queryParams.value.importOrderNo)) return false;
    if (queryParams.value.materialName && !row.materialName?.includes(queryParams.value.materialName)) return false;
    return true;
  });
});

const formatNumber = (val?: number | null) => (val != null ? utils.formatter.number(val, { digits: 2 }) : '-');

const handleQuery = async () => {
  try {
    tableRef.value?.clearSelection();
    allRows.value = await materialExportOrderApi.listAvailableImports();
  } catch {
    allRows.value = [];
  }
};

const handleReset = () => {
  queryParams.value = {
    importOrderNo: '',
    materialName: '',
  };
};

const handleSelectionChange = (items: RowData[]) => {
  selectedItems.value = items;
  selectedIds.value = items.map(item => item.materialImportId!).filter(id => id !== undefined);

  for (const item of items) {
    if (item.exportQuantity == null) {
      item.exportQuantity = item.availableQty ?? 0;
    }
  }
};

const handleConfirm = () => {
  if (selectedItems.value.length === 0) return;

  submitting.value = true;

  const items: ImportItem[] = selectedItems.value.map(row => ({
    materialImportId: row.materialImportId!,
    exportQuantity: row.exportQuantity ?? row.availableQty ?? 0,
    totalGrossWeight: row.totalGrossWeight,
    totalNetWeight: row.totalNetWeight,
    totalVolume: row.totalVolume,
    totalPackages: row.totalPackages,
    packagingMethod: row.packagingMethod,
  }));

  emits('confirm', items);
};

const handleCancel = () => {
  visible.value = false;
  emits('cancel');
};

const handleClose = () => {
  allRows.value = [];
  selectedItems.value = [];
  selectedIds.value = [];
  submitting.value = false;
  queryParams.value = {
    importOrderNo: '',
    materialName: '',
  };
};

watch(visible, (newVal) => {
  if (newVal) {
    handleQuery();
  } else {
    handleClose();
  }
});
</script>

<style scoped>
.row-selected {
  background-color: #ecf5ff;
}
</style>
