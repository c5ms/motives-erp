<template>
  <el-dialog v-model="visible" append-to-body width="80%" title="选择库存物料" @close="handleClose">
    <div class="p-2 size-full h-[680px]">
      <app-grid-view
        :grid="inventoryGrid"
        pagination
        query-form-label-width="5em"
        show-query-form
        @query="queryInventories"
      >
        <template #form>
          <app-grid-params-field label="物料品名">
            <el-input
              v-model="inventoryGridParams.query.materialName"
              clearable
              placeholder="按物料名称筛选"
              @keyup.enter="queryInventories(true)"
            />
          </app-grid-params-field>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryInventories()">查询</el-button>
          <el-button :icon="Undo" type="primary" @click="queryInventories(true)">重置</el-button>
        </template>

        <template #data>
          <el-table
            :data="inventoryGrid.rows"
            border
            height="100%"
            highlight-current-row
            row-key="id"
            @row-click="handleSelect"
          >
            <el-table-column label="ID" prop="id" width="70" align="center" />
            <el-table-column label="物料" min-width="260">
              <template #default="{row}">
                <material-cell v-if="row.material" :columns="2" :material="row.material" show-main border />
              </template>
            </el-table-column>
            <el-table-column label="供应商" min-width="160">
              <template #default="{row}">
                <supplier-cell v-if="row.supplier" :supplier="row.supplier" border />
              </template>
            </el-table-column>
            <el-table-column label="位置" min-width="160">
              <template #default="{row}">
                <div v-if="row.locationType === InventoryLocationType.FACTORY.name && row.factory">
                  <factory-cell :factory="row.factory" show-biz-type border />
                </div>
                <div v-else-if="row.locationType === InventoryLocationType.WAREHOUSE.name && row.locationSupplier">
                  <span class="text-gray-500">供应商:</span>
                  <supplier-cell :supplier="row.locationSupplier" border />
                </div>
                <div v-else class="text-gray-400">-</div>
              </template>
            </el-table-column>
            <el-table-column label="可用数量" width="140">
              <template #default="{row}">
                {{ row.availableQty }}
                {{ row.material?.baseUnit ? bizDictionary.MaterialUnit.findLabel(row.material.baseUnit) : '' }}
              </template>
            </el-table-column>
            <el-table-column label="单价" width="120">
              <template #default="{row}">
                {{ formatMoney(row.unitPrice) }}
              </template>
            </el-table-column>
            <el-table-column label="总价值" width="120">
              <template #default="{row}">
                {{ formatMoney((row.availableQty || 0) * (row.unitPrice || 0)) }}
              </template>
            </el-table-column>
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search, Undo} from "@icon-park/vue-next";
import type InventoryDto from "@/application/model/dto/InventoryDto.ts";
import type InventoryQuery from "@/application/model/query/InventoryQuery.ts";
import inventoryApi from "@/application/api/inventoryApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import InventoryLocationType from "@/application/model/enums/InventoryLocationType.ts";

const props = defineProps<{
  materialId?: number | null;
}>();

const emits = defineEmits<{
  change: [inventory: InventoryDto | null];
}>();

const visible = defineModel<boolean>();

const inventoryGrid = useDataGrid<InventoryDto>();
const inventoryGridParams = useDataGridParams<InventoryQuery>({});

const formatMoney = (amount?: number | null) => {
  if (amount == null) {
    return "-";
  }
  return utils.formatter.money(amount, {currency: "CNY", digits: 2});
};

const queryInventories = async (reset: boolean = false) => {
  try {
    if (reset) {
      inventoryGridParams.reset();
    }
    inventoryGrid.startLoading();
    const result = await inventoryApi.queryTransferMaterial(inventoryGridParams.query, inventoryGrid.pagination);
    inventoryGrid.updatePage(result);
  } catch (error) {
    inventoryGrid.clear();
    Notifier.messageError((error as Error).message || "加载库存失败");
  } finally {
    inventoryGrid.finishLoading();
  }
};

const handleSelect = (row: InventoryDto) => {
  emits("change", row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(
  visible,
  newVal => {
    if (newVal) {
      queryInventories(true);
    }
  }
);

watch(
  () => props.materialId,
  () => {
    if (visible.value) {
      queryInventories(true);
    }
  }
);
</script>

