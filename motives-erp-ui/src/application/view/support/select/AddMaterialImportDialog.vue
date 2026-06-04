<template>
  <el-dialog v-model="visible" append-to-body title="新增物料进口明细" width="90%" @close="handleClose">
    <div class="p-2">
      <div class="mb-4 flex items-center gap-4">
        <el-input v-model="queryParams.contractNo" clearable placeholder="合同编号" style="width: 150px" />
        <el-input v-model="queryParams.materialName" clearable placeholder="物料名称" style="width: 150px" />
        <el-input v-model="queryParams.bulkOrderNo" clearable placeholder="订单编号" style="width: 150px" />
        <el-select
          v-model="queryParams.supplierId"
          clearable
          filterable
          placeholder="供应商"
          style="width: 150px"
        >
          <el-option v-for="item in supplierOptions" :key="item.id" :label="item.shortName || item.name" :value="item.id" />
        </el-select>
        <el-button :icon="Search" type="primary" @click="handleQuery">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="handleReset">重置</el-button>
      </div>

      <el-table
        ref="tableRef"
        :data="grid.rows"
        :row-class-name="getRowClassName"
        border
        height="500px"
        row-key="scheduleId"
        show-overflow-tooltip
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="40" align="center" />
        <el-table-column label="合同编号" prop="contractNo" width="100" />
        <el-table-column label="物料名称" prop="materialName" width="120" />
        <el-table-column label="款式" prop="styleName" width="80">
          <template #default="{ row }">
            <span>{{ row.styleName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单编号" prop="bulkOrderNo" width="100">
          <template #default="{ row }">
            <span>{{ row.bulkOrderNo || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="工厂" prop="factoryName" width="100">
          <template #default="{ row }">
            <span>{{ row.factoryName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="采购数量" prop="purchaseQuantity" width="80" align="right">
          <template #default="{ row }">
            <span>{{ formatNumber(row.purchaseQuantity) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="进口数量" width="100">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.importQty"
              type="number"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="毛重(KG)" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.totalGrossWeight"
              type="number"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="净重(KG)" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.totalNetWeight"
              type="number"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="体积(M³)" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.totalVolume"
              type="number"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="件数" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.totalPackages"
              type="number"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="包装方式" width="100">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.packagingMethod"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="采购币种" width="80">
          <template #default="{ row }">
            <span>{{ row.currency || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="汇率" width="80">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.exchangeRate"
              type="number"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="合同单价" width="100">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.contractUnitPrice"
              type="number"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="HS编码" width="100">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.hsCode"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="品牌" width="100">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.brand"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="国内产地" width="100">
          <template #default="{ row }">
            <el-input
              v-if="row.scheduleId && selectedIds.includes(row.scheduleId)"
              v-model="row.inlandOrigin"
              :disabled="!row.scheduleId || !selectedIds.includes(row.scheduleId)"
              size="small"
              style="width: 100%"
            />
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-2 flex items-center justify-between">
        <div class="text-sm text-gray-500">
          已选：<span class="text-blue-600 font-medium">{{ selectedItems.length }}</span> 条物料
        </div>
        <el-pagination
          v-model:current-page="grid.page.curr"
          v-model:page-size="grid.page.size"
          :page-sizes="[50, 100, 200]"
          :total="grid.total"
          background
          layout="total, sizes, prev, pager, next"
          small
          @size-change="handleQuery"
          @current-change="handleQuery"
        />
      </div>
    </div>

    <template #footer>
      <el-button @click="handleCancel">取消</el-button>
      <el-button :disabled="selectedItems.length === 0" :loading="submitting" type="primary" @click="handleConfirm">确认添加</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef, watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import type { TableInstance } from 'element-plus';
import utils from '@/framework/util/Utils';
import useDataGrid from '@/framework/util/useDataGrid';
import purchaseOrderApi from '@/application/api/purchaseOrderApi';
import supplierApi from '@/application/api/supplierApi';
import type { AvailableScheduleDto } from '@/application/model/dto/AvailableScheduleDto';
import type { SupplierDto } from '@/application/model/dto/SupplierDto';

const visible = defineModel<boolean>();

const props = defineProps<{
  loading?: boolean;
}>();

const emits = defineEmits<{
  confirm: [items: any[]];
  cancel: [];
}>();

const tableRef = useTemplateRef<TableInstance>('tableRef');

const grid = useDataGrid<AvailableScheduleDto>({ pageNumber: 1, pageSize: 50 });
const selectedItems = ref<AvailableScheduleDto[]>([]);
const selectedIds = ref<number[]>([]);
const supplierOptions = ref<SupplierDto[]>([]);
const submitting = ref(false);

const queryParams = ref({
  contractNo: '',
  materialName: '',
  bulkOrderNo: '',
  supplierId: null as number | null,
});

const formatNumber = (val?: number | null) => (val != null ? utils.formatter.number(val, { digits: 2 }) : '-');

const getRowClassName = ({ row }: { row: AvailableScheduleDto }) => {
  if (row.scheduleId && selectedIds.value.includes(row.scheduleId)) {
    return 'row-selected';
  }
  return '';
};

const loadSupplierOptions = async () => {
  try {
    const result = await supplierApi.search('');
    supplierOptions.value = result?.items ?? [];
  } catch {
    supplierOptions.value = [];
  }
};

const handleQuery = async () => {
  try {
    grid.startLoading();
    const query = {
      contractNo: queryParams.value.contractNo || undefined,
      materialName: queryParams.value.materialName || undefined,
      bulkOrderNo: queryParams.value.bulkOrderNo || undefined,
      supplierId: queryParams.value.supplierId || undefined,
    };
    const result = await purchaseOrderApi.queryAvailableSchedulesForShipment(query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleReset = () => {
  queryParams.value = {
    contractNo: '',
    materialName: '',
    bulkOrderNo: '',
    supplierId: null,
  };
  grid.page.curr = 1;
  handleQuery();
};

const handleSelectionChange = (items: AvailableScheduleDto[]) => {
  selectedItems.value = items;
  selectedIds.value = items.map(item => item.scheduleId!).filter(id => id !== undefined);

  for (const item of items) {
    if (item.importQty == null) {
      item.importQty = item.purchaseQuantity ?? 0;
    }
    if (item.purchaseCurrency == null) {
      item.purchaseCurrency = item.currency;
    }
  }
};

const handleConfirm = () => {
  if (selectedItems.value.length === 0) {
    return;
  }

  submitting.value = true;

  const items = selectedItems.value.map(schedule => ({
    purchaseScheduleId: schedule.scheduleId!,
    importQty: schedule.importQty ?? schedule.purchaseQuantity ?? 0,
    totalGrossWeight: schedule.totalGrossWeight,
    totalNetWeight: schedule.totalNetWeight,
    totalVolume: schedule.totalVolume,
    totalPackages: schedule.totalPackages,
    packagingMethod: schedule.packagingMethod,
    purchaseCurrency: schedule.currency || schedule.purchaseCurrency,
    exchangeRate: schedule.exchangeRate,
    contractUnitPrice: schedule.contractUnitPrice,
    hsCode: schedule.hsCode,
    brand: schedule.brand,
    inlandOrigin: schedule.inlandOrigin,
  }));

  emits('confirm', items);
};

const handleCancel = () => {
  visible.value = false;
  emits('cancel');
};

const handleClose = () => {
  grid.clear();
  selectedItems.value = [];
  selectedIds.value = [];
  submitting.value = false;
  queryParams.value = {
    contractNo: '',
    materialName: '',
    bulkOrderNo: '',
    supplierId: null,
  };
};

watch(visible, (newVal) => {
  if (newVal) {
    loadSupplierOptions();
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