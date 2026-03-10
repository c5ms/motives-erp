<template>
  <el-dialog v-model="visible" append-to-body width="80%" title="选择库存物料（可多选）" @close="handleClose">
    <div class="p-2 size-full h-[680px]">
      <app-grid-view
        :grid="inventoryGrid"
        pagination
        query-form-label-width="5em"
        show-query-form
        @query="queryInventories"
      >
        <template #form>
          <app-grid-param label="物料品名">
            <el-input
              v-model="inventoryGridParams.query.materialName"
              clearable
              placeholder="请输入物料品名"
              @keyup.enter="queryInventories()"
            />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryInventories()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryInventories(true)">重置</el-button>
        </template>

        <template #data>
          <el-table
            ref="tableRef"
            :data="inventoryGrid.rows"
            border
            height="100%"
            row-key="id"
            highlight-current-row
            @row-click="handleRowClick"
            @selection-change="(selection: InventoryDto[]) => (selectedRows = selection)"
          >
            <el-table-column type="selection" width="55" align="center"/>
            <el-table-column label="ID" prop="id" width="70" align="center"/>
            <el-table-column label="物料" min-width="260">
              <template #default="{row}">
                <material-cell v-if="row.material" :columns="2" :material="row.material" show-main border/>
              </template>
            </el-table-column>
            <el-table-column label="供应商" min-width="160">
              <template #default="{row}">
                <supplier-cell v-if="row.supplier" :supplier="row.supplier" border/>
              </template>
            </el-table-column>
            <el-table-column label="位置" min-width="160">
              <template #default="{row}">
                <div v-if="row.locationType === InventoryLocationType.FACTORY.name && row.factory">
                  <factory-cell :factory="row.factory" show-biz-type border/>
                </div>
                <div v-else-if="row.locationType === InventoryLocationType.WAREHOUSE.name && row.locationSupplier">
                  <span class="text-gray-500">供应商:</span>
                  <supplier-cell :supplier="row.locationSupplier" border/>
                </div>
                <div v-else class="text-gray-400">-</div>
              </template>
            </el-table-column>
            <el-table-column label="转换" width="140" align="center">
              <template #default="{row}">
                <div v-if="row.material?.conversionRate != null" class="flex items-center justify-center space-x-0.5 text-xs">
                  <span class="text-gray-400">转换：</span>
                  <span>1</span>
                  <span>{{ bizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit!) }}</span>
                  <span>=</span>
                  <span class="font-semibold text-amber-600">{{ row.material?.conversionRate }}</span>
                  <span>{{ bizDictionary.MaterialUnit.findLabel(row.material?.baseUnit!) }}</span>
                </div>
                <span v-else class="text-gray-400">-</span>
              </template>
            </el-table-column>
            <el-table-column label="数量信息" width="200">
              <template #default="{row}">
                <div v-if="row.material" class="rich-cell-box">
                  <div class="space-y-1 text-xs">
                    <div class="flex justify-between">
                      <span class="text-gray-500">总数量:</span>
                      <span class="text-orange-600 font-semibold">
                        {{ formatNumber(row.totalQty) }}
                        {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
                      </span>
                    </div>
                    <div class="flex justify-between">
                      <span class="text-gray-500">可用数量:</span>
                      <span class="text-orange-600 font-semibold">
                        {{ formatNumber(row.availableQty) }}
                        {{ row.material?.purchaseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) : '' }}
                      </span>
                    </div>
                    <div class="flex justify-between">
                      <span class="text-gray-500">总量:</span>
                      <span>{{ formatNumber((row.totalQty || 0) * (row.material?.conversionRate ?? 1)) }}{{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}</span>
                    </div>
                    <div class="flex justify-between">
                      <span class="text-gray-500">可用(基本):</span>
                      <span>{{ formatNumber((row.availableQty || 0) * (row.material?.conversionRate ?? 1)) }}{{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}</span>
                    </div>
                  </div>
                </div>
                <span v-else class="text-gray-400">-</span>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="130">
              <template #default="{row}">
                {{ formatMoney(row.unitPrice) }}
              </template>
            </el-table-column>
            <el-table-column label="总价值" width="130">
              <template #default="{row}">
                {{ formatMoney((row.availableQty || 0) * (row.unitPrice || 0)) }}
              </template>
            </el-table-column>
          </el-table>
        </template>
      </app-grid-view>
    </div>
    <template #footer>
      <span class="text-gray-600">已选 {{ selectedRows.length }} 条</span>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :disabled="selectedRows.length === 0" @click="handleConfirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {RefreshLeft, Search} from "@element-plus/icons-vue";
import type InventoryDto from "@/application/model/dto/InventoryDto.ts";
import type InventoryQuery from "@/application/model/query/InventoryQuery.ts";
import inventoryApi from "@/application/api/inventoryApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import InventoryLocationType from "@/application/model/enums/InventoryLocationType.ts";

const props = defineProps<{
  materialId?: number | null;
  excludeInventoryIds?: number[];
}>();

const emits = defineEmits<{
  change: [inventories: InventoryDto[]];
}>();

const visible = defineModel<boolean>();

const tableRef = ref<InstanceType<typeof import("element-plus").ElTable> | null>(null);
const inventoryGrid = useDataGrid<InventoryDto>();
const inventoryGridParams = useDataGridParams<InventoryQuery>({});
const selectedRows = ref<InventoryDto[]>([]);

const handleRowClick = (row: InventoryDto) => {
  tableRef.value?.toggleRowSelection(row);
};

const formatMoney = (amount?: number | null) => {
  if (amount == null) {
    return "-";
  }
  return utils.formatter.money(amount, {currency: "CNY", digits: 2});
};

const formatNumber = (value?: number | null) => {
  if (value == null) return "-";
  return utils.formatter.number(value, {digits: 2});
};

const queryInventories = async (reset: boolean = false) => {
  try {
    if (reset) {
      inventoryGridParams.reset();
    }
    inventoryGrid.startLoading();
    const query = {...inventoryGridParams.query};
    if (props.excludeInventoryIds?.length) {
      query.excludeInventoryIds = props.excludeInventoryIds;
    }
    const result = await inventoryApi.queryInventoryMaterial(query, inventoryGrid.pagination);
    inventoryGrid.updatePage(result);
  } catch (error) {
    inventoryGrid.clear();
    Notifier.messageError((error as Error).message || "加载库存失败");
  } finally {
    inventoryGrid.finishLoading();
  }
};

const handleConfirm = () => {
  emits("change", selectedRows.value);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(
  visible,
  newVal => {
    if (newVal) {
      selectedRows.value = [];
      queryInventories(true);
    }
  }
);

watch(
  () => [props.materialId, props.excludeInventoryIds],
  () => {
    if (visible.value) {
      queryInventories(true);
    }
  },
  {deep: true}
);
</script>
